
package View;

import Model.BunkerModel;
import Model.GridModel;
import Model.TileModel;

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
    }


    // Mengatur GridModel dari Presenter
    public void setGridModel(GridModel gridModel) {
        this.gridModel = gridModel;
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
}
