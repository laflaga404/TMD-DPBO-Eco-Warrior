
package Model;

/**
 * Tembakan air: terbang lurus dari warrior ke titik sasaran (paling jauh
 * sebatas jangkauan), lalu mendarat dan menjadi cipratan.
 *
 * Posisi memakai satuan piksel logis. getCenterX()/getCenterY() adalah
 * titik tengah peluru, yang juga menjadi pusat cipratan saat mendarat.
 */
public class WaterShotModel extends GameObjectModel {

    public enum State {
        FLYING,
        SPLASHING
    }

    private final double speed;

    // Vektor arah terbang (panjang 1)
    private final double dirX;
    private final double dirY;

    // Sisa jarak sampai titik pendaratan
    private double remaining;

    private State state;
    private double splashTimer;

    // Umur peluru (detik), dipakai View untuk animasi
    private double age;

    public WaterShotModel(
            double fromX,
            double fromY,
            double toX,
            double toY
    ) {

        super(
                0,
                0,
                (int) Math.round(
                        GameConfigModel.WATER_SHOT_SIZE * GameConfigModel.TILE_SIZE
                ),
                (int) Math.round(
                        GameConfigModel.WATER_SHOT_SIZE * GameConfigModel.TILE_SIZE
                )
        );

        this.speed = GameConfigModel.WATER_SHOT_SPEED_TILES_PER_SECOND
                * GameConfigModel.TILE_SIZE;

        double dx = toX - fromX;
        double dy = toY - fromY;
        double distance = Math.hypot(dx, dy);

        double maxRange = GameConfigModel.WATER_SHOT_RANGE_TILES
                * GameConfigModel.TILE_SIZE;

        if (distance < 1) {
            this.dirX = 0;
            this.dirY = 0;
            this.remaining = 0;
        } else {
            this.dirX = dx / distance;
            this.dirY = dy / distance;
            this.remaining = Math.min(distance, maxRange);
        }

        this.state = State.FLYING;
        this.splashTimer = 0;
        this.age = 0;

        setCenter(fromX, fromY);
    }

    public State getState() {
        return state;
    }

    public double getAge() {
        return age;
    }

    // Kemajuan efek cipratan: 0 (baru mendarat) sampai 1 (selesai)
    public double getSplashProgress() {

        if (state != State.SPLASHING) {
            return 0;
        }

        double total = GameConfigModel.WATER_SPLASH_SECONDS;

        return Math.min(1.0, Math.max(0.0, 1.0 - splashTimer / total));
    }

    // Efek cipratan sudah habis, objek boleh dibuang
    public boolean isFinished() {
        return state == State.SPLASHING && splashTimer <= 0;
    }

    /**
     * Menggerakkan peluru.
     *
     * @return true tepat pada tick ketika peluru MENDARAT
     *         (saat itulah Presenter menerapkan efek cipratan)
     */
    public boolean update(double dt) {

        age += dt;

        if (state == State.SPLASHING) {
            splashTimer -= dt;
            return false;
        }

        double step = speed * dt;

        if (step >= remaining) {

            setCenter(
                    getCenterX() + dirX * remaining,
                    getCenterY() + dirY * remaining
            );

            remaining = 0;
            state = State.SPLASHING;
            splashTimer = GameConfigModel.WATER_SPLASH_SECONDS;

            return true;
        }

        setCenter(
                getCenterX() + dirX * step,
                getCenterY() + dirY * step
        );

        remaining -= step;

        return false;
    }

    // Memindahkan titik tengah peluru
    private void setCenter(double centerX, double centerY) {
        this.x = centerX - width / 2.0;
        this.y = centerY - height / 2.0;
    }
}
