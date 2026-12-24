// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Collections;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private final SpinnerNumberModel model = new SpinnerNumberModel(0, -1, 3, 1);
  private final JComboBox<SortOrder> combo = new JComboBox<>(SortOrder.values());

  private MainPanel() {
    super(new BorderLayout());
    JTextArea log = new JTextArea();
    JFileChooser fileChooser = createFileChooser();
    JButton button = new JButton("open") {
      @Override public void updateUI() {
        super.updateUI();
        SwingUtilities.updateComponentTreeUI(fileChooser);
      }
    };
    button.addActionListener(e -> {
      int retValue = fileChooser.showOpenDialog(getRootPane());
      if (retValue == JFileChooser.APPROVE_OPTION) {
        log.setText(fileChooser.getSelectedFile().getAbsolutePath());
      }
    });
    JPanel p = new JPanel();
    p.setBorder(BorderFactory.createTitledBorder("JFileChooser"));
    p.add(new JLabel("SortKey column:"));
    p.add(new JSpinner(model));
    p.add(combo);
    p.add(button);
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(log));
    setPreferredSize(new Dimension(320, 240));
  }

  private JFileChooser createFileChooser() {
    return new JFileChooser() {
      // Do not initialize this field explicitly: the initializer runs after the
      // super constructor and would discard the listener set in updateUI()
      private transient AncestorListener handler;

      @Override public void updateUI() {
        removeAncestorListener(handler);
        super.updateUI();
        handler = new TableSortKeyHandler();
        addAncestorListener(handler);
      }
    };
  }

  private static void setTableSortKey(JTable table, int column, SortOrder order) {
    RowSorter<? extends TableModel> sorter = table.getRowSorter();
    if (sorter != null) {
      // An UNSORTED key is treated the same as no key, otherwise it would
      // prevent the sort column from being changed the next time
      boolean unsorted = sorter.getSortKeys()
          .stream()
          .allMatch(key -> key.getSortOrder() == SortOrder.UNSORTED);
      if (column < 0) {
        sorter.setSortKeys(Collections.emptyList());
      } else if (unsorted && column < table.getColumnCount()) {
        RowSorter.SortKey key = new RowSorter.SortKey(column, order);
        sorter.setSortKeys(Collections.singletonList(key));
      }
    }
  }

  private final class TableSortKeyHandler implements AncestorListener {
    @Override public void ancestorAdded(AncestorEvent e) {
      JFileChooser fc = (JFileChooser) e.getComponent();
      SwingUtils.setViewTypeDetails(fc);
      SwingUtils.descendants(fc)
          .filter(JTable.class::isInstance)
          .map(JTable.class::cast)
          .findFirst()
          .ifPresent(table -> {
            int column = model.getNumber().intValue();
            SortOrder order = combo.getItemAt(combo.getSelectedIndex());
            setTableSortKey(table, column, order);
          });
    }

    @Override public void ancestorRemoved(AncestorEvent e) {
      /* not needed */
    }

    @Override public void ancestorMoved(AncestorEvent e) {
      /* not needed */
    }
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

final class SwingUtils {
  private SwingUtils() {
    /* Singleton */
  }

  public static void setViewTypeDetails(JFileChooser fc) {
    String cmd = "viewTypeDetails";
    Action act = fc.getActionMap().get(cmd);
    if (Objects.nonNull(act)) {
      act.actionPerformed(new ActionEvent(fc, ActionEvent.ACTION_PERFORMED, cmd));
    }
  }

  public static Stream<Component> descendants(Container parent) {
    return Stream.of(parent.getComponents())
        .filter(Container.class::isInstance).map(Container.class::cast)
        .flatMap(c -> Stream.concat(Stream.of(c), descendants(c)));
  }
}
