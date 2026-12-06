
package Model;

public class TileModel {

    public enum Status {
        NORMAL,
        BURNING,
        BURNED
    }

    // Durasi pembakaran rumput (diatur di GameConfig)
    public static final long BURN_DURATION_NANOS =
            (long) (GameConfigModel.TILE_BURN_SECONDS * 1_000_000_000L);

    private int row;
    private int col;

    private Status status;
    private long burnStartedAtNanos;

    // Tile yang dilindungi (area bunker) tidak boleh terbakar sama sekali
    private boolean protectedTile;

    // Constructor kosong
    public TileModel() {
        this(0, 0);
    }

    // Constructor dengan posisi
    public TileModel(int row, int col) {
        this.row = row;
        this.col = col;
        this.status = Status.NORMAL;
        this.burnStartedAtNanos = 0L;
        this.protectedTile = false;
    }

    public boolean isProtectedTile() {
        return protectedTile;
    }

    public void setProtectedTile(boolean protectedTile) {
        this.protectedTile = protectedTile;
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

    public boolean isNormal() {
        return status == Status.NORMAL;
    }

    public boolean isBurning() {
        return status == Status.BURNING;
    }

    public boolean isBurned() {
        return status == Status.BURNED;
    }

    // Memulai pembakaran tile
    public boolean ignite() {
        if (protectedTile || !isNormal()) {
            return false;
        }

        status = Status.BURNING;
        burnStartedAtNanos = System.nanoTime();

        return true;
    }

    // Memadamkan api dan mengembalikan rumput menjadi normal
    public boolean extinguish() {
        if (!isBurning()) {
            return false;
        }

        status = Status.NORMAL;
        burnStartedAtNanos = 0L;

        return true;
    }

    // Mengecek apakah waktu pembakaran sudah habis
    public boolean isBurnExpired() {
        if (!isBurning()) {
            return false;
        }

        long elapsed = System.nanoTime() - burnStartedAtNanos;

        return elapsed >= BURN_DURATION_NANOS;
    }

    // Mengubah tile menjadi gosong
    public void markBurned() {
        if (protectedTile) {
            return;
        }

        status = Status.BURNED;
        burnStartedAtNanos = 0L;
    }

    // Reset tile ketika permainan dimulai ulang
    public void reset() {
        status = Status.NORMAL;
        burnStartedAtNanos = 0L;
    }

    // Kompatibilitas dengan kode lama GridModel
    public void setBurning(boolean burning) {
        if (burning) {
            ignite();
        } else {
            extinguish();
        }
    }
}
