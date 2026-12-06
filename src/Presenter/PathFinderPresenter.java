
package Presenter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.BiPredicate;

/**
 * Pencari jalur pada grid dengan algoritma BFS (Breadth-First Search).
 *
 * BFS menjelajah kotak demi kotak melebar dari titik awal, sehingga
 * jalur pertama yang ditemukan pasti yang terpendek (dalam jumlah kotak).
 * Gerakan hanya 4 arah (atas, bawah, kiri, kanan), cocok dengan sprite
 * yang punya 4 arah hadap.
 */
public final class PathFinderPresenter {

    // Perubahan {row, col} untuk 4 arah: atas, bawah, kiri, kanan
    private static final int[][] DIRECTIONS = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
    };

    private PathFinderPresenter() {
    }

    /**
     * Mencari jalur menuju kotak mana pun yang BERTETANGGA dengan target.
     * Kotak target sendiri tidak perlu bisa dilewati (misalnya kotak pohon),
     * karena pion cukup berdiri di sebelahnya.
     *
     * @param walkable pengecek apakah suatu kotak (row, col) boleh dilewati
     * @return daftar kotak {row, col} yang harus dilewati (tanpa kotak awal);
     *         list kosong jika sudah bertetangga dengan target;
     *         null jika target tidak bisa dijangkau
     */
    public static List<int[]> findPathNextTo(
            int rows,
            int cols,
            int startRow,
            int startCol,
            int targetRow,
            int targetCol,
            BiPredicate<Integer, Integer> walkable,
            Random random
    ) {

        return search(
                rows,
                cols,
                startRow,
                startCol,
                (row, col) -> isNeighbor(row, col, targetRow, targetCol),
                walkable,
                random
        );
    }

    /**
     * Mencari jalur menuju TEPAT kotak target (kotak itu harus bisa dilewati).
     *
     * @return daftar kotak yang harus dilewati (tanpa kotak awal);
     *         list kosong jika sudah berada di target;
     *         null jika target tidak bisa dijangkau
     */
    public static List<int[]> findPathTo(
            int rows,
            int cols,
            int startRow,
            int startCol,
            int targetRow,
            int targetCol,
            BiPredicate<Integer, Integer> walkable,
            Random random
    ) {

        return search(
                rows,
                cols,
                startRow,
                startCol,
                (row, col) -> row == targetRow && col == targetCol,
                walkable,
                random
        );
    }

    // Dua kotak bertetangga jika selisih baris + kolom tepat 1
    public static boolean isNeighbor(
            int rowA,
            int colA,
            int rowB,
            int colB
    ) {
        return Math.abs(rowA - rowB) + Math.abs(colA - colB) == 1;
    }

    // BFS umum: berhenti di kotak pertama yang memenuhi isGoal
    private static List<int[]> search(
            int rows,
            int cols,
            int startRow,
            int startCol,
            BiPredicate<Integer, Integer> isGoal,
            BiPredicate<Integer, Integer> walkable,
            Random random
    ) {

        // parentIndex[i] = indeks kotak asal sebelum sampai ke kotak i
        // (indeks kotak = row * cols + col)
        int[] parentIndex = new int[rows * cols];
        boolean[] visited = new boolean[rows * cols];

        ArrayDeque<Integer> queue = new ArrayDeque<>();

        int startIndex = startRow * cols + startCol;
        visited[startIndex] = true;
        parentIndex[startIndex] = -1;
        queue.add(startIndex);

        // Urutan arah diacak supaya jalur sama panjang tidak selalu identik
        List<int[]> directions = new ArrayList<>();
        Collections.addAll(directions, DIRECTIONS);

        while (!queue.isEmpty()) {

            int currentIndex = queue.poll();
            int currentRow = currentIndex / cols;
            int currentCol = currentIndex % cols;

            if (isGoal.test(currentRow, currentCol)) {
                return buildPath(parentIndex, currentIndex, cols);
            }

            Collections.shuffle(directions, random);

            for (int[] direction : directions) {

                int nextRow = currentRow + direction[0];
                int nextCol = currentCol + direction[1];

                if (nextRow < 0 || nextRow >= rows ||
                        nextCol < 0 || nextCol >= cols) {
                    continue;
                }

                int nextIndex = nextRow * cols + nextCol;

                if (visited[nextIndex] ||
                        !walkable.test(nextRow, nextCol)) {
                    continue;
                }

                visited[nextIndex] = true;
                parentIndex[nextIndex] = currentIndex;
                queue.add(nextIndex);
            }
        }

        // Semua kotak yang bisa dijangkau sudah dijelajahi, target tidak ketemu
        return null;
    }

    // Menelusuri parent dari kotak tujuan mundur sampai kotak awal
    private static List<int[]> buildPath(
            int[] parentIndex,
            int goalIndex,
            int cols
    ) {

        List<int[]> path = new ArrayList<>();

        int index = goalIndex;

        // Kotak awal punya parent -1 dan tidak dimasukkan ke path
        while (parentIndex[index] != -1) {
            path.add(new int[]{index / cols, index % cols});
            index = parentIndex[index];
        }

        Collections.reverse(path);

        return path;
    }
}
