// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.filechooser.FileSystemView;
import javax.swing.plaf.basic.BasicTreeUI;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout(2, 2));
    FileSystemViewTree tree = new FileSystemViewTree();
    tree.setRootVisible(false);
    tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
    tree.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    // Add the listener only once, not in updateUI() that is called on every Look&Feel change
    tree.addTreeSelectionListener(new FolderSelectionListener(FileSystemView.getFileSystemView()));

    DefaultListModel<File> listModel = new DefaultListModel<>();
    tree.addTreeSelectionListener(e -> Optional.ofNullable(e.getNewLeadSelectionPath())
        .map(TreePath::getLastPathComponent).filter(DefaultMutableTreeNode.class::isInstance)
        .map(DefaultMutableTreeNode.class::cast).map(DefaultMutableTreeNode::getUserObject)
        .ifPresent(uo -> updateListFiles(uo, listModel)));

    UIManager.put("PopupMenu.consumeEventOnClose", false);
    JPopupMenu popup = new JPopupMenu();
    popup.addPopupMenuListener(new TreePopupMenuListener(tree));
    popup.add("JMenuItem1");
    popup.add("JMenuItem2");
    popup.add("JMenuItem3");
    tree.setComponentPopupMenu(popup);

    JScrollPane s1 = new JScrollPane(tree);
    JScrollPane s2 = new JScrollPane(new JList<>(listModel));
    JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, s1, s2);
    split.setResizeWeight(.5);
    add(split);
    setPreferredSize(new Dimension(320, 240));
  }

  private static void updateListFiles(Object userObject, DefaultListModel<File> model) {
    if (userObject instanceof File) {
      File[] files = ((File) userObject).listFiles();
      model.clear();
      if (files != null) {
        for (File f : files) {
          model.addElement(f);
        }
      }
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

class FileSystemViewTree extends JTree {
  private static final Color SELECTED_COLOR = new Color(0x00_78_D7);
  private static final Color ROLLOVER_COLOR = new Color(0x64_96_C8);
  private int rolloverRowIndex = -1;
  private transient MouseAdapter rolloverHandler;
  private transient FileSystemView fileSystemView;

  protected FileSystemViewTree() {
    // Create the model only once, not in updateUI() that is called on every Look&Feel change
    super(createFileTreeModel(FileSystemView.getFileSystemView()));
  }

  @Override public void updateUI() {
    setCellRenderer(null);
    removeMouseListener(rolloverHandler);
    removeMouseMotionListener(rolloverHandler);
    // Must be set before the TreeUI is installed, since BasicTreeUI reads it in installDefaults()
    UIManager.put("Tree.repaintWholeRow", true);
    super.updateUI();
    setUI(new WholeRowSelectTreeUI());
    fileSystemView = FileSystemView.getFileSystemView();
    DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
    setCellRenderer((tree, value, selected, expanded, leaf, row, hasFocus) -> {
      Component c = renderer.getTreeCellRendererComponent(
          tree, value, selected, expanded, leaf, row, false);
      boolean rollover = row == rolloverRowIndex;
      Color fgc = renderer.getTextSelectionColor();
      Color bgc = tree.getBackground();
      updateColor(c, fgc, bgc, selected, rollover);
      updateIcon(c, value);
      return c;
    });
    setOpaque(false);
    rolloverHandler = new RolloverHandler();
    addMouseListener(rolloverHandler);
    addMouseMotionListener(rolloverHandler);
  }

  @Override protected void paintComponent(Graphics g) {
    // The tree is not opaque, so paint the background, the rollover row and
    // the selected rows across the full width even when nothing is selected
    g.setColor(getBackground());
    g.fillRect(0, 0, getWidth(), getHeight());
    Graphics2D g2 = (Graphics2D) g.create();
    paintRollover(g2);
    paintRowSelection(g2);
    super.paintComponent(g);
    if (hasFocus()) {
      Optional.ofNullable(getLeadSelectionPath()).map(this::getPathBounds).ifPresent(r -> {
        g2.setPaint(SELECTED_COLOR.darker());
        g2.drawRect(0, r.y, getWidth() - 1, r.height - 1);
      });
    }
    g2.dispose();
  }

  public void updateRolloverIndex(Point pt) {
    if (pt == null) { // null: the mouse cursor is outside the tree
      clearRollover();
    } else {
      int row = getRowForLocation(pt.x, pt.y);
      if (rolloverRowIndex != row && !isComponentPopupMenuVisible()) {
        rolloverRowIndex = row;
        repaint();
      }
    }
  }

  public boolean isComponentPopupMenuVisible() {
    JPopupMenu popup = getComponentPopupMenu();
    return popup != null && popup.isVisible();
  }

  public void clearRollover() {
    rolloverRowIndex = -1;
    repaint();
  }

  private void paintRollover(Graphics2D g2) {
    Rectangle r = getRowBounds(rolloverRowIndex); // null if the row index is invalid
    if (r != null) {
      g2.setPaint(ROLLOVER_COLOR);
      g2.fillRect(0, r.y, getWidth(), r.height);
    }
  }

  private void paintRowSelection(Graphics2D g2) {
    int[] selectedRows = getSelectionRows();
    if (selectedRows != null) {
      g2.setPaint(SELECTED_COLOR);
      Arrays.stream(selectedRows).mapToObj(this::getRowBounds)
          .forEach(r -> g2.fillRect(0, r.y, getWidth(), r.height));
    }
  }

  private void updateIcon(Component c, Object value) {
    if (value instanceof DefaultMutableTreeNode && c instanceof JLabel) {
      DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
      JLabel l = (JLabel) c;
      Object o = node.getUserObject();
      if (o instanceof File) {
        File file = (File) o;
        l.setIcon(fileSystemView.getSystemIcon(file));
        l.setText(fileSystemView.getSystemDisplayName(file));
        l.setToolTipText(file.getPath());
      }
    }
  }

  private static void updateColor(
      Component c, Color fg, Color bg, boolean selected, boolean rollover) {
    if (selected) {
      c.setBackground(SELECTED_COLOR);
    } else if (rollover) {
      c.setForeground(fg);
      c.setBackground(ROLLOVER_COLOR);
    } else {
      c.setBackground(bg);
    }
    if (c instanceof JComponent) {
      // The selected rows are painted across the full width in paintComponent(...)
      ((JComponent) c).setOpaque(!selected);
    }
  }

  protected static DefaultTreeModel createFileTreeModel(FileSystemView fileSystemView) {
    DefaultMutableTreeNode root = new DefaultMutableTreeNode();
    DefaultTreeModel treeModel = new DefaultTreeModel(root);
    Stream.of(fileSystemView.getRoots()).forEach(fileSystemRoot -> {
      DefaultMutableTreeNode node = new DefaultMutableTreeNode(fileSystemRoot);
      root.add(node);
      Stream.of(fileSystemView.getFiles(fileSystemRoot, true))
          .filter(File::isDirectory)
          .map(DefaultMutableTreeNode::new)
          .forEach(node::add);
    });
    return treeModel;
  }
}

class RolloverHandler extends MouseAdapter {
  @Override public void mouseMoved(MouseEvent e) {
    Component c = e.getComponent();
    if (c instanceof FileSystemViewTree) {
      ((FileSystemViewTree) c).updateRolloverIndex(e.getPoint());
    }
  }

  @Override public void mouseEntered(MouseEvent e) {
    Component c = e.getComponent();
    if (c instanceof FileSystemViewTree) {
      ((FileSystemViewTree) c).updateRolloverIndex(e.getPoint());
    }
  }

  @Override public void mouseExited(MouseEvent e) {
    Component c = e.getComponent();
    if (c instanceof FileSystemViewTree) {
      FileSystemViewTree tree = (FileSystemViewTree) c;
      // Opening the JPopupMenu fires mouseExited, so keep the rollover row while it is visible
      if (!tree.isComponentPopupMenuVisible()) {
        tree.clearRollover();
      }
    }
  }
}

class WholeRowSelectTreeUI extends BasicTreeUI {
  @Override public Rectangle getPathBounds(JTree tree, TreePath path) {
    Rectangle r = null;
    if (Objects.nonNull(tree) && Objects.nonNull(treeState)) {
      r = getTreePathBounds(path, tree.getInsets(), new Rectangle());
    }
    return r;
  }

  private Rectangle getTreePathBounds(TreePath path, Insets insets, Rectangle bounds) {
    Rectangle rect = treeState.getBounds(path, bounds);
    if (Objects.nonNull(rect)) {
      rect.width = tree.getWidth();
      rect.y += insets.top;
    }
    return rect;
  }
}

class TreePopupMenuListener implements PopupMenuListener {
  private final FileSystemViewTree tree;

  protected TreePopupMenuListener(FileSystemViewTree tree) {
    this.tree = tree;
  }

  @Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
    /* not needed */
  }

  @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
    // Wait until the JPopupMenu is actually hidden, then update the rollover row
    // from the current mouse position (null if the cursor is outside the tree)
    EventQueue.invokeLater(() -> tree.updateRolloverIndex(tree.getMousePosition()));
  }

  @Override public void popupMenuCanceled(PopupMenuEvent e) {
    /* not needed: popupMenuWillBecomeInvisible is also fired when canceled */
  }
}

class FolderSelectionListener implements TreeSelectionListener {
  private final FileSystemView fileSystemView;

  protected FolderSelectionListener(FileSystemView fileSystemView) {
    this.fileSystemView = fileSystemView;
  }

  @Override public void valueChanged(TreeSelectionEvent e) {
    // e.getPath() may return a deselected path, so use the new lead selection path
    TreePath path = e.getNewLeadSelectionPath();
    Object last = path == null ? null : path.getLastPathComponent();
    if (!(last instanceof DefaultMutableTreeNode)) {
      return;
    }
    DefaultMutableTreeNode node = (DefaultMutableTreeNode) last;
    Object userObject = node.getUserObject();
    if (node.isLeaf() && userObject instanceof File && ((File) userObject).isDirectory()) {
      File parent = (File) userObject;
      JTree tree = (JTree) e.getSource();
      DefaultTreeModel m = (DefaultTreeModel) tree.getModel();
      new BackgroundTask(fileSystemView, parent) {
        @Override protected void process(List<File> chunks) {
          if (tree.isDisplayable() && !isCancelled()) {
            chunks.stream().map(DefaultMutableTreeNode::new)
                .forEach(child -> {
                  int count = node.getChildCount();
                  m.insertNodeInto(child, node, count);
                });
          } else {
            cancel(true);
          }
        }
      }.execute();
    }
  }
}

class BackgroundTask extends SwingWorker<String, File> {
  private final FileSystemView fileSystemView;
  private final File parent;

  protected BackgroundTask(FileSystemView fileSystemView, File parent) {
    super();
    this.fileSystemView = fileSystemView;
    this.parent = parent;
  }

  @Override public String doInBackground() {
    Stream.of(fileSystemView.getFiles(parent, true))
        .filter(File::isDirectory)
        .forEach(this::publish);
    return "done";
  }
}
