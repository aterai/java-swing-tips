// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.UIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    TableModel model = createModel();
    JTable table = new RolloverTable(model);
    table.setAutoCreateRowSorter(true);
    JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
    split.setTopComponent(new JScrollPane(new JTable(model)));
    split.setBottomComponent(new JScrollPane(table));
    split.setResizeWeight(.5);
    add(split);
    setPreferredSize(new Dimension(320, 240));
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

class RolloverTable extends JTable {
  private transient HighlightListener highlighter;

  protected RolloverTable(TableModel model) {
    super(model);
  }

  @Override public void updateUI() {
    // Remove the previous listener, since updateUI() is called on every LookAndFeel change
    removeMouseListener(highlighter);
    removeMouseMotionListener(highlighter);
    setDefaultRenderer(Object.class, null);
    setDefaultRenderer(Number.class, null);
    setDefaultRenderer(Boolean.class, null);
    super.updateUI();
    highlighter = new HighlightListener();
    addMouseListener(highlighter);
    addMouseMotionListener(highlighter);
    setDefaultRenderer(Object.class, new RolloverDefaultTableCellRenderer(highlighter));
    setDefaultRenderer(Number.class, new RolloverNumberRenderer(highlighter));
    setDefaultRenderer(Boolean.class, new RolloverBooleanRenderer(highlighter));
  }

  @Override public Component prepareEditor(TableCellEditor editor, int row, int column) {
    Component c = super.prepareEditor(editor, row, column);
    if (c instanceof JCheckBox) {
      c.setBackground(getSelectionBackground());
    }
    return c;
  }
}

class HighlightListener extends MouseAdapter {
  private int viewRowIndex = -1;
  private int viewColumnIndex = -1;

  @Override public void mouseExited(MouseEvent e) {
    updateHighlightedCell((JTable) e.getComponent(), -1, -1);
  }

  @Override public void mouseMoved(MouseEvent e) {
    JTable table = (JTable) e.getComponent();
    Point pt = e.getPoint();
    updateHighlightedCell(table, table.rowAtPoint(pt), table.columnAtPoint(pt));
  }

  // @see https://github.com/sjas/swingset3/blob/master/trunk/SwingSet3/src/com/sun/swingset3/demos/table/HyperlinkCellRenderer.java
  private void updateHighlightedCell(JTable table, int row, int column) {
    if (viewRowIndex != row || viewColumnIndex != column) {
      // JTable#getCellRect(...) returns an empty rectangle if the row or column is -1,
      // so nothing is repainted for a position outside the cells
      table.repaint(table.getCellRect(viewRowIndex, viewColumnIndex, false));
      viewRowIndex = row;
      viewColumnIndex = column;
      table.repaint(table.getCellRect(viewRowIndex, viewColumnIndex, false));
    }
  }

  public boolean isHighlightedCell(int row, int column) {
    return viewRowIndex == row && viewColumnIndex == column;
  }
}

class RolloverDefaultTableCellRenderer extends DefaultTableCellRenderer {
  private static final Color HIGHLIGHT = new Color(0xFF_96_32);
  private final transient HighlightListener highlighter;

  protected RolloverDefaultTableCellRenderer(HighlightListener highlighter) {
    super();
    this.highlighter = highlighter;
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    Component c = super.getTableCellRendererComponent(
        table, value, isSelected, hasFocus, row, column);
    boolean highlightedCell = highlighter.isHighlightedCell(row, column);
    String fmt = highlightedCell ? "<html><u>%s" : "%s";
    if (c instanceof JLabel) {
      ((JLabel) c).setText(String.format(fmt, Objects.toString(value, "")));
    }
    Color selectionFgc = table.getSelectionForeground();
    Color selectionBgc = table.getSelectionBackground();
    if (highlightedCell) {
      c.setForeground(isSelected ? selectionFgc : HIGHLIGHT);
      c.setBackground(isSelected ? selectionBgc.darker() : table.getBackground());
    } else {
      c.setForeground(isSelected ? selectionFgc : table.getForeground());
      c.setBackground(isSelected ? selectionBgc : table.getBackground());
    }
    return c;
  }
}

class RolloverNumberRenderer extends RolloverDefaultTableCellRenderer {
  protected RolloverNumberRenderer(HighlightListener highlighter) {
    super(highlighter);
  }

  @Override public void updateUI() {
    super.updateUI();
    setHorizontalAlignment(RIGHT);
  }
}

class RolloverBooleanRenderer implements TableCellRenderer, UIResource {
  private final HighlightListener highlighter;
  private final JCheckBox check = new CellCheckBox();

  protected RolloverBooleanRenderer(HighlightListener highlighter) {
    this.highlighter = highlighter;
    // The JCheckBox constructor resets the alignment set in updateUI() to LEADING
    check.setHorizontalAlignment(SwingConstants.CENTER);
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    check.getModel().setRollover(highlighter.isHighlightedCell(row, column));
    if (isSelected) {
      check.setForeground(table.getSelectionForeground());
      check.setBackground(table.getSelectionBackground());
    } else {
      check.setForeground(table.getForeground());
      check.setBackground(table.getBackground());
    }
    check.setSelected(Objects.equals(value, true));
    return check;
  }
}

class CellCheckBox extends JCheckBox {
  @Override public void updateUI() {
    super.updateUI();
    setBorderPainted(true);
    setRolloverEnabled(true);
    setOpaque(true);
    setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
  }

  // Overridden for performance reasons. ---->
  @Override public boolean isOpaque() {
    Object o = SwingUtilities.getAncestorOfClass(JTable.class, this);
    return o instanceof JTable ? colorNotMatch((JTable) o) : super.isOpaque();
  }

  private boolean colorNotMatch(JTable t) {
    Color bgc = getBackground();
    boolean colorMatch = bgc != null && bgc.equals(t.getBackground()) && t.isOpaque();
    return !colorMatch && super.isOpaque();
  }

  @Override protected void firePropertyChange(String propertyName, Object ov, Object nv) {
    /* Overridden for performance reasons. */
  }

  @Override public void firePropertyChange(String propertyName, boolean ov, boolean nv) {
    /* Overridden for performance reasons. */
  }

  @Override public void repaint() {
    /* Overridden for performance reasons. */
  }

  @Override public void repaint(Rectangle r) {
    /* Overridden for performance reasons. */
  }

  @Override public void invalidate() {
    /* Overridden for performance reasons. */
  }

  @Override public void validate() {
    /* Overridden for performance reasons. */
  }

  @Override public void revalidate() {
    /* Overridden for performance reasons. */
  }
  // <---- Overridden for performance reasons.
}
