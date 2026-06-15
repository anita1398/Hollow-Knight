package ir.sharif.hollowknight;

import ir.sharif.hollowknight.controller.GameController;
import ir.sharif.hollowknight.model.GameModel;
import ir.sharif.hollowknight.view.GameView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameModel model = new GameModel();
            GameView view = new GameView(model);
            GameController controller = new GameController(model, view);

            JFrame frame = new JFrame("Hollow Knight - AP Project");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setContentPane(view);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            view.requestFocusInWindow();
            controller.start();
        });
    }
}
