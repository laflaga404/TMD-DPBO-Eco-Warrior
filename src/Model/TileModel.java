package Model;

public class TileModel {

    // Posisi baris (0 sampai 9) dan kolom (0 sampai 15)
    private int row;
    private int col;

    // Status apakah kotak terrain ini sedang terbakar api
    private boolean burning;

    // Constructor kosong
    public TileModel() {
    }

    // Constructor dengan parameter posisi baris dan kolom
    public TileModel(int row, int col) {
        this.row = row;
        this.col = col;
        this.burning = false;
    }

    // Mengambil indeks baris
    public int getRow() {
        return row;
    }

    // Mengatur indeks baris
    public void setRow(int row) {
        this.row = row;
    }

    // Mengambil indeks kolom
    public int getCol() {
        return col;
    }

    // Mengatur indeks kolom
    public void setCol(int col) {
        this.col = col;
    }

    // Mengecek apakah kotak sedang terbakar
    public boolean isBurning() {
        return burning;
    }

    // Mengatur status terbakar pada kotak
    public void setBurning(boolean burning) {
        this.burning = burning;
    }
}