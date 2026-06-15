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
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.HashSet;
import java.util.Set;

public final class GameController {
    private final GameModel model;
    private final GameView view;
    private final SaveManager saveManager = new SaveManager();
    private final AudioManager audioManager = new AudioManager();
    private final Set<Integer> activeCheats = new HashSet<>();
    private final Timer timer;
    private long lastFrame = System.nanoTime();

    public GameController(GameModel model, GameView view) {
        this.model = model;
        this.view = view;
        view.addKeyListener(new KeyboardHandler());
        view.addMouseListener(new MouseHandler());
        view.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                activeCheats.clear();
                model.clearInput();
            }
        });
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
            int code = event.getKeyCode();
            if (event.isControlDown() && isCheatKey(code)) {
                if (activeCheats.add(code)) {
                    model.cheat(code);
                }
            } else if (code != KeyEvent.VK_CONTROL) {
                model.keyPressed(code);
                playInputSound(code);
            }
            view.repaint();
        }

        private void playInputSound(int code) {
            if (model.screen == GameModel.Screen.GAME) {
                if (code == model.settings.attackKey) {
                    audioManager.playEffect(model.settings.sfxEnabled, 5);
                } else if (code == model.settings.jumpKey || code == KeyEvent.VK_SPACE) {
                    audioManager.playEffect(model.settings.sfxEnabled, 2);
                } else if (code == model.settings.dashKey) {
                    audioManager.playEffect(model.settings.sfxEnabled, 8);
                } else if (code == model.settings.spellKey) {
                    audioManager.playEffect(model.settings.sfxEnabled, 11);
                }
            }
        }

        private boolean isCheatKey(int code) {
            return code == KeyEvent.VK_B
                    || code == KeyEvent.VK_N
                    || code == KeyEvent.VK_H
                    || code == KeyEvent.VK_S
                    || code == KeyEvent.VK_G;
        }

        @Override
        public void keyReleased(KeyEvent event) {
            int code = event.getKeyCode();
            activeCheats.remove(code);
            if (code == KeyEvent.VK_CONTROL) {
                return;
            }
            model.keyReleased(code);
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
            case "quit-from-game" -> {
                saveManager.save(model, model.selectedSave);
                System.exit(0);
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
