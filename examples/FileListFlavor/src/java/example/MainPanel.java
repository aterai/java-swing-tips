// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    FileModel model = new FileModel();
    JTable table = new JTable(model);
    DropTargetListener dtl = new FileDropTargetAdapter(model);
    new DropTarget(table, DnDConstants.ACTION_COPY, dtl, true);
    // new DropTarget(scroll.getViewport(), DnDConstants.ACTION_COPY, dtl, true);
    // table.setDropMode(DropMode.INSERT_ROWS);
    // table.setTransferHandler(new FileTransferHandler());

    TableColumn col = table.getColumnModel().getColumn(0);
    col.setMinWidth(60);
    col.setMaxWidth(60);
    col.setResizable(false);

    table.setAutoCreateRowSorter(true);
    table.setFillsViewportHeight(true);
    table.setComponentPopupMenu(new TablePopupMenu());
    add(new JScrollPane(table));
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

class FileDropTargetAdapter extends DropTargetAdapter {
  private final FileModel model;

  protected FileDropTargetAdapter(FileModel model) {
    super();
    this.model = model;
  }

  @Override public void dragOver(DropTargetDragEvent e) {
    if (e.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
      e.acceptDrag(DnDConstants.ACTION_COPY);
    } else {
      e.rejectDrag();
    }
  }

  @Override public void drop(DropTargetDropEvent e) {
    try {
      if (e.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
        e.acceptDrop(DnDConstants.ACTION_COPY);
        Transferable t = e.getTransferable();
        List<?> list = (List<?>) t.getTransferData(DataFlavor.javaFileListFlavor);
        for (Object o : list) {
          if (o instanceof File) {
            model.addPath(((File) o).toPath());
          }
        }
        e.dropComplete(true);
      } else {
        e.rejectDrop();
      }
    } catch (UnsupportedFlavorException | IOException ex) {
      // The drop has already been accepted, so report the failure instead of rejecting it
      e.dropComplete(false);
    }
  }
}

// // table.setDropMode(DropMode.INSERT_ROWS);
// // table.setTransferHandler(new FileTransferHandler());
// class FileTransferHandler extends TransferHandler {
//   @Override public boolean importData(JComponent component, Transferable transferable) {
//     try {
//       if (canImport(component, transferable.getTransferDataFlavors())) {
//         // DefaultTableModel model = (DefaultTableModel) ((JTable) component).getModel();
//         FileModel model = (FileModel) ((JTable) component).getModel();
//         for (Object o : (List) transferable.getTransferData(DataFlavor.javaFileListFlavor)) {
//           if (o instanceof File) {
//             File file = (File) o;
//             // model.addRow(new Object[] {file, file.length(), file.getAbsolutePath()});
//             model.addPath(file.toPath());
//           }
//         }
//         return true;
//       }
//     } catch (Exception ex) {
//       ex.printStackTrace();
//     }
//     return false;
//   }
//   @Override public boolean canImport(JComponent component, DataFlavor[] flavors) {
//     for (DataFlavor f : flavors) {
//       if (DataFlavor.javaFileListFlavor.equals(f)) {
//         return true;
//       }
//     }
//     return false;
//   }
//   @Override public int getSourceActions(JComponent component) {
//     return TransferHandler.COPY;
//   }
// }

class FileModel extends DefaultTableModel {
  private static final ColumnContext[] COLUMN_ARRAY = {
      new ColumnContext("No.", Integer.class, false),
      new ColumnContext("Name", String.class, true),
      new ColumnContext("Full Path", String.class, true),
  };
  private int nextNumber;

  public void addPath(Path path) {
    // Store String values to match getColumnClass(): the default RowSorter
    // compares String columns with a Collator, which fails on Path objects
    String name = Objects.toString(path.getFileName());
    Object[] row = {nextNumber, name, path.toAbsolutePath().toString()};
    super.addRow(row);
    nextNumber++;
  }

  @Override public boolean isCellEditable(int row, int col) {
    return COLUMN_ARRAY[col].isEditable;
  }

  @Override public Class<?> getColumnClass(int column) {
    return COLUMN_ARRAY[column].columnClass;
  }

  @Override public int getColumnCount() {
    return COLUMN_ARRAY.length;
  }

  @Override public String getColumnName(int column) {
    return COLUMN_ARRAY[column].columnName;
  }

  private static final class ColumnContext {
    private final String columnName;
    private final Class<?> columnClass;
    private final boolean isEditable;

    private ColumnContext(String columnName, Class<?> columnClass, boolean isEditable) {
      this.columnName = columnName;
      this.columnClass = columnClass;
      this.isEditable = isEditable;
    }
  }
}

final class TablePopupMenu extends JPopupMenu {
  private final JMenuItem delete;

  /* default */ TablePopupMenu() {
    super();
    delete = add("Remove only from JTable");
    delete.addActionListener(e -> {
      JTable table = (JTable) getInvoker();
      DefaultTableModel model = (DefaultTableModel) table.getModel();
      int[] selection = table.getSelectedRows();
      for (int i = selection.length - 1; i >= 0; i--) {
        model.removeRow(table.convertRowIndexToModel(selection[i]));
      }
    });
  }

  @Override public void show(Component c, int x, int y) {
    if (c instanceof JTable) {
      delete.setEnabled(((JTable) c).getSelectedRowCount() > 0);
      super.show(c, x, y);
    }
  }
}
