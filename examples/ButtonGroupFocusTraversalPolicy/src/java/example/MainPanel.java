// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    box.add(new JTextField("Another focusable component"));
    box.add(Box.createVerticalStrut(5));
    ButtonGroup bg1 = new ButtonGroup();
    box.add(createButtonGroupPanel("Default", bg1));
    box.add(Box.createVerticalStrut(5));

    ButtonGroup bg2 = new ButtonGroup();
    Container buttons = createButtonGroupPanel("FocusTraversalPolicy", bg2);
    buttons.setFocusTraversalPolicyProvider(true);
    buttons.setFocusTraversalPolicy(new LayoutFocusTraversalPolicy() {
      @Override public Component getDefaultComponent(Container focusCycleRoot) {
        ButtonModel selection = bg2.getSelection();
        // Return the selected JRadioButton if it can receive the focus,
        // otherwise fall back to the default component of the layout.
        return Stream.of(focusCycleRoot.getComponents())
            .filter(c -> c instanceof AbstractButton
                && ((AbstractButton) c).getModel().equals(selection)
                && accept(c))
            .findFirst()
            .orElseGet(() -> super.getDefaultComponent(focusCycleRoot));
      }
    });
    box.add(buttons);
    box.add(Box.createVerticalStrut(5));

    JButton clear = new JButton("clear selection");
    clear.addActionListener(e -> {
      bg1.clearSelection();
      bg2.clearSelection();
    });

    Box footer = Box.createHorizontalBox();
    footer.add(Box.createHorizontalGlue());
    footer.add(clear);
    box.add(footer);
    add(box, BorderLayout.NORTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private static Container createButtonGroupPanel(String title, ButtonGroup bg) {
    JPanel p = new JPanel();
    Stream.of("aaa", "bbb", "ccc", "ddd", "eee").forEach(text -> {
      JRadioButton radio = new JRadioButton(text, "ccc".equals(text));
      bg.add(radio);
      p.add(radio);
    });
    p.setBorder(BorderFactory.createTitledBorder(title));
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
