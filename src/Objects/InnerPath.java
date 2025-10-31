package Objects;

import java.awt.*;

public class InnerPath extends Path {
    public InnerPath(Sketch sketch, double offset) {
        super(generateOffsetPoints(sketch, -offset), Color.BLUE); // Inner is negatively offset
    }
}