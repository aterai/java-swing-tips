// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private static final String SEE = "See Also: Constant Field Values";

  private MainPanel() {
    super(new BorderLayout());
    JTable table = new JTable(createModel()) {
      @Override public void updateUI() {
        setColumnCellRenderer(null);
        super.updateUI();
        setColumnCellRenderer(new ColumnSpanningCellRenderer());
      }

      private void setColumnCellRenderer(TableCellRenderer renderer) {
        TableColumnModel cm = getColumnModel();
        for (int i = 0; i < cm.getColumnCount(); i++) {
          TableColumn c = cm.getColumn(i);
          c.setCellRenderer(renderer);
          c.setMinWidth(50);
        }
      }
    };
    table.setAutoCreateRowSorter(true);
    table.getTableHeader().setReorderingAllowed(false);
    table.setRowSelectionAllowed(true);
    // table.setFocusable(false);
    table.setFillsViewportHeight(true);
    table.setShowVerticalLines(false);
    table.setIntercellSpacing(new Dimension(0, 1));
    table.setRowHeight(56);
    add(new JScrollPane(table));
    setPreferredSize(new Dimension(320, 240));
  }

  private static TableModel createModel() {
    String[] columnNames = {"A", "B"};
    Object[][] data = {
        {createOptionPaneDescription("error"), SEE},
        {createOptionPaneDescription("information"), SEE},
        {createOptionPaneDescription("question"), SEE},
        {createOptionPaneDescription("warning"), SEE},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
  }

  private static OptionPaneDescription createOptionPaneDescription(String type) {
    String key = type + "Icon";
    Icon icon = UIManager.getIcon("OptionPane." + key);
    String declaration = "public static final int " + type.toUpperCase(Locale.ENGLISH) + "_MESSAGE";
    String usage = "Used for " + type + " messages.";
    String text = String.join("\n", declaration, usage);
    return new OptionPaneDescription(key, icon, text);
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

class ColumnSpanningCellRenderer implements TableCellRenderer {
  private static final int ICON_COLUMN = 0;
  private final JTextArea textArea = new JTextArea(2, 999_999);
  private final JLabel label = new JLabel();
  private final JLabel iconLabel = new JLabel();
  private final JScrollPane scroll = new JScrollPane(textArea);
  private final JPanel renderer = new JPanel(new BorderLayout());

  protected ColumnSpanningCellRenderer() {
    scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setBorder(BorderFactory.createEmptyBorder());
    scroll.setViewportBorder(BorderFactory.createEmptyBorder());
    scroll.setOpaque(false);
    scroll.getViewport().setOpaque(false);

    textArea.setBorder(BorderFactory.createEmptyBorder());
    textArea.setMargin(new Insets(0, 0, 0, 0));
    textArea.setForeground(Color.RED);
    textArea.setEditable(false);
    textArea.setFocusable(false);
    textArea.setOpaque(false);

    iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
    iconLabel.setOpaque(false);

    Border inside = BorderFactory.createEmptyBorder(2, 2, 2, 2);
    Border outside = BorderFactory.createMatteBorder(0, 0, 1, 1, Color.GRAY);
    label.setBorder(BorderFactory.createCompoundBorder(outside, inside));

    renderer.setOpaque(true);
    renderer.add(label, BorderLayout.NORTH);
    renderer.add(iconLabel, BorderLayout.WEST);
    renderer.add(scroll);
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    // All columns share the icon and text stored in the first column of the same row
    int modelRow = table.convertRowIndexToModel(row);
    Object o = table.getModel().getValueAt(modelRow, ICON_COLUMN);
    OptionPaneDescription d = o instanceof OptionPaneDescription
        ? (OptionPaneDescription) o
        : new OptionPaneDescription(Objects.toString(o, ""), null, "");
    iconLabel.setIcon(d.getIcon());
    textArea.setText(d.getText());

    boolean isIconColumn = column == ICON_COLUMN;
    iconLabel.setVisible(isIconColumn);
    label.setText(isIconColumn ? d.getTitle() : Objects.toString(value, ""));

    // Shift the text horizontally so that it appears to continue from the previous column.
    // The y-coordinate of the cell must not be used because the text always starts at the top.
    int x = table.getCellRect(row, column, false).x;
    int textX = isIconColumn ? x : x - iconLabel.getPreferredSize().width;
    scroll.getViewport().setViewPosition(new Point(textX, 0));

    Color bgc = isSelected ? Color.ORANGE : Color.WHITE;
    renderer.setBackground(bgc);
    // NimbusLookAndFeel paints the background of a JTextArea even if it is not opaque
    textArea.setBackground(bgc);
    return renderer;
  }
}

class OptionPaneDescription {
  private final String title;
  private final Icon icon;
  private final String text;

  protected OptionPaneDescription(String title, Icon icon, String text) {
    this.title = title;
    this.icon = icon;
    this.text = text;
  }

  public String getTitle() {
    return title;
  }

  public Icon getIcon() {
    return icon;
  }

  public String getText() {
    return text;
  }

  // Used by TableRowSorter to compare the values of the first column
  @Override public String toString() {
    return title;
  }
}
