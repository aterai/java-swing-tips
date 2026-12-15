// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import java.util.Collections;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1));
    JTable table = new JTable(createModel());
    table.setCellSelectionEnabled(true);
    table.setAutoCreateRowSorter(true);
    initHeaderRenderer(table.getTableHeader());
    addSortAction(table, "ascending", "ctrl UP", SortOrder.ASCENDING);
    addSortAction(table, "descending", "ctrl DOWN", SortOrder.DESCENDING);
    addSortAction(table, "unsorted", "F9", SortOrder.UNSORTED);
    add(new JScrollPane(table));
    add(new JScrollPane(new JTextArea(createHelp())));
    setPreferredSize(new Dimension(320, 240));
  }

  private static String createHelp() {
    return String.join("\n",
        "JTableHeader, toggleSortOrder, SPACE(default)",
        "JTableHeader, selectColumnToLeft, LEFT(default)",
        "JTableHeader, selectColumnToRight, RIGHT(default)",
        "JTableHeader, focusTable, ESCAPE(default)",
        "JTableHeader, ascending, ctrl UP",
        "JTableHeader, descending, ctrl DOWN",
        "JTableHeader, unsorted, F9",
        "JTable, focusHeader, F8(default)",
        "JTable, ascending, ctrl UP",
        "JTable, descending, ctrl DOWN",
        "JTable, unsorted, F9"
    );
  }

  private static TableModel createModel() {
    String[] columnNames = {"String", "Integer", "Boolean"};
    Object[][] data = {
        {"aaa", 12, true}, {"bbb", 5, false}, {"CCC", 92, true}, {"DDD", 0, false},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        return getValueAt(0, column).getClass();
      }
    };
  }

  private static void initHeaderRenderer(JTableHeader header) {
    TableColumnModel cm = header.getColumnModel();
    // All columns share one renderer, so it always holds the last focused column
    TableCellRenderer r = new ColumnHeaderRenderer();
    for (int i = 0; i < cm.getColumnCount(); i++) {
      cm.getColumn(i).setHeaderRenderer(r);
    }
    cm.getSelectionModel().addListSelectionListener(e -> header.repaint());
  }

  private static void addSortAction(JTable table, String key, String ks, SortOrder order) {
    Action action = new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        sortSelectedColumn(e, order);
      }
    };
    KeyStroke keyStroke = KeyStroke.getKeyStroke(ks);
    for (JComponent c : Arrays.asList(table, table.getTableHeader())) {
      c.getActionMap().put(key, action);
      c.getInputMap(WHEN_FOCUSED).put(keyStroke, key);
    }
  }

  private static void sortSelectedColumn(ActionEvent e, SortOrder order) {
    Object o = e.getSource();
    if (o instanceof JTable) {
      JTable table = (JTable) o;
      JTableHeader header = table.getTableHeader();
      if (header != null) {
        // Synchronize the selected column of the header with the table
        table.getActionMap().get("focusHeader").actionPerformed(e);
        sort(table, table.getSelectedColumn(), order);
        int id = ActionEvent.ACTION_PERFORMED;
        String cmd = "focusTable";
        ActionEvent ae = new ActionEvent(header, id, cmd);
        header.getActionMap().get(cmd).actionPerformed(ae);
      }
    } else if (o instanceof JTableHeader) {
      JTableHeader header = (JTableHeader) o;
      sort(header.getTable(), getSelectedColumnIndex(header), order);
    }
  }

  private static void sort(JTable table, int viewColumn, SortOrder order) {
    RowSorter<? extends TableModel> sorter = table.getRowSorter();
    if (sorter != null && viewColumn >= 0) {
      // SortKey requires a model index, which differs from the view index
      // after the columns have been reordered
      int modelColumn = table.convertColumnIndexToModel(viewColumn);
      RowSorter.SortKey sortKey = new RowSorter.SortKey(modelColumn, order);
      sorter.setSortKeys(Collections.singletonList(sortKey));
    }
  }

  private static int getSelectedColumnIndex(JTableHeader header) {
    int col = -1;
    TableColumnModel cm = header.getColumnModel();
    for (int i = 0; i < cm.getColumnCount(); i++) {
      TableCellRenderer r = cm.getColumn(i).getHeaderRenderer();
      if (r instanceof ColumnHeaderRenderer) {
        col = ((ColumnHeaderRenderer) r).getSelectedColumnIndex();
        if (col >= 0) {
          break;
        }
      }
    }
    return col;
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
    frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

class ColumnHeaderRenderer implements TableCellRenderer {
  private int selectedIndex = -1;

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    if (hasFocus) {
      selectedIndex = column;
    }
    TableCellRenderer r = table.getTableHeader().getDefaultRenderer();
    return r.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
  }

  public int getSelectedColumnIndex() {
    return selectedIndex;
  }
}
