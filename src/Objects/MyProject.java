package Objects;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class MyProject {
    private final String name;
    private String author;
    private final List<Sketch> sketchList = new ArrayList<>();
    private final List<Path> pathList = new ArrayList<>();

    public MyProject(String name, String author, List<Sketch> sketchList, List<Path> pathList) {
        this.name = name;
        this.author = author;
        if (sketchList != null) {this.sketchList.addAll(sketchList);}
        if (pathList != null) {this.pathList.addAll(pathList);}
    }

    //getters
    public String getProjectName() {
        return name;
    }
    public String getAuthor() {
        return author;
    }

    //setters
    public void setAuthor(String username) {
        this.author = username;
    }

    // Stack operations
    public void pushSketch(Sketch sketch) {
        sketchList.add(sketch);
    }

    public Sketch popSketch() {
        if (!sketchList.isEmpty()) {
            //deleting the last sketch inserted
            return sketchList.removeLast();
        }
        return null;
    }

    public List<Sketch> getSketchList() {
        return sketchList;
    }

    //draw out the existing paths
    public void render(Graphics2D g2d) {
        // Draw base sketches
        for (Sketch sketch : sketchList) {
            sketch.draw(g2d);
        }
        // Draw paths (only if Apply Path has been clicked)
        for (Path path : pathList) {
            path.draw(g2d);
        }
    }
    public void applyPath(int offset) {
        for (Sketch sketch : sketchList) {
            sketch.generatePaths(offset);
        }
    }

    public List<Path> getPathList() {
        return pathList;
    }
}