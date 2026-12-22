// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeCellRenderer;
import javax.swing.tree.TreeModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTree tree1 = new JTree(makeModel()) {
      @Override public boolean getScrollableTracksViewportWidth() {
        return true;
      }

      @Override public void updateUI() {
        super.updateUI();
        setCellRenderer(new TableOfContentsTreeCellRenderer());
        setBorder(BorderFactory.createTitledBorder("TreeCellRenderer"));
      }
    };
    tree1.setRootVisible(false);
    // TEST: tree1.setRowHeight(40);

    JTree tree2 = new TableOfContentsTree(makeModel());
    tree2.setRootVisible(false);
    // tree2.setLargeModel(false);
    // TEST: tree2.setRowHeight(40);

    JScrollPane s1 = new JScrollPane(tree1);
    JScrollPane s2 = new JScrollPane(tree2);
    JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, s1, s2);
    split.setResizeWeight(.5);
    add(split);
    setPreferredSize(new Dimension(320, 240));
  }

  private static DefaultTreeModel makeModel() {
    DefaultMutableTreeNode root = new DefaultMutableTreeNode("root");
    root.add(makeTreeNode("1. Introduction", 1));

    DefaultMutableTreeNode s1 = makeTreeNode("2. Chapter", 1);
    s1.add(makeTreeNode("2.1. Section", 2));
    s1.add(makeTreeNode("2.2. Section", 4));
    s1.add(makeTreeNode("2.3. Section", 8));
    root.add(s1);

    DefaultMutableTreeNode s2 = makeTreeNode("3. Chapter", 10);
    s2.add(makeTreeNode("ddd", 12));
    s2.add(makeTreeNode("eee", 24));
    s2.add(makeTreeNode("fff", 38));
    root.add(s2);

    return new DefaultTreeModel(root);
  }

  private static DefaultMutableTreeNode makeTreeNode(String title, int page) {
    return new DefaultMutableTreeNode(new TableOfContents(title, page));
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

class TableOfContents {
  private final String title;
  private final int page;

  protected TableOfContents(String title, int page) {
    this.title = title;
    this.page = page;
  }

  // public String getTitle() {
  //   return title;
  // }

  public int getPage() {
    return page;
  }

  @Override public String toString() {
    return title;
  }
}

class TableOfContentsTreeCellRenderer extends DefaultTreeCellRenderer {
  public static final BasicStroke LEADER = new BasicStroke(
      1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[] {1f}, 0f);
  private int pageNumber = -1;
  private int baseline;
  private int leaderStart;
  // The following x coordinates are in the JTree coordinate system
  private int leaderEnd;
  private int rightEdge;
  private boolean isSynth;
  private final JPanel renderer = new JPanel(new BorderLayout()) {
    @Override protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      if (pageNumber >= 0) {
        Color color = isSynth ? getForeground() : getTextNonSelectionColor();
        drawLeader(g, getX(), color);
      }
    }

    @Override public Dimension getPreferredSize() {
      Dimension d = super.getPreferredSize();
      d.width = Short.MAX_VALUE;
      return d;
    }
  };

  // The renderer panel is placed at the node location (offsetX), so convert
  // the x coordinates from the JTree coordinate system to the panel's one
  private void drawLeader(Graphics g, int offsetX, Color color) {
    String str = Integer.toString(pageNumber);
    int right = rightEdge - offsetX;
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setColor(color);
    g2.drawString(str, right - g2.getFontMetrics().stringWidth(str), baseline);
    g2.setStroke(LEADER);
    g2.drawLine(leaderStart, baseline, leaderEnd - offsetX, baseline);
    g2.dispose();
  }

  @Override public void updateUI() {
    super.updateUI();
    isSynth = getUI().getClass().getName().contains("Synth");
    if (isSynth) {
      // System.out.println("XXX: FocusBorder bug?, JDK 1.7.0, Nimbus start LnF");
      setBackgroundSelectionColor(new Color(0x0, true));
    }
  }

  @Override public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
    Component c = super.getTreeCellRendererComponent(
        tree, value, selected, expanded, leaf, row, hasFocus);
    return Optional.ofNullable(value)
        .filter(DefaultMutableTreeNode.class::isInstance)
        .map(DefaultMutableTreeNode.class::cast)
        .map(DefaultMutableTreeNode::getUserObject)
        .filter(TableOfContents.class::isInstance)
        .map(TableOfContents.class::cast)
        .map(toc -> {
          pageNumber = toc.getPage();
          return getRendererComponent(tree, c);
        })
        .orElseGet(() -> {
          pageNumber = -1;
          return c;
        });
  }

  private Component getRendererComponent(JTree tree, Component c) {
    renderer.removeAll();
    renderer.add(c, BorderLayout.WEST);
    // Use the same font as the node to measure and draw the page number
    renderer.setFont(c.getFont());
    if (isSynth) {
      renderer.setForeground(c.getForeground());
    }
    int gap = c instanceof JLabel ? ((JLabel) c).getIconTextGap() : 0;
    Dimension d = c.getPreferredSize();
    d.height = tree.isFixedRowHeight() ? tree.getRowHeight() : d.height;
    baseline = c.getBaseline(d.width, d.height);
    leaderStart = d.width + gap;
    // Exclude the tree insets (e.g. TitledBorder) so that the page number
    // does not overlap the border
    rightEdge = tree.getWidth() - tree.getInsets().right - gap;
    int pageNumMaxWidth = c.getFontMetrics(c.getFont()).stringWidth("000");
    leaderEnd = rightEdge - pageNumMaxWidth - gap;
    renderer.setOpaque(false);
    return renderer;
  }

  // @Override public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
  //   Component c = super.getTreeCellRendererComponent(
  //       tree, value, selected, expanded, leaf, row, hasFocus);
  //   if (value instanceof DefaultMutableTreeNode && c instanceof JLabel) {
  //     JLabel l = (JLabel) c;
  //     DefaultMutableTreeNode n = (DefaultMutableTreeNode) value;
  //     Object o = n.getUserObject();
  //     if (o instanceof TableOfContents) {
  //       TableOfContents toc = (TableOfContents) o;
  //       int gap = l.getIconTextGap();
  //       Dimension d = l.getPreferredSize();
  //       Insets ins = tree.getInsets();
  //
  //       p.removeAll();
  //       p.add(l, BorderLayout.WEST);
  //       if (isSynth) {
  //         p.setForeground(l.getForeground());
  //       }
  //
  //       pnPt.setLocation(tree.getWidth() - gap, l.getBaseline(d.width, d.height));
  //       pn = toc.page;
  //       rxs = d.width + gap;
  //       rxe = tree.getWidth() - ins.right - gap;
  //
  //       p.setOpaque(false);
  //       return p;
  //     }
  //   }
  //   pn = -1;
  //   return c;
  // }
}

// // TEST:
// class ShortTableOfContentsTreeCellRenderer extends DefaultTreeCellRenderer {
//   protected static final String READER = "... ";
//   protected final Point pt = new Point();
//   protected String pn;
//   protected boolean isSynth;
//   protected final JPanel p = new JPanel(new BorderLayout()) {
//     @Override protected void paintComponent(Graphics g) {
//       super.paintComponent(g);
//       if (pn != null) {
//         g.setColor(isSynth ? getForeground() : getTextNonSelectionColor());
//         g.drawString(pn, pt.x - getX(), pt.y);
//       }
//     }
//
//     @Override public Dimension getPreferredSize() {
//       Dimension d = super.getPreferredSize();
//       d.width = Short.MAX_VALUE;
//       return d;
//     }
//   };
//
//   @Override public void updateUI() {
//     super.updateUI();
//     isSynth = getUI().getClass().getName().contains("Synth");
//     if (isSynth) {
//       // System.out.println("XXX: FocusBorder bug?, JDK 1.7.0, Nimbus start LnF");
//       setBackgroundSelectionColor(new Color(0x0, true));
//     }
//   }
//
//   @Override public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
//     Component c = super.getTreeCellRendererComponent(
//         tree, value, selected, expanded, leaf, row, hasFocus);
//     if (value instanceof DefaultMutableTreeNode && c instanceof JLabel) {
//       JLabel l = (JLabel) c;
//       DefaultMutableTreeNode n = (DefaultMutableTreeNode) value;
//       Object o = n.getUserObject();
//       if (o instanceof TableOfContents) {
//         TableOfContents toc = (TableOfContents) o;
//         FontMetrics metrics = l.getFontMetrics(l.getFont());
//         int gap = l.getIconTextGap();
//
//         p.removeAll();
//         p.add(l, BorderLayout.WEST);
//         if (isSynth) {
//           p.setForeground(l.getForeground());
//         }
//
//         pn = String.format("%s%3d", READER, toc.page);
//         pt.x = tree.getWidth() - metrics.stringWidth(pn) - gap;
//         pt.y = (l.getIcon().getIconHeight() + metrics.getAscent()) / 2;
//         p.setOpaque(false);
//
//         return p;
//       }
//     }
//     pn = null;
//     return c;
//   }
// }

class TableOfContentsTree extends JTree {
  protected static final BasicStroke LEADER = new BasicStroke(
      1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[] {1f}, 0f);
  private boolean isSynth;

  protected TableOfContentsTree(TreeModel model) {
    super(model);
  }

  @Override public void updateUI() {
    super.updateUI();
    setBorder(BorderFactory.createTitledBorder("JTree#paintComponent(...)"));
    isSynth = getUI().getClass().getName().contains("Synth");
  }

  //  protected Rectangle getVisibleRowsRect() {
  //    Insets i = getInsets();
  //    Rectangle visRect = getVisibleRect();
  //    //if (visRect.width == 0 && visRect.height == 0 && getVisibleRowCount() > 0) {
  //    if (visRect.isEmpty() && getVisibleRowCount() > 0) {
  //      // The tree doesn't have a valid bounds yet. Calculate
  //      // based on visible row count.
  //      visRect.width = 1;
  //      visRect.height = getRowHeight() * getVisibleRowCount();
  //    } else {
  //      visRect.x -= i.left;
  //      visRect.y -= i.top;
  //    }
  //    // we should consider a non-visible area above
  //    Class<JScrollPane> clz = JScrollPane.class;
  //    Optional.ofNullable(SwingUtilities.getAncestorOfClass(clz, this))
  //        .filter(clz::isInstance).map(clz::cast)
  //        .map(JScrollPane::getHorizontalScrollBar)
  //        .filter(JScrollBar::isVisible)
  //        .ifPresent(bar -> {
  //          int height = bar.getHeight();
  //          visRect.y -= height;
  //          visRect.height += height;
  //        });
  //    // Container container = SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
  //    // if (container instanceof JScrollPane) {
  //    //   JScrollPane pane = (JScrollPane) container;
  //    //   JScrollBar bar = pane.getHorizontalScrollBar();
  //    //   if (bar != null && bar.isVisible()) {
  //    //     int height = bar.getHeight();
  //    //     visRect.y -= height;
  //    //     visRect.height += height;
  //    //   }
  //    // }
  //    return visRect;
  //  }

  @Override protected void paintComponent(Graphics g) {
    // Clear the whole area, since the leaders and page numbers are drawn
    // outside the node bounds
    g.setColor(getBackground());
    g.fillRect(0, 0, getWidth(), getHeight());
    super.paintComponent(g);
    Rectangle rect = getVisibleRect();
    // Only the rows within the visible area need to be painted
    int firstRow = getClosestRowForLocation(rect.x, rect.y);
    int lastRow = getClosestRowForLocation(rect.x, rect.y + rect.height - 1);
    if (firstRow < 0) {
      return;
    }
    Graphics2D g2 = (Graphics2D) g.create();
    int pageNumMaxWidth = g2.getFontMetrics().stringWidth("000");
    int maxX = (int) SwingUtilities.calculateInnerArea(this, null).getMaxX();
    for (int i = firstRow; i <= lastRow; i++) {
      Rectangle r = getRowBounds(i);
      if (rect.intersects(r)) {
        drawLeader(g2, pageNumMaxWidth, maxX, r, i);
      }
    }
    g2.dispose();
  }

  private void drawLeader(Graphics2D g2, int pageNumMaxWidth, int maxX, Rectangle r, int row) {
    Object node = getPathForRow(row).getLastPathComponent();
    Object o = node instanceof DefaultMutableTreeNode
        ? ((DefaultMutableTreeNode) node).getUserObject() : null;
    TreeCellRenderer tcr = getCellRenderer();
    if (o instanceof TableOfContents && tcr instanceof Component) {
      String pageNumber = Integer.toString(((TableOfContents) o).getPage());
      g2.setPaint(getPageNumberColor(row, tcr));

      int x1 = maxX - g2.getFontMetrics().stringWidth(pageNumber);
      // int y = (int) (.5 + r.y + (r.height + fm.getAscent()) * .5);
      int y = r.y + ((Component) tcr).getBaseline(r.width, r.height);
      g2.drawString(pageNumber, x1, y);

      int gap = 5;
      int x2 = maxX - pageNumMaxWidth;
      Stroke s = g2.getStroke();
      g2.setStroke(LEADER);
      g2.drawLine(r.x + r.width + gap, y, x2 - gap, y);
      g2.setStroke(s);
    }
  }

  private Paint getPageNumberColor(int row, TreeCellRenderer renderer) {
    Paint paint;
    if (isSynth && isRowSelected(row) && renderer instanceof DefaultTreeCellRenderer) {
      paint = ((DefaultTreeCellRenderer) renderer).getTextSelectionColor();
    } else {
      paint = getForeground();
    }
    return paint;
  }
}
