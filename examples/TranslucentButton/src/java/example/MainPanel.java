// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ByteLookupTable;
import java.awt.image.LookupOp;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Optional;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;

public final class MainPanel extends JPanel {
  private static final Paint TEXTURE = ImageUtils.createCheckerTexture();

  private MainPanel() {
    super();
    // ecqlipse 2 PNG by chrfb on DeviantArt
    // https://www.deviantart.com/chrfb/art/ecqlipse-2-PNG-59941546
    String path = "example/RECYCLE BIN - EMPTY_16x16-32.png";
    URL url = Thread.currentThread().getContextClassLoader().getResource(path);
    add(createButton(createTitleWithIcon(url, "align=top", "top")));
    add(createButton(createTitleWithIcon(url, "align=middle", "middle")));
    add(createButton(createTitleWithIcon(url, "align=bottom", "bottom")));

    Icon icon = url == null ? UIManager.getIcon("html.missingImage") : new ImageIcon(url);
    JLabel label = new JLabel("JLabel", icon, SwingConstants.CENTER);
    label.setForeground(Color.WHITE);
    label.setAlignmentX(CENTER_ALIGNMENT);
    AbstractButton button = createButton("");
    button.setAlignmentX(CENTER_ALIGNMENT);
    JPanel p = new JPanel();
    p.setLayout(new OverlayLayout(p));
    p.setOpaque(false);
    p.add(label);
    p.add(button);
    add(p);
    add(createButton("☎ text"));
    add(new TranslucentButton("TranslucentButton", icon));
    add(createButton("1"));
    add(createButton("22222222"));
    add(createButton("333333333333333333"));
    add(createButton("44444444444444444444444444444"));

    BufferedImage bi = ImageUtils.getFilteredImage("example/test.jpg");
    setBorder(new CentredBackgroundBorder(bi));
    // setBackground(new Color(50, 50, 50));
    setOpaque(false);
    setPreferredSize(new Dimension(320, 240));
  }

  private static String createTitleWithIcon(URL url, String title, String align) {
    String p = String.format("<p align='%s'>", align);
    String img = String.format("<img src='%s' align='%s' />", url, align);
    return "<html>" + p + img + "&nbsp;" + title;
  }

  private static AbstractButton createButton(String title) {
    return new JButton(title) {
      @Override public void updateUI() {
        super.updateUI();
        setVerticalAlignment(CENTER);
        setVerticalTextPosition(CENTER);
        setHorizontalAlignment(CENTER);
        setHorizontalTextPosition(CENTER);
        setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        setMargin(new Insets(2, 8, 2, 8));
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setIcon(new TranslucentButtonIcon(this));
      }
    };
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

  @Override protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setPaint(TEXTURE);
    g2.fillRect(0, 0, getWidth(), getHeight());
    g2.dispose();
    super.paintComponent(g);
  }
}

class TranslucentButton extends JButton {
  private static final Color DEFAULT_START = new Color(1f, 1f, 1f, .2f);
  private static final Color DEFAULT_END = new Color(0f, 0f, 0f, .4f);
  private static final Color ROLLOVER_START = new Color(1f, 1f, 1f, .2f);
  private static final Color ROLLOVER_END = new Color(1f, 1f, 1f, .1f);
  private static final float ARC = 8f;

  protected TranslucentButton(String text, Icon icon) {
    super(text, icon);
  }

  @Override public void updateUI() {
    super.updateUI();
    setContentAreaFilled(false);
    setFocusPainted(false);
    setBorderPainted(false);
    setOpaque(false);
    setForeground(Color.WHITE);
  }

  @Override protected void paintComponent(Graphics g) {
    float w = getWidth();
    float h = getHeight();
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    Shape area = new RoundRectangle2D.Float(0f, 0f, w - 1f, h - 1f, ARC, ARC);
    Color startColor = DEFAULT_START;
    Color endColor = DEFAULT_END;
    ButtonModel m = getModel();
    if (m.isPressed()) {
      // reversed rollover gradient
      startColor = ROLLOVER_END;
      endColor = ROLLOVER_START;
    } else if (m.isRollover()) {
      startColor = ROLLOVER_START;
      endColor = ROLLOVER_END;
    }
    g2.setPaint(new GradientPaint(0f, 0f, startColor, 0f, h, endColor, true));
    g2.fill(area);
    g2.setPaint(DEFAULT_END);
    g2.draw(area);
    g2.dispose();
    super.paintComponent(g);
  }
}

class TranslucentButtonIcon implements Icon {
  private static final Color DEFAULT_START = new Color(1f, 1f, 1f, .2f);
  private static final Color DEFAULT_END = new Color(0f, 0f, 0f, .4f);
  private static final Color ROLLOVER_START = new Color(1f, 1f, 1f, .2f);
  private static final Color ROLLOVER_END = new Color(1f, 1f, 1f, .1f);
  private static final float ARC = 8f;
  private int width;
  private int height;

  protected TranslucentButtonIcon(JComponent c) {
    Insets i = c.getInsets();
    Dimension d = c.getPreferredSize();
    width = d.width - i.left - i.right;
    height = d.height - i.top - i.bottom;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    if (c instanceof AbstractButton) {
      AbstractButton b = (AbstractButton) c;
      // XXX: Insets i = b.getMargin();
      Insets i = b.getInsets();
      int w = c.getWidth();
      int h = c.getHeight();
      // Resize the icon to fill the button's content area (excluding insets)
      width = w - i.left - i.right;
      height = h - i.top - i.bottom;
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      // Expand the painted area over the insets to cover the whole button
      int ox = x - i.left;
      int oy = y - i.top;
      Shape area = new RoundRectangle2D.Float(ox, oy, w - 1f, h - 1f, ARC, ARC);
      Color startColor = DEFAULT_START;
      Color endColor = DEFAULT_END;
      ButtonModel m = b.getModel();
      if (m.isPressed()) {
        // reversed rollover gradient
        startColor = ROLLOVER_END;
        endColor = ROLLOVER_START;
      } else if (m.isRollover()) {
        startColor = ROLLOVER_START;
        endColor = ROLLOVER_END;
      }
      g2.setPaint(new GradientPaint(ox, oy, startColor, ox, oy + h, endColor, true));
      g2.fill(area);
      g2.setPaint(DEFAULT_END);
      g2.draw(area);
      g2.dispose();
    }
  }

  @Override public int getIconWidth() {
    return Math.max(width, 100);
  }

  @Override public int getIconHeight() {
    return Math.max(height, 20);
  }
}

// https://community.oracle.com/thread/1395763 How can I use TextArea with Background Picture ?
// https://ateraimemo.com/Swing/CentredBackgroundBorder.html
class CentredBackgroundBorder implements Border {
  private final BufferedImage image;

  protected CentredBackgroundBorder(BufferedImage image) {
    this.image = image;
  }

  @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    int cx = (width - image.getWidth()) / 2;
    int cy = (height - image.getHeight()) / 2;
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    g2.drawRenderedImage(image, AffineTransform.getTranslateInstance(cx, cy));
    g2.dispose();
  }

  @Override public Insets getBorderInsets(Component c) {
    return new Insets(0, 0, 0, 0);
  }

  @Override public boolean isBorderOpaque() {
    return true;
  }
}

final class ImageUtils {
  private ImageUtils() {
    /* Singleton */
  }

  public static BufferedImage getFilteredImage(String path) {
    URL url = Thread.currentThread().getContextClassLoader().getResource(path);
    BufferedImage image = Optional.ofNullable(url).map(u -> {
      BufferedImage buf;
      try (InputStream s = u.openStream()) {
        buf = ImageIO.read(s);
      } catch (IOException ex) {
        buf = createMissingImage();
      }
      return buf;
    }).orElseGet(ImageUtils::createMissingImage);

    int w = image.getWidth();
    int h = image.getHeight();
    BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    byte[] b = new byte[256];
    for (int i = 0; i < b.length; i++) {
      b[i] = (byte) (i * .5);
    }
    BufferedImageOp op = new LookupOp(new ByteLookupTable(0, b), null);
    op.filter(image, dst);
    return dst;
  }

  public static BufferedImage createMissingImage() {
    Icon missingIcon = UIManager.getIcon("OptionPane.errorIcon");
    int w = missingIcon.getIconWidth();
    int h = missingIcon.getIconHeight();
    BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    Graphics2D g2 = bi.createGraphics();
    missingIcon.paintIcon(null, g2, 0, 0);
    g2.dispose();
    return bi;
  }

  public static TexturePaint createCheckerTexture() {
    int cs = 6;
    int sz = cs * cs;
    BufferedImage img = new BufferedImage(sz, sz, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setPaint(new Color(120, 120, 120));
    g2.fillRect(0, 0, sz, sz);
    g2.setPaint(new Color(200, 200, 200, 20));
    for (int i = 0; i * cs < sz; i++) {
      for (int j = 0; j * cs < sz; j++) {
        if ((i + j) % 2 == 0) {
          g2.fillRect(i * cs, j * cs, cs, cs);
        }
      }
    }
    g2.dispose();
    return new TexturePaint(img, new Rectangle(sz, sz));
  }
}
