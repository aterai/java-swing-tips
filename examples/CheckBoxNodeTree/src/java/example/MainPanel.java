// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.Enumeration;
import java.util.EventObject;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreeCellEditor;
import javax.swing.tree.TreeCellRenderer;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    // Keep the JTree non-editable in updateUI() until the renderer and editor are set,
    // otherwise BasicTreeUI creates default editors whose TreeSelectionListeners remain
    JTree tree = new JTree() {
      @Override public void updateUI() {
        setEditable(false);
        setCellRenderer(null);
        setCellEditor(null);
        super.updateUI();
        // ???#1: JDK 1.6.0 bug??? Nimbus LnF
        setCellRenderer(new CheckBoxNodeRenderer());
        setCellEditor(new CheckBoxNodeEditor());
        setEditable(true);
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
      }

      @Override public boolean isPathEditable(TreePath path) {
        return Optional.ofNullable(path.getLastPathComponent())
            .filter(TreeNode.class::isInstance)
            .map(node -> ((TreeNode) node).isLeaf())
            .orElse(false);
      }
    };
    TreeModel model = tree.getModel();
    DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
    // Java 9: Collections.list(root.breadthFirstEnumeration()).stream()
    Collections.list((Enumeration<?>) root.breadthFirstEnumeration()).stream()
        .filter(DefaultMutableTreeNode.class::isInstance)
        .map(DefaultMutableTreeNode.class::cast)
        .filter(TreeNode::isLeaf)
        .forEach(node -> {
          boolean isEven = node.getParent().getIndex(node) % 2 == 0;
          String title = Objects.toString(node.getUserObject(), "");
          node.setUserObject(new CheckBoxNode(title, isEven));
        });

    for (int i = 0; i < tree.getRowCount(); i++) {
      tree.expandRow(i);
    }

    setBorder(BorderFactory.createTitledBorder("JCheckBoxes as JTree Leaf Nodes"));
    add(new JScrollPane(tree));
    setPreferredSize(new Dimension(320, 240));
  }

  // protected static TreeModel getDefaultTreeModel() {
  //   DefaultMutableTreeNode root = new DefaultMutableTreeNode("JTree");
  //   DefaultMutableTreeNode parent;
  //
  //   parent = new DefaultMutableTreeNode("colors");
  //   root.add(parent);
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("blue", false)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("violet", false)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("red", false)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("yellow", false)));
  //
  //   parent = new DefaultMutableTreeNode("sports");
  //   root.add(parent);
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("basketball", true)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("soccer", true)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("football", true)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("hockey", true)));
  //
  //   parent = new DefaultMutableTreeNode("food");
  //   root.add(parent);
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("hot dogs", false)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("pizza", false)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("ravioli", false)));
  //   parent.add(new DefaultMutableTreeNode(new CheckBoxNode("bananas", false)));
  //   return new DefaultTreeModel(root);
  // }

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

class CheckBoxNodeRenderer implements TreeCellRenderer {
  private final JCheckBox checkBox = new JCheckBox();
  private final TreeCellRenderer renderer = new DefaultTreeCellRenderer();

  protected CheckBoxNodeRenderer() {
    // These properties do not depend on the node, so set them only once
    checkBox.setOpaque(false);
    checkBox.setFocusable(false);
  }

  @Override public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
    Component c;
    if (leaf && value instanceof DefaultMutableTreeNode) {
      checkBox.setEnabled(tree.isEnabled());
      checkBox.setFont(tree.getFont());
      Object userObject = ((DefaultMutableTreeNode) value).getUserObject();
      if (userObject instanceof CheckBoxNode) {
        checkBox.setSelected(((CheckBoxNode) userObject).isSelected());
      } else {
        checkBox.setSelected(false);
      }
      checkBox.setText(value.toString());
      c = checkBox;
    } else {
      c = renderer.getTreeCellRendererComponent(
          tree, value, selected, expanded, leaf, row, hasFocus);
    }
    return c;
  }
}

// delegation pattern
class CheckBoxNodeEditor extends AbstractCellEditor implements TreeCellEditor {
  private final JCheckBox checkBox = new JCheckBox() {
    private transient ActionListener handler;
    @Override public void updateUI() {
      removeActionListener(handler);
      super.updateUI();
      setOpaque(false);
      setFocusable(false);
      handler = e -> stopCellEditing();
      addActionListener(handler);
    }
  };

  @Override public Component getTreeCellEditorComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row) {
    if (leaf && value instanceof DefaultMutableTreeNode) {
      Object userObject = ((DefaultMutableTreeNode) value).getUserObject();
      if (userObject instanceof CheckBoxNode) {
        checkBox.setSelected(((CheckBoxNode) userObject).isSelected());
      } else {
        checkBox.setSelected(false);
      }
      checkBox.setText(value.toString());
    }
    return checkBox;
  }

  @Override public Object getCellEditorValue() {
    return new CheckBoxNode(checkBox.getText(), checkBox.isSelected());
  }

  @Override public boolean isCellEditable(EventObject e) {
    return e instanceof MouseEvent;
    // boolean editable = false;
    // if (e instanceof MouseEvent) {
    //   MouseEvent me = (MouseEvent) e;
    //   editable = Optional.ofNullable(me.getComponent())
    //       .filter(JTree.class::isInstance)
    //       .map(c -> ((JTree) c).getPathForLocation(me.getX(), me.getY()))
    //       .map(TreePath::getLastPathComponent)
    //       .filter(TreeNode.class::isInstance)
    //       .map(node -> ((TreeNode) node).isLeaf())
    //       .orElse(false);
    // }
    // return editable;
  }
}

// // inheritance to extend a class
// class CheckBoxNodeEditor extends JCheckBox implements TreeCellEditor {
//   private final JTree tree;
//   protected CheckBoxNodeEditor(JTree tree) {
//     super();
//     this.tree = tree;
//     setOpaque(false);
//     addActionListener(e -> stopCellEditing());
//   }
//
//   @Override public Component getTreeCellEditorComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row) {
//     if (leaf && value instanceof DefaultMutableTreeNode) {
//       Object userObject = ((DefaultMutableTreeNode) value).getUserObject();
//       if (userObject instanceof CheckBoxNode) {
//         this.setSelected(((CheckBoxNode) userObject).selected);
//       } else {
//         this.setSelected(false);
//       }
//       this.setText(value.toString());
//     }
//     return this;
//   }
//
//   @Override public Object getCellEditorValue() {
//     return new CheckBoxNode(getText(), isSelected());
//   }
//
//   @Override public boolean isCellEditable(EventObject e) {
//     if (e instanceof MouseEvent) {
//       MouseEvent me = (MouseEvent) e;
//       TreePath path = tree.getPathForLocation(me.getX(), me.getY());
//       Object o = path.getLastPathComponent();
//       if (o instanceof TreeNode) {
//         return ((TreeNode) o).isLeaf();
//       }
//     }
//     return false;
//   }
//
//   @Override public void updateUI() {
//     super.updateUI();
//     setName("Tree.cellEditor");
//   }
//
//   // Copied from AbstractCellEditor
//   // protected EventListenerList listenerList = new EventListenerList();
//   // protected transient ChangeEvent changeEvent;
//   @Override public boolean shouldSelectCell(EventObject anEvent) {
//     return true;
//   }
//
//   @Override public boolean stopCellEditing() {
//     fireEditingStopped();
//     return true;
//   }
//
//   @Override public void cancelCellEditing() {
//     fireEditingCanceled();
//   }
//
//   @Override public void addCellEditorListener(CellEditorListener l) {
//     listenerList.add(CellEditorListener.class, l);
//   }
//
//   @Override public void removeCellEditorListener(CellEditorListener l) {
//     listenerList.remove(CellEditorListener.class, l);
//   }
//
//   public CellEditorListener[] getCellEditorListeners() {
//     return listenerList.getListeners(CellEditorListener.class);
//   }
//
//   protected void fireEditingStopped() {
//     // Guaranteed to return a non-null array
//     Object[] listeners = listenerList.getListenerList();
//     // Process the listeners last to first, notifying
//     // those that are interested in this event
//     for (int i = listeners.length - 2; i >= 0; i -= 2) {
//       if (listeners[i] == CellEditorListener.class) {
//         // Lazily create the event:
//         if (Objects.isNull(changeEvent)) {
//           changeEvent = new ChangeEvent(this);
//         }
//         ((CellEditorListener) listeners[i + 1]).editingStopped(changeEvent);
//       }
//     }
//   }
//
//   protected void fireEditingCanceled() {
//     // Guaranteed to return a non-null array
//     Object[] listeners = listenerList.getListenerList();
//     // Process the listeners last to first, notifying
//     // those that are interested in this event
//     for (int i = listeners.length - 2; i >= 0; i -= 2) {
//       if (listeners[i] == CellEditorListener.class) {
//         // Lazily create the event:
//         if (Objects.isNull(changeEvent)) {
//           changeEvent = new ChangeEvent(this);
//         }
//         ((CellEditorListener) listeners[i + 1]).editingCanceled(changeEvent);
//       }
//     }
//   }
// }

class CheckBoxNode {
  private final String text;
  private final boolean selected;

  protected CheckBoxNode(String text, boolean selected) {
    this.text = text;
    this.selected = selected;
  }

  public String getText() {
    return text;
  }

  public boolean isSelected() {
    return selected;
  }

  @Override public String toString() {
    return text;
  }
}

// // TEST:
// class CheckBoxNodeRenderer extends DefaultTreeCellRenderer {
//   private final JCheckBox leafRenderer = new JCheckBox();
//   private JTree tree = null;
//   @Override public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
//     this.tree = tree;
//     if (leaf && value instanceof DefaultMutableTreeNode) {
//       Object userObject = ((DefaultMutableTreeNode) value).getUserObject();
//       if (userObject instanceof CheckBoxNode) {
//         leafRenderer.setEnabled(tree.isEnabled());
//         leafRenderer.setFont(getFont());
//         leafRenderer.setOpaque(false);
//         // if (selected) {
//         //   leafRenderer.setForeground(getTextSelectionColor());
//         //   leafRenderer.setBackground(getBackgroundSelectionColor());
//         // } else {
//         //   leafRenderer.setForeground(getTextNonSelectionColor());
//         //   leafRenderer.setBackground(getBackgroundNonSelectionColor());
//         // }
//         CheckBoxNode node = (CheckBoxNode) userObject;
//         leafRenderer.setText(node.text); // leafRenderer.setText(strVal);
//         leafRenderer.setSelected(node.selected);
//         return leafRenderer;
//       }
//     }
//     Component c = super.getTreeCellRendererComponent(
//         tree, value, selected, expanded, leaf, row, hasFocus);
//     // if (selected) {
//     //   c.setForeground(getTextSelectionColor());
//     //   c.setBackground(getBackgroundSelectionColor());
//     // } else {
//     //   c.setForeground(getTextNonSelectionColor());
//     //   c.setBackground(getBackgroundNonSelectionColor());
//     // }
//     // ((JComponent) c).setOpaque(false);
//     return c;
//   }
//
//   @Override public void updateUI() {
//     if (Objects.nonNull(tree)) {
//       tree.setCellRenderer(null);
//       super.updateUI();
//       TreeCellRenderer r = tree.getCellRenderer();
//
//     }
//     if (Objects.nonNull(leafRenderer)) {
//       leafRenderer.updateUI();
//     }
//
//     // setLeafIcon(getDefaultLeafIcon());
//     setOpenIcon(getDefaultOpenIcon());
//     setClosedIcon(getDefaultClosedIcon());
//
//     // if (getTextSelectionColor() instanceof UIResource) {
//     //   setTextSelectionColor(DefaultLookup.getColor(this, ui, "Tree.selectionForeground"));
//     // }
//     // if (getTextNonSelectionColor() instanceof UIResource) {
//     //   setTextNonSelectionColor(DefaultLookup.getColor(this, ui, "Tree.textForeground"));
//     // }
//     // if (getBackgroundSelectionColor() instanceof UIResource) {
//     //   setBackgroundSelectionColor(
//     //       DefaultLookup.getColor(this, ui, "Tree.selectionBackground"));
//     // }
//     // if (getBackgroundNonSelectionColor() instanceof UIResource) {
//     //   setBackgroundNonSelectionColor(
//     //       DefaultLookup.getColor(this, ui, "Tree.textBackground"));
//     // }
//     // if (getBorderSelectionColor() instanceof UIResource) {
//     //   setBorderSelectionColor(
//     //       DefaultLookup.getColor(this, ui, "Tree.selectionBorderColor"));
//     // }
//     // // drawsFocusBorderAroundIcon = DefaultLookup.getBoolean(
//     // //     this, ui, "Tree.drawsFocusBorderAroundIcon", false);
//     // // drawDashedFocusIndicator = DefaultLookup.getBoolean(
//     // //     this, ui, "Tree.drawDashedFocusIndicator", false);
//     // // fillBackground = DefaultLookup.getBoolean(
//     // //     this, ui, "Tree.rendererFillBackground", true);
//     // Insets margins = DefaultLookup.getInsets(this, ui, "Tree.rendererMargins");
//     // if (Objects.nonNull(margins)) {
//     //   setBorder(new EmptyBorder(
//     //       margins.top, margins.left, margins.bottom, margins.right));
//     //   // if (Objects.nonNull(leafRenderer)) {
//     //   //   leafRenderer.setBorder(getBorder());
//     //   // }
//     // }
//     setName("Tree.cellRenderer");
//     // if (Objects.nonNull(tree)) tree.revalidate();
//   }
// }
