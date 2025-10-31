package Objects;

import java.awt.*;

public class Sketch {
    private Coordinate startNode;
    private Coordinate endNode;
    private Shape shapeType;
    private boolean isSelected = false;
    private Path innerPath;
    private Path outerPath;
    private boolean showInnerRed = true;

    public Sketch(Coordinate startNode, Coordinate endNode, Shape shapeType) {
        this.startNode = startNode;
        this.endNode = endNode;
        this.shapeType = shapeType;
    }

    // Setters
    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }

    // Getters
    public Coordinate getStartNode() {
        return startNode;
    }
    public Coordinate getEndNode() {
        return endNode;
    }

    //
    public void generatePaths(double offset) {
        if (shapeType == Shape.circle) {
            // Calculate center and radius
            int centerX = startNode.getX();
            int centerY = startNode.getY();
            int radius = (int) Math.hypot(endNode.getX() - centerX, endNode.getY() - centerY);

            // Create smaller and larger radius
            int innerRadius = Math.max(1, radius - (int) offset);
            int outerRadius = radius + (int) offset;

            Coordinate center = new Coordinate(centerX, centerY);
            this.innerPath = new CirclePath(center, innerRadius, Color.BLUE);
            this.outerPath = new CirclePath(center, outerRadius, Color.RED);
        } else {
            this.innerPath = new InnerPath(this, offset);
            this.outerPath = new OuterPath(this, offset);
        }
    }

    public void togglePathColors() {
        if (innerPath != null && outerPath != null) {
            System.out.println("Swapping colors: inner=" + innerPath.getColor() + ", outer=" + outerPath.getColor());
            Color temp = innerPath.getColor();
            innerPath.setColor(outerPath.getColor());
            outerPath.setColor(temp);
        } else {
            System.out.println("❌ Path not initialized!");
        }
    }

    public void draw(Graphics2D g2d) {
        if (isSelected) {
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{9}, 0));
            g2d.setColor(Color.MAGENTA); // highlight selected sketch
        } else {
            g2d.setStroke(new BasicStroke(3));
            g2d.setColor(Color.BLACK);
        }

        switch (shapeType) {
            case line -> g2d.drawLine(startNode.getX(), startNode.getY(), endNode.getX(), endNode.getY());
            case circle -> {
                int centerX = startNode.getX();
                int centerY = startNode.getY();
                int radius = (int) Math.hypot(endNode.getX() - centerX, endNode.getY() - centerY);
                g2d.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
            }
        }

        if (innerPath != null && outerPath != null) {
            innerPath.draw(g2d);
            outerPath.draw(g2d);
        }
    }

    public boolean containsPoint(Point p) {
        if (shapeType == Shape.line) {
            int x1 = startNode.getX(), y1 = startNode.getY();
            int x2 = endNode.getX(), y2 = endNode.getY();
            int px = p.x, py = p.y;

            double distToLine = Math.abs((y2 - y1) * px - (x2 - x1) * py + x2*y1 - y2*x1) /
                    Math.hypot(y2 - y1, x2 - x1);
            return distToLine < 10; // 10 pixels threshold
        } else if (shapeType == Shape.circle) {
            int cx = startNode.getX();
            int cy = startNode.getY();
            int radius = (int) Math.hypot(endNode.getX() - cx, endNode.getY() - cy);
            return Math.hypot(p.x - cx, p.y - cy) <= radius + 10;
        }
        return false;
    }

    public <E extends Enum<E>> Enum<E> getShape() {
        return (Enum<E>) shapeType;
    }

}