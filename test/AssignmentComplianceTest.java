import ir.sharif.hollowknight.controller.GameController;
import ir.sharif.hollowknight.model.GameModel;
import ir.sharif.hollowknight.persistence.SaveManager;
import ir.sharif.hollowknight.view.GameView;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public final class AssignmentComplianceTest {
    private AssignmentComplianceTest() {
    }

    public static void main(String[] args) {
        testDialogue();
        testHowlingWraiths();
        testCharmNotches();
        testEnemyRequirements();
        testSpikeRecovery();
        testBossGateEntry();
        testCheatInputDoesNotBreakControls();
        testSaveRoundTrip();
        System.out.println("Assignment compliance test passed");
    }

    private static void testDialogue() {
        GameModel model = new GameModel();
        model.newGame();
        model.player.x = model.zoteX;
        model.player.y = model.zoteY;
        model.keyPressed(KeyEvent.VK_E);
        check(model.dialogueActive, "Zote dialogue did not start");
        model.keyPressed(KeyEvent.VK_ENTER);
        model.keyPressed(KeyEvent.VK_ENTER);
        model.keyPressed(KeyEvent.VK_ENTER);
        check(!model.dialogueActive && model.zoteIntroduced,
                "Zote dialogue did not finish correctly");
    }

    private static void testHowlingWraiths() {
        GameModel model = new GameModel();
        model.newGame();
        GameModel.Enemy enemy = model.enemies.get(0);
        enemy.x = model.player.x;
        enemy.y = model.player.y - 70;
        int oldHealth = enemy.health;
        model.player.soul = 99;
        model.keyPressed(KeyEvent.VK_UP);
        model.keyPressed(KeyEvent.VK_V);
        model.keyReleased(KeyEvent.VK_V);
        model.keyReleased(KeyEvent.VK_UP);
        check(enemy.health < oldHealth, "Howling Wraiths did not damage enemy");
        check(model.player.soul == 66, "Howling Wraiths soul cost is incorrect");
    }

    private static void testCharmNotches() {
        GameModel model = new GameModel();
        model.toggleCharm(GameModel.Charm.SOUL_CATCHER);
        model.toggleCharm(GameModel.Charm.DASHMASTER);
        model.toggleCharm(GameModel.Charm.STRENGTH);
        model.toggleCharm(GameModel.Charm.QUICK_SLASH);
        long equipped = model.charms.values().stream().filter(Boolean.TRUE::equals).count();
        check(equipped == 3, "Charm notch limit was not enforced");
    }

    private static void testSaveRoundTrip() {
        GameModel source = new GameModel();
        source.newGame();
        source.player.x = 3333;
        source.player.health = 3;
        source.player.soul = 77;
        source.zoteIntroduced = true;
        source.toggleCharm(GameModel.Charm.QUICK_FOCUS);
        source.unlock(GameModel.Achievement.EXPLORER);
        source.boss.health = 17;

        SaveManager saves = new SaveManager();
        saves.save(source, 3);

        GameModel loaded = new GameModel();
        check(saves.load(loaded, 3), "Save slot could not be loaded");
        check((int) loaded.player.x == 3333, "Player position was not restored");
        check(loaded.player.health == 3 && loaded.player.soul == 77,
                "Health or soul was not restored");
        check(Boolean.TRUE.equals(loaded.charms.get(GameModel.Charm.QUICK_FOCUS)),
                "Charm state was not restored");
        check(Boolean.TRUE.equals(loaded.achievements.get(GameModel.Achievement.EXPLORER)),
                "Achievement state was not restored");
        check(loaded.zoteIntroduced && loaded.boss.health == 17,
                "World state was not restored");
    }

    private static void testEnemyRequirements() {
        GameModel model = new GameModel();
        model.newGame();
        for (GameModel.EnemyType type : GameModel.EnemyType.values()) {
            GameModel.Enemy enemy = model.enemies.stream()
                    .filter(candidate -> candidate.type == type)
                    .findFirst()
                    .orElseThrow();
            enemy.x = model.player.x + model.player.w + 5;
            enemy.y = model.player.y + 10;
            enemy.health = 1;
            model.player.attackCooldown = 0;
            model.keyPressed(KeyEvent.VK_X);
            model.keyReleased(KeyEvent.VK_X);
        }
        check(Boolean.TRUE.equals(model.achievements.get(GameModel.Achievement.TRUE_HUNTER)),
                "True Hunter did not unlock after defeating every enemy type");

        GameModel guardianModel = new GameModel();
        guardianModel.newGame();
        GameModel.Enemy guardian = guardianModel.enemies.stream()
                .filter(enemy -> enemy.type == GameModel.EnemyType.CRYSTAL_GUARDIAN)
                .findFirst()
                .orElseThrow();
        guardianModel.player.x = guardian.x - 200;
        guardianModel.player.y = guardian.y;
        guardianModel.update(0.02);
        for (int i = 0; i < 15; i++) {
            guardianModel.update(1.0 / 30.0);
        }
        check(guardian.enraged, "Crystal Guardian did not enter enraged charge state");
    }

    private static void testSpikeRecovery() {
        GameModel model = new GameModel();
        model.newGame();
        double originalSafeX = model.player.safeX;
        model.player.x = 1115;
        model.player.y = GameModel.FLOOR_Y - model.player.h;
        model.player.onGround = true;
        model.update(1.0 / 60.0);
        check(model.player.x == originalSafeX,
                "Player respawned on the spike instead of the previous safe point");
        check(model.player.safeX == originalSafeX,
                "Hazard edge was incorrectly stored as a safe checkpoint");

        model.keyPressed(KeyEvent.VK_LEFT);
        for (int i = 0; i < 10; i++) {
            model.update(1.0 / 60.0);
        }
        model.keyReleased(KeyEvent.VK_LEFT);
        check(model.player.x < originalSafeX,
                "Player could not move away after spike recovery");
    }

    private static void testCheatInputDoesNotBreakControls() {
        GameModel model = new GameModel();
        model.newGame();
        GameView view = new GameView(model);
        new GameController(model, view);
        KeyListener keyboard = view.getKeyListeners()[0];

        KeyEvent godMode = new KeyEvent(view, KeyEvent.KEY_PRESSED, 1,
                KeyEvent.CTRL_DOWN_MASK, KeyEvent.VK_G, 'G');
        keyboard.keyPressed(godMode);
        keyboard.keyPressed(godMode);
        check(model.godMode, "Held Ctrl+G toggled God Mode more than once");

        KeyEvent moveLeft = new KeyEvent(view, KeyEvent.KEY_PRESSED, 2,
                KeyEvent.CTRL_DOWN_MASK, KeyEvent.VK_LEFT, KeyEvent.CHAR_UNDEFINED);
        keyboard.keyPressed(moveLeft);
        check(model.keys.contains(KeyEvent.VK_LEFT),
                "Ctrl blocked normal movement keys after a cheat");

        keyboard.keyReleased(new KeyEvent(view, KeyEvent.KEY_RELEASED, 3,
                KeyEvent.CTRL_DOWN_MASK, KeyEvent.VK_G, 'G'));
        keyboard.keyPressed(godMode);
        check(!model.godMode, "God Mode could not be toggled off after releasing G");
    }

    private static void testBossGateEntry() {
        GameModel model = new GameModel();
        model.newGame();
        model.player.x = GameModel.BOSS_GATE_X - model.player.w - 2;
        model.player.y = GameModel.FLOOR_Y - model.player.h;
        model.update(1.0 / 60.0);
        check(!model.bossGateClosed, "Boss gate closed before the player entered the arena");

        model.player.x = GameModel.BOSS_TRIGGER_X;
        model.update(1.0 / 60.0);
        check(model.bossGateClosed, "Boss gate did not close after entering the arena");

        model.player.x = GameModel.BOSS_GATE_X + 5;
        model.keyPressed(KeyEvent.VK_LEFT);
        model.update(1.0 / 60.0);
        model.keyReleased(KeyEvent.VK_LEFT);
        check(model.player.x > GameModel.BOSS_GATE_X + GameModel.BOSS_GATE_WIDTH,
                "Boss gate trapped the player on its outside edge");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
