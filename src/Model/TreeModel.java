
package Model;

public class TreeModel {

    // Status kondisi pohon
    public enum Status {
        ALIVE,
        BURNING,
        BURNED
    }

    // Posisi pohon pada grid
    private int row;
    private int col;

    // Kondisi pohon
    private Status status;

    // Constructor kosong
    public TreeModel() {
        this(0, 0);
    }

    // Constructor dengan posisi grid
    public TreeModel(int row, int col) {
        this.row = row;
        this.col = col;
        this.status = Status.ALIVE;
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

    // Pohon mulai terbakar
    public boolean ignite() {
        if (!isAlive()) {
            return false;
        }

        status = Status.BURNING;
        return true;
    }

    // Pohon selesai terbakar
    public void markBurned() {
        status = Status.BURNED;
    }

    // Reset ketika permainan dimulai ulang
    public void reset() {
        status = Status.ALIVE;
    }

    // Pohon tetap menghalangi tile selama belum habis terbakar
    public boolean blocksTile() {
        return status != Status.BURNED;
    }
}
