package Objects;

import java.awt.*;

public class OuterPath extends Path {
    public OuterPath(Sketch sketch, double offset) {
        super(generateOffsetPoints(sketch, offset), Color.RED); // outer is positively offset
    }
}
