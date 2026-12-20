// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.Caret;
import javax.swing.text.DefaultCaret;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1));
    String line = "The quick brown fox jumps over the lazy dog.";
    String text = String.join("\n", Collections.nCopies(3, line));
    JTextArea defaultArea = new JTextArea("Default:\n" + text);
    JTextArea disabledArea = new JTextArea("Disable middle-click paste:\n" + text) {
      @Override public void updateUI() {
        // Remove the custom caret so that the new LookAndFeel installs its default caret
        setCaret(null);
        super.updateUI();
        // Reuse the blink rate of the LookAndFeel default caret
        int blinkRate = getCaret().getBlinkRate();
        Caret caret = new DisableMiddleClickPasteCaret();
        caret.setBlinkRate(blinkRate);
        setCaret(caret);
      }
    };
    add(new JScrollPane(defaultArea));
    add(new JScrollPane(disabledArea));
    setPreferredSize(new Dimension(320, 240));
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

class DisableMiddleClickPasteCaret extends DefaultCaret {
  @Override public void mouseClicked(MouseEvent e) {
    // DefaultCaret#mouseClicked(...) pastes the system selection on a middle button click,
    // so skip it for the middle button only (the event is not consumed for other listeners)
    if (!SwingUtilities.isMiddleMouseButton(e)) {
      super.mouseClicked(e);
    }
  }
}
