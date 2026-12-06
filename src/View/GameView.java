
package View;

import Model.BunkerModel;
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

public class GameView extends JPanel {

    // Konstanta ukuran bunker
    private static final int BUNKER_SIZE_IN_TILES = 2;

    // Background permainan
    private BufferedImage backgroundImage;

    // Grid permainan
    private GridModel gridModel;

    // Asset bunker
    private BufferedImage ecoBunkerImage;
    private BufferedImage destroyerBunkerImage;

    // Asset pohon dan animasi api
    private BufferedImage treeImage;
    private BufferedImage[] fireFrames;

    // Model pohon dan efek api
    private TreeModel treeModel;
    private FireEffectModel fireEffectModel;

    // Model bunker
    private BunkerModel ecoBunker;
    private BunkerModel destroyerBunker;


    // Constructor kosong
    public GameView() {
        this("/assets/MapBackground.png");
    }

    // Constructor dengan parameter
    public GameView(String imagePath) {

        setFocusable(true);
        setBackground(new Color(27, 67, 50));

        // Inisialisasi grid
        this.gridModel = new GridModel();

        // Eco Warrior: pojok kanan bawah
        this.ecoBunker = new BunkerModel(
                GridModel.ROWS - BUNKER_SIZE_IN_TILES,
                GridModel.COLS - BUNKER_SIZE_IN_TILES,
                BUNKER_SIZE_IN_TILES,
                "ECO_WARRIOR"
        );

        // Destroyer: pojok kiri atas
        this.destroyerBunker = new BunkerModel(
                0,
                0,
                BUNKER_SIZE_IN_TILES,
                "DESTROYER"
        );

        // Memuat asset
        this.backgroundImage = loadImage(imagePath);
        this.ecoBunkerImage = loadImage("/assets/EcoBunker.png");
        this.destroyerBunkerImage = loadImage("/assets/DestroyerBunker.png");

        // Memuat asset pohon
        this.treeImage = loadImage("/assets/Tree.png");

// Memuat asset pohon
        this.treeImage = loadImage("/assets/Tree.png");

// Memuat 8 frame animasi api
        this.fireFrames = loadFireFrames();
    }


    // Mengatur GridModel dari Presenter
    public void setGridModel(GridModel gridModel) {
        this.gridModel = gridModel;
        repaint();
    }

    // Menerima model pohon dari Presenter
    public void setTreeModel(TreeModel treeModel) {
        this.treeModel = treeModel;
        repaint();
    }

    // Menerima model efek api dari Presenter
    public void setFireEffectModel(FireEffectModel fireEffectModel) {
        this.fireEffectModel = fireEffectModel;
        repaint();
    }
    // Menggambar seluruh tampilan game
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g2.drawString(
                "F: Tes Api | X: Konsumsi Pohon | SPACE: Kembali ke Menu",
                16,
                getHeight() - 12
        );

        // Background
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

// Grid
        drawGrid(g2);

// Bunker
        drawBunkers(g2);

// Pohon dan animasi api
        drawTreeAndFire(g2);

// HUD
        drawHud(g2);

        // HUD
        drawHud(g2);

        // Petunjuk kontrol
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        g2.drawString(
                "Tekan SPACE untuk kembali ke menu",
                16,
                getHeight() - 12
        );

        g2.dispose();
    }


    // Menggambar HUD di bagian tengah atas
    private void drawHud(Graphics2D g2) {

        int panelWidth = 220;
        int panelHeight = 86;

        int x = Math.max(
                12,
                (getWidth() - panelWidth) / 2
        );

        int y = 12;

        // Background transparan
        g2.setColor(new Color(0, 0, 0, 170));

        g2.fillRoundRect(
                x,
                y,
                panelWidth,
                panelHeight,
                16,
                16
        );

        // Judul
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 14));

        g2.drawString(
                "ECO WARRIOR",
                x + 12,
                y + 20
        );

        // Informasi skor sementara
        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        g2.drawString("Achievement : 0", x + 12, y + 41);
        g2.drawString("Destroyer    : 0", x + 12, y + 58);
        g2.drawString("Fire              : 0", x + 12, y + 75);
    }


    // Menggambar grid 16x10
    private void drawGrid(Graphics2D g2) {

        if (gridModel == null) {
            return;
        }

        double tileWidth =
                (double) getWidth() / gridModel.getCols();

        double tileHeight =
                (double) getHeight() / gridModel.getRows();

        for (int row = 0; row < gridModel.getRows(); row++) {

            for (int col = 0; col < gridModel.getCols(); col++) {

                int x = (int) (col * tileWidth);
                int y = (int) (row * tileHeight);

                int w = (int) Math.ceil(tileWidth);
                int h = (int) Math.ceil(tileHeight);

                TileModel tile = gridModel.getTile(row, col);

                // Tile terbakar
                if (tile != null && tile.isBurning()) {

                    g2.setColor(new Color(255, 69, 0, 140));
                    g2.fillRect(x, y, w, h);
                }

                // Garis grid
                g2.setColor(new Color(255, 255, 255, 60));
                g2.drawRect(x, y, w, h);
            }
        }
    }


    // Menggambar kedua bunker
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
                    x, y, w, h,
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
                    x, y, w, h,
                    this
            );
        }
    }

    // Memuat 8 gambar api secara terpisah
    private BufferedImage[] loadFireFrames() {

        BufferedImage[] frames = new BufferedImage[8];

        for (int i = 0; i < frames.length; i++) {

            frames[i] = loadImage(
                    "/assets/fire" + (i + 1) + ".png"
            );
        }

        return frames;
    }

    // Memuat gambar dari folder resources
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


    // Memasang listener keyboard
    public void addGameKeyListener(KeyListener listener) {
        addKeyListener(listener);
    }


    // Menggambar pohon dan animasi api
    private void drawTreeAndFire(Graphics2D g2) {

        if (gridModel == null ||
                treeModel == null ||
                treeImage == null ||
                treeModel.isBurned()) {
            return;
        }

        double tileWidth =
                (double) getWidth() / gridModel.getCols();

        double tileHeight =
                (double) getHeight() / gridModel.getRows();

        int row = treeModel.getRow();
        int col = treeModel.getCol();

        // Validasi posisi pohon
        if (row < 0 || row >= gridModel.getRows() ||
                col < 0 || col >= gridModel.getCols()) {
            return;
        }

        // Titik tengah tile sebagai titik penempatan pohon
        int centerX = (int) ((col + 0.5) * tileWidth);
        int baseY = (int) ((row + 1) * tileHeight);

        // Ukuran pohon: lebar 2 tile, tinggi mengikuti rasio gambar
        int treeWidth = (int) (tileWidth * 2);
        int treeHeight = (int) (
                treeWidth *
                        ((double) treeImage.getHeight() / treeImage.getWidth())
        );

        int treeX = centerX - treeWidth / 2;
        int treeY = baseY - treeHeight;

        // Layer pertama: pohon
        g2.drawImage(
                treeImage,
                treeX,
                treeY,
                treeWidth,
                treeHeight,
                this
        );

        // Layer kedua: api
        if (treeModel.isBurning() &&
                fireEffectModel != null &&
                fireEffectModel.isActive() &&
                fireFrames != null &&
                fireFrames.length > 0) {

            int frameIndex =
                    fireEffectModel.getCurrentFrame() % fireFrames.length;

            BufferedImage currentFire = fireFrames[frameIndex];

            // Ukuran api mengikuti rasio frame
            int fireHeight = (int) (treeHeight * 0.55);

            int fireWidth = (int) (
                    fireHeight *
                            ((double) currentFire.getWidth() / currentFire.getHeight())
            );

            int fireX = centerX - fireWidth / 2;

            // Api berada di bagian tengah-bawah pohon
            int fireY = baseY - (int) (treeHeight * 0.67);

            g2.drawImage(
                    currentFire,
                    fireX,
                    fireY,
                    fireWidth,
                    fireHeight,
                    this
            );
        }
    }
}
