// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JButton button1 = new RadialGradientButton("JButton JButton JButton JButton");
    button1.setForeground(Color.WHITE);

    JButton button2 = new RadialGradientPaintButton("JButton JButton JButton JButton");
    button2.setForeground(Color.WHITE);

    JPanel p = new TexturePanel(new FlowLayout(FlowLayout.CENTER, 20, 50));
    p.setOpaque(false);
    p.add(button1);
    p.add(button2);

    add(p);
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

// Stunning hover effects with CSS variables - Prototypr
// https://blog.prototypr.io/stunning-hover-effects-with-css-variables-f855e7b95330
class RadialGradientButton extends JButton {
  protected static final int DELTA = 10;
  protected static final int MAX_RADIUS = 200;
  protected static final double ARC = 32d;
  protected static final float[] DIST = {0f, 1f};
  protected static final Color[] COLORS = {
      new Color(0x64_44_05_F7, true),
      new Color(0x00_F7_23_59, true),
  };
  protected static final Color BASE_COLOR = new Color(0xF7_23_59);
  protected static final Color ARMED_COLOR = new Color(0xFF_AA_AA);
  private final Point hoverPoint = new Point();
  private final Timer animator = new Timer(10, e -> updateRadius());
  private int radius;
  private boolean hovered;
  private transient Shape buttonShape;
  private transient Dimension cachedSize;
  private transient MouseAdapter listener;

  protected RadialGradientButton(String title) {
    super(title);
  }

  protected final Shape getShape() {
    return buttonShape;
  }

  private void updateRadius() {
    int r = radius + (hovered ? DELTA : -DELTA);
    radius = Math.max(0, Math.min(MAX_RADIUS, r));
    // Stop the timer at either end so that it does not keep repainting forever
    if (radius == 0 || radius == MAX_RADIUS) {
      animator.stop();
    }
    repaint();
  }

  @Override public void updateUI() {
    removeMouseListener(listener);
    removeMouseMotionListener(listener);
    super.updateUI();
    setOpaque(false);
    setContentAreaFilled(false);
    setFocusPainted(false);
    setBackground(BASE_COLOR);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    listener = new HoverHandler();
    addMouseListener(listener);
    addMouseMotionListener(listener);
  }

  @Override public boolean contains(int x, int y) {
    updateShapeIfSizeChanged();
    return getShape().contains(x, y);
  }

  // @Override protected void paintBorder(Graphics g) {
  //   update();
  //   Graphics2D g2 = (Graphics2D) g.create();
  //   g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
  //   // g2.setStroke(new BasicStroke(2.5f));
  //   if (getModel().isArmed()) {
  //     g2.setPaint(new Color(0x64_44_05_F7, true));
  //   } else {
  //     g2.setPaint(new Color(0xF7_23_59).darker());
  //   }
  //   g2.draw(shape);
  //   g2.dispose();
  // }

  @Override protected void paintComponent(Graphics g) {
    updateShapeIfSizeChanged();
    paintBackground(g);
    super.paintComponent(g);
  }

  protected void paintBackground(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    fillButtonShape(g2);
    // Intersect with the current clip instead of replacing it with setClip(...),
    // otherwise the gradient could be painted outside the area being repainted
    g2.clip(getShape());
    fillHoverCircle(g2);
    g2.dispose();
  }

  protected final void fillButtonShape(Graphics2D g2) {
    g2.setComposite(AlphaComposite.Src);
    g2.setPaint(getModel().isArmed() ? ARMED_COLOR : BASE_COLOR);
    g2.fill(getShape());
  }

  protected final void fillHoverCircle(Graphics2D g2) {
    if (radius > 0) {
      int diameter = radius + radius;
      // The gradient radius is twice the circle radius,
      // so the edge of the circle remains translucent rather than fading out
      g2.setPaint(new RadialGradientPaint(hoverPoint, diameter, DIST, COLORS));
      g2.setComposite(AlphaComposite.SrcAtop);
      double x = hoverPoint.getX() - radius;
      double y = hoverPoint.getY() - radius;
      g2.fill(new Ellipse2D.Double(x, y, diameter, diameter));
    }
  }

  private void updateShapeIfSizeChanged() {
    Dimension size = getSize();
    if (!size.equals(cachedSize)) {
      cachedSize = size;
      double w = size.width - 1d;
      double h = size.height - 1d;
      buttonShape = new RoundRectangle2D.Double(0d, 0d, w, h, ARC, ARC);
    }
  }

  protected final class HoverHandler extends MouseAdapter {
    @Override public void mouseEntered(MouseEvent e) {
      hovered = true;
      animator.start();
    }

    @Override public void mouseExited(MouseEvent e) {
      hovered = false;
      animator.start();
    }

    @Override public void mouseMoved(MouseEvent e) {
      updateLocation(e);
    }

    @Override public void mouseDragged(MouseEvent e) {
      updateLocation(e);
    }

    private void updateLocation(MouseEvent e) {
      hoverPoint.setLocation(e.getPoint());
      e.getComponent().repaint();
    }
  }
}

class RadialGradientPaintButton extends RadialGradientButton {
  private transient BufferedImage buf;

  protected RadialGradientPaintButton(String title) {
    super(title);
  }

  @Override protected void paintBackground(Graphics g) {
    int w = getWidth();
    int h = getHeight();
    if (buf == null || buf.getWidth() != w || buf.getHeight() != h) {
      buf = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }
    Graphics2D g2 = buf.createGraphics();
    g2.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setComposite(AlphaComposite.Clear);
    g2.fillRect(0, 0, w, h);
    fillButtonShape(g2);
    // Soft clipping: SrcAtop blends the gradient only where the button shape
    // has already been painted, so no clip is required
    fillHoverCircle(g2);
    g2.dispose();
    g.drawImage(buf, 0, 0, this);
  }
}

class TexturePanel extends JPanel {
  private static final Color CHECKER_COLOR = new Color(0xEE_32_32_32, true);
  private transient Paint texture;

  protected TexturePanel(LayoutManager layout) {
    super(layout);
  }

  @Override public void updateUI() {
    super.updateUI();
    texture = createCheckerTexture(16, CHECKER_COLOR);
  }

  @Override protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setPaint(texture);
    g2.fillRect(0, 0, getWidth(), getHeight());
    g2.dispose();
    super.paintComponent(g);
  }

  public static TexturePaint createCheckerTexture(int cs, Color color) {
    int size = cs * cs;
    BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setPaint(color);
    g2.fillRect(0, 0, size, size);
    for (int i = 0; i * cs < size; i++) {
      for (int j = 0; j * cs < size; j++) {
        if ((i + j) % 2 == 0) {
          g2.fillRect(i * cs, j * cs, cs, cs);
        }
      }
    }
    g2.dispose();
    return new TexturePaint(img, new Rectangle(size, size));
  }
}
