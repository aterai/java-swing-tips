// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private final Set<Integer> disabledIndexSet = new HashSet<>();
  private final JTextField field = new JTextField("1, 2, 5");

  private MainPanel() {
    super(new BorderLayout(5, 5));
    updateDisabledIndexSet();
    JList<String> list = createList(disabledIndexSet);
    ActionMap am = list.getActionMap();
    am.put("selectNextRow", new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        // Start from the lead index because it is kept even if a disabled item is clicked
        for (int i = list.getLeadSelectionIndex() + 1; i < list.getModel().getSize(); i++) {
          if (!disabledIndexSet.contains(i)) {
            selectAndScroll(list, i);
            break;
          }
        }
      }
    });
    am.put("selectPreviousRow", new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        for (int i = list.getLeadSelectionIndex() - 1; i >= 0; i--) {
          if (!disabledIndexSet.contains(i)) {
            selectAndScroll(list, i);
            break;
          }
        }
      }
    });

    JButton button = new JButton("init");
    button.addActionListener(e -> {
      updateDisabledIndexSet();
      list.repaint();
    });

    Box box = Box.createHorizontalBox();
    box.add(new JLabel("Disabled Item Index:"));
    box.add(field);
    box.add(Box.createHorizontalStrut(2));
    box.add(button);

    add(new JScrollPane(list));
    add(box, BorderLayout.NORTH);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JList<String> createList(Set<Integer> disabledIndexSet) {
    DefaultListModel<String> model = new DefaultListModel<>();
    model.addElement("11111111111");
    model.addElement("222222222222222222");
    model.addElement("3333333333333");
    model.addElement("4444444444");
    model.addElement("5555555555555555");
    model.addElement("6666666666666");
    model.addElement("777777");

    JList<String> list = new JList<String>(model) {
      @Override public void updateUI() {
        setCellRenderer(null);
        super.updateUI();
        ListCellRenderer<? super String> r = getCellRenderer();
        setCellRenderer((l, value, index, isSelected, cellHasFocus) -> {
          Component c;
          if (disabledIndexSet.contains(index)) {
            c = r.getListCellRendererComponent(l, value, index, false, false);
            c.setEnabled(false);
          } else {
            c = r.getListCellRendererComponent(l, value, index, isSelected, cellHasFocus);
          }
          return c;
        });
      }
    };
    list.setSelectionModel(new DisabledItemSelectionModel(disabledIndexSet));
    return list;
  }

  private static void selectAndScroll(JList<?> list, int index) {
    list.setSelectedIndex(index);
    list.ensureIndexIsVisible(index);
  }

  private void updateDisabledIndexSet() {
    try {
      // Parse the whole text first so that the current set is kept if it is invalid
      Set<Integer> set = Stream.of(field.getText().split(","))
          .map(String::trim)
          .filter(s -> !s.isEmpty())
          .map(Integer::valueOf)
          .collect(Collectors.toSet());
      disabledIndexSet.clear();
      disabledIndexSet.addAll(set);
    } catch (NumberFormatException ex) {
      UIManager.getLookAndFeel().provideErrorFeedback(field);
      String msg = "invalid value.\n" + ex.getMessage();
      JOptionPane.showMessageDialog(field, msg, "Error", JOptionPane.ERROR_MESSAGE);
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

// Hides disabled items from the selection, no matter how they were selected
// (mouse click, Shift+Down, Ctrl+A, Home, End, ...)
class DisabledItemSelectionModel extends DefaultListSelectionModel {
  private final Set<Integer> disabledIndexSet;

  protected DisabledItemSelectionModel(Set<Integer> disabledIndexSet) {
    super();
    this.disabledIndexSet = disabledIndexSet;
  }

  @Override public boolean isSelectedIndex(int index) {
    return !disabledIndexSet.contains(index) && super.isSelectedIndex(index);
  }

  @Override public int getMinSelectionIndex() {
    return selectedIndices().findFirst().orElse(-1);
  }

  @Override public int getMaxSelectionIndex() {
    return selectedIndices().max().orElse(-1);
  }

  @Override public boolean isSelectionEmpty() {
    return getMinSelectionIndex() < 0;
  }

  private IntStream selectedIndices() {
    // super.getMinSelectionIndex() calls isSelectionEmpty(), so using it here causes recursion
    return IntStream.rangeClosed(0, super.getMaxSelectionIndex())
        .filter(this::isSelectedIndex);
  }
}
