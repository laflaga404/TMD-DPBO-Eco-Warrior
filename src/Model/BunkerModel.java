package Model;

public class BunkerModel {

    // Posisi pojok kiri atas bunker pada grid (baris dan kolom)
    private int row;
    private int col;

    // Ukuran bunker dalam satuan kotak grid (256px = 2x2 kotak)
    private int sizeInTiles;

    // Jenis bunker ("ECO_WARRIOR" atau "DESTROYER")
    private String type;

    // Constructor kosong
    public BunkerModel() {
    }

    // Constructor dengan parameter lengkap
    public BunkerModel(int row, int col, int sizeInTiles, String type) {
        this.row = row;
        this.col = col;
        this.sizeInTiles = sizeInTiles;
        this.type = type;
    }

    // Mengambil posisi baris bunker
    public int getRow() {
        return row;
    }

    // Mengatur posisi baris bunker
    public void setRow(int row) {
        this.row = row;
    }

    // Mengambil posisi kolom bunker
    public int getCol() {
        return col;
    }

    // Mengatur posisi kolom bunker
    public void setCol(int col) {
        this.col = col;
    }

    // Mengambil ukuran bunker dalam satuan kotak grid
    public int getSizeInTiles() {
        return sizeInTiles;
    }

    // Mengatur ukuran bunker dalam satuan kotak grid
    public void setSizeInTiles(int sizeInTiles) {
        this.sizeInTiles = sizeInTiles;
    }

    // Mengambil jenis bunker
    public String getType() {
        return type;
    }

    // Mengatur jenis bunker
    public void setType(String type) {
        this.type = type;
    }

    // Mengecek apakah sebuah kotak grid berada di dalam area bunker
    public boolean contains(int tileRow, int tileCol) {
        return tileRow >= row && tileRow < row + sizeInTiles
                && tileCol >= col && tileCol < col + sizeInTiles;
    }
}
