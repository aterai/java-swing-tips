// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.MouseInputListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTable table = new JTable(createModel()) {
      @Override protected JTableHeader createDefaultTableHeader() {
        return new ColumnWidthTableHeader(getColumnModel());
      }
    };
    table.setFillsViewportHeight(true);
    table.setComponentPopupMenu(createPopupMenu(table));
    add(new JScrollPane(table));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JPopupMenu createPopupMenu(JTable table) {
    JPopupMenu popup = new JPopupMenu();
    ButtonGroup group = new ButtonGroup();
    for (AutoResizeMode mode : AutoResizeMode.values()) {
      JMenuItem item = createMenuItem(table, mode.toString(), mode.getAutoResizeMode());
      group.add(item);
      popup.add(item);
    }
    return popup;
  }

  private static JMenuItem createMenuItem(JTable table, String title, int mode) {
    boolean selected = table.getAutoResizeMode() == mode;
    JMenuItem item = new JRadioButtonMenuItem(title, selected);
    item.addActionListener(e -> table.setAutoResizeMode(mode));
    return item;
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

@SuppressWarnings("PMD.LongVariable")
enum AutoResizeMode {
  OFF(JTable.AUTO_RESIZE_OFF),
  NEXT_COLUMN(JTable.AUTO_RESIZE_NEXT_COLUMN),
  SUBSEQUENT_COLUMNS(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS),
  LAST_COLUMN(JTable.AUTO_RESIZE_LAST_COLUMN),
  ALL_COLUMNS(JTable.AUTO_RESIZE_ALL_COLUMNS);

  private final int mode;

  AutoResizeMode(int mode) {
    this.mode = mode;
  }

  public int getAutoResizeMode() {
    return mode;
  }

  @Override public String toString() {
    return "AUTO_RESIZE_" + super.toString();
  }
}

class ColumnWidthTableHeader extends JTableHeader {
  private transient MouseInputListener handler;

  protected ColumnWidthTableHeader(TableColumnModel columnModel) {
    super(columnModel);
  }

  @Override public void updateUI() {
    removeMouseListener(handler);
    removeMouseMotionListener(handler);
    super.updateUI();
    // Add the handler after the listeners of the TableHeaderUI so that it is called last.
    handler = new ColumnWidthResizeHandler();
    addMouseListener(handler);
    addMouseMotionListener(handler);
  }
}

class ColumnWidthResizeHandler extends MouseInputAdapter {
  private final JWindow window = new JWindow();
  private final JToolTip tip = new JToolTip();

  protected ColumnWidthResizeHandler() {
    super();
    window.add(tip);
    window.setAlwaysOnTop(true);
  }

  private static TableColumn getResizingColumn(MouseEvent e) {
    Component c = e.getComponent();
    return c instanceof JTableHeader ? ((JTableHeader) c).getResizingColumn() : null;
  }

  // The rollover column is managed by the TableHeaderUI and follows the mouse cursor,
  // so send a mouse event located at the center of the resizing column to keep it highlighted.
  private static void highlightColumn(MouseEvent e, TableColumn column) {
    JTableHeader header = (JTableHeader) e.getComponent();
    int idx = header.getTable().convertColumnIndexToView(column.getModelIndex());
    Rectangle r = header.getHeaderRect(idx);
    Point center = new Point((int) r.getCenterX(), (int) r.getCenterY());
    dispatchMouseEvent(e, MouseEvent.MOUSE_ENTERED, center);
  }

  private static void dispatchMouseEvent(MouseEvent e, int id, Point p) {
    Component c = e.getComponent();
    c.dispatchEvent(new MouseEvent(
        c, id, e.getWhen(), e.getModifiersEx(), p.x, p.y, 0, false));
  }

  private Point getToolTipLocation(MouseEvent e) {
    Point p = e.getPoint();
    SwingUtilities.convertPointToScreen(p, e.getComponent());
    p.translate(0, -window.getHeight());
    return p;
  }

  @Override public void mouseDragged(MouseEvent e) {
    TableColumn column = getResizingColumn(e);
    if (column != null) {
      // JTable#doLayout() may shrink the resizing column to fit the table width,
      // so perform the pending layout before reading the column width.
      RepaintManager.currentManager(e.getComponent()).validateInvalidComponents();
      tip.setTipText(String.format("Width: %dpx", column.getWidth()));
      window.pack();
      window.setLocation(getToolTipLocation(e));
      if (!window.isVisible()) {
        window.setVisible(true);
      }
      highlightColumn(e, column);
    }
  }

  @Override public void mouseExited(MouseEvent e) {
    TableColumn column = getResizingColumn(e);
    if (column != null) {
      highlightColumn(e, column);
    }
  }

  @Override public void mouseReleased(MouseEvent e) {
    // Release the native window; it is recreated by pack() on the next drag.
    window.dispose();
    // Clear the highlight when the mouse is released outside the header.
    if (!e.getComponent().contains(e.getPoint())) {
      dispatchMouseEvent(e, MouseEvent.MOUSE_EXITED, e.getPoint());
    }
  }
}
