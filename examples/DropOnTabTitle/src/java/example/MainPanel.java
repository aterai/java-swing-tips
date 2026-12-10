// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DragGestureEvent;
import java.awt.dnd.DragGestureListener;
import java.awt.dnd.DragSource;
import java.awt.dnd.DragSourceAdapter;
import java.awt.dnd.DragSourceDragEvent;
import java.awt.dnd.DragSourceEvent;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetContext;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.InvalidDnDOperationException;
import java.io.IOException;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("Tab:000", new JScrollPane(createList(0)));
    tabs.addTab("Tab:001", new JScrollPane(createList(1)));
    tabs.addTab("Tab:002", new JScrollPane(createList(2)));
    add(tabs);
    new DropTarget(tabs, DnDConstants.ACTION_MOVE, new TabTitleDropTargetListener(), true);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JList<String> createList(int index) {
    DefaultListModel<String> model = new DefaultListModel<>();
    model.addElement(index + " - 1111");
    model.addElement(index + " - 22222222");
    model.addElement(index + " - 333333333333");
    model.addElement(index + " - ----------");
    model.addElement(index + " - +++++++++++++++");
    model.addElement(index + " - ****");
    return new DnDList<>(model);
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

class DnDList<E> extends JList<E> implements DragGestureListener, Transferable {
  public static final DataFlavor FLAVOR = new DataFlavor(
      DataFlavor.javaJVMLocalObjectMimeType, "DnDList");

  protected DnDList(ListModel<E> model) {
    super(model);
    initDragGestureRecognizer();
  }

  private void initDragGestureRecognizer() {
    DragSource.getDefaultDragSource().createDefaultDragGestureRecognizer(
        this, DnDConstants.ACTION_MOVE, this);
  }

  // Interface: DragGestureListener
  @Override public void dragGestureRecognized(DragGestureEvent e) {
    if (isSelectionEmpty()) {
      return; // there is nothing to move
    }
    try {
      e.startDrag(DragSource.DefaultMoveDrop, this, new ListDragSourceListener());
    } catch (InvalidDnDOperationException ex) {
      throw new IllegalStateException(ex);
    }
  }

  // Interface: Transferable
  @Override public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
    if (!isDataFlavorSupported(flavor)) {
      throw new UnsupportedFlavorException(flavor);
    }
    return this;
  }

  @Override public DataFlavor[] getTransferDataFlavors() {
    return new DataFlavor[] {FLAVOR};
  }

  @Override public boolean isDataFlavorSupported(DataFlavor flavor) {
    return FLAVOR.equals(flavor);
  }
}

class TabTitleDropTargetListener extends DropTargetAdapter {
  @Override public void dragOver(DropTargetDragEvent e) {
    // Reject data dragged from outside, such as files or text from other applications
    boolean supported = e.isDataFlavorSupported(DnDList.FLAVOR);
    if (supported && getDropTabIndex(e.getDropTargetContext(), e.getLocation()) >= 0) {
      e.acceptDrag(e.getDropAction());
    } else {
      e.rejectDrag();
    }
  }

  @Override public void drop(DropTargetDropEvent e) {
    DropTargetContext context = e.getDropTargetContext();
    int index = getDropTabIndex(context, e.getLocation());
    if (index >= 0 && e.isDataFlavorSupported(DnDList.FLAVOR)) {
      e.acceptDrop(e.getDropAction());
      JTabbedPane tabbedPane = (JTabbedPane) context.getComponent();
      e.dropComplete(moveSelectedItems(e.getTransferable(), tabbedPane.getComponentAt(index)));
    } else {
      e.rejectDrop();
    }
  }

  @SuppressWarnings("unchecked")
  private static boolean moveSelectedItems(Transferable transferable, Component tabComponent) {
    boolean moved;
    try {
      JList<String> sourceList = (JList<String>) transferable.getTransferData(DnDList.FLAVOR);
      JViewport viewport = ((JScrollPane) tabComponent).getViewport();
      JList<String> targetList = (JList<String>) SwingUtilities.getUnwrappedView(viewport);
      DefaultListModel<String> sourceModel = (DefaultListModel<String>) sourceList.getModel();
      DefaultListModel<String> targetModel = (DefaultListModel<String>) targetList.getModel();

      // Remove from the end so that the remaining indices stay valid, and always
      // insert at the same position so that the original order is preserved
      int insertIndex = targetModel.getSize();
      int[] indices = sourceList.getSelectedIndices();
      for (int i = indices.length - 1; i >= 0; i--) {
        targetModel.add(insertIndex, sourceModel.remove(indices[i]));
      }
      moved = true;
    } catch (UnsupportedFlavorException | IOException ex) {
      moved = false;
    }
    return moved;
  }

  // Returns the index of the tab at the point, or -1 if there is no tab or it is the selected tab
  private static int getDropTabIndex(DropTargetContext context, Point pt) {
    JTabbedPane tabbedPane = (JTabbedPane) context.getComponent();
    int index = tabbedPane.indexAtLocation(pt.x, pt.y);
    return index == tabbedPane.getSelectedIndex() ? -1 : index;
  }
}

class ListDragSourceListener extends DragSourceAdapter {
  @Override public void dragEnter(DragSourceDragEvent e) {
    e.getDragSourceContext().setCursor(DragSource.DefaultMoveDrop);
  }

  @Override public void dragExit(DragSourceEvent e) {
    e.getDragSourceContext().setCursor(DragSource.DefaultMoveNoDrop);
  }
}
