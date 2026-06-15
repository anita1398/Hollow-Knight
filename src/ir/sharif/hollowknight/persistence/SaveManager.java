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
            Pattern.compile("\"([a-zA-Z]+)\"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)");

    public void save(GameModel model, int slot) {
        Path directory = Path.of("saves");
        try {
            Files.createDirectories(directory);
            String json = """
                    {
                      "x": %.2f,
                      "y": %.2f,
                      "health": %d,
                      "soul": %d,
                      "deaths": %d,
                      "kills": %d,
                      "elapsed": %.2f,
                      "bossHealth": %d
                    }
                    """.formatted(
                    model.player.x,
                    model.player.y,
                    model.player.health,
                    model.player.soul,
                    model.deaths,
                    model.kills,
                    model.elapsedSeconds,
                    model.boss == null ? 40 : model.boss.health
            );
            Files.writeString(directory.resolve("slot" + slot + ".json"), json,
                    StandardCharsets.UTF_8);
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
                    case "health" -> model.player.health = (int) value;
                    case "soul" -> model.player.soul = (int) value;
                    case "deaths" -> model.deaths = (int) value;
                    case "kills" -> model.kills = (int) value;
                    case "elapsed" -> model.elapsedSeconds = value;
                    case "bossHealth" -> model.boss.health = (int) value;
                    default -> {
                    }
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
}
