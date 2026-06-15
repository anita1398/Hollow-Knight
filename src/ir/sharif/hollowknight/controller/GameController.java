package ir.sharif.hollowknight.controller;

import ir.sharif.hollowknight.audio.AudioManager;
import ir.sharif.hollowknight.model.GameModel;
import ir.sharif.hollowknight.persistence.SaveManager;
import ir.sharif.hollowknight.view.GameView;

import javax.swing.Timer;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class GameController {
    private final GameModel model;
    private final GameView view;
    private final SaveManager saveManager = new SaveManager();
    private final AudioManager audioManager = new AudioManager();
    private final Timer timer;
    private long lastFrame = System.nanoTime();

    public GameController(GameModel model, GameView view) {
        this.model = model;
        this.view = view;
        view.addKeyListener(new KeyboardHandler());
        view.addMouseListener(new MouseHandler());
        saveManager.refreshSlots(model);
        timer = new Timer(16, event -> tick());
    }

    public void start() {
        timer.start();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastFrame) / 1_000_000_000.0;
        lastFrame = now;
        model.update(dt);
        if (model.pendingSound != 0) {
            audioManager.playEffect(model.settings.sfxEnabled, switch (model.pendingSound) {
                case 2 -> 0;
                case 3 -> 7;
                case 4 -> 10;
                default -> 3;
            });
            model.pendingSound = 0;
        }
        audioManager.updateMusic(model.settings.musicEnabled, model.settings.musicVolume,
                model.screen == GameModel.Screen.GAME && model.player.x > 3000);
        view.repaint();
    }

    private final class KeyboardHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent event) {
            if (event.isControlDown()) {
                model.cheat(event.getKeyCode());
            } else {
                model.keyPressed(event.getKeyCode());
                if (model.screen == GameModel.Screen.GAME) {
                    if (event.getKeyCode() == model.settings.attackKey) {
                        audioManager.playEffect(model.settings.sfxEnabled, 5);
                    } else if (event.getKeyCode() == model.settings.jumpKey) {
                        audioManager.playEffect(model.settings.sfxEnabled, 2);
                    } else if (event.getKeyCode() == model.settings.dashKey) {
                        audioManager.playEffect(model.settings.sfxEnabled, 8);
                    } else if (event.getKeyCode() == model.settings.spellKey) {
                        audioManager.playEffect(model.settings.sfxEnabled, 11);
                    }
                }
            }
            view.repaint();
        }

        @Override
        public void keyReleased(KeyEvent event) {
            model.keyReleased(event.getKeyCode());
        }
    }

    private final class MouseHandler extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent event) {
            Point point = event.getPoint();
            String action = view.actionAt(point);
            if (action == null) {
                return;
            }
            handleAction(action);
            view.requestFocusInWindow();
            view.repaint();
        }
    }

    private void handleAction(String action) {
        switch (action) {
            case "start" -> model.screen = GameModel.Screen.START;
            case "settings" -> {
                model.previousScreen = model.screen;
                model.screen = GameModel.Screen.SETTINGS;
            }
            case "guide" -> model.screen = GameModel.Screen.GUIDE;
            case "achievements" -> model.screen = GameModel.Screen.ACHIEVEMENTS;
            case "quit" -> System.exit(0);
            case "new-game", "restart" -> model.newGame();
            case "resume" -> model.screen = GameModel.Screen.GAME;
            case "inventory" -> model.screen = GameModel.Screen.INVENTORY;
            case "save-exit" -> {
                saveManager.save(model, model.selectedSave);
                model.screen = GameModel.Screen.MAIN;
                model.toast("Game saved");
            }
            case "main-menu" -> model.screen = GameModel.Screen.MAIN;
            case "back" -> {
                if (model.screen == GameModel.Screen.SETTINGS
                        && model.previousScreen == GameModel.Screen.PAUSE) {
                    model.screen = GameModel.Screen.PAUSE;
                } else if (model.screen == GameModel.Screen.INVENTORY) {
                    model.screen = GameModel.Screen.GAME;
                } else {
                    model.screen = GameModel.Screen.MAIN;
                }
            }
            case "music-toggle" -> model.settings.musicEnabled = !model.settings.musicEnabled;
            case "sfx-toggle" -> model.settings.sfxEnabled = !model.settings.sfxEnabled;
            case "audio-reset" -> {
                model.settings.musicEnabled = true;
                model.settings.sfxEnabled = true;
                model.settings.musicVolume = 70;
            }
            case "volume-down" ->
                    model.settings.musicVolume = Math.max(0, model.settings.musicVolume - 10);
            case "volume-up" ->
                    model.settings.musicVolume = Math.min(100, model.settings.musicVolume + 10);
            default -> {
                if (action.startsWith("slot-")) {
                    int slot = Integer.parseInt(action.substring(5));
                    model.selectedSave = slot;
                    if (!saveManager.load(model, slot)) {
                        model.newGame();
                    }
                } else if (action.startsWith("charm-")) {
                    int index = Integer.parseInt(action.substring(6));
                    model.toggleCharm(GameModel.Charm.values()[index]);
                }
            }
        }
        audioManager.playEffect(model.settings.sfxEnabled, 1);
    }
}
