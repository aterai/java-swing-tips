// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    String text = "012345678901234567890123456789012345678901234567890123456789";
    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    box.add(createTitledPanel("default JLabel ellipsis", new JLabel(text)));
    box.add(Box.createVerticalStrut(5));
    box.add(createTitledPanel("html JLabel fade out", new FadeOutLabel("<html>" + text)));
    box.add(Box.createVerticalStrut(5));
    box.add(createTitledPanel("JLabel TextLayout fade out", new TextOverflowFadeLabel(text)));
    box.add(Box.createVerticalStrut(5));
    box.add(createTitledPanel("JLabel BufferedImage fade out", new FadingOutLabel(text)));
    box.add(Box.createVerticalGlue());
    add(box, BorderLayout.NORTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createTitledPanel(String title, Component c) {
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    p.add(c);
    return p;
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

class FadeOutLabel extends JLabel {
  private static final int LENGTH = 20;

  protected FadeOutLabel(String text) {
    super(text);
  }

  @Override protected void paintComponent(Graphics g) {
    Rectangle r = SwingUtilities.calculateInnerArea(this, null);
    r.width -= LENGTH;

    Graphics2D g2 = (Graphics2D) g.create();
    g2.setFont(g.getFont());
    g2.setClip(r);
    g2.setComposite(AlphaComposite.SrcOver.derive(.99f));
    super.paintComponent(g2);

    // The fade-out area starts at the right edge of the opaque area (not at x = width)
    int fadeX = r.x + r.width;
    r.width = 1;
    for (int i = 0; i < LENGTH; i++) {
      r.x = fadeX + i;
      float alpha = Math.max(0f, 1f - (i + 1) / (float) LENGTH);
      g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
      g2.setClip(r);
      super.paintComponent(g2);
    }
    g2.dispose();
  }
}

class TextOverflowFadeLabel extends JLabel {
  private static final int LENGTH = 20;

  protected TextOverflowFadeLabel(String text) {
    super(text);
  }

  @Override protected void paintComponent(Graphics g) {
    String text = getText();
    if (text == null || text.isEmpty()) {
      // TextLayout throws IllegalArgumentException for an empty string
      super.paintComponent(g);
      return;
    }
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setFont(g.getFont());
    g2.setPaint(getForeground());

    FontRenderContext frc = g2.getFontRenderContext();
    TextLayout tl = new TextLayout(text, getFont(), frc);
    int baseline = getBaseline(getWidth(), getHeight());
    Rectangle r = SwingUtilities.calculateInnerArea(this, null);
    r.width -= LENGTH;
    int textX = r.x;
    g2.setClip(r);
    tl.draw(g2, textX, baseline);

    // The fade-out area starts at the right edge of the opaque area (not at x = width)
    int fadeX = r.x + r.width;
    r.width = 1;
    for (int i = 0; i < LENGTH; i++) {
      r.x = fadeX + i;
      float alpha = Math.max(0f, 1f - (i + 1) / (float) LENGTH);
      g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
      g2.setClip(r);
      tl.draw(g2, textX, baseline);
    }
    g2.dispose();
  }
}

class FadingOutLabel extends JLabel {
  private static final int LENGTH = 20;
  private final Dimension dim = new Dimension();
  private transient Image buffer;

  protected FadingOutLabel(String text) {
    super(text);
  }

  @Override protected void paintComponent(Graphics g) {
    // super.paintComponent(g);
    int w = getWidth();
    int h = getHeight();
    String text = getText();
    if (w <= 0 || h <= 0 || text == null || text.isEmpty()) {
      // BufferedImage requires a positive size and TextLayout a non-empty string
      return;
    }
    if (Objects.isNull(buffer) || dim.width != w || dim.height != h) {
      dim.setSize(w, h);
      buffer = updateImage(dim, text);
    }
    g.drawImage(buffer, 0, 0, this);
  }

  private BufferedImage updateImage(Dimension d, String text) {
    BufferedImage img = new BufferedImage(d.width, d.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setFont(getFont());
    g2.setPaint(getForeground());
    FontRenderContext frc = g2.getFontRenderContext();
    TextLayout tl = new TextLayout(text, getFont(), frc);
    int baseline = getBaseline(d.width, d.height);
    Insets i = getInsets();
    tl.draw(g2, i.left, baseline);
    g2.dispose();

    // Fade out the LENGTH pixels at the right edge of the inner area,
    // clamped to the image bounds so that a narrow label does not overflow
    int innerRight = Math.max(0, d.width - i.right);
    int spx = Math.max(0, innerRight - LENGTH);
    int fadeWidth = innerRight - spx;
    for (int x = 0; x < fadeWidth; x++) {
      float factor = 1f - x / (float) LENGTH;
      for (int y = 0; y < d.height; y++) {
        int argb = img.getRGB(spx + x, y);
        int rgb = argb & 0x00_FF_FF_FF;
        int a = (argb >> 24) & 0xFF;
        img.setRGB(spx + x, y, (Math.round(a * factor) << 24) | rgb);
      }
    }
    return img;
  }
}
