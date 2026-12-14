// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  @SuppressWarnings("PMD.UnnecessaryBoxing")
  private MainPanel() {
    super(new BorderLayout());
    // Pass wrapper objects to select the (Number, Comparable, Comparable, Number)
    // constructor. Primitive byte and short arguments would be widened to int,
    // and long to double.
    List<SpinnerNumberModel> typedModels = Arrays.asList(
        new SpinnerNumberModel(
            Byte.valueOf(Byte.MAX_VALUE),
            Byte.valueOf((byte) 0),
            Byte.valueOf(Byte.MAX_VALUE),
            Byte.valueOf((byte) 1)),
        new SpinnerNumberModel(
            Short.valueOf(Short.MAX_VALUE),
            Short.valueOf((short) 0),
            Short.valueOf(Short.MAX_VALUE),
            Short.valueOf((short) 1)),
        new SpinnerNumberModel(Integer.MAX_VALUE, 0, Integer.MAX_VALUE, 1),
        createLongModel(Long.MAX_VALUE));

    List<SpinnerNumberModel> longModels = Arrays.asList(
        createLongModel(Byte.MAX_VALUE),
        createLongModel(Short.MAX_VALUE),
        createLongModel(Integer.MAX_VALUE),
        createLongModel(Long.MAX_VALUE));

    Box box = Box.createVerticalBox();
    box.add(createTitledPanel(
        "Byte, Short, Integer, Long", createSpinnerListPanel(typedModels)));
    box.add(createTitledPanel(
        "Long.valueOf", createSpinnerListPanel(longModels)));
    box.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    add(box, BorderLayout.NORTH);
    setPreferredSize(new Dimension(320, 240));
  }

  @SuppressWarnings("PMD.UnnecessaryBoxing")
  private static SpinnerNumberModel createLongModel(long max) {
    return new SpinnerNumberModel(
        Long.valueOf(max), Long.valueOf(0L), Long.valueOf(max), Long.valueOf(1L));
  }

  private static Box createSpinnerListPanel(List<SpinnerNumberModel> list) {
    Box box = Box.createVerticalBox();
    list.stream().map(JSpinner::new).forEach(spinner -> {
      box.add(spinner);
      box.add(Box.createVerticalStrut(2));
    });
    return box;
  }

  private static Component createTitledPanel(String title, Component c) {
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    p.add(c);
    return p;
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
