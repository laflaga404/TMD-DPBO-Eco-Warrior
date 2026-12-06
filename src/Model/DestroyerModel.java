
package Model;

import java.util.List;

/**
 * Destroyer: pion pembakar hutan.
 *
 * Gerakan di atas grid diwarisi dari UnitModel. Kelas ini hanya menyimpan
 * kegiatan, target, dan nyawa destroyer; keputusan "mau ke mana" dibuat
 * oleh Presenter.
 */
public class DestroyerModel extends UnitModel {

    // Kegiatan destroyer saat ini
    public enum State {
        IDLE,       // diam sebentar, lalu mencari target baru
        WALKING,    // berjalan menuju target
        IGNITING    // berdiri menghadap target, bersiap menyalakan api
    }

    private State state;

    // Target yang akan dibakar
    private boolean hasTarget;
    private int targetRow;
    private int targetCol;
    private boolean targetIsTree;

    // Penghitung waktu untuk keadaan IDLE dan IGNITING
    private double stateTimer;

    // Nyawa: berkurang setiap terkena air
    private int hp;

    // Constructor: destroyer muncul di kotak (row, col)
    public DestroyerModel(int row, int col) {

        super(
                row,
                col,
                GameConfigModel.DESTROYER_SPEED_TILES_PER_SECOND,
                GameConfigModel.DESTROYER_WALK_FRAME_SECONDS
        );

        this.state = State.IDLE;
        this.hasTarget = false;
        this.stateTimer = 0;
        this.hp = GameConfigModel.DESTROYER_MAX_HP;
    }

    // ------------------------------------------------------------
    // Getter status
    // ------------------------------------------------------------

    public State getState() {
        return state;
    }

    public boolean hasTarget() {
        return hasTarget;
    }

    public int getTargetRow() {
        return targetRow;
    }

    public int getTargetCol() {
        return targetCol;
    }

    public boolean isTargetTree() {
        return targetIsTree;
    }

    // ------------------------------------------------------------
    // Perubahan keadaan
    // ------------------------------------------------------------

    // Mulai berjalan melewati daftar kotak menuju target
    public void beginWalk(
            List<int[]> cells,
            int targetRow,
            int targetCol,
            boolean targetIsTree
    ) {

        setPath(cells);

        this.hasTarget = true;
        this.targetRow = targetRow;
        this.targetCol = targetCol;
        this.targetIsTree = targetIsTree;

        this.state = State.WALKING;
    }

    // Berhenti, menghadap arah tertentu, lalu menunggu sebelum membakar
    public void beginIgnite(Direction facing) {

        setDirection(facing);
        this.stateTimer = GameConfigModel.DESTROYER_IGNITE_DELAY_SECONDS;
        this.state = State.IGNITING;
    }

    // Diam selama beberapa detik, target lama dilepas
    public void beginIdle(double seconds) {

        clearPath();
        this.hasTarget = false;
        this.stateTimer = seconds;
        this.state = State.IDLE;
    }

    // Mengurangi timer IDLE/IGNITING. True jika waktunya sudah habis.
    public boolean tickTimer(double dt) {

        stateTimer -= dt;

        return stateTimer <= 0;
    }


    public boolean isWalking() {
        return getState() == State.WALKING;
    }
    // ------------------------------------------------------------
    // Nyawa
    // ------------------------------------------------------------

    // Terkena air
    public void takeHit() {
        hp--;
    }

    // Destroyer lumpuh jika nyawanya habis
    public boolean isDefeated() {
        return hp <= 0;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return GameConfigModel.DESTROYER_MAX_HP;
    }
}
