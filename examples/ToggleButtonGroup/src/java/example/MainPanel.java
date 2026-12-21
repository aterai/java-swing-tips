// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    Box box = Box.createVerticalBox();
    box.add(Box.createVerticalStrut(5));
    String title1 = "Default ButtonGroup";
    box.add(createTitledPanel(title1, new ButtonGroup()));
    box.add(Box.createVerticalStrut(5));
    String title2 = "Custom ButtonGroup(clears the selection)";
    box.add(createTitledPanel(title2, new ToggleButtonGroup()));
    box.add(Box.createVerticalGlue());
    add(box);
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createTitledPanel(String title, ButtonGroup group) {
    JPanel p = new JPanel();
    p.setBorder(BorderFactory.createTitledBorder(title));
    Stream.of("aaa", "bbb", "ccc").map(JToggleButton::new).forEach(button -> {
      p.add(button);
      group.add(button);
    });
    return p;
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    try {
      UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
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

class ToggleButtonGroup extends ButtonGroup {
  @Override public void setSelected(ButtonModel model, boolean selected) {
    if (selected) {
      super.setSelected(model, true);
    } else if (Objects.equals(model, getSelection())) {
      // Clicking the selected toggle button requests deselection (selected == false),
      // which the default ButtonGroup ignores, so clear the selection of the group.
      // The nested setSelected(model, false) call from clearSelection() is a no-op
      // because the selection of the group has already been set to null.
      clearSelection();
    }
  }
}
