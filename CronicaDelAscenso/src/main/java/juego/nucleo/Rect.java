package juego.nucleo;

public final class Rect {

    public final int x;
    public final int y;
    public final int width;
    public final int height;

    public Rect(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean intersects(Rect r) {
        if (width <= 0 || height <= 0 || r.width <= 0 || r.height <= 0) {
            return false;
        }
        return r.x < x + width && r.x + r.width > x
            && r.y < y + height && r.y + r.height > y;
    }
}
