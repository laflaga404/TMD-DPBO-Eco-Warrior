
package View;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class BackgroundPanel extends JPanel {

    // Menyimpan gambar background yang sudah dibaca
    private BufferedImage backgroundImage;

    // Constructor menerima lokasi gambar dari resources
    public BackgroundPanel(String imagePath) {

        try {

            // Mengambil gambar dari resources project
            URL imageURL = getClass().getResource(imagePath);

            // Memeriksa apakah gambar berhasil ditemukan
            if (imageURL == null) {
                throw new IllegalArgumentException(
                        "Background tidak ditemukan: " + imagePath
                );
            }

            // Membaca file gambar menjadi BufferedImage
            backgroundImage = ImageIO.read(imageURL);

            // Menggunakan BorderLayout agar konten mudah ditempatkan
            setLayout(new BorderLayout());

        } catch (IOException e) {

            // Menghentikan inisialisasi jika gambar gagal dibaca
            throw new IllegalStateException(
                    "Gagal membaca gambar background.", e
            );
        }
    }

    // Menggambar background ketika panel ditampilkan atau di-resize
    @Override
    protected void paintComponent(Graphics g) {

        // Menjalankan proses painting bawaan JPanel
        super.paintComponent(g);

        // Membuat salinan Graphics agar konfigurasi tidak mengubah objek asli
        Graphics2D g2 = (Graphics2D) g.create();

        // Mengatur kualitas scaling gambar
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        // Menggambar gambar memenuhi seluruh ukuran panel
        g2.drawImage(
                backgroundImage,
                0,
                0,
                getWidth(),
                getHeight(),
                this
        );

        // Membersihkan objek Graphics
        g2.dispose();
    }
}
