// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTable table = new RoundSelectionTable(createModel());
    table.setAutoCreateRowSorter(true);
    JScrollPane scroll = new JScrollPane(table);
    scroll.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setOpaque(true);
    add(scroll);
    setPreferredSize(new Dimension(320, 240));
  }

  private static DefaultTableModel createModel() {
    String[] columnNames = {"A", "B", "C", "Integer"};
    Object[][] data = {
        {"aaa", "aa", "a", 12},
        {"bbb", "bb", "b", 5},
        {"ccc", "cc", "c", 92},
        {"ddd", "dd", "d", 0},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        // Do not derive the class from the cell value, as it becomes null
        // when an empty string is entered in the Integer column.
        return column == 3 ? Integer.class : String.class;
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

class RoundSelectionTable extends JTable {
  protected RoundSelectionTable(TableModel model) {
    super(model);
  }

  @Override public void updateUI() {
    super.updateUI();
    setRowHeight(24);
    setIntercellSpacing(new Dimension(0, 3));
    setShowGrid(false);
    setRowSelectionAllowed(true);
    setFillsViewportHeight(true);
    TableColumnModel columns = getColumnModel();
    TableCellRenderer r = new RoundSelectionRenderer();
    for (int i = 0; i < columns.getColumnCount(); i++) {
      columns.getColumn(i).setCellRenderer(r);
    }
    updateScrollPaneBackground();
  }

  // The table has no parent yet when updateUI() is called from the constructor,
  // so the background also has to be updated when the table is added to a JScrollPane.
  @Override protected void configureEnclosingScrollPane() {
    super.configureEnclosingScrollPane();
    updateScrollPaneBackground();
  }

  private void updateScrollPaneBackground() {
    Container c = SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
    if (c instanceof JScrollPane) {
      JScrollPane scroll = (JScrollPane) c;
      Color bgc = UIManager.getColor("Table.background");
      scroll.setBackground(bgc);
      scroll.getViewport().setBackground(bgc);
    }
  }
}

class RoundSelectionRenderer extends DefaultTableCellRenderer {
  private static final double ARC = 6d;
  private boolean firstColumn;
  private boolean lastColumn;
  private boolean leadRow;

  @Override protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    Shape shape = createSelectionShape();
    g2.setColor(getBackground().brighter());
    g2.fill(shape);
    if (leadRow) {
      g2.setColor(getBackground());
      g2.draw(shape);
    }
    g2.dispose();
    super.paintComponent(g);
  }

  // Extend the sides adjacent to other cells beyond the cell bounds so that
  // their rounded corners and borders are clipped and the row looks continuous.
  private Shape createSelectionShape() {
    double left = firstColumn ? 0d : -ARC;
    double right = getWidth() - 1d + (lastColumn ? 0d : ARC);
    double height = getHeight() - 1d;
    return new RoundRectangle2D.Double(left, 0d, right - left, height, ARC, ARC);
  }

  @Override public Component getTableCellRendererComponent(
      JTable table, Object value,
      boolean isSelected, boolean hasFocus,
      int row, int column) {
    Component c = super.getTableCellRendererComponent(
        table, value, isSelected, false, row, column);
    if (c instanceof JLabel) {
      JLabel l = (JLabel) c;
      l.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
      l.setOpaque(false);
      l.setHorizontalAlignment(value instanceof Number ? RIGHT : LEFT);
    }
    firstColumn = column == 0;
    lastColumn = column == table.getColumnCount() - 1;
    leadRow = table.getSelectionModel().getLeadSelectionIndex() == row;
    return c;
  }
}
