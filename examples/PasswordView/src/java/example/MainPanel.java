// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.text.Element;
import javax.swing.text.PasswordView;
import javax.swing.text.View;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1));
    JPasswordField pf1 = new JPasswordField();
    pf1.setEchoChar('★'); // U+2605

    JPasswordField pf2 = new JPasswordField() {
      @Override public void updateUI() {
        super.updateUI();
        setUI(IconPasswordFieldUI.createUI(this));
      }
    };

    add(createTitledPanel("setEchoChar('★')", pf1));
    add(createTitledPanel("drawEchoCharacter", pf2));
    setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createTitledPanel(String title, Component cmp) {
    JPanel p = new JPanel(new GridBagLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    GridBagConstraints c = new GridBagConstraints();
    c.weightx = 1d;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.insets = new Insets(5, 5, 5, 5);
    p.add(cmp, c);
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
    frame.setResizable(false);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

class IconPasswordFieldUI extends BasicPasswordFieldUI {
  private static final Icon ICON = new StarIcon();

  public static IconPasswordFieldUI createUI(JPasswordField c) {
    c.setEchoChar('■'); // U+25A0: As wide as a CJK character cell (full width)
    return new IconPasswordFieldUI();
  }

  @Override public View create(Element elem) {
    return new IconPasswordView(elem);
  }

  private static final class IconPasswordView extends PasswordView {
    private IconPasswordView(Element element) {
      super(element);
    }

    // PasswordView#drawEchoCharacter(Graphics, int, int, char) is kept for Java 8 compatibility
    // Java 9: drawEchoCharacter(Graphics2D, float, float, char)
    @SuppressWarnings("deprecation")
    @Override protected int drawEchoCharacter(Graphics g, int x, int y, char c) {
      // PasswordView computes the caret position and the hit test from
      // FontMetrics#charWidth(echoChar), so the icon is centered in that cell
      // and the returned advance must be the same width.
      FontMetrics fm = g.getFontMetrics();
      int w = fm.charWidth(c);
      int ix = x + (w - ICON.getIconWidth()) / 2;
      int iy = y - fm.getAscent() + (fm.getHeight() - ICON.getIconHeight()) / 2;
      ICON.paintIcon(null, g, ix, iy);
      return x + w;
    }
  }
}

class StarIcon implements Icon {
  private final Shape star = createStar(6, 3, 8);
  private final Rectangle bounds = star.getBounds();

  private static Shape createStar(int r1, int r2, int vertexCount) {
    double outerRadius = Math.max(r1, r2);
    double innerRadius = Math.min(r1, r2);
    double step = Math.PI / vertexCount;
    Path2D p = new Path2D.Double();
    p.moveTo(outerRadius, 0d);
    for (int i = 1; i < vertexCount * 2; i++) {
      double r = i % 2 == 0 ? outerRadius : innerRadius;
      double angle = step * i;
      p.lineTo(r * Math.cos(angle), r * Math.sin(angle));
    }
    p.closePath();
    // Point the first vertex upward and move the center to (outerRadius, outerRadius)
    AffineTransform at = AffineTransform.getTranslateInstance(outerRadius, outerRadius);
    at.rotate(-Math.PI / 2d);
    return at.createTransformedShape(p);
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setPaint(Color.PINK);
    g2.fill(star);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return bounds.width;
  }

  @Override public int getIconHeight() {
    return bounds.height;
  }
}
