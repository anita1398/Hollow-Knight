package ir.sharif.hollowknight.view;

import ir.sharif.hollowknight.model.GameModel;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GameView extends JPanel {
    private static final Color INK = new Color(10, 15, 28);
    private static final Color PALE = new Color(220, 239, 244);
    private static final Color CYAN = new Color(122, 215, 224);
    private static final Color VIOLET = new Color(161, 112, 209);
    private static final Font TITLE = new Font("Serif", Font.BOLD, 58);
    private static final Font HEADING = new Font("Serif", Font.BOLD, 34);
    private static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 18);
    private static final Font SMALL = new Font("SansSerif", Font.PLAIN, 14);

    private final GameModel model;
    private final Map<String, Rectangle> actions = new LinkedHashMap<>();

    public GameView(GameModel model) {
        this.model = model;
        setPreferredSize(new Dimension(GameModel.WIDTH, GameModel.HEIGHT));
        setFocusable(true);
        setDoubleBuffered(true);
    }

    public String actionAt(Point point) {
        for (Map.Entry<String, Rectangle> entry : actions.entrySet()) {
            if (entry.getValue().contains(point)) {
                return entry.getKey();
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        actions.clear();
        switch (model.screen) {
            case MAIN -> drawMainMenu(g);
            case START -> drawStartMenu(g);
            case SETTINGS -> drawSettings(g);
            case GUIDE -> drawGuide(g);
            case ACHIEVEMENTS -> drawAchievements(g);
            case GAME -> drawGame(g, false);
            case PAUSE -> {
                drawGame(g, true);
                drawPause(g);
            }
            case INVENTORY -> {
                drawGame(g, true);
                drawInventory(g);
            }
            case END -> drawEnd(g);
        }
        g.dispose();
    }

    private void drawMenuBackground(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(9, 13, 27),
                0, getHeight(), new Color(31, 48, 66)));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(100, 180, 200, 28));
        for (int i = 0; i < 90; i++) {
            int x = (i * 149) % getWidth();
            int y = (i * 83) % getHeight();
            int r = 2 + i % 5;
            g.fillOval(x, y, r, r);
        }
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval(-250, 430, 850, 400);
        g.fillOval(700, 390, 900, 480);
    }

    private void drawMainMenu(Graphics2D g) {
        drawMenuBackground(g);
        drawKnightSilhouette(g, 830, 170, 3.2);
        g.setFont(TITLE);
        g.setColor(PALE);
        centered(g, "HOLLOW KNIGHT", 415, 130);
        g.setFont(NORMAL);
        g.setColor(new Color(180, 205, 216));
        centered(g, "Advanced Programming Project", 415, 166);
        button(g, "start", "START GAME", 210, 245, 410, 55);
        button(g, "settings", "SETTINGS", 210, 315, 410, 55);
        button(g, "guide", "GUIDE", 210, 385, 410, 55);
        button(g, "achievements", "ACHIEVEMENTS", 210, 455, 410, 55);
        button(g, "quit", "QUIT GAME", 210, 525, 410, 55);
        g.setFont(SMALL);
        g.setColor(new Color(150, 170, 185));
        centered(g, "Java2D Edition  |  MVC Architecture", 415, 640);
    }

    private void drawStartMenu(Graphics2D g) {
        drawMenuBackground(g);
        heading(g, "SELECT A JOURNEY");
        button(g, "new-game", "NEW GAME", 440, 180, 400, 60);
        for (int i = 0; i < 4; i++) {
            String state = model.saveSlots[i] ? "CONTINUE" : "EMPTY";
            button(g, "slot-" + i, "SAVE SLOT " + (i + 1) + "  -  " + state,
                    440, 270 + i * 72, 400, 54);
        }
        button(g, "back", "BACK", 515, 610, 250, 48);
    }

    private void drawSettings(Graphics2D g) {
        drawMenuBackground(g);
        heading(g, "SETTINGS");
        panel(g, 290, 150, 700, 405);
        label(g, "Music", 350, 215, 22, PALE);
        button(g, "music-toggle", model.settings.musicEnabled ? "ON" : "OFF",
                745, 180, 170, 48);
        label(g, "Sound Effects", 350, 285, 22, PALE);
        button(g, "sfx-toggle", model.settings.sfxEnabled ? "ON" : "OFF",
                745, 250, 170, 48);
        label(g, "Music Volume", 350, 355, 22, PALE);
        button(g, "volume-down", "-", 690, 320, 58, 48);
        label(g, model.settings.musicVolume + "%", 775, 355, 20, CYAN);
        button(g, "volume-up", "+", 860, 320, 58, 48);
        label(g, "Move: Arrow Keys", 350, 425, 18, new Color(184, 205, 214));
        label(g, "Jump Z/Space   Attack X   Dash C   Spell V   Focus A", 350, 462,
                18, new Color(184, 205, 214));
        label(g, "Pause Esc   Inventory I", 350, 499, 18, new Color(184, 205, 214));
        button(g, "audio-reset", "RESET AUDIO", 745, 475, 170, 45);
        button(g, "back", "BACK", 515, 590, 250, 48);
    }

    private void drawGuide(Graphics2D g) {
        drawMenuBackground(g);
        heading(g, "GUIDE");
        panel(g, 145, 130, 990, 470);
        String[] lines = {
                "Arrow Keys  -  move and aim the nail",
                "Z or Space  -  jump / double jump     C  -  dash",
                "X  -  nail attack     V  -  Vengeful Spirit",
                "Up + V  -  Howling Wraiths     E  -  talk to Zote",
                "Hold A  -  spend 33 soul to restore one mask",
                "Down + X in air  -  pogo from spikes and enemies",
                "I  -  inventory     Esc  -  pause",
                "",
                "Cheat codes: Ctrl+B boss room, Ctrl+N noclip, Ctrl+H heal,",
                "Ctrl+S refill soul, Ctrl+G god mode.",
                "Defeat the False Knight at the far end of Crystal Peaks."
        };
        int y = 180;
        for (String line : lines) {
            label(g, line, 205, y, 18, line.isEmpty() ? CYAN : PALE);
            y += 38;
        }
        button(g, "back", "BACK", 515, 625, 250, 48);
    }

    private void drawAchievements(Graphics2D g) {
        drawMenuBackground(g);
        heading(g, "ACHIEVEMENTS");
        int y = 145;
        for (GameModel.Achievement achievement : GameModel.Achievement.values()) {
            boolean unlocked = Boolean.TRUE.equals(model.achievements.get(achievement));
            g.setColor(unlocked ? new Color(55, 95, 105, 210) : new Color(25, 30, 42, 210));
            g.fillRoundRect(275, y, 730, 76, 16, 16);
            g.setColor(unlocked ? CYAN : new Color(90, 95, 105));
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(275, y, 730, 76, 16, 16);
            label(g, unlocked ? achievement.title : "LOCKED", 345, y + 31, 21,
                    unlocked ? PALE : new Color(110, 115, 125));
            label(g, achievement.description, 345, y + 57, 14,
                    unlocked ? new Color(180, 210, 215) : new Color(90, 95, 105));
            drawLock(g, 300, y + 21, !unlocked);
            y += 88;
        }
        button(g, "back", "BACK", 515, 610, 250, 48);
    }

    private void drawGame(Graphics2D g, boolean darken) {
        double randomShakeX = model.shake > 0 ? Math.sin(model.elapsedSeconds * 90) * model.shake : 0;
        double randomShakeY = model.shake > 0 ? Math.cos(model.elapsedSeconds * 77) * model.shake * 0.5 : 0;
        g.translate(randomShakeX, randomShakeY);
        int camera = (int) model.cameraX;
        boolean crystal = model.player.x > 3000;
        Color top = crystal ? new Color(33, 18, 58) : new Color(15, 33, 47);
        Color bottom = crystal ? new Color(91, 41, 105) : new Color(28, 55, 65);
        g.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
        g.fillRect(-20, -20, getWidth() + 40, getHeight() + 40);

        drawParallax(g, camera, crystal);
        g.translate(-camera, 0);
        drawPlatforms(g, camera, crystal);
        drawSpikes(g, camera, crystal);
        drawEnemies(g, camera);
        drawZote(g, camera);
        drawBoss(g, camera);
        drawProjectiles(g, camera);
        drawPlayer(g);
        g.translate(camera, 0);
        drawHud(g);
        drawAreaLabel(g);
        drawDialogue(g);
        if (darken) {
            g.setColor(new Color(0, 0, 0, 155));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        g.translate(-randomShakeX, -randomShakeY);
    }

    private void drawParallax(Graphics2D g, int camera, boolean crystal) {
        int offset = -(camera / 4) % 330;
        for (int x = offset - 330; x < getWidth() + 330; x += 330) {
            if (crystal) {
                g.setColor(new Color(205, 85, 225, 35));
                Polygon p = new Polygon(
                        new int[]{x, x + 80, x + 130, x + 180, x + 260},
                        new int[]{560, 170, 510, 240, 560}, 5);
                g.fillPolygon(p);
            } else {
                g.setColor(new Color(83, 150, 160, 26));
                g.fillOval(x, 90, 210, 500);
                g.setColor(new Color(160, 210, 215, 22));
                g.fillRect(x + 95, 0, 18, 520);
            }
        }
        g.setColor(new Color(210, 240, 245, 40));
        for (int i = 0; i < 70; i++) {
            int x = (i * 181 - camera / 2) % (getWidth() + 100);
            if (x < 0) {
                x += getWidth() + 100;
            }
            int y = 50 + (i * 97) % 500;
            g.fillOval(x, y, 2 + i % 3, 2 + i % 3);
        }
    }

    private void drawPlatforms(Graphics2D g, int camera, boolean crystal) {
        for (GameModel.Platform platform : model.platforms) {
            Rectangle r = platform.bounds();
            if (r.x + r.width < camera - 100 || r.x > camera + getWidth() + 100) {
                continue;
            }
            g.setColor(crystal && r.x > 2900 ? new Color(72, 47, 91) : new Color(45, 61, 67));
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(crystal && r.x > 2900 ? new Color(198, 96, 220) : new Color(102, 142, 145));
            g.fillRect(r.x, r.y, r.width, 6);
            g.setColor(new Color(0, 0, 0, 45));
            for (int x = r.x + 20; x < r.x + r.width; x += 48) {
                g.drawLine(x, r.y + 10, x + 18, r.y + 35);
            }
        }
        if (model.bossGateClosed) {
            g.setColor(new Color(12, 13, 18));
            g.fillRect(GameModel.BOSS_GATE_X, 330, GameModel.BOSS_GATE_WIDTH,
                    GameModel.FLOOR_Y - 330);
            g.setColor(new Color(180, 190, 195));
            for (int y = 340; y < GameModel.FLOOR_Y; y += 35) {
                g.fillRect(GameModel.BOSS_GATE_X, y, GameModel.BOSS_GATE_WIDTH, 6);
            }
        }
    }

    private void drawSpikes(Graphics2D g, int camera, boolean crystal) {
        for (Rectangle spike : model.spikes) {
            if (spike.x < camera - 50 || spike.x > camera + getWidth() + 50) {
                continue;
            }
            g.setColor(spike.x > 2900 ? new Color(232, 113, 242) : new Color(185, 210, 211));
            Polygon triangle = new Polygon(
                    new int[]{spike.x, spike.x + spike.width / 2, spike.x + spike.width},
                    new int[]{spike.y + spike.height, spike.y, spike.y + spike.height}, 3);
            g.fillPolygon(triangle);
        }
    }

    private void drawEnemies(Graphics2D g, int camera) {
        for (GameModel.Enemy enemy : model.enemies) {
            Rectangle r = enemy.bounds();
            if (r.x < camera - 100 || r.x > camera + getWidth() + 100) {
                continue;
            }
            if (!enemy.alive) {
                g.setColor(new Color(20, 20, 25, 120));
                g.fillOval(r.x, r.y + r.height - 10, r.width, 14);
                continue;
            }
            switch (enemy.type) {
                case CRAWLID -> {
                    g.setColor(new Color(90, 109, 116));
                    g.fillRoundRect(r.x, r.y, r.width, r.height, 22, 22);
                    g.setColor(PALE);
                    g.fillOval(r.x + 9, r.y + 8, 7, 7);
                    g.fillOval(r.x + 30, r.y + 8, 7, 7);
                }
                case MOSQUITO -> {
                    g.setColor(new Color(65, 76, 88));
                    g.fillOval(r.x + 10, r.y + 5, 28, 32);
                    g.setColor(new Color(190, 225, 230, 120));
                    g.fillOval(r.x - 3, r.y - 2, 25, 22);
                    g.fillOval(r.x + 28, r.y - 2, 25, 22);
                    g.setColor(PALE);
                    g.drawLine(r.x + 34, r.y + 20, r.x + 55, r.y + 28);
                }
                case HUSK_HORNHEAD -> {
                    g.setColor(new Color(108, 78, 52));
                    g.fillRoundRect(r.x, r.y + 12, r.width, r.height - 12, 18, 18);
                    g.setColor(new Color(225, 220, 190));
                    g.fillOval(r.x + 8, r.y, 32, 30);
                    g.drawLine(r.x + 12, r.y + 6, r.x + 2, r.y - 12);
                    g.drawLine(r.x + 36, r.y + 6, r.x + 46, r.y - 12);
                }
                case CRYSTAL_GUARDIAN -> {
                    g.setColor(new Color(60, 45, 78));
                    g.fillRoundRect(r.x, r.y + 20, r.width, r.height - 20, 16, 16);
                    g.setColor(new Color(222, 115, 238));
                    Polygon crystal = new Polygon(
                            new int[]{r.x + 10, r.x + 24, r.x + 38, r.x + 52},
                            new int[]{r.y + 28, r.y, r.y + 25, r.y + 4}, 4);
                    g.fillPolygon(crystal);
                    g.setColor(PALE);
                    g.fillOval(r.x + 22, r.y + 38, 8, 8);
                }
            }
        }
    }

    private void drawBoss(Graphics2D g, int camera) {
        GameModel.Boss boss = model.boss;
        if (boss == null || !boss.alive || boss.x < camera - 200 || boss.x > camera + getWidth() + 200) {
            return;
        }
        int x = (int) boss.x;
        int y = (int) boss.y;
        g.setColor(boss.stunned ? new Color(110, 110, 120) : new Color(87, 72, 68));
        g.fillRoundRect(x + 18, y + 42, boss.w - 36, boss.h - 42, 28, 28);
        g.setColor(new Color(215, 208, 186));
        g.fillOval(x + 18, y + 5, boss.w - 36, 68);
        g.setColor(INK);
        g.fillOval(x + 39, y + 36, 12, 16);
        g.fillOval(x + 65, y + 36, 12, 16);
        g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(75, 62, 57));
        g.drawLine(x + 88, y + 65, x + 125, y + 112);
        g.setColor(new Color(125, 115, 105));
        g.fillOval(x + 111, y + 98, 35, 35);
    }

    private void drawZote(Graphics2D g, int camera) {
        if (model.zoteX < camera - 100 || model.zoteX > camera + getWidth() + 100) {
            return;
        }
        int x = (int) model.zoteX;
        int bob = (int) (Math.sin(model.elapsedSeconds * 3) * 2);
        int y = (int) model.zoteY + bob;
        g.setColor(new Color(38, 34, 45));
        g.fillRoundRect(x + 7, y + 26, 38, 39, 16, 16);
        g.setColor(new Color(224, 220, 199));
        g.fillOval(x + 3, y + 4, 46, 36);
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x + 12, y + 12, x + 5, y - 7);
        g.drawLine(x + 40, y + 12, x + 47, y - 7);
        g.setColor(INK);
        g.fillOval(x + 14, y + 20, 5, 7);
        g.fillOval(x + 31, y + 20, 5, 7);
        g.setColor(new Color(177, 184, 188));
        g.drawLine(x + 43, y + 42, x + 65, y + 62);
        if (model.isNearZote() && !model.dialogueActive) {
            g.setColor(new Color(5, 8, 15, 210));
            g.fillRoundRect(x - 22, y - 52, 96, 32, 12, 12);
            label(g, "E  TALK", x - 4, y - 30, 14, PALE);
        }
    }

    private void drawProjectiles(Graphics2D g, int camera) {
        for (GameModel.Projectile projectile : model.projectiles) {
            g.setColor(projectile.enemyOwned ? new Color(236, 94, 184) : new Color(235, 246, 250));
            g.fill(new Ellipse2D.Double(projectile.x - 12, projectile.y - 9, 24, 18));
            g.setColor(new Color(255, 255, 255, 80));
            g.fillOval((int) projectile.x - 22, (int) projectile.y - 4, 20, 8);
        }
    }

    private void drawPlayer(Graphics2D g) {
        GameModel.Player p = model.player;
        if (p.invincibleTime > 0 && ((int) (p.invincibleTime * 14)) % 2 == 0) {
            return;
        }
        int x = (int) p.x;
        int y = (int) p.y;
        g.setColor(new Color(25, 29, 42));
        g.fillRoundRect(x + 7, y + 27, p.w - 14, p.h - 27, 16, 16);
        g.setColor(new Color(239, 241, 225));
        g.fillOval(x + 2, y + 5, p.w - 4, 36);
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x + 10, y + 12, x + 2, y - 9);
        g.drawLine(x + p.w - 10, y + 12, x + p.w - 2, y - 9);
        g.setColor(INK);
        g.fillOval(x + 13, y + 21, 5, 8);
        g.fillOval(x + 25, y + 21, 5, 8);
        if (p.dashTime > 0) {
            g.setColor(new Color(210, 240, 245, 90));
            for (int i = 1; i <= 4; i++) {
                int trailX = x - p.facing * i * 18;
                g.drawOval(trailX + 5, y + 12, p.w - 10, p.h - 15);
            }
        }
        if (p.attackCooldown > 0.19) {
            g.setColor(PALE);
            g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int sx = p.facing > 0 ? x + p.w : x - 55;
            g.drawArc(sx, y - 5, 55, 62, p.facing > 0 ? -75 : -105, p.facing > 0 ? 150 : -150);
        }
        if (p.focusTime > 0) {
            g.setColor(new Color(240, 250, 255, 75));
            int radius = 45 + (int) (p.focusTime * 12);
            g.fillOval(x + p.w / 2 - radius, y + p.h / 2 - radius, radius * 2, radius * 2);
        }
        if (model.wraithTime > 0) {
            int alpha = (int) Math.max(30, 190 * model.wraithTime / 0.45);
            g.setColor(new Color(225, 240, 255, alpha));
            g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = -1; i <= 1; i++) {
                int wx = x + p.w / 2 + i * 27;
                g.drawArc(wx - 20, y - 105 - Math.abs(i) * 8, 40, 100, 20, 140);
            }
        }
    }

    private void drawHud(Graphics2D g) {
        int x = 32;
        for (int i = 0; i < model.player.maxHealth; i++) {
            drawMask(g, x + i * 46, 27, i < model.player.health);
        }
        g.setColor(new Color(10, 15, 25, 190));
        g.fillOval(34, 78, 74, 74);
        g.setColor(new Color(220, 240, 245, 65));
        g.fillArc(42, 86, 58, 58, 90, -(int) (360 * model.player.soul / 99.0));
        g.setColor(PALE);
        g.setStroke(new BasicStroke(3));
        g.drawOval(34, 78, 74, 74);
        label(g, String.valueOf(model.player.soul), 57, 121, 16, PALE);

        if (model.bossGateClosed && model.boss != null && model.boss.alive) {
            int barX = 380;
            int barY = 650;
            int barW = 520;
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRoundRect(barX, barY, barW, 24, 12, 12);
            g.setColor(new Color(180, 62, 67));
            int fill = (int) ((barW - 6) * model.boss.health / (double) model.boss.maxHealth);
            g.fillRoundRect(barX + 3, barY + 3, fill, 18, 9, 9);
            label(g, "FALSE KNIGHT", 562, 642, 15, PALE);
        }
        if (model.toastTime > 0) {
            g.setColor(new Color(5, 8, 15, 190));
            g.fillRoundRect(430, 62, 420, 48, 18, 18);
            centered(g, model.toast, 640, 93);
        }
        label(g, String.format("%02d:%02d", (int) model.elapsedSeconds / 60,
                (int) model.elapsedSeconds % 60), 1165, 40, 15, new Color(190, 205, 215));
    }

    private void drawAreaLabel(Graphics2D g) {
        String area = model.player.x < 3000 ? "FORGOTTEN CROSSROADS" : "CRYSTAL PEAKS";
        g.setFont(SMALL);
        g.setColor(new Color(210, 230, 235, 110));
        centered(g, area, 640, 40);
    }

    private void drawDialogue(Graphics2D g) {
        if (!model.dialogueActive) {
            return;
        }
        g.setColor(new Color(4, 7, 13, 235));
        g.fillRoundRect(145, 530, 990, 135, 22, 22);
        g.setColor(new Color(175, 210, 218));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(145, 530, 990, 135, 22, 22);
        label(g, "ZOTE THE MIGHTY", 190, 570, 18, CYAN);
        label(g, model.dialogueText, 190, 610, 19, PALE);
        label(g, "Enter / E", 990, 642, 14, new Color(160, 180, 190));
    }

    private void drawPause(Graphics2D g) {
        g.setFont(HEADING);
        g.setColor(PALE);
        centered(g, "PAUSED", 640, 150);
        button(g, "resume", "CONTINUE", 440, 205, 400, 54);
        button(g, "inventory", "INVENTORY", 440, 274, 400, 54);
        button(g, "settings", "SETTINGS", 440, 343, 400, 54);
        button(g, "save-exit", "SAVE & MAIN MENU", 440, 412, 400, 54);
        button(g, "quit-from-game", "SAVE & QUIT GAME", 440, 481, 400, 54);
        label(g, "Cheats: Ctrl+B / N / H / S / G", 485, 580, 16, new Color(180, 200, 210));
    }

    private void drawInventory(Graphics2D g) {
        panel(g, 190, 80, 900, 560);
        g.setFont(HEADING);
        g.setColor(PALE);
        centered(g, "CHARMS", 640, 130);
        label(g, "Notches: " + model.charms.values().stream().filter(Boolean.TRUE::equals).count()
                + " / 3", 930, 128, 16, CYAN);
        int y = 170;
        int index = 0;
        for (GameModel.Charm charm : GameModel.Charm.values()) {
            boolean equipped = Boolean.TRUE.equals(model.charms.get(charm));
            g.setColor(equipped ? new Color(62, 102, 110, 230) : new Color(28, 34, 47, 230));
            g.fillRoundRect(260, y, 760, 70, 14, 14);
            g.setColor(equipped ? CYAN : new Color(100, 115, 125));
            g.drawRoundRect(260, y, 760, 70, 14, 14);
            label(g, charm.title, 300, y + 29, 20, PALE);
            label(g, charm.description, 300, y + 53, 14, new Color(175, 196, 205));
            actions.put("charm-" + index, new Rectangle(260, y, 760, 70));
            y += 82;
            index++;
        }
        button(g, "back", "RETURN", 515, 590, 250, 42);
    }

    private void drawEnd(Graphics2D g) {
        drawMenuBackground(g);
        g.setFont(TITLE);
        g.setColor(PALE);
        centered(g, "VICTORY", 640, 140);
        drawKnightSilhouette(g, 565, 175, 1.4);
        panel(g, 390, 390, 500, 145);
        label(g, "Deaths", 455, 435, 20, PALE);
        label(g, String.valueOf(model.deaths), 800, 435, 20, CYAN);
        label(g, "Enemies defeated", 455, 475, 20, PALE);
        label(g, String.valueOf(model.kills), 800, 475, 20, CYAN);
        label(g, "Total time", 455, 515, 20, PALE);
        label(g, String.format("%02d:%02d", (int) model.elapsedSeconds / 60,
                (int) model.elapsedSeconds % 60), 770, 515, 20, CYAN);
        button(g, "restart", "PLAY AGAIN", 350, 575, 270, 50);
        button(g, "main-menu", "MAIN MENU", 660, 575, 270, 50);
    }

    private void drawKnightSilhouette(Graphics2D g, int x, int y, double scale) {
        int w = (int) (55 * scale);
        int h = (int) (80 * scale);
        g.setColor(new Color(5, 8, 14, 215));
        g.fillOval(x, y, w, (int) (42 * scale));
        g.fillRoundRect(x + (int) (8 * scale), y + (int) (30 * scale),
                w - (int) (16 * scale), h - (int) (28 * scale),
                (int) (20 * scale), (int) (20 * scale));
        g.setStroke(new BasicStroke((float) (5 * scale), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        g.drawLine(x + (int) (13 * scale), y + (int) (13 * scale),
                x + (int) (3 * scale), y - (int) (15 * scale));
        g.drawLine(x + w - (int) (13 * scale), y + (int) (13 * scale),
                x + w - (int) (3 * scale), y - (int) (15 * scale));
        g.setColor(new Color(220, 238, 242, 170));
        g.fillOval(x + (int) (16 * scale), y + (int) (18 * scale),
                (int) (5 * scale), (int) (8 * scale));
        g.fillOval(x + (int) (34 * scale), y + (int) (18 * scale),
                (int) (5 * scale), (int) (8 * scale));
    }

    private void drawMask(Graphics2D g, int x, int y, boolean full) {
        g.setColor(full ? PALE : new Color(75, 82, 92));
        g.fillOval(x, y, 34, 30);
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x + 8, y + 6, x + 4, y - 4);
        g.drawLine(x + 26, y + 6, x + 30, y - 4);
        g.setColor(full ? INK : new Color(35, 40, 48));
        g.fillOval(x + 10, y + 13, 4, 7);
        g.fillOval(x + 21, y + 13, 4, 7);
    }

    private void drawLock(Graphics2D g, int x, int y, boolean locked) {
        g.setColor(locked ? new Color(90, 95, 105) : CYAN);
        g.setStroke(new BasicStroke(3));
        g.drawArc(x + 5, y, 18, 22, 0, 180);
        g.fillRoundRect(x, y + 10, 28, 24, 6, 6);
    }

    private void heading(Graphics2D g, String text) {
        g.setFont(HEADING);
        g.setColor(PALE);
        centered(g, text, 640, 85);
    }

    private void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(7, 11, 20, 205));
        g.fillRoundRect(x, y, w, h, 25, 25);
        g.setColor(new Color(125, 185, 195, 90));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, w, h, 25, 25);
    }

    private void button(Graphics2D g, String action, String text, int x, int y, int w, int h) {
        g.setColor(new Color(16, 24, 37, 220));
        g.fillRoundRect(x, y, w, h, 15, 15);
        g.setColor(new Color(120, 190, 202, 135));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, w, h, 15, 15);
        g.setFont(new Font("Serif", Font.BOLD, 20));
        g.setColor(PALE);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, x + (w - metrics.stringWidth(text)) / 2,
                y + (h + metrics.getAscent() - metrics.getDescent()) / 2);
        actions.put(action, new Rectangle(x, y, w, h));
    }

    private void label(Graphics2D g, String text, int x, int y, int size, Color color) {
        g.setFont(new Font("SansSerif", Font.PLAIN, size));
        g.setColor(color);
        g.drawString(text, x, y);
    }

    private void centered(Graphics2D g, String text, int centerX, int baseline) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }
}
