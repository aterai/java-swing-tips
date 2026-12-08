// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.net.URL;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(4, 1, 5, 5));
    ClassLoader cl = Thread.currentThread().getContextClassLoader();
    URL url = cl.getResource("example/16x16.png");
    Icon icon;
    String path;
    if (Objects.nonNull(url)) {
      path = url.toString();
      icon = new ImageIcon(url);
    } else {
      path = "html.missingImage";
      icon = UIManager.getIcon(path);
    }

    String title1 = String.format("<html><img src='%s' />test", path);
    add(createComponent(title1, BorderFactory.createTitledBorder(title1)));

    String img = String.format("<img src='%s' />", path);
    String tr = String.format("<tr><td>%s</td><td>test</td></tr>", img);
    String title2 = String.format("<html><table cellpadding='0'>%s</table>", tr);
    add(createComponent(title2, BorderFactory.createTitledBorder(title2)));

    // Leading spaces in the title make room for the icon painted at a fixed position
    add(createComponent("TitledBorder#paintBorder(...)", new TitledBorder("  test") {
      @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        super.paintBorder(c, g, x, y, width, height);
        icon.paintIcon(c, g, x + 5, y);
      }
    }));

    JLabel label = new JLabel("test", icon, SwingConstants.LEADING);
    Border border = new ComponentTitledBorder(label, UIManager.getBorder("TitledBorder.border"));
    add(createComponent("ComponentTitledBorder", border));

    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createComponent(String text, Border border) {
    JLabel label = new JLabel();
    // Show the HTML title string as plain text
    label.putClientProperty("html.disable", true);
    label.setText(text);
    // Set the border on a wrapper panel: since JDK-8349111 (JDK 11.0.28, 17.0.16, 21.0.8,
    // 24.0.2, 25 and later), TitledBorder copies the "html.disable" client property
    // of the bordered component to its title label
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(border);
    panel.add(label);
    return panel;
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

class ComponentTitledBorder implements Border {
  private static final int OFFSET = 5;
  private final Component comp;
  private final Border border;

  protected ComponentTitledBorder(Component comp, Border border) {
    this.comp = comp;
    this.border = border;
    if (comp instanceof JComponent) {
      ((JComponent) comp).setOpaque(true);
    }
  }

  @Override public boolean isBorderOpaque() {
    return true;
  }

  @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    if (c instanceof Container) {
      Insets borderInsets = border.getBorderInsets(c);
      Insets insets = getBorderInsets(c);
      // Center the inner border line vertically on the title component
      int offsetY = (insets.top - borderInsets.top) / 2;
      border.paintBorder(c, g, x, y + offsetY, width, height - offsetY);
      Dimension size = comp.getPreferredSize();
      Rectangle rect = new Rectangle(x + OFFSET, y, size.width, size.height);
      // SwingUtilities#paintComponent(...) also sets the bounds of the component
      SwingUtilities.paintComponent(g, comp, (Container) c, rect);
    }
  }

  @Override public Insets getBorderInsets(Component c) {
    Dimension size = comp.getPreferredSize();
    Insets i = border.getBorderInsets(c);
    // Return a new Insets instead of modifying the one returned by the inner border
    return new Insets(Math.max(i.top, size.height), i.left, i.bottom, i.right);
  }
}
