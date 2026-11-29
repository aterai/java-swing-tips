// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.geom.Line2D;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.LayerUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1));
    add(new JScrollPane(createTable()));
    add(new JLayer<>(new JScrollPane(createTable()), new VerticalRulesLayerUI()));
    setPreferredSize(new Dimension(320, 240));
  }

  private static TableModel createModel() {
    String[] columnNames = {"A1", "B1", "A2", "B2"};
    Object[][] data = {
        {1, 33, 5, 7},
        {2, 35, 6, 11},
        {3, 34, 7, 12},
        {4, 35, 8, 9},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        return getValueAt(0, column).getClass();
      }
    };
  }

  private static JTable createTable() {
    return new JTable(createModel()) {
      @Override public void updateUI() {
        super.updateUI();
        setFillsViewportHeight(true);
        setShowVerticalLines(false);
        setShowHorizontalLines(false);
        setIntercellSpacing(new Dimension());
        setAutoCreateRowSorter(true);
        getTableHeader().setReorderingAllowed(false);
      }

      @Override public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        if (c instanceof JComponent) {
          ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 3));
        }
        return c;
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

class VerticalRulesLayerUI extends LayerUI<JScrollPane> {
  @Override public void paint(Graphics g, JComponent c) {
    super.paint(g, c);
    if (c instanceof JLayer) {
      Component view = ((JLayer<?>) c).getView();
      if (view instanceof JScrollPane) {
        paintVerticalRules(g, (JScrollPane) view);
      }
    }
  }

  private static void paintVerticalRules(Graphics g, JScrollPane scroll) {
    Component view = scroll.getViewport().getView();
    if (!(view instanceof JTable)) {
      return;
    }
    JTable table = (JTable) view;
    // Use the view column count, as getCellRect(...) expects a view column index
    int columnCount = table.getColumnCount();
    if (columnCount > 0 && columnCount % 2 == 0) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setPaint(UIManager.getColor("Table.gridColor"));
      Rectangle cell = table.getCellRect(0, columnCount / 2 - 1, false);
      // Convert from JTable coordinates to JScrollPane (= JLayer) coordinates,
      // taking the JScrollPane border insets and horizontal scrolling into account
      Point pt = SwingUtilities.convertPoint(table, cell.x + cell.width, 0, scroll);
      Rectangle r = SwingUtilities.calculateInnerArea(scroll, null);
      double x1 = pt.x;
      g2.draw(new Line2D.Double(x1, r.getY(), x1, r.getMaxY()));
      double x2 = x1 + 2d;
      g2.draw(new Line2D.Double(x2, r.getY(), x2, r.getMaxY()));
      g2.dispose();
    }
  }
}
