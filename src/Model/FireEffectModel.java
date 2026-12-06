
package Model;

public class FireEffectModel {

    private int currentFrame;
    private boolean active;

    // Constructor kosong
    public FireEffectModel() {
        this.currentFrame = 0;
        this.active = false;
    }

    // Memulai animasi api
    public void start() {
        currentFrame = 0;
        active = true;
    }

    // Menghentikan animasi api
    public void stop() {
        active = false;
        currentFrame = 0;
    }

    // Berpindah ke frame berikutnya
    public void advanceFrame(int frameCount) {
        if (!active || frameCount <= 0) {
            return;
        }

        currentFrame = (currentFrame + 1) % frameCount;
    }

    public int getCurrentFrame() {
        return currentFrame;
    }

    public boolean isActive() {
        return active;
    }
}
