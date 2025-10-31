package GUI;

import Objects.MyProject;
import Objects.SessionManager;
import Objects.Sketch;
import Objects.Shape;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import static Objects.Shape.*;

public class DrawingPanelContainer extends JPanel {
    private Shape currentShape;
    private final MyProject currentProject;
    private DrawingPanel canvas;
    private JSlider offsetSlider;

    public DrawingPanel getCanvas() {
        return canvas;
    }

    public DrawingPanelContainer(JPanel parentPanel) {
        setLayout(new BorderLayout());

        // ✅ FIXED: initialize with empty lists to avoid NullPointerException
        currentProject = new MyProject("unnamed", "anonymous", new ArrayList<>(), new ArrayList<>());
        canvas = new DrawingPanel(currentProject);
        JScrollPane scrollPane = new JScrollPane(canvas);
        canvas.setPreferredSize(new Dimension(1600, 1200));
        JLabel progressLabel = new JLabel();
        canvas.setProgressLabel(progressLabel);

        // === Top Bar ===
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton backButton = new JButton("Back to Home");
        backButton.addActionListener(e -> {
            if (SessionManager.getCurrentUser() != null) {
                CatalogPanel catalog = new CatalogPanel(parentPanel);
                parentPanel.add(catalog, "Catalog");
                CardLayout cl = (CardLayout) parentPanel.getLayout();
                cl.show(parentPanel, "Catalog");
            }else {
                canvas.clearCanvas();
                CardLayout cl = (CardLayout) parentPanel.getLayout();
                cl.show(parentPanel, "main");
            }
        });
        topBar.add(backButton); // ✅ FIXED: add backButton to topBar, not to layout directly


        JButton exportButton = new JButton("Export as PNG");
        exportButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".png")) {
                    file = new File(file.getAbsolutePath() + ".png");
                }
                exportAsImage(canvas, file); // use the field
            }
        });
        topBar.add(exportButton);

        // === Bottom Bar ===
        JPanel bottomBar = new JPanel(new BorderLayout());

// 🖼️ Add image on the LEFT
        ImageIcon icon = new ImageIcon("src/Constants/img.png");
        Image scaled = icon.getImage().getScaledInstance(300, 100, Image.SCALE_SMOOTH);
        JLabel imageLabel = new JLabel(new ImageIcon(scaled));
        imageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // optional padding
        bottomBar.add(imageLabel, BorderLayout.WEST);

// 🎛️ Buttons in the CENTER
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton applyPathButton = new JButton("Apply Path");
        JButton removeButton = new JButton("Remove");

        applyPathButton.addActionListener(e -> {
            int offset = offsetSlider.getValue();
            SessionManager.getCurrentProject().applyPath(offset);
            canvas.repaint();
        });

        removeButton.addActionListener(e -> {
            Sketch removed = SessionManager.getCurrentProject().popSketch();
            if (removed != null) {
                canvas.repaint();
            } else {
                JOptionPane.showMessageDialog(this, "Nothing to remove.");
            }
        });

        buttonPanel.add(applyPathButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(progressLabel);
        bottomBar.add(buttonPanel, BorderLayout.CENTER);

        // === Side Bar ===
        JPanel sideBar = new JPanel();
        sideBar.setLayout(new BoxLayout(sideBar, BoxLayout.Y_AXIS));
        sideBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton uploadButton = new JButton("Upload Image");
        uploadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select an image");
            fileChooser.addChoosableFileFilter(
                    new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png")
            );
            int result = fileChooser.showOpenDialog(parentPanel);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                canvas.setBackgroundImage(selectedFile);
            }
        });

        JButton lineButton = new JButton("Line");
        lineButton.addActionListener(e -> {
            currentShape = line;
            canvas.setCurrentShape(line);
            canvas.enableDrawingMode();
            canvas.activateMouseListener(2, coords -> {
                Sketch sketch = new Sketch(coords[0], coords[1], currentShape);
                currentProject.pushSketch(sketch);
                SessionManager.getCurrentProject().pushSketch(sketch);
                canvas.disableDrawingMode();
                canvas.repaint();
            });
        });

        JButton circleButton = new JButton("Circle");
        circleButton.addActionListener(e -> {
            currentShape = circle;
            canvas.setCurrentShape(circle);
            canvas.enableDrawingMode();
            canvas.activateMouseListener(2, coords -> {
                Sketch sketch = new Sketch(coords[0], coords[1], currentShape);
                currentProject.pushSketch(sketch);
                SessionManager.getCurrentProject().pushSketch(sketch);
                canvas.disableDrawingMode();
                canvas.repaint();
            });
        });

        JButton toggleButton = new JButton("Toggle Path");
        toggleButton.addActionListener(e -> {
            Sketch selected = canvas.getSelectedSketch();
            if (selected != null) {
                selected.togglePathColors();  // ✅ toggles color
                canvas.repaint();
            } else {
                JOptionPane.showMessageDialog(this, "No sketch selected.");
            }
        });

        JLabel offsetLabel = new JLabel("Offset: 15");
        offsetSlider = new JSlider(0, 100, 15); // min=1, max=100, default=15
        offsetSlider.setMajorTickSpacing(10);
        offsetSlider.setMinorTickSpacing(1);
        offsetSlider.setPaintTicks(true);
        offsetSlider.setPaintLabels(true);
        offsetSlider.addChangeListener(e -> {
            offsetLabel.setText("Offset: " + offsetSlider.getValue());
        });


        sideBar.add(uploadButton);
        sideBar.add(Box.createVerticalStrut(10));
        sideBar.add(lineButton);
        sideBar.add(Box.createVerticalStrut(10));
        sideBar.add(circleButton);
        sideBar.add(Box.createVerticalStrut(10));
        sideBar.add(toggleButton);

        sideBar.add(Box.createVerticalStrut(300));
        sideBar.add(offsetLabel);




        sideBar.add(offsetSlider);
        sideBar.add(Box.createVerticalStrut(10));


        canvas.enableSketchSelection();

        // === Layout Assembly ===
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(sideBar, BorderLayout.NORTH);

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);
        add(rightPanel, BorderLayout.EAST);
    }

    public void exportAsImage(DrawingPanel panel, File file) {
        BufferedImage image = new BufferedImage(
                panel.getWidth(),
                panel.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        // Paint the panel's content into the image
        Graphics2D g2d = image.createGraphics();
        panel.paint(g2d); // paint everything (grid, background, sketches)
        g2d.dispose();

        try {
            ImageIO.write(image, "png", file);
            System.out.println("Exported to: " + file.getAbsolutePath());
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}