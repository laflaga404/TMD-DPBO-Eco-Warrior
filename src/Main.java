
package Main;

import View.MainMenuView;
import Presenter.MainMenuPresenter;
import Model.AchievementModel;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        // Menjalankan GUI Swing pada Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {

            // 1. Membuat objek View
            MainMenuView view = new MainMenuView();

            // 2. Membuat objek Model
            AchievementModel achievementModel = new AchievementModel();

            // 3. Membuat Presenter dan menghubungkannya dengan View dan Model
            // Constructor Presenter akan langsung memuat leaderboard.
            MainMenuPresenter presenter = new MainMenuPresenter(
                    view,
                    achievementModel
            );

            // 4. Membuat JFrame sebagai jendela utama aplikasi
            JFrame frame = new JFrame("Eco Warrior");

            // Memasang JPanel dari MainMenuView ke dalam JFrame
            frame.setContentPane(view.getTampilan());

            // Mengatur perilaku dan ukuran jendela
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1024, 600);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            // Menampilkan aplikasi
            frame.setVisible(true);
        });
    }
}
