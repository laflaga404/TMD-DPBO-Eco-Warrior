
package Presenter;

import Model.TreeModel;
import Model.FireEffectModel;
import View.GameView;

import javax.swing.Timer;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GamePresenter {

    private static final int FIRE_FRAME_COUNT = 8;
    private static final int ANIMATION_DELAY = 100;

    private final GameView view;
    private final TreeModel treeModel;
    private final FireEffectModel fireEffectModel;

    private final Timer animationTimer;

    public GamePresenter() {
        this(new GameView());
    }

    // Constructor dengan GameView
    public GamePresenter(GameView view) {

        this.view = view;

        // Pohon sementara di baris 4 kolom 7
        this.treeModel = new TreeModel(4, 7);

        this.fireEffectModel = new FireEffectModel();

        // Mengirim model kepada View
        view.setTreeModel(treeModel);
        view.setFireEffectModel(fireEffectModel);

        // Timer animasi
        // Timer animasi
        animationTimer = new Timer(ANIMATION_DELAY, e -> {

            // Hentikan animasi jika pohon tidak lagi terbakar
            if (!treeModel.isBurning()) {
                ((Timer) e.getSource()).stop();
                return;
            }

            // Pindah ke frame berikutnya
            fireEffectModel.advanceFrame(FIRE_FRAME_COUNT);

            // Gambar ulang View
            view.repaint();
        });

        initListeners();
    }

    // Listener untuk pengujian
    private void initListeners() {

        view.addGameKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                // F untuk menguji pohon terbakar
                if (e.getKeyCode() == KeyEvent.VK_F) {
                    igniteTree();
                }

                // X untuk menguji pohon habis terbakar
                if (e.getKeyCode() == KeyEvent.VK_X) {
                    consumeTree();
                }
            }
        });
    }

    // Dipanggil ketika permainan dimulai
    public void startGame() {

        animationTimer.stop();

        treeModel.reset();
        fireEffectModel.stop();

        view.repaint();
        view.requestFocusInWindow();
    }

    // Dipanggil ketika permainan dihentikan
    public void stopGame() {

        animationTimer.stop();
        fireEffectModel.stop();

        view.repaint();
    }

    // Membuat pohon mulai terbakar
    public void igniteTree() {

        if (treeModel.ignite()) {

            fireEffectModel.start();

            animationTimer.start();

            view.repaint();
        }
    }

    // Membuat pohon habis terbakar
    public void consumeTree() {

        treeModel.markBurned();

        fireEffectModel.stop();
        animationTimer.stop();

        view.repaint();
    }

    public TreeModel getTreeModel() {
        return treeModel;
    }
}
