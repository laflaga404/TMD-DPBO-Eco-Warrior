
package Presenter;

import Model.AchievementModel;
import View.MainMenuView;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

public class MainMenuPresenter {

     // Menyimpan referensi ke View dan Model
    private final MainMenuView view;
    private final AchievementModel achievementModel;
    // Menghubungkan gamepresenter dan mainmenu
    private final GamePresenter gamePresenter;
    // Constructor menerima View dan Model dari Main
    public MainMenuPresenter(
            MainMenuView view,
            AchievementModel achievementModel
    ) {

        //inisialisasi
        this.view = view;
        this.achievementModel = achievementModel;

        //mengatur logic permainan
        this.gamePresenter = new GamePresenter(view.getGameView());

        // Memasang aksi untuk tombol-tombol menu
        initListeners();

        // Setelah Presenter dibuat, langsung muat leaderboard
        loadLeaderboard();
    }

    // Memasang listener tombol pada View
    private void initListeners() {

        // Tombol Credit menampilkan halaman credits
        view.addCreditListener(e -> view.showCredits());

        // Tombol Back pada halaman credits kembali ke menu utama
        view.addCreditBackListener(e -> view.showMainMenu());

        // Tombol Play menyimpan username lalu memulai permainan
        view.addPlayListener(e -> handlePlay());

        // Tombol Quit meminta konfirmasi lalu menutup aplikasi
        view.addQuitListener(e -> {

            // Menutup aplikasi hanya jika pengguna memilih Yes
            if (view.confirmExit()) {
                System.exit(0);
            }
        });

// Tombol SPACE menghentikan game dan kembali ke menu
        view.getGameView().addGameKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                if (e.getKeyCode() == KeyEvent.VK_SPACE) {

                    gamePresenter.stopGame();

                    view.showMainMenu();
                }
            }
        });
    }

    // Mengambil data dari Model dan mengirimkannya ke View
    public void loadLeaderboard() {

        try {

            // Meminta Model mengambil data dari database
            DefaultTableModel data =
                    achievementModel.getAllAchievements();

            // Mengirimkan data ke JTable melalui View
            view.setLeaderboardModel(data);

            System.out.println(
                    "Leaderboard berhasil dimuat: "
                            + data.getRowCount() + " data."
            );

        } catch (SQLException e) {

            // Menampilkan pesan jika proses pengambilan data gagal
            view.showError(
                    "Gagal memuat leaderboard: " + e.getMessage()
            );

            // Menampilkan detail error di console untuk debugging
            e.printStackTrace();
        }
    }

    // Memproses klik tombol Play
    private void handlePlay() {

        // Mengambil username dari View
        String username = view.getInputUsn();

        // Username tidak boleh kosong
        if (username.isEmpty()) {
            view.showError("Username tidak boleh kosong.");
            return;
        }

        try {

            // Menyimpan username hanya jika belum ada di database
            if (achievementModel.isUsernameExists(username)) {
                view.showMessage("Selamat datang kembali, " + username + "!");
            } else {
                achievementModel.insertUsername(username);
                view.showMessage("Username baru tersimpan: " + username);
            }

            // Memuat ulang leaderboard agar data terbaru tampil
            loadLeaderboard();


            // TODO: memulai permainan setelah game selesai dibuat
// Menampilkan layar permainan
            view.showGame();

// Memulai atau mereset kondisi permainan
            gamePresenter.startGame();

        } catch (SQLException e) {

            // Menampilkan pesan jika proses penyimpanan gagal
            view.showError(
                    "Gagal menyimpan username: " + e.getMessage()
            );

            // Menampilkan detail error di console untuk debugging
            e.printStackTrace();
        }
    }

}
