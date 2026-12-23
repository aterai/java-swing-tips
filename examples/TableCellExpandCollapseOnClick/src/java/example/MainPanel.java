// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private static final int DEFAULT_HEIGHT = 20;

  private MainPanel() {
    super(new BorderLayout());
    JTable table = new JTable(createModel()) {
      @Override public void updateUI() {
        super.updateUI();
        setAutoCreateRowSorter(true);
        setSurrendersFocusOnKeystroke(true);
        setRowHeight(DEFAULT_HEIGHT);
        setDefaultRenderer(RowHeader.class, new RowHeaderRenderer());
        setDefaultEditor(RowHeader.class, new RowHeaderEditor());
        TableColumn column = getColumnModel().getColumn(1);
        column.setCellRenderer(new TextAreaCellRenderer());
        column.setPreferredWidth(160);
      }
    };
    table.getModel().addTableModelListener(e -> updateRowHeight(e, table));
    add(new JScrollPane(table));
    setPreferredSize(new Dimension(320, 240));
  }

  private static void updateRowHeight(TableModelEvent e, JTable table) {
    if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 0) {
      int modelRow = e.getFirstRow();
      int row = table.convertRowIndexToView(modelRow);
      int height = DEFAULT_HEIGHT;
      Object o = table.getModel().getValueAt(modelRow, 0);
      if (o instanceof RowHeader && ((RowHeader) o).isSelected()) {
        // The columns may have been reordered by the user
        int column = table.convertColumnIndexToView(1);
        TableCellRenderer renderer = table.getCellRenderer(row, column);
        height = table.prepareRenderer(renderer, row, column).getPreferredSize().height;
      }
      table.setRowHeight(row, height);
    }
  }

  private static TableModel createModel() {
    String[] columnNames = {"RowHeader", "Description"};
    Object[][] data = {
        {new RowHeader("aaa", true), "0000\n1\n2\n3\n4\n5\n6\n7\n8\n9\n10"},
        {new RowHeader("bbb", false), "1111111"},
        {new RowHeader("ccc", true), "2222222222222\n1\n2\n3"},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        return getValueAt(0, column).getClass();
      }

      @Override public boolean isCellEditable(int row, int column) {
        return column == 0;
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

class TextAreaCellRenderer implements TableCellRenderer {
  private final JTextArea textArea = new JTextArea();

  protected TextAreaCellRenderer() {
    super();
    textArea.setLineWrap(true);
    textArea.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    textArea.setFont(table.getFont());
    textArea.setText(Objects.toString(value, ""));
    textArea.setSize(table.getCellRect(row, column, true).width, 0);
    return textArea;
  }
}

class RowHeader {
  private final String title;
  private final boolean expandable;
  private final boolean selected;

  protected RowHeader(String title, boolean expandable) {
    this(title, expandable, false);
  }

  protected RowHeader(String title, boolean expandable, boolean selected) {
    this.title = title;
    this.expandable = expandable;
    this.selected = selected;
  }

  public String getTitle() {
    return title;
  }

  public boolean isExpandable() {
    return expandable;
  }

  public boolean isSelected() {
    return selected;
  }

  @Override public boolean equals(Object o) {
    return this == o || o instanceof RowHeader && hasSameFields((RowHeader) o);
  }

  private boolean hasSameFields(RowHeader rh) {
    return isExpandable() == rh.isExpandable()
        && isSelected() == rh.isSelected()
        && Objects.equals(getTitle(), rh.getTitle());
  }

  @Override public int hashCode() {
    return Objects.hash(getTitle(), isExpandable(), isSelected());
  }

  // TableRowSorter compares the values as strings
  @Override public String toString() {
    return getTitle();
  }
}

class RowHeaderPanel extends JPanel {
  private final JLabel label = new JLabel(" ");
  private final JCheckBox check = new JCheckBox();

  protected RowHeaderPanel() {
    super(new BorderLayout());
    label.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 0));
    check.setOpaque(false);
    check.setIcon(new CheckIcon());
    Box box = Box.createHorizontalBox();
    box.add(label);
    box.add(Box.createHorizontalGlue());
    box.add(check);
    add(box, BorderLayout.NORTH);
  }

  @Override public final void add(Component comp, Object constraints) {
    super.add(comp, constraints);
  }

  public void setRowHeader(RowHeader header) {
    label.setText(header.getTitle());
    check.setVisible(header.isExpandable());
    check.setSelected(header.isSelected());
  }

  public JCheckBox getCheckBox() {
    return check;
  }
}

class RowHeaderRenderer implements TableCellRenderer {
  private final RowHeaderPanel panel = new RowHeaderPanel();

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    if (value instanceof RowHeader) {
      panel.setRowHeader((RowHeader) value);
    }
    return panel;
  }
}

class RowHeaderEditor extends AbstractCellEditor implements TableCellEditor {
  private final RowHeaderPanel panel = new RowHeaderPanel();
  private transient RowHeader rowHeader;

  protected RowHeaderEditor() {
    super();
    panel.getCheckBox().addActionListener(e -> {
      if (rowHeader != null) {
        String title = rowHeader.getTitle();
        boolean expandable = rowHeader.isExpandable();
        boolean selected = panel.getCheckBox().isSelected();
        rowHeader = new RowHeader(title, expandable, selected);
      }
      fireEditingStopped();
    });
    panel.addMouseListener(new MouseAdapter() {
      @Override public void mousePressed(MouseEvent e) {
        fireEditingStopped();
      }
    });
  }

  @Override public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
    if (value instanceof RowHeader) {
      rowHeader = (RowHeader) value;
      // The editor is shared by all rows, so reset the check box to the state of this row
      panel.setRowHeader(rowHeader);
    }
    return panel;
  }

  @Override public Object getCellEditorValue() {
    return rowHeader;
  }
}

class CheckIcon implements Icon {
  private static final double GLYPH_WIDTH = 10d;
  private static final double GLYPH_HEIGHT = 5d;

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    if (c instanceof AbstractButton) {
      String txt = ((AbstractButton) c).isSelected() ? "∧" : "∨";
      g2.translate(x, y);
      g2.fill(createFlattenedGlyph(g2, c.getFont(), txt));
    }
    g2.dispose();
  }

  // Scale the tall and narrow glyph to a wide one and center it in the icon
  private Shape createFlattenedGlyph(Graphics2D g2, Font font, String txt) {
    Shape glyph = font.createGlyphVector(g2.getFontRenderContext(), txt).getOutline();
    Rectangle2D r = glyph.getBounds2D();
    AffineTransform at = AffineTransform.getTranslateInstance(
        (getIconWidth() - GLYPH_WIDTH) / 2d, (getIconHeight() - GLYPH_HEIGHT) / 2d);
    at.scale(GLYPH_WIDTH / r.getWidth(), GLYPH_HEIGHT / r.getHeight());
    at.translate(-r.getX(), -r.getY());
    return at.createTransformedShape(glyph);
  }

  @Override public int getIconWidth() {
    return 12;
  }

  @Override public int getIconHeight() {
    return 12;
  }
}
