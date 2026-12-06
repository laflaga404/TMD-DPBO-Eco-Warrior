
package Presenter;

import Model.BunkerModel;
import Model.DestroyerModel;
import Model.FireEffectModel;
import Model.GameConfigModel;
import Model.GridModel;
import Model.TileModel;
import Model.TreeModel;
import View.GameView;

import javax.swing.Timer;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GamePresenter {

    private static final int FIRE_FRAME_COUNT = 8;

    // Game loop berdetak sekitar 60 kali per detik
    private static final int TICK_MS = 16;

    // Batas dt supaya tidak ada "lompatan" besar saat jendela sempat macet
    private static final double MAX_DT_SECONDS = 0.1;

    private static final int BUNKER_SIZE_IN_TILES = 2;

    private final GameView view;
    private final GridModel gridModel;
    private final List<TreeModel> trees;
    private final List<DestroyerModel> destroyers;

    private final BunkerModel ecoBunker;
    private final BunkerModel destroyerBunker;

    private final FireEffectModel fireEffectModel;

    // Satu timer sebagai game loop untuk semua pergerakan dan animasi
    private final Timer gameTimer;
    private final Random random = new Random();

    private long lastTickNanos;
    private double spawnTimer;
    private double fireFrameTimer;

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
        this.destroyers = new ArrayList<>();

        this.fireEffectModel = new FireEffectModel();

        // Eco Warrior: kanan bawah, Destroyer: kiri atas
        this.ecoBunker = new BunkerModel(
                GridModel.ROWS - BUNKER_SIZE_IN_TILES,
                GridModel.COLS - BUNKER_SIZE_IN_TILES,
                BUNKER_SIZE_IN_TILES,
                "ECO_WARRIOR"
        );

        this.destroyerBunker = new BunkerModel(
                0,
                0,
                BUNKER_SIZE_IN_TILES,
                "DESTROYER"
        );

        // Area bunker tidak boleh terbakar
        gridModel.protectArea(ecoBunker);
        gridModel.protectArea(destroyerBunker);

        // Menginisialisasi seluruh pohon
        initTrees();

        // Mengirim model kepada View
        view.setGridModel(gridModel);
        view.setBunkers(ecoBunker, destroyerBunker);
        view.setTrees(trees);
        view.setDestroyers(destroyers);
        view.setFireEffectModel(fireEffectModel);

        // Game loop: menghitung dt (selisih waktu) lalu memperbarui dunia
        gameTimer = new Timer(TICK_MS, e -> onTick());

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

        gameTimer.stop();

        gridModel.resetGrid();

        for (TreeModel tree : trees) {
            tree.reset();
        }

        destroyers.clear();

        fireEffectModel.stop();
        fireFrameTimer = 0;

        // Timer spawn dibuat penuh agar destroyer pertama langsung muncul
        spawnTimer = GameConfigModel.DESTROYER_SPAWN_INTERVAL_SECONDS;

        lastTickNanos = System.nanoTime();
        gameTimer.start();

        view.repaint();
        view.requestFocusInWindow();
    }

    // Menghentikan game loop ketika kembali ke menu
    public void stopGame() {

        gameTimer.stop();

        destroyers.clear();
        fireEffectModel.stop();

        view.repaint();
    }

    // Dipanggil Timer: hitung dt dalam detik, lalu perbarui dunia
    private void onTick() {

        long now = System.nanoTime();

        double dt = Math.min(
                (now - lastTickNanos) / 1_000_000_000.0,
                MAX_DT_SECONDS
        );

        lastTickNanos = now;

        update(dt);
    }

    // Satu langkah permainan (dipisah dari Timer agar mudah diuji)
    void update(double dt) {

        updateFire(dt);
        updateSpawning(dt);
        updateDestroyers(dt);

        view.repaint();
    }

    // Menandai api sedang ada (animasi api mulai berjalan)
    private void startFireLoop() {
        fireEffectModel.start();
    }

    // Memperbarui timer pembakaran dan animasi api
    private void updateFire(double dt) {

        // Pohon yang waktu bakarnya habis menjadi hilang
        for (TreeModel tree : trees) {

            if (tree.isBurnExpired()) {
                tree.markBurned();
            }
        }

        // Rumput yang waktu bakarnya habis menjadi gosong
        gridModel.updateBurningTiles();

        boolean anyTreeBurning = false;

        for (TreeModel tree : trees) {

            if (tree.isBurning()) {
                anyTreeBurning = true;
                break;
            }
        }

        boolean anyTileBurning = gridModel.countBurningTiles() > 0;

        if (anyTreeBurning || anyTileBurning) {

            fireEffectModel.start();

            fireFrameTimer += dt;

            double frameSeconds = GameConfigModel.FIRE_FRAME_MS / 1000.0;

            while (fireFrameTimer >= frameSeconds) {
                fireFrameTimer -= frameSeconds;
                fireEffectModel.advanceFrame(FIRE_FRAME_COUNT);
            }

        } else {

            fireEffectModel.stop();
            fireFrameTimer = 0;
        }
    }

    // ------------------------------------------------------------
    // DESTROYER
    // ------------------------------------------------------------

    // Memunculkan destroyer baru setiap sekian detik
    private void updateSpawning(double dt) {

        spawnTimer = Math.min(
                spawnTimer + dt,
                GameConfigModel.DESTROYER_SPAWN_INTERVAL_SECONDS
        );

        boolean timeToSpawn =
                spawnTimer >= GameConfigModel.DESTROYER_SPAWN_INTERVAL_SECONDS;

        boolean hasRoom =
                destroyers.size() < GameConfigModel.DESTROYER_MAX_ALIVE;

        if (timeToSpawn && hasRoom) {
            spawnDestroyer();
            spawnTimer = 0;
        }
    }

    // Destroyer muncul dari sudut dalam bunker (arah ke tengah peta)
    private void spawnDestroyer() {

        int row = destroyerBunker.getRow()
                + destroyerBunker.getSizeInTiles() - 1;

        int col = destroyerBunker.getCol()
                + destroyerBunker.getSizeInTiles() - 1;

        DestroyerModel destroyer = new DestroyerModel(row, col);

        // Diam sebentar sebelum berangkat
        destroyer.beginIdle(0.3);

        destroyers.add(destroyer);
    }

    // Menjalankan "otak" setiap destroyer sesuai keadaannya
    private void updateDestroyers(double dt) {

        for (DestroyerModel destroyer : destroyers) {

            switch (destroyer.getState()) {

                case IDLE:
                    // Setelah jeda, cari target. Jika belum ada, coba lagi nanti.
                    if (destroyer.tickTimer(dt) && !assignNewTarget(destroyer)) {
                        destroyer.beginIdle(1.0);
                    }
                    break;

                case WALKING:
                    // Sampai di sebelah target: berhenti dan menghadapnya
                    if (destroyer.walk(dt)) {
                        destroyer.beginIgnite(
                                facingTowards(
                                        destroyer,
                                        destroyer.getTargetRow(),
                                        destroyer.getTargetCol()
                                )
                        );
                    }
                    break;

                case IGNITING:
                    if (destroyer.tickTimer(dt)) {
                        finishIgniting(destroyer);
                    }
                    break;
            }
        }
    }

    // Destroyer boleh melewati kotak yang ada di dalam grid, tidak ada pohon
    // yang menghalangi (pohon hilang = bisa dilewati), dan bukan bunker musuh.
    private boolean isWalkableForDestroyer(int row, int col) {

        return gridModel.isInside(row, col)
                && !isCellBlockedByTree(row, col)
                && !ecoBunker.contains(row, col);
    }

    // Memilih target baru (pohon atau rumput) yang bisa dijangkau.
    // Return false jika tidak ada target yang tersedia.
    private boolean assignNewTarget(DestroyerModel destroyer) {

        // Setiap kandidat: {row, col, 1 jika pohon / 0 jika rumput}
        List<int[]> treeTargets = new ArrayList<>();
        List<int[]> grassTargets = new ArrayList<>();

        for (TreeModel tree : trees) {

            if (tree.isAlive() &&
                    !isTargetClaimed(destroyer, tree.getRow(), tree.getCol())) {

                treeTargets.add(new int[]{tree.getRow(), tree.getCol(), 1});
            }
        }

        for (int row = 0; row < GridModel.ROWS; row++) {

            for (int col = 0; col < GridModel.COLS; col++) {

                TileModel tile = gridModel.getTile(row, col);

                boolean ignitable =
                        tile.isNormal() && !tile.isProtectedTile();

                // Kotak pohon ditangani sebagai target pohon, bukan rumput
                boolean ownCell =
                        row == destroyer.getRow() && col == destroyer.getCol();

                if (ignitable &&
                        !isCellBlockedByTree(row, col) &&
                        !ownCell &&
                        !isTargetClaimed(destroyer, row, col)) {

                    grassTargets.add(new int[]{row, col, 0});
                }
            }
        }

        Collections.shuffle(treeTargets, random);
        Collections.shuffle(grassTargets, random);

        // Urutan percobaan: kelompok yang dipilih lebih dulu, lalu sisanya
        List<int[]> candidates = new ArrayList<>();

        if (random.nextDouble() < GameConfigModel.DESTROYER_TREE_PREFERENCE) {
            candidates.addAll(treeTargets);
            candidates.addAll(grassTargets);
        } else {
            candidates.addAll(grassTargets);
            candidates.addAll(treeTargets);
        }

        for (int[] target : candidates) {

            List<int[]> path = PathFinderPresenter.findPathNextTo(
                    GridModel.ROWS,
                    GridModel.COLS,
                    destroyer.getRow(),
                    destroyer.getCol(),
                    target[0],
                    target[1],
                    this::isWalkableForDestroyer,
                    random
            );

            if (path != null) {
                destroyer.beginWalk(path, target[0], target[1], target[2] == 1);
                return true;
            }
        }

        return false;
    }

    // Apakah destroyer LAIN sudah menuju kotak ini?
    private boolean isTargetClaimed(
            DestroyerModel self,
            int row,
            int col
    ) {

        for (DestroyerModel other : destroyers) {

            if (other != self &&
                    other.hasTarget() &&
                    other.getTargetRow() == row &&
                    other.getTargetCol() == col) {

                return true;
            }
        }

        return false;
    }

    // Arah hadap dari kotak destroyer menuju kotak target
    private DestroyerModel.Direction facingTowards(
            DestroyerModel destroyer,
            int targetRow,
            int targetCol
    ) {

        int dRow = targetRow - destroyer.getRow();
        int dCol = targetCol - destroyer.getCol();

        if (Math.abs(dCol) > Math.abs(dRow)) {
            return dCol > 0
                    ? DestroyerModel.Direction.RIGHT
                    : DestroyerModel.Direction.LEFT;
        }

        return dRow > 0
                ? DestroyerModel.Direction.DOWN
                : DestroyerModel.Direction.UP;
    }

    // Menyalakan api pada target, lalu destroyer diam sebentar
    private void finishIgniting(DestroyerModel destroyer) {

        int row = destroyer.getTargetRow();
        int col = destroyer.getTargetCol();

        if (destroyer.isTargetTree()) {
            igniteTree(row, col);
        } else {
            igniteTile(row, col);
        }

        double think = GameConfigModel.DESTROYER_THINK_MIN_SECONDS
                + random.nextDouble() * (
                GameConfigModel.DESTROYER_THINK_MAX_SECONDS
                        - GameConfigModel.DESTROYER_THINK_MIN_SECONDS);

        destroyer.beginIdle(think);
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

    public List<DestroyerModel> getDestroyers() {
        return destroyers;
    }

    // Kompatibilitas dengan kode lama yang mengambil satu pohon
    public TreeModel getTreeModel() {
        return trees.isEmpty() ? null : trees.get(0);
    }
}
