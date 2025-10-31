package GUI;

import Objects.*;
import Objects.Shape;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.util.ArrayList;

public class DrawingPanel extends JPanel {
    private boolean isPreviewing = false;
    private Coordinate previewStart = null;
    private Point currentMouse = null;
    private ArrayList<Sketch> sketches = new ArrayList<>();

    private MyProject project;

    private Objects.Shape currentShape;

    public void setCurrentShape(Objects.Shape shape) {
        this.currentShape = shape;
    }

    private int requiredClicks = 0;

    private Coordinate[] tempCoords;

    private int clickCount = 0;

    private MouseAdapter clickListener;

    private JLabel progressLabel;

    private Image backgroundImage;

    private Sketch selectedSketch;

    private boolean isDrawingMode = false;

    public void enableDrawingMode() {
        isDrawingMode = true;
    }

    public void disableDrawingMode() {
        isDrawingMode = false;
    }

    public DrawingPanel(MyProject project) {
        this.project = project;
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
    }

    public void setProgressLabel(JLabel label) {
        this.progressLabel = label;
    }

    public void activateMouseListener(int requiredClicks, java.util.function.Consumer<Coordinate[]> onDone) {
        this.requiredClicks = requiredClicks;
        this.tempCoords = new Coordinate[requiredClicks];
        this.clickCount = 0;

        if (clickListener != null) {
            removeMouseListener(clickListener);
            removeMouseMotionListener(clickListener); // ✅ remove previous motion listener too
        }

        clickListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // ✅ Always check for selection first
                selectedSketch = null;
                for (Sketch sketch : project.getSketchList()) {
                    if (sketch.containsPoint(e.getPoint())) {
                        selectedSketch = sketch;
                        sketch.setSelected(true);
                        System.out.println("✅ Selected sketch at: " + e.getPoint());
                    } else {
                        sketch.setSelected(false);
                    }
                }

                repaint();

                // ✅ Only handle drawing if drawing mode is active
                if (!isDrawingMode || clickCount >= requiredClicks) return;

                tempCoords[clickCount] = new Coordinate(e.getX(), e.getY());
                clickCount++;

                if (clickCount == 1) {
                    isPreviewing = true;
                    previewStart = tempCoords[0];
                }

                if (progressLabel != null) {
                    progressLabel.setText("Click " + clickCount + " / " + requiredClicks);
                }

                if (clickCount == requiredClicks) {
                    isPreviewing = false;
                    onDone.accept(tempCoords);
                    clickCount = 0;
                    tempCoords = new Coordinate[requiredClicks];
                    previewStart = null;
                    disableDrawingMode(); // ✅ Disable drawing mode after shape complete
                    repaint();

                    if (progressLabel != null) progressLabel.setText("Ready");
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                currentMouse = e.getPoint();
                if (isPreviewing) repaint();
            }
        };

        addMouseListener(clickListener);
        addMouseMotionListener(clickListener);

        if (requiredClicks > 0 && progressLabel != null) {
            progressLabel.setText("Click 0 / " + requiredClicks);
        }
    }

    public void enableSketchSelection() {
        MouseAdapter selectionListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                boolean found = false;
                for (Sketch sketch : project.getSketchList()) {
                    if (sketch.containsPoint(e.getPoint())) {
                        selectedSketch = sketch;
                        sketch.setSelected(true);
                        System.out.println("✅ Selected sketch at: " + e.getPoint());
                        found = true;
                    } else {
                        sketch.setSelected(false);
                    }
                }

                if (!found) selectedSketch = null;
                repaint();
            }
        };

        // Remove all previous listeners to avoid stacking them
        for (MouseListener ml : getMouseListeners()) {
            removeMouseListener(ml);
        }

        addMouseListener(selectionListener);
    }

    public void setBackgroundImage(File file) {
        backgroundImage = Toolkit.getDefaultToolkit().createImage(file.getAbsolutePath());
        repaint();
    }

    public Sketch getSelectedSketch() {
        return selectedSketch;
    }
    private void drawDottedGrid(Graphics2D g2d) {
        g2d.setColor(Color.LIGHT_GRAY);
        int spacing = 20;
        int dotSize = 3;

        for (int x = 0; x < getWidth(); x += spacing) {
            for (int y = 0; y < getHeight(); y += spacing) {
                g2d.fillOval(x - dotSize / 2, y - dotSize / 2, dotSize, dotSize);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // 1. Draw grid
        drawDottedGrid(g2d);

        // 2. Draw semi-transparent background image (optional)
        if (backgroundImage != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            g2.dispose();
        }

        // 3. Draw sketches
        MyProject current = SessionManager.getCurrentProject();
        if (current != null) {
            current.render(g2d); // just draw, no repaint()
        }

        // 5. Rubberband preview for lines
        if (isPreviewing && previewStart != null && currentMouse != null) {
            g2d.setColor(Color.GRAY);
            g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
            g2d.drawLine(previewStart.getX(), previewStart.getY(), currentMouse.x, currentMouse.y);
        }

        // 6. Rubberband preview for circles
        if (requiredClicks == 2 && clickCount == 1 && currentShape == Shape.circle && tempCoords[0] != null) {
            Point mousePos = getMousePosition();
            if (mousePos != null) {
                int centerX = tempCoords[0].getX();
                int centerY = tempCoords[0].getY();
                int radius = (int) Math.hypot(mousePos.x - centerX, mousePos.y - centerY);

                g2d.setColor(Color.GRAY);
                g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                g2d.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
            }
        }
    }

    public void clearCanvas() {
        backgroundImage = null;             // remove photo
        project.getSketchList().clear();    // clear sketches
        project.getPathList().clear();      // clear paths
        repaint();
    }

    public void clearSketches() {
        sketches.clear();
        repaint();
    }
}