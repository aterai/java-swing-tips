// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.Collections;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    UIManager.put("CheckBoxMenuItem.doNotCloseOnMouseClick", true);
    JTable table = new JTable(new DefaultTableModel(12, 8));
    table.getTableHeader().setComponentPopupMenu(new TableHeaderPopupMenu(table));

    add(new JScrollPane(table));
    setPreferredSize(new Dimension(320, 240));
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

final class TableHeaderPopupMenu extends JPopupMenu {
  /* default */ TableHeaderPopupMenu(JTable table) {
    super();
    TableColumnModel columnModel = table.getColumnModel();
    for (TableColumn tableColumn : Collections.list(columnModel.getColumns())) {
      add(createCheckBoxMenuItem(tableColumn, columnModel));
    }
  }

  private JMenuItem createCheckBoxMenuItem(TableColumn column, TableColumnModel model) {
    String name = Objects.toString(column.getHeaderValue());
    JMenuItem item = new JCheckBoxMenuItem(name, true);
    item.addItemListener(e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        addColumn(model, column);
      } else {
        model.removeColumn(column);
      }
      updateMenuItems(model);
    });
    return item;
  }

  // Restore the column near its original position instead of appending it to the end
  private static void addColumn(TableColumnModel model, TableColumn column) {
    int modelIndex = column.getModelIndex();
    int count = model.getColumnCount();
    int target = IntStream.range(0, count)
        .filter(i -> model.getColumn(i).getModelIndex() > modelIndex)
        .findFirst()
        .orElse(count);
    model.addColumn(column);
    model.moveColumn(count, target);
  }

  @Override public void show(Component c, int x, int y) {
    if (c instanceof JTableHeader) {
      JTableHeader header = (JTableHeader) c;
      // Clear the dragged column to avoid ArrayIndexOutOfBoundsException
      // when a column is removed while the popup stays open (Java 9+)
      header.setDraggedColumn(null);
      header.repaint();
      header.getTable().repaint();
      updateMenuItems(header.getColumnModel());
      super.show(c, x, y);
    }
  }

  // Prevent all columns from being hidden by disabling the last selected item
  private void updateMenuItems(TableColumnModel model) {
    boolean isOnlyOne = model.getColumnCount() == 1;
    descendants(this)
        .map(MenuElement::getComponent)
        .forEach(c -> c.setEnabled(!isOnlyOne || !isSelected(c)));
  }

  private static boolean isSelected(Component c) {
    return c instanceof AbstractButton && ((AbstractButton) c).isSelected();
  }

  private static Stream<MenuElement> descendants(MenuElement me) {
    return Stream.of(me.getSubElements())
        .flatMap(m -> Stream.concat(Stream.of(m), descendants(m)));
  }
}
