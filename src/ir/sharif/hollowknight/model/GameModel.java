package ir.sharif.hollowknight.model;

import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class GameModel {
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;
    public static final int WORLD_WIDTH = 6200;
    public static final int FLOOR_Y = 610;
    public static final int BOSS_GATE_X = 5320;
    public static final int BOSS_GATE_WIDTH = 28;
    public static final int BOSS_TRIGGER_X = BOSS_GATE_X + BOSS_GATE_WIDTH + 8;

    public enum Screen {
        MAIN, START, SETTINGS, GUIDE, ACHIEVEMENTS, GAME, PAUSE, INVENTORY, END
    }

    public enum Charm {
        SOUL_CATCHER("Soul Catcher", "More soul from every successful strike."),
        DASHMASTER("Dashmaster", "Reduces the dash cooldown."),
        STRENGTH("Unbreakable Strength", "Increases nail damage."),
        QUICK_SLASH("Quick Slash", "Reduces attack cooldown."),
        QUICK_FOCUS("Quick Focus", "Reduces focus duration.");

        public final String title;
        public final String description;

        Charm(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    public enum Achievement {
        COMPLETION("Completion", "Finish the game"),
        SPEEDRUN("Speedrun", "Finish in under five minutes"),
        TRUE_HUNTER("True Hunter", "Defeat every enemy type"),
        FALSE_KNIGHT("Defeat False Knight", "Win the boss fight"),
        EXPLORER("Explorer", "Reach Crystal Peaks");

        public final String title;
        public final String description;

        Achievement(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    public enum EnemyType {
        CRAWLID, MOSQUITO, HUSK_HORNHEAD, CRYSTAL_GUARDIAN
    }

    public final Player player = new Player();
    public final List<Platform> platforms = new ArrayList<>();
    public final List<Rectangle> spikes = new ArrayList<>();
    public final List<Enemy> enemies = new ArrayList<>();
    public final List<Projectile> projectiles = new ArrayList<>();
    public final EnumMap<Charm, Boolean> charms = new EnumMap<>(Charm.class);
    public final EnumMap<Achievement, Boolean> achievements = new EnumMap<>(Achievement.class);
    public final Set<Integer> keys = new HashSet<>();
    public final Set<EnemyType> defeatedTypes = EnumSet.noneOf(EnemyType.class);
    public final Settings settings = new Settings();
    public final boolean[] saveSlots = new boolean[4];
    public final Random random = new Random();

    public Screen screen = Screen.MAIN;
    public Screen previousScreen = Screen.MAIN;
    public Boss boss;
    public double cameraX;
    public double shake;
    public double elapsedSeconds;
    public int deaths;
    public int kills;
    public int selectedSave;
    public String toast = "";
    public double toastTime;
    public double wraithTime;
    public boolean godMode;
    public boolean noclip;
    public boolean bossGateClosed;
    public boolean dialogueActive;
    public boolean zoteIntroduced;
    public int dialogueIndex;
    public final double zoteX = 2725;
    public final double zoteY = FLOOR_Y - 65;
    public String dialogueText = "";
    public int pendingSound;

    public GameModel() {
        for (Charm charm : Charm.values()) {
            charms.put(charm, false);
        }
        for (Achievement achievement : Achievement.values()) {
            achievements.put(achievement, false);
        }
        buildWorld();
        resetPlayer();
    }

    public void newGame() {
        elapsedSeconds = 0;
        deaths = 0;
        kills = 0;
        godMode = false;
        noclip = false;
        bossGateClosed = false;
        projectiles.clear();
        defeatedTypes.clear();
        dialogueActive = false;
        dialogueIndex = 0;
        dialogueText = "";
        zoteIntroduced = false;
        wraithTime = 0;
        for (Achievement achievement : Achievement.values()) {
            achievements.put(achievement, false);
        }
        for (Charm charm : Charm.values()) {
            charms.put(charm, false);
        }
        buildEnemies();
        boss = new Boss(5520, FLOOR_Y - 130);
        resetPlayer();
        screen = Screen.GAME;
        toast("Forgotten Crossroads");
    }

    public void update(double dt) {
        if (screen != Screen.GAME) {
            return;
        }
        dt = Math.min(dt, 0.033);
        elapsedSeconds += dt;
        if (toastTime > 0) {
            toastTime -= dt;
        }
        updatePlayer(dt);
        updateEnemies(dt);
        updateBoss(dt);
        updateProjectiles(dt);
        resolveHazards();
        updateCamera(dt);
        if (player.x > 3050 && !Boolean.TRUE.equals(achievements.get(Achievement.EXPLORER))) {
            unlock(Achievement.EXPLORER);
            toast("Crystal Peaks");
        }
    }

    private void updatePlayer(double dt) {
        Player p = player;
        wraithTime = Math.max(0, wraithTime - dt);
        if (dialogueActive) {
            p.vx = 0;
            p.vy = 0;
            return;
        }
        boolean left = keys.contains(settings.leftKey);
        boolean right = keys.contains(settings.rightKey);

        if (noclip) {
            p.vx = (right ? 500 : 0) - (left ? 500 : 0);
            p.vy = (keys.contains(settings.downKey) ? 500 : 0)
                    - (keys.contains(settings.jumpKey) ? 500 : 0);
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.x = clamp(p.x, 0, WORLD_WIDTH - p.w);
            p.y = clamp(p.y, 20, HEIGHT - p.h);
            return;
        }

        double acceleration = p.onGround ? 2300 : 1450;
        if (left == right) {
            p.vx = approach(p.vx, 0, (p.onGround ? 2300 : 650) * dt);
        } else {
            int direction = right ? 1 : -1;
            p.facing = direction;
            p.vx = approach(p.vx, direction * 310, acceleration * dt);
        }

        if (p.dashTime > 0) {
            p.dashTime -= dt;
            p.vx = p.facing * 820;
            p.vy = 0;
        } else {
            p.vy += 1750 * dt;
        }
        p.dashCooldown = Math.max(0, p.dashCooldown - dt);
        p.attackCooldown = Math.max(0, p.attackCooldown - dt);
        p.invincibleTime = Math.max(0, p.invincibleTime - dt);

        if (keys.contains(settings.focusKey) && p.onGround && p.health < p.maxHealth && p.soul >= 33) {
            p.focusTime += dt;
            p.vx = 0;
            double required = charms.get(Charm.QUICK_FOCUS) ? 0.9 : 1.5;
            if (p.focusTime >= required) {
                p.health++;
                p.soul -= 33;
                p.focusTime = 0;
                pendingSound = 4;
                toast("Mask restored");
            }
        } else {
            p.focusTime = 0;
        }

        movePlayerX(p.vx * dt);
        p.onGround = false;
        movePlayerY(p.vy * dt);
        p.x = clamp(p.x, 0, WORLD_WIDTH - p.w);

        if (p.y > HEIGHT + 100) {
            damagePlayer(1);
            respawnAtSafeSpot();
        }
        if (p.onGround && isSafeCheckpoint(p.bounds())) {
            p.safeX = p.x;
            p.safeY = p.y;
            p.doubleJumpAvailable = true;
            p.airDashAvailable = true;
        }
    }

    private void movePlayerX(double amount) {
        Player p = player;
        p.x += amount;
        Rectangle box = p.bounds();
        for (Platform platform : platforms) {
            if (box.intersects(platform.bounds)) {
                if (amount > 0) {
                    p.x = platform.bounds.x - p.w;
                } else if (amount < 0) {
                    p.x = platform.bounds.x + platform.bounds.width;
                }
                p.vx = 0;
                box = p.bounds();
            }
        }
        if (bossGateClosed && p.x < BOSS_GATE_X + BOSS_GATE_WIDTH
                && p.x + p.w > BOSS_GATE_X) {
            p.x = BOSS_GATE_X + BOSS_GATE_WIDTH + 1;
            p.vx = Math.max(0, p.vx);
        }
    }

    private void movePlayerY(double amount) {
        Player p = player;
        p.y += amount;
        Rectangle box = p.bounds();
        for (Platform platform : platforms) {
            if (box.intersects(platform.bounds)) {
                if (amount > 0) {
                    p.y = platform.bounds.y - p.h;
                    p.vy = 0;
                    p.onGround = true;
                } else if (amount < 0) {
                    p.y = platform.bounds.y + platform.bounds.height;
                    p.vy = 0;
                }
                box = p.bounds();
            }
        }
    }

    private void updateEnemies(double dt) {
        for (Enemy enemy : enemies) {
            if (!enemy.alive) {
                continue;
            }
            enemy.cooldown -= dt;
            double dx = player.x - enemy.x;
            double dy = player.y - enemy.y;
            switch (enemy.type) {
                case CRAWLID -> {
                    enemy.x += enemy.direction * enemy.speed * dt;
                    if (enemy.x < enemy.minX || enemy.x > enemy.maxX) {
                        enemy.direction *= -1;
                    }
                }
                case MOSQUITO -> {
                    if (enemy.stateTime > 0) {
                        enemy.stateTime -= dt;
                        enemy.x += enemy.attackVx * dt;
                        enemy.y += enemy.attackVy * dt;
                    } else if (Math.hypot(dx, dy) < 520 && enemy.cooldown <= 0) {
                        double length = Math.max(1, Math.hypot(dx, dy));
                        enemy.attackVx = dx / length * 340;
                        enemy.attackVy = dy / length * 340;
                        enemy.stateTime = 0.85;
                        enemy.cooldown = 1.7;
                    } else {
                        enemy.y += Math.sin(elapsedSeconds * 2 + enemy.spawnX) * 25 * dt;
                    }
                }
                case HUSK_HORNHEAD -> {
                    if (Math.abs(dx) < 420 && Math.abs(dy) < 100) {
                        enemy.direction = dx > 0 ? 1 : -1;
                        enemy.x += enemy.direction * 330 * dt;
                        enemy.patrolTime = 2.5;
                        enemy.stateTime = 0;
                    } else if (enemy.stateTime > 0) {
                        enemy.stateTime -= dt;
                    } else {
                        enemy.x += enemy.direction * enemy.speed * dt;
                        enemy.patrolTime -= dt;
                        if (enemy.patrolTime <= 0) {
                            enemy.stateTime = 1.0;
                            enemy.patrolTime = 2.5;
                        }
                        if (enemy.x < enemy.minX || enemy.x > enemy.maxX) {
                            enemy.direction *= -1;
                        }
                    }
                }
                case CRYSTAL_GUARDIAN -> {
                    enemy.direction = dx > 0 ? 1 : -1;
                    if (enemy.enraged) {
                        enemy.stateTime -= dt;
                        enemy.x += enemy.direction * 285 * dt;
                        if (enemy.stateTime <= 0) {
                            enemy.enraged = false;
                            enemy.cooldown = 1.5;
                        }
                    } else if (enemy.stateTime > 0) {
                        enemy.stateTime -= dt;
                        if (enemy.stateTime <= 0) {
                            enemy.enraged = true;
                            enemy.stateTime = 0.8;
                        }
                    } else if (Math.abs(dx) < 650 && Math.abs(dy) < 130 && enemy.cooldown <= 0) {
                        projectiles.add(new Projectile(enemy.x + 25, enemy.y + 35,
                                enemy.direction * 620, 0, true, 3.0));
                        enemy.stateTime = 0.4;
                    }
                }
            }
            if (player.bounds().intersects(enemy.bounds())) {
                damagePlayer(1);
            }
            if (enemy.type == EnemyType.CRYSTAL_GUARDIAN) {
                enemy.x = clamp(enemy.x, enemy.minX, enemy.maxX);
            }
        }
    }

    private void updateBoss(double dt) {
        if (boss == null || !boss.alive) {
            return;
        }
        if (player.x >= BOSS_TRIGGER_X) {
            bossGateClosed = true;
        }
        if (!bossGateClosed) {
            return;
        }
        boss.cooldown -= dt;
        boss.actionTime -= dt;
        boss.vy += 1600 * dt;
        boss.y += boss.vy * dt;
        if (boss.y > FLOOR_Y - boss.h) {
            boss.y = FLOOR_Y - boss.h;
            if (boss.vy > 500) {
                shake = 18;
            }
            boss.vy = 0;
        }
        boss.x += boss.vx * dt;
        boss.x = clamp(boss.x, 5360, 6070 - boss.w);
        if (boss.actionTime <= 0) {
            boss.vx = approach(boss.vx, 0, 900 * dt);
        }

        if (!boss.phaseTwo && boss.health <= boss.maxHealth / 2) {
            boss.phaseTwo = true;
            boss.stunned = true;
            boss.actionTime = 3.0;
            boss.cooldown = 3.0;
            boss.vx = 0;
            toast("False Knight is stunned!");
        }
        if (boss.stunned) {
            if (boss.actionTime <= 0) {
                boss.stunned = false;
                boss.cooldown = 0.4;
            }
            return;
        }

        double speedScale = boss.phaseTwo ? 1.35 : 1.0;
        if (boss.cooldown <= 0 && boss.actionTime <= 0) {
            chooseBossMove(speedScale);
        }
        if (player.bounds().intersects(boss.bounds())) {
            damagePlayer(1);
        }
    }

    private void chooseBossMove(double scale) {
        double distance = Math.abs(player.x - boss.x);
        int move;
        do {
            if (distance < 180) {
                move = random.nextInt(100) < 60 ? 0 : random.nextInt(5);
            } else if (distance > 430) {
                move = 1 + random.nextInt(4);
            } else {
                move = random.nextInt(5);
            }
        } while (move == boss.lastMove);
        boss.lastMove = move;
        int direction = player.x > boss.x ? 1 : -1;
        switch (move) {
            case 0 -> {
                boss.actionTime = 0.65 / scale;
                boss.cooldown = 1.2 / scale;
                projectiles.add(new Projectile(boss.x + direction * 80, FLOOR_Y - 35,
                        direction * 230, 0, true, 0.8));
                shake = 12;
            }
            case 1 -> {
                boss.vx = direction * 520 * scale;
                boss.actionTime = 0.8;
                boss.cooldown = 1.4 / scale;
            }
            case 2 -> {
                boss.vx = direction * 250 * scale;
                boss.vy = -720 * scale;
                boss.actionTime = 1.1;
                boss.cooldown = 1.2 / scale;
            }
            case 3 -> {
                boss.vx = -direction * 300 * scale;
                boss.vy = -520 * scale;
                boss.actionTime = 0.8;
                boss.cooldown = 1.0 / scale;
            }
            default -> {
                boss.vy = -850 * scale;
                boss.actionTime = 1.25;
                boss.cooldown = 1.8 / scale;
                if (boss.phaseTwo) {
                    projectiles.add(new Projectile(boss.x, FLOOR_Y - 28, -360, 0, true, 2.2));
                    projectiles.add(new Projectile(boss.x + boss.w, FLOOR_Y - 28, 360, 0, true, 2.2));
                }
            }
        }
    }

    private void updateProjectiles(double dt) {
        for (Projectile projectile : projectiles) {
            projectile.life -= dt;
            projectile.x += projectile.vx * dt;
            projectile.y += projectile.vy * dt;
            if (projectile.enemyOwned && projectile.bounds().intersects(player.bounds())) {
                damagePlayer(1);
                projectile.life = 0;
            }
            if (!projectile.enemyOwned) {
                if (hitEnemies(projectile.bounds(), projectile.damage, false)) {
                    projectile.life = 0;
                }
            }
        }
        projectiles.removeIf(p -> p.life <= 0 || p.x < -100 || p.x > WORLD_WIDTH + 100);
    }

    private void resolveHazards() {
        for (Rectangle spike : spikes) {
            if (player.bounds().intersects(spike)) {
                damagePlayer(1);
                respawnAtSafeSpot();
                break;
            }
        }
    }

    private void updateCamera(double dt) {
        double target = clamp(player.x - WIDTH * 0.42, 0, WORLD_WIDTH - WIDTH);
        if (bossGateClosed && boss != null && boss.alive) {
            target = clamp(target, 5160, WORLD_WIDTH - WIDTH);
        }
        cameraX += (target - cameraX) * Math.min(1, dt * 6);
        shake = Math.max(0, shake - 55 * dt);
    }

    public void keyPressed(int code) {
        keys.add(code);
        if (screen == Screen.GAME) {
            if (dialogueActive) {
                if (code == KeyEvent.VK_ENTER || code == settings.interactKey) {
                    advanceDialogue();
                }
            } else if (code == settings.interactKey && isNearZote()) {
                startDialogue();
            } else if (code == settings.jumpKey || code == KeyEvent.VK_SPACE) {
                jump();
            } else if (code == settings.dashKey) {
                dash();
            } else if (code == settings.attackKey) {
                attack();
            } else if (code == settings.spellKey) {
                castSpell();
            } else if (code == KeyEvent.VK_ESCAPE) {
                screen = Screen.PAUSE;
            } else if (code == KeyEvent.VK_I) {
                screen = Screen.INVENTORY;
            }
        } else if ((screen == Screen.PAUSE || screen == Screen.INVENTORY) && code == KeyEvent.VK_ESCAPE) {
            screen = Screen.GAME;
        }
    }

    public void keyReleased(int code) {
        keys.remove(code);
        if ((code == settings.jumpKey || code == KeyEvent.VK_SPACE) && player.vy < -250) {
            player.vy *= 0.45;
        }
    }

    public void clearInput() {
        keys.clear();
        player.vx = 0;
        player.focusTime = 0;
    }

    private void jump() {
        if (player.focusTime > 0) {
            return;
        }
        if (player.onGround) {
            player.vy = -650;
            player.onGround = false;
        } else if (player.doubleJumpAvailable) {
            player.vy = -610;
            player.doubleJumpAvailable = false;
            toast("Monarch Wings");
        }
    }

    private void dash() {
        double cooldown = charms.get(Charm.DASHMASTER) ? 0.45 : 0.8;
        if (player.focusTime == 0 && player.dashCooldown <= 0 && (player.onGround || player.airDashAvailable)) {
            player.dashTime = 0.16;
            player.dashCooldown = cooldown;
            player.airDashAvailable = false;
        }
    }

    private void attack() {
        double cooldown = charms.get(Charm.QUICK_SLASH) ? 0.18 : 0.34;
        if (player.focusTime > 0 || player.attackCooldown > 0) {
            return;
        }
        player.attackCooldown = cooldown;
        int range = 74;
        Rectangle hitbox;
        if (keys.contains(settings.downKey) && !player.onGround) {
            hitbox = new Rectangle((int) player.x - 10, (int) player.y + player.h - 5, player.w + 20, range);
            if (hitEnemies(hitbox, nailDamage()) || intersectsSpike(hitbox)) {
                player.vy = -520;
                player.doubleJumpAvailable = true;
                player.airDashAvailable = true;
            }
        } else if (keys.contains(settings.upKey)) {
            hitbox = new Rectangle((int) player.x - 10, (int) player.y - range, player.w + 20, range);
            hitEnemies(hitbox, nailDamage());
        } else {
            int x = player.facing > 0 ? (int) player.x + player.w : (int) player.x - range;
            hitbox = new Rectangle(x, (int) player.y + 8, range, player.h - 12);
            hitEnemies(hitbox, nailDamage());
        }
    }

    private int nailDamage() {
        return charms.get(Charm.STRENGTH) ? 2 : 1;
    }

    private boolean hitEnemies(Rectangle hitbox, int damage) {
        return hitEnemies(hitbox, damage, true);
    }

    private boolean hitEnemies(Rectangle hitbox, int damage, boolean awardSoul) {
        boolean hit = false;
        for (Enemy enemy : enemies) {
            if (enemy.alive && hitbox.intersects(enemy.bounds())) {
                enemy.health -= damage;
                enemy.x += player.facing * 22;
                hit = true;
                if (awardSoul) {
                    gainSoul();
                }
                if (enemy.health <= 0) {
                    enemy.alive = false;
                    kills++;
                    defeatedTypes.add(enemy.type);
                    checkHunterAchievement();
                }
            }
        }
        if (boss != null && boss.alive && hitbox.intersects(boss.bounds())) {
            boss.health -= damage;
            hit = true;
            if (awardSoul) {
                gainSoul();
            }
            if (boss.health <= 0) {
                boss.alive = false;
                bossGateClosed = false;
                unlock(Achievement.FALSE_KNIGHT);
                unlock(Achievement.COMPLETION);
                if (elapsedSeconds < 300) {
                    unlock(Achievement.SPEEDRUN);
                }
                screen = Screen.END;
            }
        }
        return hit;
    }

    private void gainSoul() {
        int amount = charms.get(Charm.SOUL_CATCHER) ? 17 : 11;
        player.soul = Math.min(99, player.soul + amount);
        pendingSound = 3;
    }

    private boolean intersectsSpike(Rectangle hitbox) {
        for (Rectangle spike : spikes) {
            if (hitbox.intersects(spike)) {
                return true;
            }
        }
        return false;
    }

    private boolean isSafeCheckpoint(Rectangle playerBox) {
        Rectangle safetyZone = new Rectangle(
                playerBox.x - 45,
                playerBox.y - 10,
                playerBox.width + 90,
                playerBox.height + 25
        );
        for (Rectangle spike : spikes) {
            if (safetyZone.intersects(spike)) {
                return false;
            }
        }
        return true;
    }

    private void castSpell() {
        if (player.soul < 33 || player.focusTime > 0) {
            return;
        }
        player.soul -= 33;
        if (keys.contains(settings.upKey)) {
            Rectangle hitbox = new Rectangle((int) player.x - 45, (int) player.y - 105,
                    player.w + 90, 115);
            hitEnemies(hitbox, 3, false);
            wraithTime = 0.45;
            toast("Howling Wraiths");
        } else {
            projectiles.add(new Projectile(player.x + player.w / 2.0, player.y + 25,
                    player.facing * 650, 0, false, 2.0, 2));
        }
    }

    public boolean isNearZote() {
        return Math.abs(player.x - zoteX) < 115 && Math.abs(player.y - zoteY) < 90;
    }

    private void startDialogue() {
        dialogueActive = true;
        dialogueIndex = 0;
        dialogueText = zoteIntroduced
                ? randomPrecept()
                : "You there! Why are you skulking about in the shadows?";
    }

    private void advanceDialogue() {
        if (zoteIntroduced) {
            dialogueActive = false;
            dialogueText = "";
            return;
        }
        dialogueIndex++;
        if (dialogueIndex == 1) {
            dialogueText = "I am Zote the Mighty, a knight of great renown.";
        } else if (dialogueIndex == 2) {
            dialogueText = "Precept One: Always win your battles.";
        } else {
            zoteIntroduced = true;
            dialogueActive = false;
            dialogueText = "";
        }
    }

    private String randomPrecept() {
        String[] precepts = {
                "Precept Four: Forget your past.",
                "Precept Eleven: Mothers will always betray you.",
                "Precept Thirty-Seven: Borrow, but do not lend.",
                "Precept Fifty-Seven: Obey all precepts."
        };
        return precepts[random.nextInt(precepts.length)];
    }

    public void damagePlayer(int amount) {
        if (godMode || player.invincibleTime > 0) {
            return;
        }
        player.health -= amount;
        pendingSound = 2;
        player.invincibleTime = 1.0;
        player.vx = -player.facing * 330;
        player.vy = -300;
        shake = 11;
        if (player.health <= 0) {
            deaths++;
            resetPlayer();
            toast("The Knight awakens again");
        }
    }

    private void respawnAtSafeSpot() {
        player.x = player.safeX;
        player.y = player.safeY - 4;
        player.vx = 0;
        player.vy = 0;
    }

    public void resetPlayer() {
        player.x = 120;
        player.y = FLOOR_Y - player.h;
        player.safeX = player.x;
        player.safeY = player.y;
        player.vx = 0;
        player.vy = 0;
        player.onGround = true;
        player.doubleJumpAvailable = true;
        player.airDashAvailable = true;
        player.health = player.maxHealth;
        player.soul = 0;
        player.invincibleTime = 1;
        cameraX = 0;
    }

    public void toggleCharm(Charm charm) {
        boolean equipped = Boolean.TRUE.equals(charms.get(charm));
        if (equipped) {
            charms.put(charm, false);
            return;
        }
        long count = charms.values().stream().filter(Boolean.TRUE::equals).count();
        if (count >= 3) {
            toast("All three charm notches are occupied");
        } else {
            charms.put(charm, true);
        }
    }

    public void unlock(Achievement achievement) {
        if (!Boolean.TRUE.equals(achievements.get(achievement))) {
            achievements.put(achievement, true);
            toast("Achievement: " + achievement.title);
        }
    }

    private void checkHunterAchievement() {
        if (defeatedTypes.size() == EnemyType.values().length) {
            unlock(Achievement.TRUE_HUNTER);
        }
    }

    public void toast(String message) {
        toast = message;
        toastTime = 2.8;
    }

    public void cheat(int code) {
        switch (code) {
            case KeyEvent.VK_B -> {
                player.x = 5360;
                player.y = FLOOR_Y - player.h;
                cameraX = 5160;
                toast("Cheat: Boss teleport");
            }
            case KeyEvent.VK_N -> {
                noclip = !noclip;
                toast("Cheat: Noclip " + (noclip ? "ON" : "OFF"));
            }
            case KeyEvent.VK_H -> {
                player.health = player.maxHealth;
                toast("Cheat: Emergency heal");
            }
            case KeyEvent.VK_S -> {
                player.soul = 99;
                toast("Cheat: Soul refilled");
            }
            case KeyEvent.VK_G -> {
                godMode = !godMode;
                toast("Cheat: God mode " + (godMode ? "ON" : "OFF"));
            }
            default -> {
            }
        }
    }

    private void buildWorld() {
        platforms.clear();
        spikes.clear();
        platforms.add(new Platform(0, FLOOR_Y, 1180, 120));
        platforms.add(new Platform(1250, FLOOR_Y, 660, 120));
        platforms.add(new Platform(1980, FLOOR_Y, 820, 120));
        platforms.add(new Platform(2870, FLOOR_Y, 700, 120));
        platforms.add(new Platform(3660, FLOOR_Y, 720, 120));
        platforms.add(new Platform(4450, FLOOR_Y, 620, 120));
        platforms.add(new Platform(5150, FLOOR_Y, 1050, 120));

        platforms.add(new Platform(430, 490, 220, 24));
        platforms.add(new Platform(760, 410, 180, 24));
        platforms.add(new Platform(1080, 500, 170, 24));
        platforms.add(new Platform(1430, 450, 220, 24));
        platforms.add(new Platform(1710, 350, 180, 24));
        platforms.add(new Platform(2100, 470, 240, 24));
        platforms.add(new Platform(2460, 380, 180, 24));
        platforms.add(new Platform(3010, 480, 200, 24));
        platforms.add(new Platform(3340, 390, 190, 24));
        platforms.add(new Platform(3740, 500, 200, 24));
        platforms.add(new Platform(4050, 410, 220, 24));
        platforms.add(new Platform(4550, 470, 220, 24));

        addSpikeStrip(1120, FLOOR_Y - 28, 4);
        addSpikeStrip(1905, FLOOR_Y - 28, 4);
        addSpikeStrip(2800, FLOOR_Y - 28, 4);
        addSpikeStrip(3575, FLOOR_Y - 28, 5);
        addSpikeStrip(4385, FLOOR_Y - 28, 4);
        addSpikeStrip(5075, FLOOR_Y - 28, 4);
        buildEnemies();
        boss = new Boss(5520, FLOOR_Y - 130);
    }

    private void addSpikeStrip(int x, int y, int count) {
        for (int i = 0; i < count; i++) {
            spikes.add(new Rectangle(x + i * 22, y, 22, 28));
        }
    }

    private void buildEnemies() {
        enemies.clear();
        enemies.add(new Enemy(EnemyType.CRAWLID, 650, FLOOR_Y - 34, 500, 1020, 85, 2));
        enemies.add(new Enemy(EnemyType.MOSQUITO, 1510, 300, 1330, 1800, 105, 2));
        enemies.add(new Enemy(EnemyType.HUSK_HORNHEAD, 2250, FLOOR_Y - 58, 2050, 2670, 70, 4));
        enemies.add(new Enemy(EnemyType.CRYSTAL_GUARDIAN, 2480, FLOOR_Y - 80, 2400, 2580, 0, 6));
        enemies.add(new Enemy(EnemyType.CRAWLID, 3180, FLOOR_Y - 34, 2920, 3500, 100, 2));
        enemies.add(new Enemy(EnemyType.MOSQUITO, 3850, 300, 3700, 4250, 125, 3));
        enemies.add(new Enemy(EnemyType.HUSK_HORNHEAD, 4320, FLOOR_Y - 58, 4100, 4400, 80, 4));
        enemies.add(new Enemy(EnemyType.CRYSTAL_GUARDIAN, 4660, FLOOR_Y - 80, 4500, 5000, 0, 6));
    }

    private static double approach(double value, double target, double amount) {
        if (value < target) {
            return Math.min(value + amount, target);
        }
        return Math.max(value - amount, target);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static final class Settings {
        public int musicVolume = 70;
        public boolean musicEnabled = true;
        public boolean sfxEnabled = true;
        public int leftKey = KeyEvent.VK_LEFT;
        public int rightKey = KeyEvent.VK_RIGHT;
        public int upKey = KeyEvent.VK_UP;
        public int downKey = KeyEvent.VK_DOWN;
        public int jumpKey = KeyEvent.VK_Z;
        public int attackKey = KeyEvent.VK_X;
        public int dashKey = KeyEvent.VK_C;
        public int focusKey = KeyEvent.VK_A;
        public int spellKey = KeyEvent.VK_V;
        public int interactKey = KeyEvent.VK_E;
    }

    public static final class Player {
        public double x;
        public double y;
        public double vx;
        public double vy;
        public double safeX;
        public double safeY;
        public final int w = 42;
        public final int h = 66;
        public int facing = 1;
        public int maxHealth = 5;
        public int health = 5;
        public int soul;
        public boolean onGround;
        public boolean doubleJumpAvailable = true;
        public boolean airDashAvailable = true;
        public double dashTime;
        public double dashCooldown;
        public double attackCooldown;
        public double invincibleTime;
        public double focusTime;

        public Rectangle bounds() {
            return new Rectangle((int) x + 5, (int) y + 4, w - 10, h - 5);
        }
    }

    public record Platform(Rectangle bounds) {
        public Platform(int x, int y, int w, int h) {
            this(new Rectangle(x, y, w, h));
        }
    }

    public static final class Enemy {
        public final EnemyType type;
        public final double spawnX;
        public final double minX;
        public final double maxX;
        public final double speed;
        public double x;
        public double y;
        public double cooldown;
        public double stateTime;
        public double patrolTime = 2.5;
        public double attackVx;
        public double attackVy;
        public int direction = 1;
        public int health;
        public boolean alive = true;
        public boolean enraged;

        public Enemy(EnemyType type, double x, double y, double minX, double maxX,
                     double speed, int health) {
            this.type = type;
            this.x = x;
            this.spawnX = x;
            this.y = y;
            this.minX = minX;
            this.maxX = maxX;
            this.speed = speed;
            this.health = health;
        }

        public Rectangle bounds() {
            int w = type == EnemyType.CRYSTAL_GUARDIAN ? 62 : 48;
            int h = switch (type) {
                case MOSQUITO -> 42;
                case HUSK_HORNHEAD -> 58;
                case CRYSTAL_GUARDIAN -> 80;
                default -> 34;
            };
            return new Rectangle((int) x, (int) y, w, h);
        }
    }

    public static final class Boss {
        public double x;
        public double y;
        public double vx;
        public double vy;
        public final int w = 112;
        public final int h = 130;
        public final int maxHealth = 40;
        public int health = maxHealth;
        public int lastMove = -1;
        public double cooldown = 1.2;
        public double actionTime;
        public boolean alive = true;
        public boolean phaseTwo;
        public boolean stunned;

        public Boss(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public Rectangle bounds() {
            return new Rectangle((int) x + 10, (int) y + 5, w - 20, h - 5);
        }
    }

    public static final class Projectile {
        public double x;
        public double y;
        public double vx;
        public double vy;
        public double life;
        public final boolean enemyOwned;
        public final int damage;
        public boolean hit;

        public Projectile(double x, double y, double vx, double vy,
                          boolean enemyOwned, double life) {
            this(x, y, vx, vy, enemyOwned, life, 1);
        }

        public Projectile(double x, double y, double vx, double vy,
                          boolean enemyOwned, double life, int damage) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.enemyOwned = enemyOwned;
            this.life = life;
            this.damage = damage;
        }

        public Rectangle bounds() {
            return new Rectangle((int) x - 10, (int) y - 8, 20, 16);
        }
    }
}
