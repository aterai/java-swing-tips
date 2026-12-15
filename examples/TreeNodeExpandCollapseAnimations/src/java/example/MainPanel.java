// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.ExpandVetoException;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public final class MainPanel extends JPanel {
  private static final int START_HEIGHT = 8;
  private static final int END_HEIGHT = 16;
  private static final int DELAY = 10;

  private MainPanel() {
    super(new GridLayout(1, 2));
    JTree tree = new JTree() {
      @Override public void updateUI() {
        super.updateUI();
        setRowHeight(-1);
        setCellRenderer(new HeightTreeCellRenderer());
      }
    };
    TreeModel model = tree.getModel();
    DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
    // Java 9: Collections.list(root.breadthFirstEnumeration()).stream()
    Collections.list((Enumeration<?>) root.breadthFirstEnumeration())
        .stream()
        .filter(DefaultMutableTreeNode.class::isInstance)
        .map(DefaultMutableTreeNode.class::cast)
        .forEach(n -> n.setUserObject(createUserObject(n, END_HEIGHT)));
    tree.addTreeWillExpandListener(new AnimatedTreeWillExpandListener());
    add(createTitledPanel("Default", new JScrollPane(new JTree())));
    add(createTitledPanel("Expand/Collapse Animations", new JScrollPane(tree)));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Object createUserObject(DefaultMutableTreeNode node, int height) {
    String title = Objects.toString(node.getUserObject());
    return new SizeNode(title, height);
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

  private static final class AnimatedTreeWillExpandListener implements TreeWillExpandListener {
    // Running animations, keyed by the path of the parent node
    private final Map<TreePath, Timer> timers = new ConcurrentHashMap<>();

    @Override public void treeWillExpand(TreeExpansionEvent e) {
      TreePath path = e.getPath();
      stopAnimation(path);
      List<DefaultMutableTreeNode> children = getChildNodes(path);
      // The children are not visible yet, so there is no need to notify the TreeModel
      children.forEach(n -> n.setUserObject(createUserObject(n, START_HEIGHT)));
      startExpandAnimation((JTree) e.getSource(), path, children);
    }

    @Override public void treeWillCollapse(TreeExpansionEvent e) throws ExpandVetoException {
      TreePath path = e.getPath();
      // If an animation is still running, cancel it and collapse the node immediately
      boolean animating = stopAnimation(path);
      List<DefaultMutableTreeNode> children = getChildNodes(path);
      if (!animating && children.stream().anyMatch(AnimatedTreeWillExpandListener::isFullHeight)) {
        startCollapseAnimation((JTree) e.getSource(), path, children);
        throw new ExpandVetoException(e);
      }
    }

    private void startExpandAnimation(
        JTree tree, TreePath path, List<DefaultMutableTreeNode> children) {
      AtomicInteger height = new AtomicInteger(START_HEIGHT);
      startAnimation(path, e -> {
        int h = height.incrementAndGet();
        updateNodeHeight(tree.getModel(), children, h);
        if (h >= END_HEIGHT) {
          stopAnimation(path);
        }
      });
    }

    private void startCollapseAnimation(
        JTree tree, TreePath path, List<DefaultMutableTreeNode> children) {
      AtomicInteger height = new AtomicInteger(END_HEIGHT);
      startAnimation(path, e -> {
        int h = height.decrementAndGet();
        updateNodeHeight(tree.getModel(), children, h);
        if (h <= START_HEIGHT) {
          stopAnimation(path);
          // The children are no longer full height, so this collapse is not vetoed
          tree.collapsePath(path);
        }
      });
    }

    private void startAnimation(TreePath path, ActionListener listener) {
      Timer timer = new Timer(DELAY, listener);
      timers.put(path, timer);
      timer.start();
    }

    private boolean stopAnimation(TreePath path) {
      Timer timer = timers.remove(path);
      boolean running = timer != null;
      if (running) {
        timer.stop();
      }
      return running;
    }

    private static List<DefaultMutableTreeNode> getChildNodes(TreePath path) {
      TreeNode parent = (TreeNode) path.getLastPathComponent();
      return Collections.list((Enumeration<?>) parent.children())
          .stream()
          .filter(DefaultMutableTreeNode.class::isInstance)
          .map(DefaultMutableTreeNode.class::cast)
          .collect(Collectors.toList());
    }

    private static boolean isFullHeight(DefaultMutableTreeNode node) {
      Object uo = node.getUserObject();
      return uo instanceof SizeNode && ((SizeNode) uo).getHeight() == END_HEIGHT;
    }

    private static void updateNodeHeight(
        TreeModel model, List<DefaultMutableTreeNode> nodes, int height) {
      nodes.forEach(n -> {
        Object uo = createUserObject(n, height);
        model.valueForPathChanged(new TreePath(n.getPath()), uo);
      });
    }
  }
}

class HeightTreeCellRenderer extends DefaultTreeCellRenderer {
  @Override public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
    Component c = super.getTreeCellRendererComponent(
        tree, value, selected, expanded, leaf, row, hasFocus);
    DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
    Object uo = node.getUserObject();
    if (c instanceof JLabel && uo instanceof SizeNode) {
      JLabel l = (JLabel) c;
      SizeNode n = (SizeNode) uo;
      // The renderer is shared by all nodes, so clear the size set for the previous node
      l.setPreferredSize(null);
      l.setText(n.getLabel());
      Dimension d = l.getPreferredSize();
      d.height = n.getHeight();
      l.setPreferredSize(d);
    }
    return c;
  }
}

class SizeNode {
  private final String label;
  private final int height;

  protected SizeNode(String label, int height) {
    this.label = label;
    this.height = height;
  }

  public int getHeight() {
    return height;
  }

  public String getLabel() {
    return label;
  }

  @Override public String toString() {
    return label;
  }
}
