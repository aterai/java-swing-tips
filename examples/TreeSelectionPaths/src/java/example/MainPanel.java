// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Collections;
import java.util.Enumeration;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(1, 2, 5, 5));
    JTree tree = new JTree();
    // Prevent the node being expanded from being expanded again
    // when its children are selected in treeWillExpand(...)
    tree.setExpandsSelectedPaths(false);
    tree.addTreeWillExpandListener(new TreeSelectExpandListener());
    add(new JScrollPane(new JTree()));
    add(new JScrollPane(tree));
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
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

class TreeSelectExpandListener implements TreeWillExpandListener {
  @Override public void treeWillExpand(TreeExpansionEvent e) {
    JTree tree = (JTree) e.getSource();
    TreePath path = e.getPath();
    Object node = path.getLastPathComponent();
    if (node instanceof TreeNode && tree.isPathSelected(path)) {
      TreePath anchor = tree.getAnchorSelectionPath();
      TreePath lead = tree.getLeadSelectionPath();
      TreePath[] paths = Collections.list((Enumeration<?>) ((TreeNode) node).children())
          .stream()
          .map(path::pathByAddingChild)
          .toArray(TreePath[]::new);
      tree.addSelectionPaths(paths);
      // addSelectionPaths(...) moves the anchor and lead to the last child
      tree.setAnchorSelectionPath(anchor);
      tree.setLeadSelectionPath(lead);
    }
  }

  @Override public void treeWillCollapse(TreeExpansionEvent e) {
    /* do nothing */
  }
}
