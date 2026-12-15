// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicSeparatorUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    add(createVerticalBox(), BorderLayout.NORTH);
    add(createHorizontalBox(), BorderLayout.EAST);
    JMenuBar mb = new JMenuBar();
    mb.add(LookAndFeelUtils.createLookAndFeelMenu());
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(mb));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Box createVerticalBox() {
    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    box.add(Box.createVerticalStrut(10));
    box.add(new JSeparator(SwingConstants.HORIZONTAL));
    box.add(Box.createVerticalStrut(10));
    box.add(new JLabel("↑ Default JSeparator"));
    box.add(Box.createVerticalStrut(20));
    box.add(new GradientFadeOutSeparator(SwingConstants.HORIZONTAL));
    box.add(Box.createVerticalStrut(10));
    box.add(new JLabel("↑ GradientFadeOutSeparator"));
    box.add(Box.createVerticalStrut(10));
    return box;
  }

  private static Box createHorizontalBox() {
    Box box = Box.createHorizontalBox();
    box.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    box.add(Box.createHorizontalStrut(10));
    box.add(new JSeparator(SwingConstants.VERTICAL));
    box.add(Box.createHorizontalStrut(10));
    box.add(new GradientFadeOutSeparator(SwingConstants.VERTICAL));
    box.add(Box.createHorizontalStrut(10));
    return box;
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

class GradientFadeOutSeparator extends JSeparator {
  protected GradientFadeOutSeparator(int orientation) {
    super(orientation);
  }

  @Override public void updateUI() {
    super.updateUI();
    setUI(GradientSeparatorUI.createUI(this));
  }
}

class GradientSeparatorUI extends BasicSeparatorUI {
  private Color background;
  private Color shadow;
  private Color highlight;

  public static ComponentUI createUI(JComponent c) {
    return new GradientSeparatorUI();
  }

  private void updateColors(Component c) {
    Color bgc = c.getBackground();
    Color panelBg = UIManager.getColor("Panel.background");
    background = panelBg instanceof ColorUIResource ? panelBg : bgc;
    Color shadowColor = UIManager.getColor("Separator.shadow");
    shadow = shadowColor instanceof ColorUIResource ? shadowColor : bgc.darker();
    Color highlightColor = UIManager.getColor("Separator.highlight");
    highlight = highlightColor instanceof ColorUIResource ? highlightColor : bgc.brighter();
  }

  @Override public void installUI(JComponent c) {
    super.installUI(c);
    updateColors(c);
  }

  @Override public void paint(Graphics g, JComponent c) {
    // Paint inside the border insets
    Rectangle r = SwingUtilities.calculateInnerArea(c, null);
    // RadialGradientPaint throws an IllegalArgumentException if the radius is not positive
    if (c instanceof JSeparator && !r.isEmpty()) {
      Graphics2D g2 = (Graphics2D) g.create();
      Paint shadowPaint = createFadeOutPaint(r, shadow);
      Paint highlightPaint = createFadeOutPaint(r, highlight);
      if (((JSeparator) c).getOrientation() == SwingConstants.HORIZONTAL) {
        g2.setPaint(shadowPaint);
        g2.fillRect(r.x, r.y, r.width, 1);
        g2.setPaint(highlightPaint);
        g2.fillRect(r.x, r.y + 1, r.width, 1);
      } else {
        g2.setPaint(shadowPaint);
        g2.fillRect(r.x, r.y, 1, r.height);
        g2.setPaint(highlightPaint);
        g2.fillRect(r.x + 1, r.y, 1, r.height);
      }
      g2.dispose();
    }
  }

  private Paint createFadeOutPaint(Rectangle r, Color color) {
    Point2D center = new Point2D.Double(r.getCenterX(), r.getCenterY());
    // The radius is the full length of the line, so both ends are at the fraction 0.5
    float radius = Math.max(r.width, r.height);
    // Same as {0f, .1f, .6f, 1f} with {color, color, background, background}
    float[] fractions = {.1f, .6f};
    Color[] colors = {color, background};
    return new RadialGradientPaint(center, radius, fractions, colors);
  }

  @Override public Dimension getPreferredSize(JComponent c) {
    // BasicSeparatorUI ignores the border insets, so the line would be hidden by a Border
    Dimension d = super.getPreferredSize(c);
    Insets i = c.getInsets();
    d.width += i.left + i.right;
    d.height += i.top + i.bottom;
    return d;
  }
}

final class LookAndFeelUtils {
  private static String lookAndFeel = UIManager.getLookAndFeel().getClass().getName();

  private LookAndFeelUtils() {
    /* Singleton */
  }

  public static JMenu createLookAndFeelMenu() {
    JMenu menu = new JMenu("LookAndFeel");
    ButtonGroup buttonGroup = new ButtonGroup();
    for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
      AbstractButton b = createButton(info);
      initLookAndFeelAction(info, b);
      menu.add(b);
      buttonGroup.add(b);
    }
    return menu;
  }

  private static AbstractButton createButton(UIManager.LookAndFeelInfo info) {
    boolean selected = info.getClassName().equals(lookAndFeel);
    return new JRadioButtonMenuItem(info.getName(), selected);
  }

  public static void initLookAndFeelAction(UIManager.LookAndFeelInfo info, AbstractButton b) {
    String cmd = info.getClassName();
    b.setText(info.getName());
    b.setActionCommand(cmd);
    b.setHideActionText(true);
    b.addActionListener(e -> setLookAndFeel(cmd));
  }

  private static void setLookAndFeel(String newLookAndFeel) {
    String oldLookAndFeel = lookAndFeel;
    if (!oldLookAndFeel.equals(newLookAndFeel)) {
      try {
        UIManager.setLookAndFeel(newLookAndFeel);
        lookAndFeel = newLookAndFeel;
      } catch (UnsupportedLookAndFeelException ignored) {
        Toolkit.getDefaultToolkit().beep();
      } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
        Logger.getGlobal().severe(ex::getMessage);
        return;
      }
      updateLookAndFeel();
      // firePropertyChange("lookAndFeel", oldLookAndFeel, newLookAndFeel);
    }
  }

  private static void updateLookAndFeel() {
    for (Window window : Window.getWindows()) {
      SwingUtilities.updateComponentTreeUI(window);
    }
  }
}
