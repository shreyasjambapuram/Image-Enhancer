import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.awt.image.ByteLookupTable;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.awt.image.LookupOp;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

public class ImageEnhancer extends Component implements ActionListener {
    private static final long serialVersionUID = 1L;
    String startingImage = "AYPE-Rainier-Vista.jpg";
    BufferedImage biTemp; // Used when reading in an image.
    BufferedImage biWorking; // The current image.
    BufferedImage biFiltered; // Result of processing the current image.
    Graphics gWorking; // Object that allows drawing pixels into biWorking.
    int width, height;

    // Undo and Redo Stacks
    BufferedImageStack undo;
    BufferedImageStack redo;

    // Operators for image transformations
    byte[] darkening_lut, photoneg_lut, threshold_lut;
    LookupOp darkening_op, photoneg_op, threshold_op;
    ConvolveOp blurring_op, sharpening_op;

    private static JMenuBar menuBar;
    private static JMenu fileMenu, editMenu, imageMenu;
    public static JMenuItem exitItem, undoItem, redoItem, darkenItem,
            blurItem, sharpenItem, photoNegItem, thresholdItem;

    public static final float[] highPass = {
            0.f, -1.f, 0.f,
            -1.f, 5.f, -1.f,
            0.f, -1.f, 0.f
    };

    public static final float[] lowPass = {
            0.1f, 0.1f, 0.1f,
            0.1f, 0.2f, 0.1f,
            0.1f, 0.1f, 0.1f
    };

    private void createMenu() {
        menuBar = new JMenuBar();
        fileMenu = new JMenu("File");
        editMenu = new JMenu("Edit");
        imageMenu = new JMenu("Image");
        exitItem = new JMenuItem("Exit");
        undoItem = new JMenuItem("Undo");
        redoItem = new JMenuItem("Redo");
        darkenItem = new JMenuItem("Darken");
        blurItem = new JMenuItem("Blur");
        sharpenItem = new JMenuItem("Sharpen");
        photoNegItem = new JMenuItem("Photo-negative");
        thresholdItem = new JMenuItem("Threshold");

        exitItem.addActionListener(this);
        undoItem.addActionListener(this);
        redoItem.addActionListener(this);
        darkenItem.addActionListener(this);
        blurItem.addActionListener(this);
        sharpenItem.addActionListener(this);
        photoNegItem.addActionListener(this);
        thresholdItem.addActionListener(this);

        fileMenu.add(exitItem);
        editMenu.add(undoItem);
        editMenu.add(redoItem);
        imageMenu.add(darkenItem);
        imageMenu.add(blurItem);
        imageMenu.add(sharpenItem);
        imageMenu.add(photoNegItem);
        imageMenu.add(thresholdItem);
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(imageMenu);

        // Initially, undo and redo are not possible
        undoItem.setEnabled(false);
        redoItem.setEnabled(false);
    }

    void setUpImageTransformations() {
        darkening_lut = new byte[256];
        for (int j = 0; j < 256; j++) {
            darkening_lut[j] = (byte) (j * 9.0 / 10.0);
        }
        darkening_op = new LookupOp(new ByteLookupTable(0, darkening_lut), null);

        photoneg_lut = new byte[256];
        for (int j = 0; j < 256; j++) {
            photoneg_lut[j] = (byte) (255 - j);
        }
        photoneg_op = new LookupOp(new ByteLookupTable(0, photoneg_lut), null);

        threshold_lut = new byte[256];
        for (int j = 0; j < 256; j++) {
            threshold_lut[j] = (byte) (j < 128 ? 0 : 255);
        }
        threshold_op = new LookupOp(new ByteLookupTable(0, threshold_lut), null);

        blurring_op = new ConvolveOp(new Kernel(3, 3, lowPass), ConvolveOp.EDGE_NO_OP, null);
        sharpening_op = new ConvolveOp(new Kernel(3, 3, highPass), ConvolveOp.EDGE_NO_OP, null);
    }

    public ImageEnhancer() {
        createMenu();
        setUpImageTransformations();
        try {
            biTemp = ImageIO.read(new File(startingImage));
            width = biTemp.getWidth(null);
            height = biTemp.getHeight(null);
            biWorking = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            gWorking = biWorking.getGraphics();
            gWorking.drawImage(biTemp, 0, 0, null);
        } catch (IOException e) {
            System.out.println("Image could not be read: " + startingImage);
            System.exit(1);
        }

        // Create empty stack instances
        undo = new BufferedImageStack();
        redo = new BufferedImageStack();
    }

    public Dimension getPreferredSize() {
        return new Dimension(width, height);
    }

    public void paint(Graphics g) {
        g.drawImage(biWorking, 0, 0, null);
    }

    // Filter methods
    public void blur() { biFiltered = blurring_op.filter(biWorking, null); }
    public void sharpen() { biFiltered = sharpening_op.filter(biWorking, null); }
    public void darken() { biFiltered = darkening_op.filter(biWorking, null); }
    public void photoneg() { biFiltered = photoneg_op.filter(biWorking, null); }
    public void threshold() { biFiltered = threshold_op.filter(biWorking, null); }

    // Update menu item states based on stack sizes
    private void updateMenuStates() {
        undoItem.setEnabled(!undo.isEmpty());
        redoItem.setEnabled(!redo.isEmpty());
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        boolean isImageModification = false;

        if (source == exitItem) 
        {
            System.exit(0);
        } 
        else if (source == undoItem) 
        {
            if (!undo.isEmpty()) 
            {
                redo.push(copyImage(biWorking)); // Save current state for redo
                biWorking = undo.pop(); // Revert to previous state
            }
        } 
        else if (source == redoItem) 
        {
            if (!redo.isEmpty()) 
            {
                undo.push(copyImage(biWorking)); // Save current state for undo
                biWorking = redo.pop(); // Re apply the undone state
            }
        } 
        else 
        {
            // This is an image modification action
            isImageModification = true;
            undo.push(copyImage(biWorking)); // Save state BEFORE modification
            
            if (source == blurItem) { blur(); }
            if (source == sharpenItem) { sharpen(); }
            if (source == darkenItem) { darken(); }
            if (source == photoNegItem) { photoneg(); }
            if (source == thresholdItem) { threshold(); }

            // A new action invalidates the old redo stack
            redo = new BufferedImageStack();
            
            // Apply the filtered image to our working buffer
            gWorking.drawImage(biFiltered, 0, 0, null);
        }

        repaint(); // Ask Swing to update the screen
        updateMenuStates(); // Update the Undo/Redo buttons
        printNumbersOfElementsInBothStacks();
    }

    public void printNumbersOfElementsInBothStacks() {
        System.out.println("The Undo stack contains " + undo.getSize() + " elements.");
        System.out.println("The Redo stack contains " + redo.getSize() + " elements.");
    }

    public static BufferedImage copyImage(BufferedImage source) {
        BufferedImage b = new BufferedImage(source.getWidth(), source.getHeight(), source.getType());
        Graphics g = b.getGraphics();
        g.drawImage(source, 0, 0, null);
        g.dispose();
        return b;
    }

    // --- Main method and GUI setup ---
    public void run() {
        JFrame f = new JFrame("ImageEnhancer with Undo/Redo");
        f.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        f.setJMenuBar(this.menuBar);
        f.add("Center", this);
        f.pack();
        f.setVisible(true);
    }
    
    public static void main(String[] args) {
        new ImageEnhancer().run();
    }
    
    // --- Autograder helper methods ---
    public BufferedImage getBufferedImage() {
        return biWorking;
    }
}