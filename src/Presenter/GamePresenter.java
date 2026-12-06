
package Presenter;

import Model.TreeModel;
import Model.TileModel;
import Model.GridModel;
import Model.FireEffectModel;
import View.GameView;

import javax.swing.Timer;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class GamePresenter {

    private static final int FIRE_FRAME_COUNT = 8;
    private static final int ANIMATION_DELAY = 100;

    private final GameView view;
    private final GridModel gridModel;
    private final List<TreeModel> trees;

    private final FireEffectModel fireEffectModel;
    private final Timer animationTimer;

    // Posisi 7 pohon: {row, col}
    private static final int[][] TREE_POSITIONS = {
            {2, 4},
            {2, 10},
            {4, 7},
            {6, 2},
            {6, 13},
            {7, 5},
            {7, 10}
    };

    // Constructor dengan dependency injection
    public GamePresenter(GameView view) {

        this.view = view;

        this.gridModel = new GridModel();
        this.trees = new ArrayList<>();

        this.fireEffectModel = new FireEffectModel();

        // Menginisialisasi seluruh pohon
        initTrees();

        // Mengirim model kepada View
        view.setGridModel(gridModel);
        view.setTrees(trees);
        view.setFireEffectModel(fireEffectModel);

        // Timer untuk animasi dan pengecekan durasi api
        animationTimer = new Timer(
                ANIMATION_DELAY,
                e -> updateFireWorld()
        );

        initListeners();
    }

    // Membuat pohon berdasarkan posisi yang telah ditentukan
    private void initTrees() {

        trees.clear();

        for (int[] position : TREE_POSITIONS) {

            TreeModel tree = new TreeModel(
                    position[0],
                    position[1]
            );

            trees.add(tree);
        }
    }

    // Listener untuk pengujian sementara
    private void initListeners() {

        view.addGameKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                // F: membakar pohon pertama
                if (e.getKeyCode() == KeyEvent.VK_F) {

                    TreeModel tree = trees.get(0);

                    igniteTree(tree.getRow(), tree.getCol());
                }

                // X: menguji pohon habis terbakar
                if (e.getKeyCode() == KeyEvent.VK_X) {

                    TreeModel tree = trees.get(0);

                    consumeTree(tree.getRow(), tree.getCol());
                }

// G: menguji pembakaran rumput biasa
                if (e.getKeyCode() == KeyEvent.VK_G) {
                    igniteTile(4, 1);
                }

// H: menguji pemadaman rumput biasa
                if (e.getKeyCode() == KeyEvent.VK_H) {
                    extinguishTile(4, 1);
                }
            }
        });
    }

    // Memulai permainan dan mereset lingkungan
    public void startGame() {

        animationTimer.stop();

        gridModel.resetGrid();

        for (TreeModel tree : trees) {
            tree.reset();
        }

        fireEffectModel.stop();

        view.repaint();
        view.requestFocusInWindow();
    }

    // Menghentikan timer ketika kembali ke menu
    public void stopGame() {

        animationTimer.stop();
        fireEffectModel.stop();

        view.repaint();
    }

    // Mengaktifkan timer saat ada api
    private void startFireLoop() {

        fireEffectModel.start();

        if (!animationTimer.isRunning()) {
            animationTimer.start();
        }
    }

    // Memperbarui timer pembakaran seluruh objek
    private void updateFireWorld() {

        // Periksa seluruh pohon
        for (TreeModel tree : trees) {

            if (tree.isBurnExpired()) {
                tree.markBurned();
            }
        }

        // Periksa seluruh tile
        gridModel.updateBurningTiles();

        // Cek apakah masih ada pohon yang terbakar
        boolean anyTreeBurning = false;

        for (TreeModel tree : trees) {

            if (tree.isBurning()) {
                anyTreeBurning = true;
                break;
            }
        }

        // Cek apakah masih ada rumput yang terbakar
        boolean anyTileBurning =
                gridModel.countBurningTiles() > 0;

        // Selama ada api, animasi terus berjalan
        if (anyTreeBurning || anyTileBurning) {

            fireEffectModel.advanceFrame(FIRE_FRAME_COUNT);

        } else {

            animationTimer.stop();
            fireEffectModel.stop();
        }

        view.repaint();
    }

    // Mencari pohon berdasarkan koordinat tile
    private TreeModel findTree(int row, int col) {

        for (TreeModel tree : trees) {

            if (tree.getRow() == row &&
                    tree.getCol() == col) {

                return tree;
            }
        }

        return null;
    }

    // MONSTER: membakar pohon
    public boolean igniteTree(int row, int col) {

        TreeModel tree = findTree(row, col);

        if (tree == null || !tree.ignite()) {
            return false;
        }

        // Rumput di bawah pohon ikut mulai terbakar.
        // Timer rumput tetap 12 detik, timer pohon 7 detik.
        TileModel tile = gridModel.getTile(row, col);

        if (tile != null && tile.isNormal()) {
            tile.ignite();
        }

        startFireLoop();

        view.repaint();

        return true;
    }

    // MONSTER: membakar rumput biasa tanpa harus ada pohon
    public boolean igniteTile(int row, int col) {

        boolean ignited = gridModel.igniteTile(row, col);

        if (ignited) {
            startFireLoop();
            view.repaint();
        }

        return ignited;
    }

    // WARRIOR: memadamkan pohon dan api pada tile dasarnya
    public boolean extinguishTree(int row, int col) {

        TreeModel tree = findTree(row, col);

        boolean treeExtinguished =
                tree != null && tree.extinguish();

        boolean tileExtinguished =
                gridModel.extinguishTile(row, col);

        view.repaint();

        return treeExtinguished || tileExtinguished;
    }

    // WARRIOR: memadamkan rumput tanpa harus memengaruhi pohon
    public boolean extinguishTile(int row, int col) {

        boolean extinguished =
                gridModel.extinguishTile(row, col);

        view.repaint();

        return extinguished;
    }

    // WARRIOR: memadamkan api pada koordinat tertentu.
    // Berguna ketika warrior tidak perlu membedakan target pohon/rumput.
    public boolean extinguishFireAt(int row, int col) {

        boolean treeExtinguished = false;

        TreeModel tree = findTree(row, col);

        if (tree != null) {
            treeExtinguished = tree.extinguish();
        }

        boolean tileExtinguished =
                gridModel.extinguishTile(row, col);

        view.repaint();

        return treeExtinguished || tileExtinguished;
    }

    // Pengujian manual: membuat pohon langsung habis terbakar
    public void consumeTree(int row, int col) {

        TreeModel tree = findTree(row, col);

        if (tree != null) {
            tree.markBurned();
        }

        // Tile tidak langsung gosong.
        // Jika masih burning, ia tetap punya sisa waktu sampai 12 detik.
        view.repaint();
    }

    // Collision pohon: hanya tile tempat batang berada yang menghalangi
    public boolean isCellBlockedByTree(int row, int col) {

        for (TreeModel tree : trees) {

            if (tree.getRow() == row &&
                    tree.getCol() == col &&
                    tree.blocksTile()) {

                return true;
            }
        }

        return false;
    }

    public GridModel getGridModel() {
        return gridModel;
    }

    public List<TreeModel> getTrees() {
        return trees;
    }

    // Kompatibilitas dengan kode lama yang mengambil satu pohon
    public TreeModel getTreeModel() {
        return trees.isEmpty() ? null : trees.get(0);
    }
}
