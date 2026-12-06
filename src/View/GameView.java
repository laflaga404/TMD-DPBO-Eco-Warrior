
package View;

import Model.BunkerModel;
import Model.DestroyerModel;
import Model.GameConfigModel;
import Model.GridModel;
import Model.TileModel;
import Model.TreeModel;
import Model.FireEffectModel;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;

import java.io.IOException;
import java.net.URL;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GameView extends JPanel {

    // Background
    private BufferedImage backgroundImage;
    private BufferedImage burnedBackgroundImage;

    // Grid
    private GridModel gridModel;

    // Bunker
    private BufferedImage ecoBunkerImage;
    private BufferedImage destroyerBunkerImage;

    private BunkerModel ecoBunker;
    private BunkerModel destroyerBunker;

    // Pohon dan api
    private BufferedImage treeImage;
    private BufferedImage[] fireFrames;

    private List<TreeModel> trees = new ArrayList<>();
    private FireEffectModel fireEffectModel;

    // Destroyer: list ini dipakai bersama Presenter (isinya terus berubah)
    private List<DestroyerModel> destroyers = new ArrayList<>();

    // Sprite destroyer per arah: [arah][frame]
    private BufferedImage[][] destroyerFrames;

    // Constructor kosong
    public GameView() {
        this("/assets/MapBackground.png");
    }

    // Constructor dengan background
    public GameView(String imagePath) {

        setFocusable(true);
        setBackground(new Color(27, 67, 50));

        gridModel = new GridModel();

        // Memuat background
        backgroundImage = loadImage(imagePath);

        burnedBackgroundImage =
                loadImage("/assets/MapBackgroundBurned.png");

        // Memuat bunker
        ecoBunkerImage =
                loadImage("/assets/EcoBunker.png");

        destroyerBunkerImage =
                loadImage("/assets/DestroyerBunker.png");

        // Memuat pohon
        treeImage =
                loadImage("/assets/Tree.png");

        // Memuat delapan frame api
        fireFrames = loadFireFrames();

        // Memuat sprite destroyer (Back, Front, Left, Right)
        destroyerFrames = loadDestroyerFrames();
    }

    // Menerima bunker (dibuat oleh Presenter karena Presenter perlu
    // mengetahui area bunker untuk melindunginya dari api)
    public void setBunkers(
            BunkerModel ecoBunker,
            BunkerModel destroyerBunker
    ) {
        this.ecoBunker = ecoBunker;
        this.destroyerBunker = destroyerBunker;
        repaint();
    }

    // Menerima daftar destroyer (tanpa disalin, agar selalu mutakhir)
    public void setDestroyers(List<DestroyerModel> destroyers) {
        this.destroyers = destroyers;
        repaint();
    }

    // Menerima GridModel
    public void setGridModel(GridModel gridModel) {
        this.gridModel = gridModel;
        repaint();
    }

    // Menerima seluruh pohon
    public void setTrees(List<TreeModel> trees) {
        this.trees = new ArrayList<>(trees);
        repaint();
    }

    // Menerima model animasi api
    public void setFireEffectModel(
            FireEffectModel fireEffectModel
    ) {
        this.fireEffectModel = fireEffectModel;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        // 1. Background normal
        if (backgroundImage != null) {

            g2.drawImage(
                    backgroundImage,
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    this
            );
        }

        // 2. Burned tile dan garis grid
        drawGrid(g2);

        // 3. Api yang membakar rumput
        drawTileFires(g2);

        // 4. Bunker
        drawBunkers(g2);

        // 5. Pohon, api pohon, dan destroyer.
        // Digambar berurutan dari yang paling atas ke paling bawah di layar
        // supaya destroyer yang berada di belakang pohon tertutup tajuknya.
        drawTreesAndDestroyers(g2);

        // 6. HUD
        drawHud(g2);

        // 7. Petunjuk kontrol
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        g2.drawString(
                "F: Tes Pohon | X: Habiskan Pohon | G: Tes Rumput | H: Padamkan Rumput | SPACE: Menu",
                12,
                getHeight() - 12
        );

        g2.dispose();
    }

    // Menggambar HUD
    private void drawHud(Graphics2D g2) {

        int panelWidth = 220;
        int panelHeight = 86;

        int x = Math.max(
                12,
                (getWidth() - panelWidth) / 2
        );

        int y = 12;

        g2.setColor(new Color(0, 0, 0, 170));

        g2.fillRoundRect(
                x,
                y,
                panelWidth,
                panelHeight,
                16,
                16
        );

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 14));

        g2.drawString(
                "ECO WARRIOR",
                x + 12,
                y + 20
        );

        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        g2.drawString("Achievement : 0", x + 12, y + 41);
        g2.drawString("Destroyer    : 0", x + 12, y + 58);
        g2.drawString("Fire              : 0", x + 12, y + 75);
    }

    // Menggambar tile dan burned background
    private void drawGrid(Graphics2D g2) {

        if (gridModel == null) {
            return;
        }

        int cols = gridModel.getCols();
        int rows = gridModel.getRows();

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                int x1 = col * getWidth() / cols;
                int y1 = row * getHeight() / rows;

                int x2 = (col + 1) * getWidth() / cols;
                int y2 = (row + 1) * getHeight() / rows;

                TileModel tile = gridModel.getTile(row, col);

                if (tile != null && tile.isBurned()) {

                    drawBurnedTile(
                            g2,
                            row,
                            col,
                            x1,
                            y1,
                            x2,
                            y2
                    );
                }

                // Garis grid
                g2.setColor(new Color(255, 255, 255, 60));

                g2.drawRect(
                        x1,
                        y1,
                        x2 - x1,
                        y2 - y1
                );
            }
        }
    }

    // Mengambil potongan background gosong sesuai koordinat tile
    private void drawBurnedTile(
            Graphics2D g2,
            int row,
            int col,
            int destX1,
            int destY1,
            int destX2,
            int destY2
    ) {

        if (burnedBackgroundImage == null) {

            // Fallback jika gambar burned tidak ditemukan
            g2.setColor(new Color(67, 48, 38));

            g2.fillRect(
                    destX1,
                    destY1,
                    destX2 - destX1,
                    destY2 - destY1
            );

            return;
        }

        int cols = gridModel.getCols();
        int rows = gridModel.getRows();

        // Koordinat sumber pada gambar burned background
        int srcX1 =
                col * burnedBackgroundImage.getWidth() / cols;

        int srcY1 =
                row * burnedBackgroundImage.getHeight() / rows;

        int srcX2 =
                (col + 1) * burnedBackgroundImage.getWidth() / cols;

        int srcY2 =
                (row + 1) * burnedBackgroundImage.getHeight() / rows;

        // Menggambar potongan gambar ke tile tujuan
        g2.drawImage(
                burnedBackgroundImage,
                destX1,
                destY1,
                destX2,
                destY2,
                srcX1,
                srcY1,
                srcX2,
                srcY2,
                this
        );
    }

    // Menggambar api pada grass tile yang terbakar
    private void drawTileFires(Graphics2D g2) {

        if (gridModel == null ||
                fireEffectModel == null ||
                !fireEffectModel.isActive()) {
            return;
        }

        BufferedImage fire = getCurrentFireFrame();

        if (fire == null) {
            return;
        }

        int cols = gridModel.getCols();
        int rows = gridModel.getRows();

        double tileWidth = (double) getWidth() / cols;
        double tileHeight = (double) getHeight() / rows;

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                TileModel tile = gridModel.getTile(row, col);

                if (tile == null || !tile.isBurning()) {
                    continue;
                }

                int centerX = (int) ((col + 0.5) * tileWidth);
                int centerY = (int) ((row + 0.5) * tileHeight);

                int fireHeight = (int) (tileHeight * 0.9);

                drawFireSprite(
                        g2,
                        fire,
                        centerX,
                        centerY,
                        fireHeight
                );
            }
        }
    }

    // Menggambar bunker
    private void drawBunkers(Graphics2D g2) {

        if (gridModel == null) {
            return;
        }

        double tileWidth =
                (double) getWidth() / gridModel.getCols();

        double tileHeight =
                (double) getHeight() / gridModel.getRows();

        // Eco Warrior
        if (ecoBunker != null && ecoBunkerImage != null) {

            int x = (int) (ecoBunker.getCol() * tileWidth);
            int y = (int) (ecoBunker.getRow() * tileHeight);

            int w = (int) Math.ceil(
                    ecoBunker.getSizeInTiles() * tileWidth
            );

            int h = (int) Math.ceil(
                    ecoBunker.getSizeInTiles() * tileHeight
            );

            g2.drawImage(
                    ecoBunkerImage,
                    x,
                    y,
                    w,
                    h,
                    this
            );
        }

        // Destroyer
        if (destroyerBunker != null && destroyerBunkerImage != null) {

            int x = (int) (destroyerBunker.getCol() * tileWidth);
            int y = (int) (destroyerBunker.getRow() * tileHeight);

            int w = (int) Math.ceil(
                    destroyerBunker.getSizeInTiles() * tileWidth
            );

            int h = (int) Math.ceil(
                    destroyerBunker.getSizeInTiles() * tileHeight
            );

            g2.drawImage(
                    destroyerBunkerImage,
                    x,
                    y,
                    w,
                    h,
                    this
            );
        }
    }

    // Satu benda yang akan digambar beserta posisi "kaki"-nya di layar
    private static class DrawItem {

        final double baseY;
        final Runnable action;

        DrawItem(double baseY, Runnable action) {
            this.baseY = baseY;
            this.action = action;
        }
    }

    // Menggambar semua pohon (beserta api) dan destroyer
    private void drawTreesAndDestroyers(Graphics2D g2) {

        if (gridModel == null) {
            return;
        }

        double tileWidth =
                (double) getWidth() / gridModel.getCols();

        double tileHeight =
                (double) getHeight() / gridModel.getRows();

        // Skala dari satuan logis Model ke piksel layar
        double scaleX = getWidth()
                / (double) (gridModel.getCols() * GameConfigModel.TILE_SIZE);

        double scaleY = getHeight()
                / (double) (gridModel.getRows() * GameConfigModel.TILE_SIZE);

        List<DrawItem> items = new ArrayList<>();

        if (treeImage != null && trees != null) {

            for (TreeModel tree : trees) {

                // Pohon yang telah habis terbakar tidak digambar
                if (tree == null || tree.isBurned()) {
                    continue;
                }

                if (tree.getRow() < 0 || tree.getRow() >= gridModel.getRows() ||
                        tree.getCol() < 0 || tree.getCol() >= gridModel.getCols()) {
                    continue;
                }

                double baseY = (tree.getRow() + 1) * tileHeight;

                items.add(new DrawItem(
                        baseY,
                        () -> drawTree(g2, tree, tileWidth, tileHeight)
                ));
            }
        }

        if (destroyers != null) {

            for (DestroyerModel destroyer : destroyers) {

                double baseY =
                        (destroyer.getY() + destroyer.getHeight()) * scaleY;

                items.add(new DrawItem(
                        baseY,
                        () -> drawDestroyer(g2, destroyer, scaleX, scaleY)
                ));
            }
        }

        // Sort stabil: jika sama tinggi, urutan masuk dipertahankan
        // (pohon dulu, lalu destroyer di depannya)
        items.sort(Comparator.comparingDouble(item -> item.baseY));

        for (DrawItem item : items) {
            item.action.run();
        }
    }

    // Menggambar satu pohon dan api di atasnya jika sedang terbakar
    private void drawTree(
            Graphics2D g2,
            TreeModel tree,
            double tileWidth,
            double tileHeight
    ) {

        int row = tree.getRow();
        int col = tree.getCol();

        // Posisi dasar pohon pada tile
        int centerX =
                (int) ((col + 0.5) * tileWidth);

        int baseY =
                (int) ((row + 1) * tileHeight);

        // Lebar pohon: dua tile
        int treeWidth = (int) (tileWidth * 2);

        int treeHeight = (int) (
                treeWidth *
                        ((double) treeImage.getHeight()
                                / treeImage.getWidth())
        );

        int treeX = centerX - treeWidth / 2;
        int treeY = baseY - treeHeight;

        // Gambar pohon
        g2.drawImage(
                treeImage,
                treeX,
                treeY,
                treeWidth,
                treeHeight,
                this
        );

        // Api hanya muncul jika pohon sedang terbakar
        if (tree.isBurning() &&
                fireEffectModel != null &&
                fireEffectModel.isActive()) {

            BufferedImage fire = getCurrentFireFrame();

            if (fire != null) {

                int fireHeight =
                        (int) (treeHeight * 0.55);

                int fireCenterY =
                        baseY - (int) (treeHeight * 0.395);

                drawFireSprite(
                        g2,
                        fire,
                        centerX,
                        fireCenterY,
                        fireHeight
                );
            }
        }
    }

    // Menggambar satu destroyer sesuai arah hadap dan frame jalannya
    private void drawDestroyer(
            Graphics2D g2,
            DestroyerModel destroyer,
            double scaleX,
            double scaleY
    ) {

        // Titik tengah-bawah ("kaki") destroyer di layar
        int footX = (int) (destroyer.getCenterX() * scaleX);

        int footY = (int) (
                (destroyer.getY() + destroyer.getHeight()) * scaleY
        );

        BufferedImage[] frames =
                destroyerFrames[destroyer.getDirection().ordinal()];

        // Cadangan jika sprite belum ada: lingkaran merah supaya tetap terlihat
        if (frames == null || frames.length == 0) {

            int size = (int) (destroyer.getWidth() * scaleX * 0.6);

            g2.setColor(new Color(200, 30, 30));
            g2.fillOval(footX - size / 2, footY - size, size, size);

            g2.setColor(Color.BLACK);
            g2.drawOval(footX - size / 2, footY - size, size, size);

            return;
        }

        // Berdiri diam memakai frame pertama, berjalan memakai frame bergantian
        int frameIndex = destroyer.isWalking()
                ? destroyer.getAnimFrame() % frames.length
                : 0;

        BufferedImage sprite = frames[frameIndex];

        if (sprite == null) {
            return;
        }

        // Lebar sprite mengikuti ukuran satu kotak, tinggi mengikuti rasio asli
        int spriteWidth = (int) (destroyer.getWidth() * scaleX * 0.85);

        int spriteHeight = (int) (
                spriteWidth *
                        ((double) sprite.getHeight() / sprite.getWidth())
        );

        g2.drawImage(
                sprite,
                footX - spriteWidth / 2,
                footY - spriteHeight,
                spriteWidth,
                spriteHeight,
                this
        );
    }

    // Menggambar satu frame api dengan ukuran yang proporsional
    private void drawFireSprite(
            Graphics2D g2,
            BufferedImage fire,
            int centerX,
            int centerY,
            int fireHeight
    ) {

        if (fire == null || fireHeight <= 0) {
            return;
        }

        int fireWidth = (int) (
                fireHeight *
                        ((double) fire.getWidth() / fire.getHeight())
        );

        int x = centerX - fireWidth / 2;
        int y = centerY - fireHeight / 2;

        g2.drawImage(
                fire,
                x,
                y,
                fireWidth,
                fireHeight,
                this
        );
    }

    // Mengambil frame api saat ini
    private BufferedImage getCurrentFireFrame() {

        if (fireFrames == null ||
                fireFrames.length == 0 ||
                fireEffectModel == null) {
            return null;
        }

        int index =
                fireEffectModel.getCurrentFrame()
                        % fireFrames.length;

        return fireFrames[index];
    }

    // Memuat 8 frame api secara terpisah
    private BufferedImage[] loadFireFrames() {

        BufferedImage[] frames = new BufferedImage[8];

        for (int i = 0; i < frames.length; i++) {

            frames[i] = loadImage(
                    "/assets/fire" + (i + 1) + ".png"
            );
        }

        return frames;
    }

    // Memuat sprite destroyer. Nama file: Monster + Arah + Nomor,
    // contoh MonsterFront1.png, MonsterLeft5.png.
    // Jumlah frame per arah dideteksi otomatis (1, 2, 3, ... sampai file habis).
    private BufferedImage[][] loadDestroyerFrames() {

        // Urutan harus sama dengan DestroyerModel.Direction: UP, DOWN, LEFT, RIGHT
        String[] directionNames = {"Back", "Front", "Left", "Right"};

        BufferedImage[][] result = new BufferedImage[directionNames.length][];

        for (int d = 0; d < directionNames.length; d++) {

            List<BufferedImage> frames = new ArrayList<>();

            for (int i = 1; i <= 20; i++) {

                String path =
                        "/assets/Monster" + directionNames[d] + i + ".png";

                // Cek dulu tanpa memunculkan pesan error saat file habis
                if (getClass().getResource(path) == null) {
                    break;
                }

                BufferedImage image = loadImage(path);

                if (image != null) {
                    frames.add(image);
                }
            }

            if (frames.isEmpty()) {
                System.err.println(
                        "Sprite destroyer arah " + directionNames[d]
                                + " tidak ditemukan di /assets/"
                );
            }

            result[d] = frames.toArray(new BufferedImage[0]);
        }

        return result;
    }

    // Memuat gambar dari resources
    private BufferedImage loadImage(String imagePath) {

        try {

            URL imageURL = getClass().getResource(imagePath);

            if (imageURL == null) {

                System.err.println(
                        "Asset tidak ditemukan: " + imagePath
                );

                return null;
            }

            return ImageIO.read(imageURL);

        } catch (IOException e) {

            System.err.println(
                    "Gagal membaca asset: " + imagePath
            );

            e.printStackTrace();

            return null;
        }
    }

    // Listener keyboard
    public void addGameKeyListener(KeyListener listener) {
        addKeyListener(listener);
    }
}
