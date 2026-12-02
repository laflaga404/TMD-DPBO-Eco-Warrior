
package Database;

// Import library untuk mengelola koneksi database
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Class DatabaseConnection digunakan untuk mengatur
 * koneksi antara aplikasi Eco Warrior dengan database MariaDB.
 */
public class DatabaseConnection {

    // URL koneksi database yang berisi jenis database,
    // alamat server, port, dan nama database.

    private static final String URL =
            "jdbc:mariadb://localhost:3306/dbecowarrior?sslMode=disable";


    // Username untuk mengakses database MariaDB.
    private static final String USER = "root";

    // Password untuk mengakses database MariaDB.
    // Pada konfigurasi lokal XAMPP, password root biasanya kosong.
    private static final String PASSWORD = "";

    /**
     * Method untuk membuat dan mengembalikan koneksi database.
     *
     * Menggunakan DriverManager untuk menghubungkan aplikasi
     * dengan database berdasarkan URL, username, dan password.
     *
     * @return Connection objek koneksi database
     * @throws SQLException jika koneksi database mengalami error
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}
