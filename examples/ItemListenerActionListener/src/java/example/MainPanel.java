// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private final JTextArea log = new JTextArea();

  private MainPanel() {
    super(new BorderLayout());
    JPanel p = new JPanel(new GridLayout(0, 1));
    p.add(createComboBox());
    p.add(createCheckBoxes());
    p.add(createRadioButtons());
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(log));
    setPreferredSize(new Dimension(320, 240));
  }

  private Component createComboBox() {
    JComboBox<DayOfWeek> combo = new JComboBox<>(DayOfWeek.values());
    combo.addItemListener(e -> {
      ItemSelectable c = e.getItemSelectable();
      DayOfWeek dow = (DayOfWeek) e.getItem();
      boolean b = e.getStateChange() == ItemEvent.SELECTED;
      print(e, c.getClass(), b, dow);
    });
    combo.addActionListener(e -> {
      Object c = e.getSource();
      DayOfWeek dow = combo.getItemAt(combo.getSelectedIndex());
      // The action command is always "comboBoxChanged", even when the selection is cleared
      boolean b = combo.getSelectedIndex() >= 0;
      print(e, c.getClass(), b, dow);
    });

    JButton button0 = new JButton("0");
    button0.addActionListener(e -> combo.setSelectedIndex(0));

    JButton button1 = new JButton("clear(-1)");
    button1.addActionListener(e -> combo.setSelectedIndex(-1));

    JPanel p = new JPanel();
    Stream.of(Box.createVerticalStrut(40), combo, button0, button1).forEach(p::add);
    return p;
  }

  private Component createCheckBoxes() {
    ItemListener il = e -> {
      AbstractButton c = (AbstractButton) e.getItemSelectable(); // e.getItem();
      boolean b = e.getStateChange() == ItemEvent.SELECTED;
      String ac = c.getActionCommand();
      print(e, c.getClass(), b, ac);
      // if (e.getStateChange() == ItemEvent.SELECTED)
      //   for (Object o : e.getItemSelectable().getSelectedObjects()) ...;
    };
    ActionListener al = e -> {
      AbstractButton c = (AbstractButton) e.getSource();
      print(e, c.getClass(), c.isSelected(), e.getActionCommand());
    };
    List<AbstractButton> list = new ArrayList<>(7);
    Box p = Box.createHorizontalBox();
    Stream.of(DayOfWeek.values()).map(Objects::toString).map(JCheckBox::new).forEach(check -> {
      list.add(check);
      check.addItemListener(il);
      check.addActionListener(al);
      p.add(check);
    });

    JButton button0 = new JButton("clear");
    button0.addActionListener(e -> list.forEach(c -> c.setSelected(false)));

    JButton button1 = new JButton("all");
    button1.addActionListener(e -> list.forEach(c -> c.setSelected(true)));

    p.add(button0);
    p.add(button1);
    return new JScrollPane(p);
  }

  private Component createRadioButtons() {
    ButtonGroup bg = new ButtonGroup();
    ItemListener il = e -> {
      AbstractButton c = (AbstractButton) e.getItemSelectable();
      String ac = Optional.ofNullable(bg.getSelection())
          .map(ButtonModel::getActionCommand)
          .orElse("NULL");
      print(e, c.getClass(), e.getStateChange() == ItemEvent.SELECTED, ac);
    };
    ActionListener al = e -> {
      AbstractButton c = (AbstractButton) e.getSource();
      print(e, c.getClass(), c.isSelected(), e.getActionCommand());
    };
    Box p = Box.createHorizontalBox();
    Stream.of(DayOfWeek.values())
        .map(Objects::toString)
        .map(JRadioButton::new)
        .forEach(r -> {
          // ButtonModel#getActionCommand() returns null unless it is set explicitly
          r.setActionCommand(r.getText());
          r.addItemListener(il);
          r.addActionListener(al);
          p.add(r);
          bg.add(r);
        });

    JButton button0 = new JButton("clear");
    button0.addActionListener(e -> bg.clearSelection());

    JButton button1 = new JButton("MONDAY");
    button1.addActionListener(e -> bg.getElements().nextElement().setSelected(true));

    p.add(button0);
    p.add(button1);
    return new JScrollPane(p);
  }

  private void print(AWTEvent e, Class<?> clz, boolean selected, Object o) {
    String event = e.getClass().getSimpleName();
    String state = selected ? "SELECTED" : "DESELECTED";
    log.append(String.format("%-14s %s %-10s %s%n", event, clz.getSimpleName(), state, o));
    log.setCaretPosition(log.getDocument().getLength());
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
