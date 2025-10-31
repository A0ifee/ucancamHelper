package Objects;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CirclePath extends Path {
    private final Coordinate center;
    private final int radius;

    public CirclePath(Coordinate center, int radius, Color color) {
        super(new ArrayList<>(), color); // pathPoints not used for circle but keeps structure
        this.center = center;
        this.radius = radius;
        this.color = color;
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(color);
        g.drawOval(center.getX() - radius, center.getY() - radius,
                radius * 2, radius * 2);
    }
}