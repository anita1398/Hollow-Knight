import ir.sharif.hollowknight.model.GameModel;
import ir.sharif.hollowknight.view.GameView;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public final class SmokeTest {
    private SmokeTest() {
    }

    public static void main(String[] args) {
        GameModel model = new GameModel();
        model.newGame();
        double groundY = model.player.y;
        model.keyPressed(KeyEvent.VK_SPACE);
        model.update(1.0 / 60.0);
        model.keyReleased(KeyEvent.VK_SPACE);
        if (model.player.y >= groundY || model.player.vy >= 0) {
            throw new AssertionError("Player jump failed");
        }
        for (int i = 0; i < 90; i++) {
            model.update(1.0 / 60.0);
        }
        model.keyPressed(KeyEvent.VK_RIGHT);
        for (int i = 0; i < 600; i++) {
            if (i == 40) {
                model.keyPressed(KeyEvent.VK_Z);
            }
            if (i == 42) {
                model.keyReleased(KeyEvent.VK_Z);
            }
            if (i % 90 == 0) {
                model.keyPressed(KeyEvent.VK_X);
                model.keyReleased(KeyEvent.VK_X);
            }
            model.update(1.0 / 60.0);
        }
        model.keyReleased(KeyEvent.VK_RIGHT);

        GameView view = new GameView(model);
        view.setSize(GameModel.WIDTH, GameModel.HEIGHT);
        BufferedImage image = new BufferedImage(
                GameModel.WIDTH, GameModel.HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        view.paint(graphics);
        graphics.dispose();

        if (model.player.x <= 120) {
            throw new AssertionError("Player movement failed");
        }
        if (image.getRGB(GameModel.WIDTH / 2, GameModel.HEIGHT / 2) == 0) {
            throw new AssertionError("Rendering failed");
        }
        System.out.println("Smoke test passed");
    }
}
