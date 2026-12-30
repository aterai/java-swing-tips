// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.EventObject;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultTreeCellEditor;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(1, 2));
    JTree tree1 = new JTree();
    tree1.setEditable(true);
    // DefaultTreeCellEditor registers itself as a TreeSelectionListener of the JTree,
    // so remove the previous one whenever the cell editor is replaced
    tree1.addPropertyChangeListener(JTree.CELL_EDITOR_PROPERTY, e -> {
      Object editor = e.getOldValue();
      if (editor instanceof TreeSelectionListener) {
        tree1.removeTreeSelectionListener((TreeSelectionListener) editor);
      }
    });

    JTree tree2 = new JTree() {
      @Override public void updateUI() {
        // BasicTreeUI does not remove its CellEditorListener from a custom cell editor
        // when it is uninstalled, so make the JTree non-editable while the UI is replaced
        boolean editable = isEditable();
        setEditable(false);
        super.updateUI();
        setEditable(editable);
      }
    };
    DefaultTreeCellRenderer renderer = (DefaultTreeCellRenderer) tree2.getCellRenderer();
    tree2.setCellEditor(new LeafTreeCellEditor(tree2, renderer));
    tree2.setEditable(true);

    add(createTitledPanel("DefaultTreeCellEditor", new JScrollPane(tree1)));
    add(createTitledPanel("LeafTreeCellEditor", new JScrollPane(tree2)));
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

class LeafTreeCellEditor extends DefaultTreeCellEditor {
  protected LeafTreeCellEditor(JTree tree, DefaultTreeCellRenderer renderer) {
    super(tree, renderer);
  }

  @Override public boolean isCellEditable(EventObject e) {
    // When multiple nodes are selected, the F2 key edits the lead node, but
    // JTree#getLastSelectedPathComponent() returns the first selected node
    TreePath path = tree.getLeadSelectionPath();
    return super.isCellEditable(e) && path != null && isLeaf(path.getLastPathComponent());
  }

  private static boolean isLeaf(Object node) {
    return node instanceof TreeNode && ((TreeNode) node).isLeaf();
  }
}
