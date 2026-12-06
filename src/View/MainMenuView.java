
package View;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JScrollBar;
import javax.swing.ScrollPaneConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class MainMenuView {

    // Main Panel
    private JPanel tampilan;

    // Judul dan Username
    private JLabel judul;
    private JLabel usernameLabel;
    private JTextField inputUsn;

    // Leaderboard
    private JScrollPane scrollLeaderboard;
    private JTable leaderboard;

    // Panel dan tombol menu
    private JPanel buttons;
    private JButton play;
    private JButton option;
    private JButton credit;
    private JButton quit;

    // Panel pembungkus untuk menampilkan background
    private JPanel backgroundPanel;

    // Tampilan credits yang menggantikan menu saat tombol Credit diklik
    private CreditView creditView;

    // Tampilan permainan yang menggantikan menu saat tombol Play diklik
    private GameView gameView;

    // Constructor MainMenuView
    public MainMenuView() {

        // Membuat panel background menggunakan gambar dari resources
        backgroundPanel = new BackgroundPanel(
                "/assets/Background.png"
        );

        // Membuat tampilan credits (belum ditampilkan)
        creditView = new CreditView();

        // Membuat tampilan permainan (belum ditampilkan)
        gameView = new GameView();

        // Membuat panel utama transparan agar background terlihat
        tampilan.setOpaque(false);

        // Membuat panel tombol transparan
        buttons.setOpaque(false);

        // Memasukkan tampilan utama ke dalam background panel
        backgroundPanel.add(tampilan, BorderLayout.CENTER);

        styleLeaderboard();
    }


    // Mengambil panel utama beserta background
    public JPanel getTampilan() {
        return backgroundPanel;
    }


    // Mengambil username
    public String getInputUsn() {
        return inputUsn.getText().trim();
    }

    // Mengatur username
    public void setInputUsn(String username) {
        inputUsn.setText(username);
    }

    // Mengosongkan input username
    public void clearInput() {
        inputUsn.setText("");
    }


    // Listener tombol Play
    public void addPlayListener(ActionListener listener) {
        play.addActionListener(listener);
    }

    // Listener tombol Option
    public void addOptionListener(ActionListener listener) {
        option.addActionListener(listener);
    }

    // Listener tombol Credit
    public void addCreditListener(ActionListener listener) {
        credit.addActionListener(listener);
    }

    // Listener tombol Quit
    public void addQuitListener(ActionListener listener) {
        quit.addActionListener(listener);
    }

    // Listener tombol Back pada halaman Credits
    public void addCreditBackListener(ActionListener listener) {
        creditView.addBackListener(listener);
    }


    // Mengatur data leaderboard
    public void setLeaderboardModel(TableModel model) {
        leaderboard.setModel(model);
    }


    // Menampilkan pesan informasi
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(
                tampilan,
                message,
                "Eco Warrior",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Menampilkan pesan error
    public void showError(String message) {
        JOptionPane.showMessageDialog(
                tampilan,
                message,
                "Eco Warrior",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Menampilkan konfirmasi sebelum aplikasi ditutup
    public boolean confirmExit() {

        int result = JOptionPane.showConfirmDialog(
                tampilan,
                "Apakah kamu yakin ingin meninggalkan Eco Warrior?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        // Mengembalikan true jika pengguna memilih Yes
        return result == JOptionPane.YES_OPTION;
    }

    // Menampilkan halaman Credits menggantikan menu
    public void showCredits() {

        // Melepas tampilan menu dan memasang tampilan credits
        backgroundPanel.remove(tampilan);
        backgroundPanel.add(creditView, BorderLayout.CENTER);

        // Menyegarkan tampilan agar perubahan langsung terlihat
        backgroundPanel.revalidate();
        backgroundPanel.repaint();
    }

    // Mengambil panel tampilan game
    public GameView getGameView() {
        return gameView;
    }

    // Menampilkan halaman permainan menggantikan menu utama
    public void showGame() {

        // Melepas tampilan menu dan memasang tampilan game
        backgroundPanel.remove(tampilan);
        backgroundPanel.add(gameView, BorderLayout.CENTER);

        // Menyegarkan tampilan
        backgroundPanel.revalidate();
        backgroundPanel.repaint();

        // Meminta fokus keyboard agar tombol SPACE langsung terdeteksi
        gameView.requestFocusInWindow();
    }

    // Menampilkan kembali menu utama (dari Credits maupun dari Game)
    public void showMainMenu() {

        // Melepas tampilan credits dan game, lalu memasang kembali menu
        backgroundPanel.remove(creditView);
        backgroundPanel.remove(gameView);
        backgroundPanel.add(tampilan, BorderLayout.CENTER);

        // Menyegarkan tampilan agar perubahan langsung terlihat
        backgroundPanel.revalidate();
        backgroundPanel.repaint();
    }


    private void styleLeaderboard() {

        // Konfigurasi dasar tabel
        leaderboard.setRowHeight(28);
        leaderboard.setFont(new Font("Inter", Font.PLAIN, 13));

        // Header tabel
        leaderboard.getTableHeader().setPreferredSize(
                new Dimension(0, 32)
        );

        leaderboard.getTableHeader().setFont(
                new Font("Rajdhani", Font.BOLD, 14)
        );

        leaderboard.getTableHeader().setBackground(
                new Color(32, 59, 44)
        );

        leaderboard.getTableHeader().setForeground(Color.WHITE);

        // Menghilangkan garis grid default
        leaderboard.setShowGrid(false);
        leaderboard.setIntercellSpacing(new Dimension(0, 0));

        // Warna selection
        leaderboard.setSelectionBackground(
                new Color(92, 125, 83)
        );

        leaderboard.setSelectionForeground(Color.WHITE);

        // Background tabel
        leaderboard.setBackground(
                new Color(235, 239, 229)
        );

        // Jumlah baris yang terlihat: 6
        leaderboard.setPreferredScrollableViewportSize(
                new Dimension(750, 6 * 28)
        );

        // Pengaturan ScrollPane
        scrollLeaderboard.setPreferredSize(
                new Dimension(750, 205)
        );

        scrollLeaderboard.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS
        );

        scrollLeaderboard.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        // Kecepatan scroll
        scrollLeaderboard.getVerticalScrollBar().setUnitIncrement(20);
    }

}
