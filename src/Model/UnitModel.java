
package Model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Kelas dasar untuk semua pion yang berjalan di atas grid
 * (Destroyer dan Eco Warrior).
 *
 * Posisi (x, y) memakai satuan piksel logis (lihat GameConfigModel.TILE_SIZE)
 * dan menunjuk pojok kiri atas kotak yang sedang ditempati.
 * Pion bergerak dari tengah kotak ke tengah kotak berikutnya mengikuti path,
 * sehingga tidak pernah memotong sudut kotak pohon.
 */
public abstract class UnitModel extends GameObjectModel {

    // Arah hadap (dipakai View untuk memilih sprite)
    public enum Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT
    }

    protected static final int TILE = GameConfigModel.TILE_SIZE;

    private Direction direction;

    // Kecepatan dalam piksel logis per detik
    private final double speed;

    // Jeda pergantian frame animasi jalan (detik)
    private final double walkFrameSeconds;

    // Kotak-kotak {row, col} yang akan dilewati berurutan
    private final Deque<int[]> path;

    // Penghitung animasi jalan
    private double animTimer;
    private int animFrame;

    protected UnitModel(
            int row,
            int col,
            double speedTilesPerSecond,
            double walkFrameSeconds
    ) {

        super(col * TILE, row * TILE, TILE, TILE);

        this.direction = Direction.DOWN;
        this.speed = speedTilesPerSecond * TILE;
        this.walkFrameSeconds = walkFrameSeconds;
        this.path = new ArrayDeque<>();
        this.animTimer = 0;
        this.animFrame = 0;
    }

    // ------------------------------------------------------------
    // Posisi pada grid
    // ------------------------------------------------------------

    // Baris kotak yang sedang ditempati (berdasarkan titik tengah)
    public int getRow() {
        return (int) (getCenterY() / TILE);
    }

    // Kolom kotak yang sedang ditempati (berdasarkan titik tengah)
    public int getCol() {
        return (int) (getCenterX() / TILE);
    }

    /**
     * Kotak yang sedang dituju (jika sedang berjalan) atau yang sedang
     * ditempati (jika diam). Pencarian jalur baru harus dimulai dari kotak
     * ini, bukan dari getRow()/getCol(), supaya pion tidak memotong sudut
     * ketika diberi perintah baru di tengah jalan.
     */
    public int[] getAnchorCell() {

        if (!path.isEmpty()) {
            return path.peekFirst();
        }

        return new int[]{getRow(), getCol()};
    }

    // ------------------------------------------------------------
    // Arah dan animasi
    // ------------------------------------------------------------

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    // Menghadap sebuah titik (satuan piksel logis), dibulatkan ke 4 arah
    public void faceTowardPoint(double pointX, double pointY) {

        double dx = pointX - getCenterX();
        double dy = pointY - getCenterY();

        if (dx == 0 && dy == 0) {
            return;
        }

        if (Math.abs(dx) > Math.abs(dy)) {
            direction = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            direction = dy > 0 ? Direction.DOWN : Direction.UP;
        }
    }

    // Nomor frame animasi terus bertambah; View yang memotongnya
    // dengan modulo sesuai jumlah frame sprite.
    public int getAnimFrame() {
        return animFrame;
    }

    // Apakah masih ada kotak yang harus dilewati
    public boolean isMoving() {
        return !path.isEmpty();
    }

    // ------------------------------------------------------------
    // Path
    // ------------------------------------------------------------

    // Mengganti seluruh path (pion harus sedang berdiri tepat di sebuah kotak)
    protected void setPath(List<int[]> cells) {
        path.clear();
        path.addAll(cells);
    }

    // Mengganti path, tetapi langkah yang sedang berjalan diselesaikan dulu.
    // "cells" harus dihitung mulai dari getAnchorCell().
    protected void setPathKeepingCurrentStep(List<int[]> cells) {

        int[] currentStep = path.peekFirst();

        path.clear();

        if (currentStep != null) {
            path.add(currentStep);
        }

        path.addAll(cells);
    }

    protected void clearPath() {
        path.clear();
    }

    // ------------------------------------------------------------
    // Gerakan
    // ------------------------------------------------------------

    /**
     * Berjalan menyusuri path sejauh (kecepatan x dt).
     *
     * @return true jika seluruh path sudah habis dilalui
     */
    public boolean walk(double dt) {

        double remaining = speed * dt;

        while (remaining > 0 && !path.isEmpty()) {

            int[] next = path.peekFirst();

            double goalX = next[1] * TILE;
            double goalY = next[0] * TILE;

            double dx = goalX - x;
            double dy = goalY - y;
            double distance = Math.hypot(dx, dy);

            // Arah hadap mengikuti arah gerak
            if (distance > 0) {
                if (Math.abs(dx) > Math.abs(dy)) {
                    direction = dx > 0 ? Direction.RIGHT : Direction.LEFT;
                } else {
                    direction = dy > 0 ? Direction.DOWN : Direction.UP;
                }
            }

            if (distance <= remaining) {

                // Sampai di kotak berikutnya
                x = goalX;
                y = goalY;
                remaining -= distance;
                path.pollFirst();

            } else {

                x += dx / distance * remaining;
                y += dy / distance * remaining;
                remaining = 0;
            }
        }

        // Animasi langkah kaki
        animTimer += dt;

        while (animTimer >= walkFrameSeconds) {
            animTimer -= walkFrameSeconds;
            animFrame++;
        }

        return path.isEmpty();
    }
}
