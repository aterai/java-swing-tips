// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public final class MainPanel extends JPanel {
  private final JTextArea log = new JTextArea();

  private MainPanel() {
    super(new BorderLayout());
    JButton defaultButton = new JButton("Default");
    defaultButton.addActionListener(e -> openDefaultFileChooser());
    JButton listViewButton = new JButton("ListView");
    listViewButton.addActionListener(e -> openListViewFileChooser());
    JButton detailsViewButton = new JButton("DetailsView");
    detailsViewButton.addActionListener(e -> openDetailsViewFileChooser());
    JPanel p1 = new JPanel();
    String title1 = "The cell editor selects the whole file name";
    p1.setBorder(BorderFactory.createTitledBorder(title1));
    p1.add(defaultButton);
    JPanel p2 = new JPanel();
    String title2 = "The cell editor selects the file name without the extension";
    p2.setBorder(BorderFactory.createTitledBorder(title2));
    p2.add(listViewButton);
    p2.add(detailsViewButton);
    JPanel p = new JPanel(new GridLayout(2, 1));
    p.add(p1);
    p.add(p2);
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(log));
    setPreferredSize(new Dimension(320, 240));
  }

  private void openDefaultFileChooser() {
    showOpenDialog(new JFileChooser());
  }

  private void openDetailsViewFileChooser() {
    JFileChooser chooser = new JFileChooser();
    String cmd = "viewTypeDetails";
    Action detailsAction = chooser.getActionMap().get(cmd);
    if (Objects.nonNull(detailsAction)) {
      ActionEvent ae = new ActionEvent(chooser, ActionEvent.ACTION_PERFORMED, cmd);
      detailsAction.actionPerformed(ae);
    }
    SwingUtils.descendants(chooser)
        .filter(JTable.class::isInstance)
        .map(JTable.class::cast)
        .findFirst()
        .ifPresent(MainPanel::addCellEditorFocusListener);
    showOpenDialog(chooser);
  }

  private void openListViewFileChooser() {
    JFileChooser chooser = new JFileChooser();
    SwingUtils.descendants(chooser)
        .filter(JList.class::isInstance)
        .map(JList.class::cast)
        .findFirst()
        .ifPresent(MainPanel::addCellEditorListener);
    showOpenDialog(chooser);
  }

  private void showOpenDialog(JFileChooser chooser) {
    int retValue = chooser.showOpenDialog(log.getRootPane());
    if (retValue == JFileChooser.APPROVE_OPTION) {
      log.setText(chooser.getSelectedFile().getAbsolutePath());
    }
  }

  private static void selectWithoutExtension(JTextField editor) {
    // Run after FilePane calls JTextField#selectAll() when editing starts
    EventQueue.invokeLater(() -> {
      String name = editor.getText();
      int end = name.lastIndexOf('.');
      // A leading dot (e.g. ".gitignore") is not treated as an extension separator
      editor.select(0, end > 0 ? end : name.length());
    });
  }

  private static void addCellEditorListener(JList<?> list) {
    boolean readOnly = UIManager.getBoolean("FileChooser.readOnly");
    if (!readOnly) {
      list.addContainerListener(new ContainerAdapter() {
        @Override public void componentAdded(ContainerEvent e) {
          Component c = e.getChild();
          if (c instanceof JTextField && "Tree.cellEditor".equals(c.getName())) {
            selectWithoutExtension((JTextField) c);
          }
        }
      });
    }
  }

  private static void addCellEditorFocusListener(JTable table) {
    boolean readOnly = UIManager.getBoolean("FileChooser.readOnly");
    TableColumnModel columnModel = table.getColumnModel();
    if (!readOnly && columnModel.getColumnCount() > 0) {
      TableColumn column = columnModel.getColumn(0);
      Optional.ofNullable(column.getCellEditor())
          .filter(DefaultCellEditor.class::isInstance)
          .map(editor -> ((DefaultCellEditor) editor).getComponent())
          .filter(JTextField.class::isInstance)
          .map(JTextField.class::cast)
          .ifPresent(field -> field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
              selectWithoutExtension(field);
            }
          }));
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

  public static Stream<Component> descendants(Container parent) {
    return Stream.of(parent.getComponents())
        .filter(Container.class::isInstance).map(Container.class::cast)
        .flatMap(c -> Stream.concat(Stream.of(c), descendants(c)));
  }
}
