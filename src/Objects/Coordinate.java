package Objects;

public class Coordinate {
    int x;
    int y;
    int z;

    public Coordinate(int x, int y){
        this.x = x;
        this.y = y;
    }

    public Coordinate(int x, int y, int z){
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
}



