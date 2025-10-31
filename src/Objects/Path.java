package Objects;

import java.awt.*;
import java.util.List;

public class Path {
    protected List<Coordinate> pathPoints;
    protected Color color; // Use this as the default drawing color

    //setter
    public void setColor(Color color) {
        this.color = color;
    }

    //getter
    public Color getColor() {
        return color;
    }

    public Path(List<Coordinate> pathPoints, Color color) {
        this.pathPoints = pathPoints;
        this.color = color;
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));
        for (int i = 0; i < pathPoints.size() - 1; i++) {
            //getting the coordinates of the path points
            Coordinate p1 = pathPoints.get(i);
            Coordinate p2 = pathPoints.get(i + 1);
            //drawing the line between the two points
            g2d.drawLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        }
    }

    protected static java.util.List<Coordinate> generateOffsetPoints(Sketch sketch, double offset) {
        java.util.List<Coordinate> points = new java.util.ArrayList<>();
        if (sketch.getShape() == Shape.line) {
            //getting every point of the line, then offsetting it
            Coordinate p1 = sketch.getStartNode();
            Coordinate p2 = sketch.getEndNode();

            // Direction vector
            double dx = p2.getX() - p1.getX();
            double dy = p2.getY() - p1.getY();
            double length = Math.hypot(dx, dy);

            // Normalized perpendicular vector
            double nx = -dy / length;
            double ny = dx / length;

            // Offset both points
            int x1 = (int) (p1.getX() + nx * offset);
            int y1 = (int) (p1.getY() + ny * offset);
            int x2 = (int) (p2.getX() + nx * offset);
            int y2 = (int) (p2.getY() + ny * offset);

            points.add(new Coordinate(x1, y1));
            points.add(new Coordinate(x2, y2));
        }
        // Optionally handle circle, arc, etc. in future
        return points;
    }
}