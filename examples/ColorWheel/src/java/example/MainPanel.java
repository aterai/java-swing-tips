// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    add(new ColorWheel());
    setPreferredSize(new Dimension(320, 240));
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (UnsupportedLookAndFeelException ignored) {
      Toolkit.getDefaultToolkit().beep();
    } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
      Logger.getGlobal().severe(ex::getMessage);
      return;
    }
    JFrame frame = new JFrame("@title@");
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

class ColorWheel extends JPanel {
  private static final int SIZE = 180;
  // The soft-clipped color wheel does not depend on the panel size,
  // so create it only once instead of on every paintComponent(...) call
  private final transient BufferedImage colorWheelImage = createSoftClippedImage(
      createColorMap());

  @Override protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    g.drawImage(colorWheelImage, (getWidth() - SIZE) / 2, (getHeight() - SIZE) / 2, this);
  }

  private static BufferedImage createSoftClippedImage(BufferedImage colorMap) {
    // Soft Clipping
    BufferedImage buf = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = buf.createGraphics();
    g2.setComposite(AlphaComposite.Src);
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.fill(new Ellipse2D.Float(0f, 0f, SIZE, SIZE));
    g2.setComposite(AlphaComposite.SrcAtop);
    g2.drawImage(colorMap, 0, 0, null);
    g2.dispose();
    return buf;
  }

  // Colors: a Color Dialog | Java Graphics
  // https://javagraphics.blogspot.com/2007/04/jcolorchooser-making-alternative.html
  //   https://javagraphics.java.net/
  //   http://www.javased.com/index.php?source_dir=SPREAD/src/colorpicker/swing/ColorPickerPanel.java
  private static BufferedImage createColorMap() {
    BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    int[] row = new int[SIZE];
    float radius = SIZE / 2f;
    for (int yi = 0; yi < SIZE; yi++) {
      // Use the pixel center so that the wheel is symmetric about its center
      float y = yi + .5f - radius;
      for (int xi = 0; xi < SIZE; xi++) {
        float x = xi + .5f - radius;
        // Rotate by 90 degrees so that the hue 0f (red) is at the top.
        // A negative hue is fine because Color.HSBtoRGB(...) uses only
        // its fractional part (hue - floor(hue)).
        double theta = Math.atan2(y, x) + Math.PI / 2d;
        float hue = (float) (theta / (2d * Math.PI));
        float saturation = Math.min((float) (Math.hypot(x, y) / radius), 1f);
        float brightness = 1f;
        row[xi] = Color.HSBtoRGB(hue, saturation, brightness);
      }
      img.getRaster().setDataElements(0, yi, SIZE, 1, row);
    }
    return img;
  }
}
