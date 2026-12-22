// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serializable;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

// @version 1.0 02/25/99
// @author Nobuo Tamemasa
// modified by aterai aterai@outlook.com
public class SortableTableModel extends DefaultTableModel {
  @SuppressWarnings({"unchecked", "JdkObsolete"})
  public final void sortByColumn(int column, boolean ascending) {
    getDataVector().sort(new ColumnComparator(column, ascending));
    fireTableDataChanged();
  }
}

class ColumnComparator implements Comparator<Object>, Serializable {
  private static final long serialVersionUID = 1L;
  private final int index;
  private final boolean ascending;

  protected ColumnComparator(int index, boolean ascending) {
    this.index = index;
    this.ascending = ascending;
  }

  @Override public int compare(Object one, Object two) {
    return one instanceof List && two instanceof List
        ? columnCompare((List<?>) one, (List<?>) two) : 0;
  }

  @SuppressWarnings("unchecked")
  private int columnCompare(List<?> one, List<?> two) {
    Comparable<Object> o1 = (Comparable<Object>) one.get(index);
    Comparable<Object> o2 = (Comparable<Object>) two.get(index);
    int c = Objects.compare(o1, o2, Comparator.nullsFirst(Comparator.naturalOrder()));
    return ascending ? c : -c;
  }
}

class SortButtonRenderer extends JButton implements TableCellRenderer {
  public static final int NONE = 0;
  public static final int ASCENDING = 1;
  public static final int DESCENDING = 2;
  private final Set<Integer> disabledColumns = new HashSet<>();
  private final JTableHeader header;
  private Dimension iconSize;
  private int pressedColumn = -1;
  // Only one column is sorted at a time, so keep its model index and order
  // instead of a Map of all column states.
  private int sortedColumn = -1;
  private int sortOrder = NONE;

  protected SortButtonRenderer(JTableHeader header) {
    super();
    this.header = header;
  }

  @Override public void updateUI() {
    super.updateUI();
    Icon i = UIManager.getIcon("Table.ascendingSortIcon");
    iconSize = new Dimension(i.getIconWidth(), i.getIconHeight());
    setIcon(new EmptyIcon(iconSize));
    setHorizontalTextPosition(LEFT);
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    setText(Objects.toString(value, ""));
    int modelColumn = table.convertColumnIndexToModel(column);
    boolean isEnabled = isEnabledAt(modelColumn);
    setIcon(getSortIcon(isEnabled ? getSortOrder(modelColumn) : NONE));
    // DefaultButtonModel ignores setPressed(...) and setArmed(...) while disabled,
    // so the enabled state must be updated first.
    getModel().setEnabled(isEnabled);
    boolean isPressed = isEnabled && modelColumn == pressedColumn;
    getModel().setPressed(isPressed);
    getModel().setArmed(isPressed);
    return this;
  }

  private Icon getSortIcon(int order) {
    Icon icon;
    switch (order) {
      case ASCENDING:
        icon = UIManager.getIcon("Table.ascendingSortIcon");
        break;
      case DESCENDING:
        icon = UIManager.getIcon("Table.descendingSortIcon");
        break;
      default:
        icon = new EmptyIcon(iconSize);
        break;
    }
    return icon;
  }

  public void setPressedColumn(int column) {
    pressedColumn = column;
  }

  public void setEnabledAt(int column, boolean enabled) {
    if (enabled) {
      disabledColumns.remove(column);
    } else {
      disabledColumns.add(column);
    }
    header.repaint();
  }

  public boolean isEnabledAt(int column) {
    return !disabledColumns.contains(column);
  }

  public void toggleSortOrder(int column) {
    // Clicking a new column sorts it in ascending order,
    // clicking the sorted column again toggles its order.
    boolean toDescending = column == sortedColumn && sortOrder == ASCENDING;
    sortOrder = toDescending ? DESCENDING : ASCENDING;
    sortedColumn = column;
  }

  public int getSortOrder(int column) {
    return column == sortedColumn ? sortOrder : NONE;
  }
}

class HeaderMouseListener extends MouseAdapter {
  @Override public void mousePressed(MouseEvent e) {
    JTableHeader header = (JTableHeader) e.getComponent();
    JTable table = header.getTable();
    if (table.isEditing()) {
      table.getCellEditor().stopCellEditing();
    }
    TableCellRenderer renderer = header.getDefaultRenderer();
    int viewColumn = table.columnAtPoint(e.getPoint());
    if (viewColumn >= 0 && renderer instanceof SortButtonRenderer) {
      SortButtonRenderer sbr = (SortButtonRenderer) renderer;
      int column = table.convertColumnIndexToModel(viewColumn);
      if (sbr.isEnabledAt(column)) {
        sbr.setPressedColumn(column);
        sbr.toggleSortOrder(column);
        header.repaint();
        SortableTableModel model = (SortableTableModel) table.getModel();
        model.sortByColumn(column, sbr.getSortOrder(column) == SortButtonRenderer.ASCENDING);
      }
    }
  }

  @Override public void mouseReleased(MouseEvent e) {
    JTableHeader header = (JTableHeader) e.getComponent();
    TableCellRenderer renderer = header.getDefaultRenderer();
    if (renderer instanceof SortButtonRenderer) {
      // Release the pressed look of the header button,
      // otherwise the clicked header stays pressed forever.
      ((SortButtonRenderer) renderer).setPressedColumn(-1);
    }
    header.repaint();
  }
}

class EmptyIcon implements Icon {
  private final Dimension size;

  protected EmptyIcon(Dimension size) {
    this.size = size;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    /* Empty icon */
  }

  @Override public int getIconWidth() {
    return size.width;
  }

  @Override public int getIconHeight() {
    return size.height;
  }
}
