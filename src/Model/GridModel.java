
package Model;

import java.util.Vector;

public class GridModel {

    public static final int COLS = 16;
    public static final int ROWS = 10;

    private Vector<Vector<TileModel>> grid;

    // Constructor kosong
    public GridModel() {
        initGrid();
    }

    private void initGrid() {

        grid = new Vector<>();

        for (int row = 0; row < ROWS; row++) {

            Vector<TileModel> rowVector = new Vector<>();

            for (int col = 0; col < COLS; col++) {
                rowVector.add(new TileModel(row, col));
            }

            grid.add(rowVector);
        }
    }

    // Menandai area bunker sebagai area terlindungi (tidak bisa dibakar)
    public void protectArea(BunkerModel bunker) {

        for (int row = bunker.getRow();
             row < bunker.getRow() + bunker.getSizeInTiles();
             row++) {

            for (int col = bunker.getCol();
                 col < bunker.getCol() + bunker.getSizeInTiles();
                 col++) {

                TileModel tile = getTile(row, col);

                if (tile != null) {
                    tile.setProtectedTile(true);
                }
            }
        }
    }

    // Mengecek apakah koordinat berada di dalam grid
    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    // Mengambil tile berdasarkan koordinat
    public TileModel getTile(int row, int col) {

        if (row < 0 || row >= ROWS ||
                col < 0 || col >= COLS) {
            return null;
        }

        return grid.get(row).get(col);
    }

    // Membakar tile
    public boolean igniteTile(int row, int col) {

        TileModel tile = getTile(row, col);

        return tile != null && tile.ignite();
    }

    // Memadamkan tile
    public boolean extinguishTile(int row, int col) {

        TileModel tile = getTile(row, col);

        return tile != null && tile.extinguish();
    }

    // Mengubah tile langsung menjadi burned
    public void burnTileCompletely(int row, int col) {

        TileModel tile = getTile(row, col);

        if (tile != null) {
            tile.markBurned();
        }
    }

    // Kompatibilitas dengan kode GridModel sebelumnya
    public void setTileBurning(int row, int col, boolean burning) {

        if (burning) {
            igniteTile(row, col);
        } else {
            extinguishTile(row, col);
        }
    }

    public boolean isTileBurning(int row, int col) {

        TileModel tile = getTile(row, col);

        return tile != null && tile.isBurning();
    }

    public boolean isTileBurned(int row, int col) {

        TileModel tile = getTile(row, col);

        return tile != null && tile.isBurned();
    }

    // Memperbarui seluruh timer pembakaran tile.
    // Mengembalikan jumlah tile yang baru saja menjadi burned.
    public int updateBurningTiles() {

        int burnedCount = 0;

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                TileModel tile = getTile(row, col);

                if (tile.isBurnExpired()) {
                    tile.markBurned();
                    burnedCount++;
                }
            }
        }

        return burnedCount;
    }

    // Menghitung jumlah tile yang sedang terbakar
    public int countBurningTiles() {

        int count = 0;

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                if (getTile(row, col).isBurning()) {
                    count++;
                }
            }
        }

        return count;
    }

    // Menghitung jumlah tile yang sudah gosong
    public int countBurnedTiles() {

        int count = 0;

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                if (getTile(row, col).isBurned()) {
                    count++;
                }
            }
        }

        return count;
    }

    // Reset seluruh kondisi tile
    public void resetGrid() {

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {
                getTile(row, col).reset();
            }
        }
    }

    public Vector<Vector<TileModel>> getGrid() {
        return grid;
    }

    public int getCols() {
        return COLS;
    }

    public int getRows() {
        return ROWS;
    }
}
