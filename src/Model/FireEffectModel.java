
package Model;

public class FireEffectModel {

    private int currentFrame;
    private boolean active;

    // Constructor kosong
    public FireEffectModel() {
        this.currentFrame = 0;
        this.active = false;
    }

    public void start() {

        if (!active) {
            currentFrame = 0;
            active = true;
        }
    }

    public void stop() {

        active = false;
        currentFrame = 0;
    }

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
