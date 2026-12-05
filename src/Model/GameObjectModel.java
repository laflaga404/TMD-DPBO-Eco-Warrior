package Model;

// biar bisa pake koordinat XY
import java.awt.Rectangle;

public abstract class GameObjectModel {

    //posisi objek di layar
    //pake protected, antisipasi takutnya view bisa ga sengaja ngubah koordinat (walaupun gaakan?)
    protected double x;
    protected double y;

    //ukuran lebar dan tinggi objek
    protected int width;
    protected int height;

    // Constructor kosong
    public GameObjectModel() {}

    // Constructor dengan parameter untuk inisialisasi posisi dan ukuran
    public GameObjectModel(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    // Mengambil posisi X
    public double getX() {
        return x;
    }

    // Mengatur posisi X
    public void setX(double x) {
        this.x = x;
    }

    // Mengambil posisi Y
    public double getY() {
        return y;
    }

    // Mengatur posisi Y
    public void setY(double y) {
        this.y = y;
    }

    // Mengambil lebar objek
    public int getWidth() {
        return width;
    }

    // Mengatur lebar objek
    public void setWidth(int width) {
        this.width = width;
    }

    // Mengambil tinggi objek
    public int getHeight() {
        return height;
    }

    // Mengatur tinggi objek
    public void setHeight(int height) {
        this.height = height;
    }

    // Mengambil kotak hitbox objek untuk mendeteksi tabrakan (collision)
    // dan klik mouse
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    // Mengambil titik tengah X objek (berguna untuk arah tembakan dan jarak)
    public double getCenterX() {
        return x + (width / 2.0);
    }

    // Mengambil titik tengah Y objek (berguna untuk arah tembakan dan jarak)
    public double getCenterY() {
        return y + (height / 2.0);
    }
}
