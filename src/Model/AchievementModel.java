
package Model;

import Database.DatabaseConnection;

import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AchievementModel {

    // Mengambil seluruh data achievement dari database
    public DefaultTableModel getAllAchievements() throws SQLException {

        // Menentukan nama kolom yang akan ditampilkan di JTable
        String[] columns = {
                "Username",
                "Achievement",
                "Destroyer",
                "Fire"
        };

        // Membuat model tabel dengan nama kolom di atas
        // isCellEditable() dibuat false agar leaderboard tidak bisa
        // diedit langsung oleh pengguna melalui JTable.
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Query untuk mengambil seluruh achievement.
        // Data dengan achievement tertinggi ditampilkan terlebih dahulu.
        String sql = """
                SELECT username, achievement, destroyer, fire
                FROM tachievement
                ORDER BY achievement DESC
                """;

        // Membuka koneksi dan menyiapkan query SQL
        // try-with-resources otomatis menutup Connection,
        // PreparedStatement, dan ResultSet setelah selesai.
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            // Membaca setiap baris hasil query
            while (result.next()) {

                // Mengambil nilai setiap kolom berdasarkan nama kolom database
                String username = result.getString("username");
                int achievement = result.getInt("achievement");
                int destroyer = result.getInt("destroyer");
                int fire = result.getInt("fire");

                // Memasukkan data ke dalam JTable model
                tableModel.addRow(new Object[]{
                        username,
                        achievement,
                        destroyer,
                        fire
                });
            }
        }

        // Mengembalikan model yang sudah berisi data database
        return tableModel;
    }

    public boolean isUsernameExists(String username) throws SQLException {

        // Query untuk mencari username yang sama
        String sql = """
                SELECT 1
                FROM tachievement
                WHERE username = ?
                """;

        // Membuka koneksi dan menyiapkan query SQL
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            // Mengisi tanda tanya (?) dengan username dari pengguna
            statement.setString(1, username);

            // Menjalankan query lalu memeriksa apakah ada hasilnya
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }


    // Menyimpan username baru dengan nilai awal 0
    public void insertUsername(String username) throws SQLException {

        // Query untuk menambahkan pemain baru
        String sql = """
                INSERT INTO tachievement (username, achievement, destroyer, fire)
                VALUES (?, 0, 0, 0)
                """;

        // Membuka koneksi dan menyiapkan query SQL
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            // Mengisi tanda tanya (?) dengan username dari pengguna
            statement.setString(1, username);

            // Menjalankan perintah INSERT
            statement.executeUpdate();
        }
    }
}
