// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1));
    add(createPanel(new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10))));
    add(createPanel(new ScrollableWrapPanel(new ScrollableWrapLayout(10, 10))));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createPanel(JPanel box) {
    List<ListItem> model = Arrays.asList(
        new ListItem("red", new ColorIcon(Color.RED)),
        new ListItem("green", new ColorIcon(Color.GREEN)),
        new ListItem("blue", new ColorIcon(Color.BLUE)),
        new ListItem("cyan", new ColorIcon(Color.CYAN)),
        new ListItem("darkGray", new ColorIcon(Color.DARK_GRAY)),
        new ListItem("gray", new ColorIcon(Color.GRAY)),
        new ListItem("lightGray", new ColorIcon(Color.LIGHT_GRAY)),
        new ListItem("magenta", new ColorIcon(Color.MAGENTA)),
        new ListItem("orange", new ColorIcon(Color.ORANGE)),
        new ListItem("pink", new ColorIcon(Color.PINK)),
        new ListItem("yellow", new ColorIcon(Color.YELLOW)),
        new ListItem("black", new ColorIcon(Color.BLACK)),
        new ListItem("white", new ColorIcon(Color.WHITE)));

    model.forEach(item -> {
      JButton button = new JButton(item.getIcon());
      JLabel label = new JLabel(item.getTitle(), SwingConstants.CENTER);
      JPanel p = new JPanel(new BorderLayout());
      p.add(button);
      p.add(label, BorderLayout.SOUTH);
      box.add(p);
    });
    return new JScrollPane(box);
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  public static void createAndShowGui() {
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

class ScrollableWrapPanel extends JPanel implements Scrollable {
  protected ScrollableWrapPanel(LayoutManager lmg) {
    super(lmg);
  }

  @Override public Dimension getPreferredScrollableViewportSize() {
    Container c = SwingUtilities.getUnwrappedParent(this);
    return c instanceof JViewport ? c.getSize() : super.getPreferredSize();
  }

  @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
    return 32;
  }

  @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
    return 32;
  }

  @Override public boolean getScrollableTracksViewportWidth() {
    return true;
  }

  @Override public boolean getScrollableTracksViewportHeight() {
    return false;
  }
}

class ScrollableWrapLayout extends FlowLayout {
  private final int minHorizontalGap;

  protected ScrollableWrapLayout(int hgap, int vgap) {
    super(LEADING, hgap, vgap);
    minHorizontalGap = hgap;
  }

  // Assuming all child components have the same preferred size, divide the
  // remaining space of the first row evenly among the n + 1 gaps
  // (including the left and right margins) of the n components in the row.
  private int getPreferredHorizontalGap(Container target, int width) {
    Insets insets = target.getInsets();
    int availableWidth = width - insets.left - insets.right;
    int usedWidth = minHorizontalGap;
    int columns = 0;
    // If all components fit in a single row, keep the minimum gap
    int gap = minHorizontalGap;
    for (Component c : target.getComponents()) {
      if (c.isVisible()) {
        int w = c.getPreferredSize().width;
        if (columns > 0 && usedWidth + w + minHorizontalGap > availableWidth) {
          // The components wrap, so expand the gaps of the first row
          int componentsWidth = usedWidth - minHorizontalGap * (columns + 1);
          gap = Math.max(minHorizontalGap, (availableWidth - componentsWidth) / (columns + 1));
          break;
        }
        usedWidth += w + minHorizontalGap;
        columns++;
      }
    }
    return gap;
  }

  @Override public void layoutContainer(Container target) {
    setHgap(getPreferredHorizontalGap(target, target.getWidth()));
    super.layoutContainer(target);
  }

  @SuppressWarnings("PMD.AvoidSynchronizedStatement")
  @Override public Dimension preferredLayoutSize(Container target) {
    synchronized (target.getTreeLock()) {
      Container parent = target.getParent();
      return parent instanceof JViewport
          ? getWrappedLayoutSize(target, parent.getWidth())
          : super.preferredLayoutSize(target);
    }
  }

  // Calculate the wrapped height for the viewport width in the same way as
  // FlowLayout#layoutContainer(...), instead of using the positions of the
  // previous layout, which are stale after resizing.
  private Dimension getWrappedLayoutSize(Container target, int width) {
    int hgap = getPreferredHorizontalGap(target, width);
    int vgap = getVgap();
    Insets insets = target.getInsets();
    int maxWidth = width - insets.left - insets.right - hgap * 2;
    int height = insets.top + insets.bottom + vgap;
    int x = 0;
    int rowHeight = 0;
    for (Component c : target.getComponents()) {
      if (c.isVisible()) {
        Dimension d = c.getPreferredSize();
        if (x > 0 && x + d.width > maxWidth) {
          height += rowHeight + vgap;
          x = 0;
          rowHeight = 0;
        }
        x += (x > 0 ? hgap : 0) + d.width;
        rowHeight = Math.max(rowHeight, d.height);
      }
    }
    if (rowHeight > 0) {
      height += rowHeight + vgap;
    }
    return new Dimension(width, height);
  }
}

class ListItem {
  private final Icon icon;
  private final String title;

  protected ListItem(String title, Icon icon) {
    this.title = title;
    this.icon = icon;
  }

  public Icon getIcon() {
    return icon;
  }

  public String getTitle() {
    return title;
  }
}

class ColorIcon implements Icon {
  private final Color color;

  protected ColorIcon(Color color) {
    this.color = color;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    g2.setPaint(color);
    g2.fillRect(0, 0, getIconWidth(), getIconHeight());
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 32;
  }

  @Override public int getIconHeight() {
    return 32;
  }
}
