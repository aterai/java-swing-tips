// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.plaf.metal.MetalComboBoxUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTextField widthField = new JTextField(5);
    widthField.setEditable(false);

    JTextField heightField = new JTextField(5);
    heightField.setEditable(false);

    TableModel model = createTableModel();
    JComboBox<PaperSize> combo = new DropdownTableComboBox(PaperSize.values(), model);
    combo.addItemListener(e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        PaperSize item = (PaperSize) e.getItem();
        widthField.setText(Integer.toString(item.getWidth()));
        heightField.setText(Integer.toString(item.getHeight()));
      }
    });
    ListCellRenderer<? super PaperSize> renderer = combo.getRenderer();
    combo.setRenderer(new PaperSizeListCellRenderer(renderer));
    EventQueue.invokeLater(() -> combo.setSelectedIndex(3));

    Box box = Box.createHorizontalBox();
    box.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    box.add(combo);
    box.add(Box.createHorizontalStrut(15));
    box.add(new JLabel("width: "));
    box.add(widthField);
    box.add(Box.createHorizontalStrut(5));
    box.add(new JLabel("height: "));
    box.add(heightField);
    box.add(Box.createHorizontalGlue());

    JMenuBar mb = new JMenuBar();
    mb.add(LookAndFeelUtils.createLookAndFeelMenu());
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(mb));

    add(box, BorderLayout.NORTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private static TableModel createTableModel() {
    String[] columnNames = {"A series", "width", "height"};
    DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
      @Override public Class<?> getColumnClass(int column) {
        return column == 0 ? String.class : Integer.class;
      }

      @Override public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
    for (PaperSize v : PaperSize.values()) {
      Object[] row = {v.getSeries(), v.getWidth(), v.getHeight()};
      model.addRow(row);
    }
    return model;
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

enum PaperSize {
  A1("A1", 594, 841),
  A2("A2", 420, 594),
  A3("A3", 297, 420),
  A4("A4", 210, 297),
  A5("A5", 148, 210),
  A6("A6", 105, 148);
  private final String series;
  private final int width;
  private final int height;

  /* default */ PaperSize(String series, int width, int height) {
    this.series = series;
    this.width = width;
    this.height = height;
  }

  /* default */ String getSeries() {
    return series;
  }

  /* default */ int getWidth() {
    return width;
  }

  /* default */ int getHeight() {
    return height;
  }

  @Override public String toString() {
    return String.format("%s(%dx%d)", series, width, height);
  }
}

class PaperSizeListCellRenderer implements ListCellRenderer<PaperSize> {
  private final ListCellRenderer<? super PaperSize> renderer;

  protected PaperSizeListCellRenderer(ListCellRenderer<? super PaperSize> renderer) {
    this.renderer = renderer;
  }

  @Override public Component getListCellRendererComponent(JList<? extends PaperSize> list, PaperSize value, int index, boolean isSelected, boolean cellHasFocus) {
    Component c = renderer.getListCellRendererComponent(
        list, value, index, isSelected, cellHasFocus);
    if (isSelected) {
      c.setBackground(list.getSelectionBackground());
      c.setForeground(list.getSelectionForeground());
    } else {
      c.setBackground(list.getBackground());
      c.setForeground(list.getForeground());
    }
    if (c instanceof JLabel) {
      JLabel l = (JLabel) c;
      l.setOpaque(true);
      l.setText(Objects.isNull(value) ? "" : value.getSeries());
    }
    return c;
  }
}

class DropdownTableComboBox extends JComboBox<PaperSize> {
  private final JTable table = new DropdownTable();

  protected DropdownTableComboBox(PaperSize[] paperSizes, TableModel tableModel) {
    super(paperSizes);
    table.setModel(tableModel);
  }

  @Override public void updateUI() {
    super.updateUI();
    // The JTable is not in the component hierarchy while the dropdown list is hidden,
    // so SwingUtilities#updateComponentTreeUI(...) does not reach it.
    // JTable#updateUI() does not update the JTableHeader either,
    // because the header still has a parent (the JScrollPane of the previous popup)
    EventQueue.invokeLater(() -> {
      SwingUtilities.updateComponentTreeUI(table);
      SwingUtilities.updateComponentTreeUI(table.getTableHeader());
      setUI(new MetalComboBoxUI() {
        @Override protected ComboPopup createPopup() {
          return new ComboTablePopup(comboBox, table);
        }
      });
    });
  }
}

class DropdownTable extends JTable {
  private transient RowHighlightListener highlighter;

  @Override public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
    Component c = super.prepareRenderer(renderer, row, column);
    if (highlighter != null && highlighter.isHighlightedRow(row)) {
      c.setForeground(getSelectionForeground());
      c.setBackground(blend(getSelectionBackground(), getBackground()));
    } else if (isRowSelected(row)) {
      c.setForeground(getSelectionForeground());
      c.setBackground(getSelectionBackground());
    } else {
      c.setForeground(getForeground());
      c.setBackground(getBackground());
    }
    return c;
  }

  // Color#brighter() turns a light selection color (such as the one of
  // MetalLookAndFeel: 184, 207, 229) into white, which is the same as the background
  private static Color blend(Color c1, Color c2) {
    return new Color(
        (c1.getRed() + c2.getRed()) / 2,
        (c1.getGreen() + c2.getGreen()) / 2,
        (c1.getBlue() + c2.getBlue()) / 2);
  }

  @Override public void updateUI() {
    // Changing to Nimbus LAF and back doesn't reset look and feel of JTable completely
    // https://bugs.openjdk.org/browse/JDK-6788475
    // Set a temporary ColorUIResource to avoid this issue
    setSelectionForeground(new ColorUIResource(Color.RED));
    setSelectionBackground(new ColorUIResource(Color.RED));
    removeMouseListener(highlighter);
    removeMouseMotionListener(highlighter);
    super.updateUI();
    // SynthTableUI#uninstallDefaults() restores the default renderers that were
    // replaced when it was installed, after JTable#updateUI() has updated the UI
    // of the current default renderers, so update them again here.
    for (Object renderer : defaultRenderersByColumnClass.values()) {
      if (renderer instanceof JComponent) {
        ((JComponent) renderer).updateUI();
      }
    }
    highlighter = new RowHighlightListener();
    addMouseListener(highlighter);
    addMouseMotionListener(highlighter);
    setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    getTableHeader().setReorderingAllowed(false);
  }
}

class ComboTablePopup extends BasicComboPopup {
  private static final int POPUP_WIDTH = 240;
  private final JTable table;
  private final JScrollPane scroll;
  private final transient ItemListener itemListener;
  private final transient MouseListener mouseListener;

  // Java 8: protected ComboTablePopup(JComboBox<?> combo, JTable table) {
  // Java 9: protected ComboTablePopup(JComboBox<Object> combo, JTable table) {
  @SuppressWarnings("unchecked")
  protected ComboTablePopup(JComboBox combo, JTable table) {
    super(combo);
    this.table = table;
    this.scroll = new JScrollPane(table);

    itemListener = e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        setRowSelection(combo.getSelectedIndex());
      }
    };
    combo.addItemListener(itemListener);

    mouseListener = new MouseAdapter() {
      @Override public void mousePressed(MouseEvent e) {
        int row = table.rowAtPoint(e.getPoint());
        if (row >= 0) {
          combo.setSelectedIndex(row);
          setVisible(false);
        }
      }
    };
    table.addMouseListener(mouseListener);
  }

  @Override public void uninstallingUI() {
    comboBox.removeItemListener(itemListener);
    table.removeMouseListener(mouseListener);
    super.uninstallingUI();
  }

  // JPopupMenu#setVisible(true) is called from both BasicComboPopup#show()
  // (keyboard: Alt+Down, F4, ...) and #togglePopup() (mouse click)
  @Override public void setVisible(boolean visible) {
    if (visible) {
      // The ItemListener is not notified of the item selected before this popup was created
      // (such as the initial item set in the JComboBox constructor)
      setRowSelection(comboBox.getSelectedIndex());
      Insets ins = scroll.getInsets();
      int tableHeight = table.getPreferredSize().height;
      int headerHeight = table.getTableHeader().getPreferredSize().height;
      int scrollHeight = tableHeight + headerHeight + ins.top + ins.bottom;
      scroll.setPreferredSize(new Dimension(POPUP_WIDTH, scrollHeight));
      removeAll();
      add(scroll);
      setBorderPainted(false);
      // setBorder(BorderFactory.createEmptyBorder());
    }
    super.setVisible(visible);
  }

  private void setRowSelection(int index) {
    if (index >= 0) {
      table.setRowSelectionInterval(index, index);
      table.scrollRectToVisible(table.getCellRect(index, 0, true));
    } else {
      table.clearSelection();
    }
  }
}

class RowHighlightListener extends MouseAdapter {
  private int highlightedRow = -1;

  public boolean isHighlightedRow(int row) {
    return highlightedRow == row;
  }

  private void updateHighlightedRow(MouseEvent e) {
    Component c = e.getComponent();
    if (c instanceof JTable) {
      int row = ((JTable) c).rowAtPoint(e.getPoint());
      if (row != highlightedRow) {
        highlightedRow = row;
        c.repaint();
      }
    }
  }

  @Override public void mouseMoved(MouseEvent e) {
    updateHighlightedRow(e);
  }

  @Override public void mouseDragged(MouseEvent e) {
    updateHighlightedRow(e);
  }

  @Override public void mouseExited(MouseEvent e) {
    highlightedRow = -1;
    e.getComponent().repaint();
  }
}

final class LookAndFeelUtils {
  private static String lookAndFeel = UIManager.getLookAndFeel().getClass().getName();

  private LookAndFeelUtils() {
    /* Singleton */
  }

  public static JMenu createLookAndFeelMenu() {
    JMenu menu = new JMenu("LookAndFeel");
    ButtonGroup buttonGroup = new ButtonGroup();
    for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
      AbstractButton b = createButton(info);
      initLookAndFeelAction(info, b);
      menu.add(b);
      buttonGroup.add(b);
    }
    return menu;
  }

  private static AbstractButton createButton(UIManager.LookAndFeelInfo info) {
    boolean selected = info.getClassName().equals(lookAndFeel);
    return new JRadioButtonMenuItem(info.getName(), selected);
  }

  public static void initLookAndFeelAction(UIManager.LookAndFeelInfo info, AbstractButton b) {
    String cmd = info.getClassName();
    b.setText(info.getName());
    b.setActionCommand(cmd);
    b.setHideActionText(true);
    b.addActionListener(e -> setLookAndFeel(cmd));
  }

  private static void setLookAndFeel(String newLookAndFeel) {
    String oldLookAndFeel = lookAndFeel;
    if (!oldLookAndFeel.equals(newLookAndFeel)) {
      try {
        UIManager.setLookAndFeel(newLookAndFeel);
        lookAndFeel = newLookAndFeel;
      } catch (UnsupportedLookAndFeelException ignored) {
        Toolkit.getDefaultToolkit().beep();
      } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
        Logger.getGlobal().severe(ex::getMessage);
        return;
      }
      updateLookAndFeel();
      // firePropertyChange("lookAndFeel", oldLookAndFeel, newLookAndFeel);
    }
  }

  private static void updateLookAndFeel() {
    for (Window window : Window.getWindows()) {
      SwingUtilities.updateComponentTreeUI(window);
    }
  }
}
