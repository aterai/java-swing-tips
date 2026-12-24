// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Arrays;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private static final String INFO = String.join("\n",
      "CheckBox.foreground, Color.RED",
      "CheckBox.background, Color.GREEN",
      "CheckBox.interiorBackground, Color.BLUE",
      "RadioButton.foreground, Color.RED",
      "RadioButton.background, Color.GREEN",
      "RadioButton.interiorBackground, Color.BLUE");

  private MainPanel() {
    super(new BorderLayout());
    UIManager.put("CheckBox.foreground", Color.RED);
    UIManager.put("CheckBox.background", Color.GREEN);
    UIManager.put("CheckBox.interiorBackground", Color.BLUE);
    UIManager.put("RadioButton.foreground", Color.RED);
    UIManager.put("RadioButton.background", Color.GREEN);
    UIManager.put("RadioButton.interiorBackground", Color.BLUE);

    JCheckBox check1 = new JCheckBox("JCheckBox1", true);
    JCheckBox check2 = new JCheckBox("JCheckBox2");
    JCheckBox check3 = new JCheckBox("JCheckBox3");

    JRadioButton radio1 = new JRadioButton("JRadioButton1", true);
    JRadioButton radio2 = new JRadioButton("JRadioButton2");
    JRadioButton radio3 = new JRadioButton("JRadioButton3");
    ButtonGroup group = new ButtonGroup();
    Arrays.asList(radio1, radio2, radio3).forEach(group::add);

    JPanel p = new JPanel(new GridLayout(2, 1, 5, 5));
    p.add(createButtonBox(check1, check2, check3));
    p.add(createButtonBox(radio1, radio2, radio3));
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(new JTextArea(INFO)));

    JMenuBar mb = new JMenuBar();
    mb.add(LookAndFeelUtils.createLookAndFeelMenu());
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(mb));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Box createButtonBox(AbstractButton... buttons) {
    Box box = Box.createHorizontalBox();
    box.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    for (AbstractButton b : buttons) {
      b.setOpaque(false);
      box.add(b);
      box.add(Box.createHorizontalGlue());
    }
    return box;
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    try {
      UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel");
    } catch (UnsupportedLookAndFeelException | ClassNotFoundException ignored) {
      // Not available on this platform: continue with the default LookAndFeel
      Toolkit.getDefaultToolkit().beep();
    } catch (InstantiationException | IllegalAccessException ex) {
      Logger.getGlobal().severe(ex::getMessage);
      return;
    }
    JFrame frame = new JFrame("@title@");
    frame.setMinimumSize(new Dimension(256, 100));
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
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
