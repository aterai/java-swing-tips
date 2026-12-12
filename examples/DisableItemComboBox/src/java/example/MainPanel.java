// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTextField field = new JTextField("1, 2, 5");

    DisableItemComboBox<String> combo = new DisableItemComboBox<>(createModel());
    combo.setDisabledIndices(parseIndices(field));

    JButton button = new JButton("init");
    button.addActionListener(e -> combo.setDisabledIndices(parseIndices(field)));

    Box box = Box.createHorizontalBox();
    box.add(new JLabel("Disabled Item Index:"));
    box.add(field);
    box.add(Box.createHorizontalStrut(2));
    box.add(button);
    add(box, BorderLayout.SOUTH);
    add(combo, BorderLayout.NORTH);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    setPreferredSize(new Dimension(320, 240));
  }

  private static ComboBoxModel<String> createModel() {
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    model.addElement("0000000000000");
    model.addElement("111111");
    model.addElement("222222222222");
    model.addElement("33");
    model.addElement("4444444444444444");
    model.addElement("555555555555555555555555");
    model.addElement("6666666666");
    return model;
  }

  private static Set<Integer> parseIndices(JTextField field) {
    Set<Integer> indices;
    try {
      indices = Stream.of(field.getText().split(","))
          .map(String::trim)
          .filter(s -> !s.isEmpty())
          .map(Integer::valueOf)
          .collect(Collectors.toSet());
    } catch (NumberFormatException ex) {
      UIManager.getLookAndFeel().provideErrorFeedback(field);
      String msg = "invalid value.\n" + ex.getMessage();
      JOptionPane.showMessageDialog(field, msg, "Error", JOptionPane.ERROR_MESSAGE);
      indices = Collections.emptySet();
    }
    return indices;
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

class DisableItemComboBox<E> extends JComboBox<E> {
  private final Set<Integer> disabledIndices = new HashSet<>();
  private boolean selectionRejected;

  protected DisableItemComboBox(ComboBoxModel<E> model) {
    super(model);
    initActions();
  }

  @Override public void updateUI() {
    setRenderer(null);
    super.updateUI();
    ListCellRenderer<? super E> r = getRenderer();
    setRenderer((list, value, index, isSelected, cellHasFocus) -> {
      boolean enabled = isEnabledIndex(index);
      Component c = r.getListCellRendererComponent(
          list, value, index, enabled && isSelected, enabled && cellHasFocus);
      c.setEnabled(enabled);
      return c;
    });
  }

  // The maps owned by the component survive a LookAndFeel change,
  // so the key bindings need to be registered only once.
  private void initActions() {
    String selectPrev = "selectPrevious3";
    String selectNext = "selectNext3";
    ActionMap am = getActionMap();
    am.put(selectPrev, createSelectAction(-1));
    am.put(selectNext, createSelectAction(1));
    InputMap im = getInputMap();
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), selectPrev);
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_KP_UP, 0), selectPrev);
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), selectNext);
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_KP_DOWN, 0), selectNext);
  }

  // Select the nearest enabled item in the direction of the step (-1 or 1)
  private Action createSelectAction(int step) {
    return new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        int i = getSelectedIndex() + step;
        while (i >= 0 && i < getItemCount() && !isEnabledIndex(i)) {
          i += step;
        }
        if (i >= 0 && i < getItemCount()) {
          setSelectedIndex(i);
        }
      }
    };
  }

  @Override public void setPopupVisible(boolean v) {
    if (v || !selectionRejected) {
      super.setPopupVisible(v);
    }
  }

  @Override public void setSelectedIndex(int index) {
    if (isEnabledIndex(index)) {
      super.setSelectedIndex(index);
    } else {
      rejectSelection();
    }
  }

  // The Enter key selects the item highlighted in the popup
  // via setSelectedItem(...) instead of setSelectedIndex(...).
  @Override public void setSelectedItem(Object item) {
    if (isEnabledIndex(indexOf(item))) {
      super.setSelectedItem(item);
    } else {
      rejectSelection();
    }
  }

  // Keep the popup open only during the current event. Otherwise, a selection
  // rejected without closing the popup (e.g. by the End key) would cause
  // a later, unrelated request to close the popup to be ignored.
  private void rejectSelection() {
    selectionRejected = true;
    EventQueue.invokeLater(() -> selectionRejected = false);
  }

  private int indexOf(Object item) {
    return IntStream.range(0, getItemCount())
        .filter(i -> Objects.equals(getItemAt(i), item))
        .findFirst()
        .orElse(-1);
  }

  public boolean isEnabledIndex(int index) {
    return !disabledIndices.contains(index);
  }

  public void setDisabledIndices(Set<Integer> indices) {
    disabledIndices.clear();
    disabledIndices.addAll(indices);
  }
}
