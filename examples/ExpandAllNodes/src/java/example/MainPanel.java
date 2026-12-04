// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTree tree = new JTree();

    JButton expandButtonA = new JButton("expand A");
    expandButtonA.addActionListener(e -> expandAll(tree));

    JButton collapseButtonA = new JButton("collapse A");
    collapseButtonA.addActionListener(e -> collapseAll(tree));

    JButton expandButtonB = new JButton("expand B");
    expandButtonB.addActionListener(e -> visitAll(tree, getRootPath(tree), true));

    JButton collapseButtonB = new JButton("collapse B");
    collapseButtonB.addActionListener(e -> visitAll(tree, getRootPath(tree), false));

    JPanel buttons = new JPanel(new GridLayout(0, 1, 2, 2));
    Stream.of(expandButtonA, collapseButtonA, expandButtonB, collapseButtonB)
        .forEach(buttons::add);

    JPanel panel = new JPanel(new BorderLayout());
    panel.add(buttons, BorderLayout.NORTH);
    add(panel, BorderLayout.EAST);
    add(new JScrollPane(tree));
    setPreferredSize(new Dimension(320, 240));
  }

  private static TreePath getRootPath(JTree tree) {
    return new TreePath(tree.getModel().getRoot());
  }

  // Expanding or Collapsing All Nodes in a JTree Component (Java Developers Almanac Example)
  // http://www.exampledepot.com/egs/javax.swing.tree/ExpandAll.html
  public static void visitAll(JTree tree, TreePath parent, boolean expand) {
    TreeNode node = (TreeNode) parent.getLastPathComponent();
    // A leaf node can be neither expanded nor collapsed, so stop the recursion here
    if (node.isLeaf()) {
      return;
    }
    // Index-based access avoids the raw Enumeration cast needed for Java 8 compatibility
    for (int i = 0; i < node.getChildCount(); i++) {
      visitAll(tree, parent.pathByAddingChild(node.getChildAt(i)), expand);
    }
    if (expand) {
      tree.expandPath(parent);
    } else {
      tree.collapsePath(parent);
    }
  }

  // Expand or collapse a JTree - Real's Java How-to
  // https://www.rgagnon.com/javadetails/java-0210.html
  public static void expandAll(JTree tree) {
    // getRowCount() increases as rows are expanded, so it must be re-evaluated on every iteration
    for (int row = 0; row < tree.getRowCount(); row++) {
      tree.expandRow(row);
    }
  }

  public static void collapseAll(JTree tree) {
    // Collapse from the bottom so that the indices of the remaining rows are not shifted
    for (int row = tree.getRowCount() - 1; row >= 0; row--) {
      tree.collapseRow(row);
    }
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
