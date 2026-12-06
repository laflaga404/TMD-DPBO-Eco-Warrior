
package Model;

import java.util.List;

/**
 * Eco Warrior: pion pemadam api yang dikendalikan pemain dengan mouse.
 *
 * Klik kiri  -> warrior terdekat berjalan ke titik yang diklik.
 * Klik kanan -> warrior terdekat yang siap menembakkan air ke titik itu.
 */
public class EcoWarriorModel extends UnitModel {

    public enum State {
        IDLE,
        WALKING
    }

    private State state;

    // Sisa waktu sampai warrior bisa menembak lagi
    private double shotCooldown;

    // Setelah menembak, warrior tetap menghadap arah tembakan sebentar
    private Direction aimDirection;
    private double aimHoldTimer;

    // Constructor: warrior muncul di kotak (row, col)
    public EcoWarriorModel(int row, int col) {

        super(
                row,
                col,
                GameConfigModel.WARRIOR_SPEED_TILES_PER_SECOND,
                GameConfigModel.WARRIOR_WALK_FRAME_SECONDS
        );

        this.state = State.IDLE;
        this.shotCooldown = 0;
        this.aimHoldTimer = 0;
    }

    public State getState() {
        return state;
    }

    // ------------------------------------------------------------
    // Perintah
    // ------------------------------------------------------------

    /**
     * Perintah jalan baru. Jalur lama diganti, tetapi langkah yang sedang
     * berjalan diselesaikan dulu. "cells" dihitung mulai dari getAnchorCell().
     */
    public void orderMove(List<int[]> cells) {

        setPathKeepingCurrentStep(cells);

        state = isMoving() ? State.WALKING : State.IDLE;
    }

    // Apakah warrior sudah boleh menembak lagi
    public boolean canShoot() {
        return shotCooldown <= 0;
    }

    // Menghadap titik sasaran, lalu mulai menghitung jeda tembakan
    public void fireAt(double targetX, double targetY) {

        faceTowardPoint(targetX, targetY);

        aimDirection = getDirection();
        aimHoldTimer = GameConfigModel.WARRIOR_AIM_HOLD_SECONDS;
        shotCooldown = GameConfigModel.WARRIOR_SHOT_COOLDOWN_SECONDS;
    }

    // ------------------------------------------------------------
    // Pembaruan tiap tick
    // ------------------------------------------------------------

    public void update(double dt) {

        if (shotCooldown > 0) {
            shotCooldown = Math.max(0, shotCooldown - dt);
        }

        if (state == State.WALKING && walk(dt)) {
            state = State.IDLE;
        }

        // Tetap menghadap arah tembakan walaupun sedang berjalan
        if (aimHoldTimer > 0) {
            aimHoldTimer -= dt;
            setDirection(aimDirection);
        }
    }
}
