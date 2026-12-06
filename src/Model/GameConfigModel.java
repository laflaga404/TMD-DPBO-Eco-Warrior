
package Model;

/**
 * Semua angka penyeimbang (balancing) game dikumpulkan di sini
 * supaya mudah diatur tanpa harus mencari ke banyak file.
 */
public final class GameConfigModel {

    private GameConfigModel() {
    }

    // Water shot
    public static final double WATER_SHOT_SIZE = 0.16;
    public static final double WATER_SHOT_SPEED_TILES_PER_SECOND = 7.0;
    public static final double WATER_SHOT_RANGE_TILES = 5.0;
    public static final double WATER_SPLASH_SECONDS = 0.35;

    // Warrior
    public static final double WARRIOR_SPEED_TILES_PER_SECOND = 2.4;
    public static final double WARRIOR_WALK_FRAME_SECONDS = 0.12;
    public static final double WARRIOR_AIM_HOLD_SECONDS = 0.20;
    public static final double WARRIOR_SHOT_COOLDOWN_SECONDS = 0.85;

    // Destroyer
    public static final int DESTROYER_MAX_HP = 100;

    // ------------------------------------------------------------
    // DUNIA
    // ------------------------------------------------------------

    // Satu kotak grid = 64 satuan "piksel logis".
    // Dunia game 16 x 10 kotak = 1024 x 640 satuan logis.
    // View-lah yang mengubah satuan logis ini menjadi piksel layar,
    // sehingga Model tidak bergantung pada ukuran jendela.
    public static final int TILE_SIZE = 64;

    // ------------------------------------------------------------
    // API
    // ------------------------------------------------------------

    // Lama pohon terbakar sebelum habis (detik).
    // Ini sekaligus jendela waktu bagi Eco Warrior untuk memadamkannya.
    public static final double TREE_BURN_SECONDS = 6.0;

    // Lama rumput terbakar sebelum gosong (detik).
    // Sengaja sedikit lebih lama dari pohon supaya rumput di bawah pohon
    // tidak menyala jauh setelah pohonnya hilang.
    public static final double TILE_BURN_SECONDS = 7.0;

    // Jeda pergantian frame animasi api (milidetik)
    public static final int FIRE_FRAME_MS = 100;

    // ------------------------------------------------------------
    // DESTROYER
    // ------------------------------------------------------------

    // Satu destroyer baru muncul setiap sekian detik
    public static final double DESTROYER_SPAWN_INTERVAL_SECONDS = 6.0;

    // Batas jumlah destroyer yang hidup bersamaan
    public static final int DESTROYER_MAX_ALIVE = 5;

    // Kecepatan jalan (kotak per detik)
    public static final double DESTROYER_SPEED_TILES_PER_SECOND = 2.0;

    // Lama destroyer berdiri menghadap target sebelum menyalakan api (detik)
    public static final double DESTROYER_IGNITE_DELAY_SECONDS = 0.6;

    // Jeda destroyer sebelum mencari target berikutnya (detik, acak min..max)
    public static final double DESTROYER_THINK_MIN_SECONDS = 0.5;
    public static final double DESTROYER_THINK_MAX_SECONDS = 1.5;

    // Peluang destroyer memilih pohon (sisanya memilih rumput biasa)
    public static final double DESTROYER_TREE_PREFERENCE = 0.7;

    // Jeda pergantian frame animasi jalan (detik)
    public static final double DESTROYER_WALK_FRAME_SECONDS = 0.12;
}
