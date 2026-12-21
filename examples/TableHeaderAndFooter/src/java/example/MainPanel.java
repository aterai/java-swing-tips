// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTable table = new JTable(createModel());
    table.setAutoCreateRowSorter(true);
    // The footer shares the TableColumnModel with the header,
    // so column moves and width changes in the header are synchronized
    JTableHeader footer = new JTableHeader(table.getColumnModel());
    // Setting the parent JTable enables sorting by clicking a footer column
    footer.setTable(table);
    // WindowsTableHeaderUI replaces a UIResource default renderer with its
    // XPDefaultRenderer, which overwrites the UI's header field with
    // table.getTableHeader(). The footer UI would then fail to uninstall its
    // mouse listener on a LookAndFeel change, and the duplicated listeners
    // would move a dragged column twice. A non-UIResource renderer that
    // delegates to the table header's renderer avoids this.
    footer.setDefaultRenderer((t, value, isSelected, hasFocus, row, column) -> {
      TableCellRenderer r = table.getTableHeader().getDefaultRenderer();
      return r.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
    });
    // Wrap the footer in a JScrollPane column header to draw it with the same
    // look as the table header (the empty viewport has zero preferred height)
    JScrollPane footerScroll = new JScrollPane();
    footerScroll.setColumnHeaderView(footer);
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    p.add(new JScrollPane(table));
    p.add(footerScroll, BorderLayout.SOUTH);
    add(p);
    setPreferredSize(new Dimension(320, 240));
  }

  private static TableModel createModel() {
    String[] columnNames = {"String", "Integer", "Boolean"};
    Object[][] data = {
        {"aaa", 12, true}, {"bbb", 5, false}, {"CCC", 92, true}, {"DDD", 0, false},
        {"eee", 22, true}, {"fff", 6, false}, {"ggg", 83, true}, {"hhh", 9, false},
        {"iii", 31, true}, {"jjj", 4, false}, {"kkk", 75, true}, {"lll", 8, false},
        {"mmm", 77, true}, {"nnn", 2, false}, {"OOO", 68, true}, {"PPP", 7, false},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        return getValueAt(0, column).getClass();
      }
    };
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
