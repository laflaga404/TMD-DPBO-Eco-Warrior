
package Model;

public class TreeModel {

    public enum Status {
        ALIVE,
        BURNING,
        BURNED
    }

    // Durasi pembakaran pohon (diatur di GameConfig)
    public static final long BURN_DURATION_NANOS =
            (long) (GameConfigModel.TREE_BURN_SECONDS * 1_000_000_000L);

    private int row;
    private int col;

    private Status status;
    private long burnStartedAtNanos;

    // Constructor kosong
    public TreeModel() {
        this(0, 0);
    }

    // Constructor dengan posisi
    public TreeModel(int row, int col) {
        this.row = row;
        this.col = col;
        this.status = Status.ALIVE;
        this.burnStartedAtNanos = 0L;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isAlive() {
        return status == Status.ALIVE;
    }

    public boolean isBurning() {
        return status == Status.BURNING;
    }

    public boolean isBurned() {
        return status == Status.BURNED;
    }

    // Memulai pembakaran pohon
    public boolean ignite() {

        if (!isAlive()) {
            return false;
        }

        status = Status.BURNING;
        burnStartedAtNanos = System.nanoTime();

        return true;
    }

    // Memadamkan pohon
    public boolean extinguish() {

        if (!isBurning()) {
            return false;
        }

        status = Status.ALIVE;
        burnStartedAtNanos = 0L;

        return true;
    }

    // Mengecek apakah waktu pembakaran telah habis
    public boolean isBurnExpired() {

        if (!isBurning()) {
            return false;
        }

        long elapsed = System.nanoTime() - burnStartedAtNanos;

        return elapsed >= BURN_DURATION_NANOS;
    }

    // Pohon habis terbakar
    public void markBurned() {

        status = Status.BURNED;
        burnStartedAtNanos = 0L;
    }

    // Reset permainan
    public void reset() {

        status = Status.ALIVE;
        burnStartedAtNanos = 0L;
    }

    // Collision hanya aktif selama pohon belum habis terbakar
    public boolean blocksTile() {
        return status != Status.BURNED;
    }
}
