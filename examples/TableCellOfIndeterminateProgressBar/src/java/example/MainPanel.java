// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import javax.swing.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;

public final class MainPanel extends JPanel {
  private static final int PROGRESS_COLUMN = 2;
  private static final int WORKER_COLUMN = 3;
  private final DefaultTableModel model = createModel();
  private final JTable table = new JTable(model) {
    @Override public void updateUI() {
      super.updateUI();
      int progressIndex = convertColumnIndexToView(PROGRESS_COLUMN);
      TableColumn progressColumn = getColumnModel().getColumn(progressIndex);
      progressColumn.setCellRenderer(new ProgressRenderer());
    }
  };
  private int rowNumber;

  private MainPanel() {
    super(new BorderLayout());
    table.setRowSorter(new TableRowSorter<>(model));
    // Hide the last column only once here, not in JTable#updateUI(), because the
    // column no longer exists in the TableColumnModel when the LookAndFeel is
    // changed. Its value (a SwingWorker) is still available from the TableModel.
    table.removeColumn(table.getColumnModel().getColumn(WORKER_COLUMN));
    addProgressRow("Name 1", 100, null);

    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.getViewport().setBackground(Color.WHITE);
    table.setComponentPopupMenu(new TablePopupMenu());
    table.setFillsViewportHeight(true);
    table.setIntercellSpacing(new Dimension());
    table.setShowGrid(false);
    table.putClientProperty("terminateEditOnFocusLost", true);

    TableColumn column = table.getColumnModel().getColumn(0);
    column.setMaxWidth(60);
    column.setMinWidth(60);
    column.setResizable(false);

    JButton button = new JButton("add");
    button.addActionListener(e -> addActionPerformed());
    add(button, BorderLayout.SOUTH);
    add(scrollPane);
    setPreferredSize(new Dimension(320, 240));
  }

  private void addProgressRow(String name, Integer progress, SwingWorker<?, ?> worker) {
    Object[] rowData = {rowNumber, name, progress, worker};
    model.addRow(rowData);
    rowNumber++;
  }

  private void addActionPerformed() {
    SwingWorker<?, ?> worker = new ProgressWorker();
    addProgressRow("example", 0, worker);
    worker.execute();
  }

  private int rowIndexOf(SwingWorker<?, ?> worker) {
    return IntStream.range(0, model.getRowCount())
        .filter(i -> Objects.equals(model.getValueAt(i, WORKER_COLUMN), worker))
        .findFirst()
        .orElse(-1);
  }

  private void setProgressValue(SwingWorker<?, ?> worker, Object value) {
    int modelRow = rowIndexOf(worker);
    if (modelRow >= 0) {
      model.setValueAt(value, modelRow, PROGRESS_COLUMN);
    }
  }

  private static DefaultTableModel createModel() {
    String[] columnNames = {"No.", "Name", "Progress", ""};
    return new DefaultTableModel(columnNames, 0);
  }

  private final class ProgressWorker extends BackgroundTask {
    @Override protected void process(List<Object> chunks) {
      if (isDisplayable() && !isCancelled()) {
        chunks.forEach(v -> setProgressValue(this, v));
      } else {
        cancel(true);
      }
    }

    @Override protected void done() {
      String text = isCancelled() ? "Cancelled" : getResultMessage();
      setProgressValue(this, text);
    }
  }

  private final class TablePopupMenu extends JPopupMenu {
    private final JMenuItem cancelMenuItem;
    private final JMenuItem deleteMenuItem;

    /* default */ TablePopupMenu() {
      super();
      add("add").addActionListener(e -> addActionPerformed());
      addSeparator();
      cancelMenuItem = add("cancel");
      cancelMenuItem.addActionListener(e -> cancelActionPerformed());
      deleteMenuItem = add("delete");
      deleteMenuItem.addActionListener(e -> deleteActionPerformed());
    }

    @Override public void show(Component c, int x, int y) {
      if (c instanceof JTable) {
        boolean hasSelection = ((JTable) c).getSelectedRowCount() > 0;
        cancelMenuItem.setEnabled(hasSelection);
        deleteMenuItem.setEnabled(hasSelection);
        super.show(c, x, y);
      }
    }

    private void cancelWorker(int modelRow) {
      SwingWorker<?, ?> worker = (SwingWorker<?, ?>) model.getValueAt(modelRow, WORKER_COLUMN);
      if (Objects.nonNull(worker) && !worker.isDone()) {
        worker.cancel(true);
      }
    }

    private void deleteActionPerformed() {
      int[] modelRows = Arrays.stream(table.getSelectedRows())
          .map(table::convertRowIndexToModel)
          .sorted()
          .toArray();
      for (int i = modelRows.length - 1; i >= 0; i--) {
        cancelWorker(modelRows[i]);
        model.removeRow(modelRows[i]);
      }
      table.clearSelection();
    }

    private void cancelActionPerformed() {
      int[] selection = table.getSelectedRows();
      for (int viewRow : selection) {
        cancelWorker(table.convertRowIndexToModel(viewRow));
      }
      table.repaint();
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
    frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    // frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

class ProgressRenderer implements TableCellRenderer {
  private final TableCellRenderer renderer = new DefaultTableCellRenderer();
  private final JProgressBar progressBar = new JProgressBar();
  // private final JLabel label = new JLabel(null, null, SwingConstants.CENTER);
  // private final URL url;

  protected ProgressRenderer() {
    // ClassLoader cl = Thread.currentThread().getContextClassLoader();
    // url = cl.getResource("example/restore_to_background_color.gif");
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    Component c;
    // label.setIcon(createImageIcon(url, table, row, column));
    // c = label;
    if (value instanceof JProgressBar) {
      c = (JProgressBar) value;
    } else if (value instanceof Integer) {
      progressBar.setValue((int) value);
      c = progressBar;
    } else {
      c = renderer.getTableCellRendererComponent(
          table, Objects.toString(value), isSelected, hasFocus, row, column);
    }
    return c;
  }

  // public static Icon createImageIcon(URL url, JTable table, int row, int col) {
  //   if (Objects.nonNull(url)) {
  //     ImageIcon icon = new ImageIcon(url);
  //     // Wastefulness: icon.setImageObserver((ImageObserver) table);
  //     icon.setImageObserver((img, flags, x, y, w, h) -> {
  //       // @see http://www2.gol.com/users/tame/swing/examples/SwingExamples.html
  //       if (!table.isShowing()) {
  //         return false; // @see javax.swing.JLabel#imageUpdate(...)
  //       }
  //       // @see java.awt.Component#imageUpdate(...)
  //       if ((flags & (FRAMEBITS | ALLBITS)) != 0) {
  //         int vr = table.convertRowIndexToView(row); // JDK 1.6.0
  //         int vc = table.convertColumnIndexToView(col);
  //         table.repaint(table.getCellRect(vr, vc, false));
  //       }
  //       return (flags & (ALLBITS | ABORT)) == 0;
  //     });
  //     return icon;
  //   } else {
  //     return UIManager.getIcon("html.missingImage");
  //   }
  // }
}

class IndeterminateProgressBarUI extends BasicProgressBarUI {
  @Override public void incrementAnimationIndex() {
    super.incrementAnimationIndex();
  }
}

class BackgroundTask extends SwingWorker<Integer, Object> {
  private final Random rnd = new Random();

  @Override protected Integer doInBackground() throws InterruptedException {
    int lengthOfTask = calculateTaskSize();
    int current = 0;
    int total = 0;
    while (current <= lengthOfTask && !isCancelled()) {
      publish(100 * current / lengthOfTask);
      total += sleepRandomly();
      current++;
    }
    return total;
  }

  private int calculateTaskSize() throws InterruptedException {
    int total = 0;
    JProgressBar indeterminate = new JProgressBar() {
      @Override public void updateUI() {
        super.updateUI();
        setUI(new IndeterminateProgressBarUI());
      }
    };
    indeterminate.setIndeterminate(true);
    // Indeterminate loop:
    for (int i = 0; i < 200; i++) {
      total += sleepRandomly();
      // The JProgressBar is not displayed in a container, so its animation timer
      // does not run: advance the animation frame manually
      ((IndeterminateProgressBarUI) indeterminate.getUI()).incrementAnimationIndex();
      publish(indeterminate);
    }
    return 1 + total / 100;
  }

  protected String getResultMessage() {
    String text;
    try {
      text = String.format("Done(%dms)", get());
    } catch (InterruptedException ex) {
      text = ex.getMessage();
      Thread.currentThread().interrupt();
    } catch (ExecutionException ex) {
      text = ex.getMessage();
    }
    return text;
  }

  private int sleepRandomly() throws InterruptedException {
    int sleepTime = rnd.nextInt(50) + 1;
    Thread.sleep(sleepTime);
    return sleepTime;
  }
}
