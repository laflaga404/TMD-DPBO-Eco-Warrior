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

    // Menyimpan gambar background permainan
    private BufferedImage backgroundImage;

    // Menyimpan referensi data grid 16x10 untuk digambar
    private GridModel gridModel;

    // Menyimpan gambar kedua bunker
    private BufferedImage ecoBunkerImage;
    private BufferedImage destroyerBunkerImage;

    // Menyimpan data posisi kedua bunker
    private BunkerModel ecoBunker;
    private BunkerModel destroyerBunker;

    // Constructor kosong (langsung memuat background bawaan)
    public GameView() {
        this("/assets/MapBackground.png");
    }

    // Constructor dengan parameter lokasi gambar background
    public GameView(String imagePath) {

        // Agar panel ini bisa menerima input keyboard (seperti tombol SPACE)
        setFocusable(true);

        // Warna cadangan jika gambar gagal dimuat
        setBackground(new Color(27, 67, 50));

        // Membuat grid sementara agar garis 16x10 langsung terlihat saat dicoba
        this.gridModel = new GridModel();

        // Membuat posisi awal kedua bunker (2x2 kotak)
        this.ecoBunker = new BunkerModel(4, 13, 2, "ECO_WARRIOR");
        this.destroyerBunker = new BunkerModel(4, 1, 2, "DESTROYER");

        // Memuat seluruh gambar asset dari folder resources
        this.backgroundImage = loadImage(imagePath);
        this.ecoBunkerImage = loadImage("/assets/EcoBunker.png");
        this.destroyerBunkerImage = loadImage("/assets/DestroyerBunker.png");
    }

    // Mengatur GridModel dari Presenter (sesuai konsep MVP)
    public void setGridModel(GridModel gridModel) {
        this.gridModel = gridModel;
    }

    // Menggambar seluruh tampilan game ke layar
    @Override
    protected void paintComponent(Graphics g) {

        // Menjalankan proses gambar bawaan JPanel
        super.paintComponent(g);

        // Membuat salinan Graphics agar konfigurasi tidak merusak objek asli
        Graphics2D g2 = (Graphics2D) g.create();

        // Mengatur kualitas scaling agar gambar tidak pecah
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        // 1. Menggambar background jika berhasil dimuat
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

        // 2. Menggambar grid 16x10 di atas background
        drawGrid(g2);

        // 3. Menggambar kedua bunker di atas grid
        drawBunkers(g2);

        // 4. Menggambar teks HUD (skor sementara)
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString("achievement: 0", 20, 30);
        g2.drawString("destroyer: 0", 20, 55);
        g2.drawString("fire: 0", 20, 80);

        // Petunjuk sementara di bagian bawah layar
        g2.drawString("Tekan SPACE untuk kembali ke menu", 20, getHeight() - 25);

        // Membersihkan objek Graphics
        g2.dispose();
    }

    // Method khusus untuk menggambar kotak-kotak grid 16x10
    private void drawGrid(Graphics2D g2) {

        if (gridModel == null) {
            return;
        }

        // Menghitung ukuran lebar dan tinggi 1 kotak secara otomatis
        double tileWidth = (double) getWidth() / gridModel.getCols();
        double tileHeight = (double) getHeight() / gridModel.getRows();

        for (int row = 0; row < gridModel.getRows(); row++) {
            for (int col = 0; col < gridModel.getCols(); col++) {

                int x = (int) (col * tileWidth);
                int y = (int) (row * tileHeight);
                int w = (int) Math.ceil(tileWidth);
                int h = (int) Math.ceil(tileHeight);

                TileModel tile = gridModel.getTile(row, col);

                // Jika kotak sedang terbakar, beri warna merah transparan
                if (tile != null && tile.isBurning()) {
                    g2.setColor(new Color(255, 69, 0, 140));
                    g2.fillRect(x, y, w, h);
                }

                // Menggambar garis batas kotak (putih transparan tipis)
                g2.setColor(new Color(255, 255, 255, 60));
                g2.drawRect(x, y, w, h);
            }
        }
    }

    // Method khusus untuk menggambar kedua bunker sesuai posisi dan ukuran grid
    private void drawBunkers(Graphics2D g2) {

        if (gridModel == null) {
            return;
        }

        // Menghitung ukuran 1 kotak grid di layar
        double tileWidth = (double) getWidth() / gridModel.getCols();
        double tileHeight = (double) getHeight() / gridModel.getRows();

        // Menggambar Bunker Eco Warrior (kanan)
        if (ecoBunker != null && ecoBunkerImage != null) {
            int x = (int) (ecoBunker.getCol() * tileWidth);
            int y = (int) (ecoBunker.getRow() * tileHeight);
            int w = (int) Math.ceil(ecoBunker.getSizeInTiles() * tileWidth);
            int h = (int) Math.ceil(ecoBunker.getSizeInTiles() * tileHeight);

            g2.drawImage(ecoBunkerImage, x, y, w, h, this);
        }

        // Menggambar Bunker Destroyer (kiri)
        if (destroyerBunker != null && destroyerBunkerImage != null) {
            int x = (int) (destroyerBunker.getCol() * tileWidth);
            int y = (int) (destroyerBunker.getRow() * tileHeight);
            int w = (int) Math.ceil(destroyerBunker.getSizeInTiles() * tileWidth);
            int h = (int) Math.ceil(destroyerBunker.getSizeInTiles() * tileHeight);

            g2.drawImage(destroyerBunkerImage, x, y, w, h, this);
        }
    }

    // Method bantu untuk membaca gambar dari folder resources
    private BufferedImage loadImage(String imagePath) {

        try {
            URL imageURL = getClass().getResource(imagePath);

            if (imageURL == null) {
                System.err.println("Asset tidak ditemukan: " + imagePath);
                return null;
            }

            return ImageIO.read(imageURL);

        } catch (IOException e) {
            System.err.println("Gagal membaca asset: " + imagePath);
            e.printStackTrace();
            return null;
        }
    }

    // Memasang listener keyboard pada panel game
    public void addGameKeyListener(KeyListener listener) {
        addKeyListener(listener);
    }
}