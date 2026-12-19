// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public final class MainPanel extends JPanel {
  private static final Color WARNING_COLOR = new Color(0xFF_C8_C8);
  private final JTextField field = new JTextField("ab+");
  private final HighlightTableCellRenderer renderer = new HighlightTableCellRenderer();
  private final transient TableRowSorter<? extends TableModel> sorter;

  private MainPanel() {
    super(new BorderLayout(5, 5));
    TableModel model = makeModel();
    JTable table = new JTable(model);
    sorter = new TableRowSorter<>(model);
    table.setRowSorter(sorter);
    table.setDefaultRenderer(String.class, renderer);
    table.setFillsViewportHeight(true);

    field.getDocument().addDocumentListener(new DocumentListener() {
      @Override public void insertUpdate(DocumentEvent e) {
        fireDocumentChangeEvent();
      }

      @Override public void removeUpdate(DocumentEvent e) {
        fireDocumentChangeEvent();
      }

      @Override public void changedUpdate(DocumentEvent e) {
        /* not needed */
      }
    });
    fireDocumentChangeEvent();

    JPanel p = new JPanel(new BorderLayout(5, 5));
    p.add(new JLabel("regex pattern:"), BorderLayout.WEST);
    p.add(field);
    p.add(Box.createVerticalStrut(2), BorderLayout.SOUTH);
    p.setBorder(BorderFactory.createTitledBorder("Search"));

    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(table));
    setPreferredSize(new Dimension(320, 240));
  }

  private static TableModel makeModel() {
    String[] columnNames = {"A", "B"};
    Object[][] data = {
        {"aaa", "bb aa cc"}, {"bbb", "def"},
        {"ccc bbb aaa bbb aae abe", "xxx"}, {"ddd aaa bbb bbb", "cc bb aa"},
        {"cc cc bb bb aaa bb bb e", "xxx"}, {"ddd aaa b bb bb", "cc bb aa"}};
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        return String.class;
      }
    };
  }

  public void fireDocumentChangeEvent() {
    field.setBackground(Color.WHITE);
    String regex = field.getText().trim();
    try {
      // An empty pattern matches all rows and adds no highlights
      Pattern pattern = Pattern.compile(regex);
      sorter.setRowFilter(RowFilter.regexFilter(regex));
      renderer.setPattern(pattern);
    } catch (PatternSyntaxException ex) {
      // Keep the rows and highlights of the last valid pattern
      field.setBackground(WARNING_COLOR);
    }
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    try {
      UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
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

class HighlightTableCellRenderer extends DefaultTableCellRenderer {
  private Pattern pattern = Pattern.compile("");

  public void setPattern(Pattern newPattern) {
    pattern = newPattern;
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    String txt = highlight(Objects.toString(value, ""));
    return super.getTableCellRendererComponent(table, txt, isSelected, hasFocus, row, column);
  }

  private String highlight(String txt) {
    Matcher matcher = pattern.matcher(txt);
    StringBuilder buf = new StringBuilder(100);
    buf.append("<html>");
    int pos = 0;
    while (matcher.find()) {
      int start = matcher.start();
      int end = matcher.end();
      // Skip empty matches (e.g. "a*"), Matcher#find() advances past them by itself
      if (end > start) {
        buf.append(txt, pos, start)
            .append("<span style='color:#000000; background-color:#FFFF00'>")
            .append(txt, start, end)
            .append("</span>");
        pos = end;
      }
    }
    // Return the original text if there is nothing to highlight
    return pos > 0 ? buf.append(txt.substring(pos)).toString() : txt;
  }
}
