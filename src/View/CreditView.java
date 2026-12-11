package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class CreditView extends JPanel {

    // Area teks untuk menampilkan isi credits
    private JTextArea creditText;

    // Scroll agar credits yang panjang tetap bisa dibaca
    private JScrollPane scrollCredit;

    // Tombol untuk kembali ke menu utama
    private JButton back;


    // Constructor CreditViews
    public CreditView() {

        // Menggunakan BorderLayout untuk menyusun judul, isi, dan tombol
        setLayout(new BorderLayout(12, 12));

        // Membuat panel transparan agar background menu tetap terlihat
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Membuat judul halaman credits
        JLabel title = new JLabel("CREDITS", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setForeground(Color.WHITE);

        // Membuat area teks yang tidak bisa diedit
        creditText = new JTextArea(getCreditsContent());
        creditText.setEditable(false);
        creditText.setLineWrap(true);
        creditText.setWrapStyleWord(true);
        creditText.setOpaque(false);
        creditText.setForeground(Color.WHITE);
        creditText.setFont(creditText.getFont().deriveFont(16f));
        creditText.setMargin(new Insets(16, 16, 16, 16));

        // Membungkus area teks dengan scroll dan membuatnya transparan
        scrollCredit = new JScrollPane(creditText);
        scrollCredit.setOpaque(false);
        scrollCredit.getViewport().setOpaque(false);
        scrollCredit.setBorder(BorderFactory.createEmptyBorder());

        // Membuat tombol Back
        back = new JButton("Back");

        // Membuat panel bawah untuk menempatkan tombol Back
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.add(back);

        // Menyusun komponen ke dalam panel
        add(title, BorderLayout.NORTH);
        add(scrollCredit, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }


    // Menggambar lapisan gelap transparan agar teks mudah dibaca di atas background
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        // Membuat salinan Graphics agar konfigurasi tidak mengubah objek asli
        Graphics2D g2 = (Graphics2D) g.create();

        // Mengisi seluruh panel dengan hitam semi transparan
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Membersihkan objek Graphics
        g2.dispose();
    }


    // Listener tombol Back
    public void addBackListener(ActionListener listener) {
        back.addActionListener(listener);
    }


    // Mengambil isi teks credits
    private String getCreditsContent() {

        return """
ECO WARRIOR

Developed by:
laflaga - 2507096

Assets & Resources:
Background Menu : edermunizz - itch.io
Grass Background: srblackrave - itch.io
Burned (dirt, actually) Background : mando37 - itch.io
Firefighter : anemoncreativ - itch.io 
The fire guy one : pinogames - itch.io
Bunker : dogobongocat - itch.io
Fire Effect : sheriffobo - itch.io
Tree : ninjikin - itch.io
Splash Effect: A small, smart potato - itch.io

Special Thanks:
Bu Rosa Ariani Sukamto as My Lecturer

Thank you for playing!
""";
    }
}