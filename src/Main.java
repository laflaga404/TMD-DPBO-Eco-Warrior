/*
 * Saya Nabil Azka Saputra sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */

package Main;

import Model.AchievementModel;
import Presenter.MainMenuPresenter;
import View.MainMenuView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {


    public static void main(String[] args) {

        // Menjalankan GUI Swing pada Event Dispatch Thread agar tampilan aman dan responsif
        SwingUtilities.invokeLater(() -> {

            // Membuat objek View (tampilan menu utama)
            MainMenuView view = new MainMenuView();

            // Membuat objek Model (pengelola data database tachievement)
            AchievementModel achievementModel = new AchievementModel();

            // Membuat objek Presenter untuk menghubungkan View dan Model
            // (Leaderboard akan langsung dimuat di dalam constructor Presenter)
            new MainMenuPresenter(view, achievementModel);

            // Membuat JFrame sebagai jendela utama aplikasi desktop
            JFrame frame = new JFrame("Eco Warrior");

            // Memasang panel tampilan dari MainMenuView ke dalam JFrame
            frame.setContentPane(view.getTampilan());

            // Mengatur perilaku penutupan, ukuran, dan posisi jendela di tengah layar
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1024, 600);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            // Menampilkan jendela aplikasi ke layar
            frame.setVisible(true);
        });
    }
}