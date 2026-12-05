package Model;

import java.util.Vector;

public class GridModel {

    // Ukuran grid tetap: 16 kolom dan 10 baris
    public static final int COLS = 16;
    public static final int ROWS = 10;

    // Menyimpan seluruh kotak grid dalam bentuk Vector 2 dimensi (baris x kolom)
    private Vector<Vector<TileModel>> grid;

    // Constructor kosong (otomatis membuat grid 16x10)
    public GridModel() {
        initGrid();
    }

    // Mengisi Vector 2 dimensi dengan objek TileModel
    private void initGrid() {

        grid = new Vector<>();

        for (int row = 0; row < ROWS; row++) {

            // Membuat satu baris baru
            Vector<TileModel> rowVector = new Vector<>();

            for (int col = 0; col < COLS; col++) {
                // Menambahkan kotak ke dalam baris
                rowVector.add(new TileModel(row, col));
            }

            // Memasukkan baris ke dalam grid utama
            grid.add(rowVector);
        }
    }

    // Mengambil satu kotak berdasarkan baris dan kolom
    public TileModel getTile(int row, int col) {

        // Memastikan indeks tidak keluar dari batas grid
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }

        return grid.get(row).get(col);
    }

    // Mengatur status terbakar pada kotak tertentu
    public void setTileBurning(int row, int col, boolean burning) {

        TileModel tile = getTile(row, col);

        if (tile != null) {
            tile.setBurning(burning);
        }
    }

    // Mengecek apakah kotak tertentu sedang terbakar
    public boolean isTileBurning(int row, int col) {

        TileModel tile = getTile(row, col);
        return tile != null && tile.isBurning();
    }

    // Menghitung total kotak yang sedang terbakar (berguna untuk syarat Game Over)
    public int countBurningTiles() {

        int count = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (grid.get(row).get(col).isBurning()) {
                    count++;
                }
            }
        }

        return count;
    }

    // Mengambil seluruh data grid
    public Vector<Vector<TileModel>> getGrid() {
        return grid;
    }

    // Mengambil jumlah kolom
    public int getCols() {
        return COLS;
    }

    // Mengambil jumlah baris
    public int getRows() {
        return ROWS;
    }
}