
package View;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;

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


    // Constructor MainMenuView
    public MainMenuView() {

        // Membuat panel background menggunakan gambar dari resources
        backgroundPanel = new BackgroundPanel(
                "/assets/Background.png"
        );

        // Membuat tampilan credits (belum ditampilkan)
        creditView = new CreditView();

        // Membuat panel utama transparan agar background terlihat
        tampilan.setOpaque(false);

        // Membuat panel tombol transparan
        buttons.setOpaque(false);

        // Memasukkan tampilan utama ke dalam background panel
        backgroundPanel.add(tampilan, BorderLayout.CENTER);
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

    // Menampilkan kembali menu utama menggantikan Credits
    public void showMainMenu() {

        // Melepas tampilan credits dan memasang kembali tampilan menu
        backgroundPanel.remove(creditView);
        backgroundPanel.add(tampilan, BorderLayout.CENTER);

        // Menyegarkan tampilan agar perubahan langsung terlihat
        backgroundPanel.revalidate();
        backgroundPanel.repaint();
    }

}
