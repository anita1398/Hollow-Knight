package ir.sharif.hollowknight.persistence;

import ir.sharif.hollowknight.model.GameModel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SaveManager {
    private static final Pattern NUMBER =
            Pattern.compile("\"([a-zA-Z0-9]+)\"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern BOOLEAN =
            Pattern.compile("\"([a-zA-Z0-9]+)\"\\s*:\\s*(true|false)");

    public void save(GameModel model, int slot) {
        Path directory = Path.of("saves");
        try {
            Files.createDirectories(directory);
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            append(json, "x", model.player.x);
            append(json, "y", model.player.y);
            append(json, "safeX", model.player.safeX);
            append(json, "safeY", model.player.safeY);
            append(json, "health", model.player.health);
            append(json, "soul", model.player.soul);
            append(json, "deaths", model.deaths);
            append(json, "kills", model.kills);
            append(json, "elapsed", model.elapsedSeconds);
            append(json, "bossHealth", model.boss == null ? 40 : model.boss.health);
            append(json, "bossAlive", model.boss != null && model.boss.alive);
            append(json, "zoteIntroduced", model.zoteIntroduced);
            append(json, "musicEnabled", model.settings.musicEnabled);
            append(json, "sfxEnabled", model.settings.sfxEnabled);
            append(json, "musicVolume", model.settings.musicVolume);
            for (GameModel.Charm charm : GameModel.Charm.values()) {
                append(json, "charm" + charm.ordinal(),
                        Boolean.TRUE.equals(model.charms.get(charm)));
            }
            for (GameModel.Achievement achievement : GameModel.Achievement.values()) {
                append(json, "achievement" + achievement.ordinal(),
                        Boolean.TRUE.equals(model.achievements.get(achievement)));
            }
            json.setLength(json.length() - 2);
            json.append("\n}\n");
            Files.writeString(directory.resolve("slot" + slot + ".json"), json,
                    StandardCharsets.UTF_8);
            model.saveSlots[slot] = true;
        } catch (IOException exception) {
            model.toast("Could not save game");
        }
    }

    public boolean load(GameModel model, int slot) {
        Path file = Path.of("saves", "slot" + slot + ".json");
        if (!Files.exists(file)) {
            return false;
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            model.newGame();
            Matcher matcher = NUMBER.matcher(json);
            while (matcher.find()) {
                double value = Double.parseDouble(matcher.group(2));
                switch (matcher.group(1)) {
                    case "x" -> model.player.x = value;
                    case "y" -> model.player.y = value;
                    case "safeX" -> model.player.safeX = value;
                    case "safeY" -> model.player.safeY = value;
                    case "health" -> model.player.health = (int) value;
                    case "soul" -> model.player.soul = (int) value;
                    case "deaths" -> model.deaths = (int) value;
                    case "kills" -> model.kills = (int) value;
                    case "elapsed" -> model.elapsedSeconds = value;
                    case "bossHealth" -> model.boss.health = (int) value;
                    case "musicVolume" -> model.settings.musicVolume = (int) value;
                    default -> {
                    }
                }
            }
            Matcher booleanMatcher = BOOLEAN.matcher(json);
            while (booleanMatcher.find()) {
                String key = booleanMatcher.group(1);
                boolean value = Boolean.parseBoolean(booleanMatcher.group(2));
                if (key.equals("bossAlive")) {
                    model.boss.alive = value;
                } else if (key.equals("zoteIntroduced")) {
                    model.zoteIntroduced = value;
                } else if (key.equals("musicEnabled")) {
                    model.settings.musicEnabled = value;
                } else if (key.equals("sfxEnabled")) {
                    model.settings.sfxEnabled = value;
                } else if (key.startsWith("charm")) {
                    int index = Integer.parseInt(key.substring(5));
                    model.charms.put(GameModel.Charm.values()[index], value);
                } else if (key.startsWith("achievement")) {
                    int index = Integer.parseInt(key.substring(11));
                    model.achievements.put(GameModel.Achievement.values()[index], value);
                }
            }
            model.cameraX = Math.max(0, model.player.x - 450);
            model.toast("Save slot " + (slot + 1) + " loaded");
            return true;
        } catch (IOException | NumberFormatException exception) {
            model.toast("Save file is damaged");
            return false;
        }
    }

    public void refreshSlots(GameModel model) {
        for (int slot = 0; slot < model.saveSlots.length; slot++) {
            model.saveSlots[slot] = Files.exists(Path.of("saves", "slot" + slot + ".json"));
        }
    }

    private static void append(StringBuilder json, String key, double value) {
        json.append("  \"").append(key).append("\": ").append(value).append(",\n");
    }

    private static void append(StringBuilder json, String key, int value) {
        json.append("  \"").append(key).append("\": ").append(value).append(",\n");
    }

    private static void append(StringBuilder json, String key, boolean value) {
        json.append("  \"").append(key).append("\": ").append(value).append(",\n");
    }
}
