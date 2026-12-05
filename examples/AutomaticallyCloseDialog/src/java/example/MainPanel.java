// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTextArea textArea = new JTextArea();
    // Set the initial text so that the dialog is packed with the label's full size
    int seconds = AutomaticallyCloseListener.SECONDS;
    JLabel label = new JLabel(AutomaticallyCloseListener.createMessage(seconds));
    label.addHierarchyListener(new AutomaticallyCloseListener());
    JButton button = new JButton("show");
    button.addActionListener(e -> {
      String title = "Automatically close dialog";
      int option = JOptionPane.OK_CANCEL_OPTION;
      int type = JOptionPane.INFORMATION_MESSAGE;
      int ret = JOptionPane.showConfirmDialog(getRootPane(), label, title, option, type);
      textArea.append(getResultText(ret));
    });
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder("HierarchyListener"));
    p.add(button);
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(textArea));
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private static String getResultText(int ret) {
    String msg;
    switch (ret) {
      case JOptionPane.OK_OPTION:
        msg = "OK";
        break;
      case JOptionPane.CANCEL_OPTION:
        msg = "Cancel";
        break;
      case JOptionPane.CLOSED_OPTION:
        msg = "Closed(automatically)";
        break;
      default:
        msg = "----";
        break;
    }
    return msg + "\n";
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

class AutomaticallyCloseListener implements HierarchyListener {
  public static final int SECONDS = 5;
  private final Timer timer = new Timer(1000, e -> countDown());
  // javax.swing.Timer fires on the EDT, so a plain int is enough (no AtomicInteger needed)
  private int remaining;
  private JLabel label;

  @Override public void hierarchyChanged(HierarchyEvent e) {
    boolean showingChanged = (e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0;
    Component c = e.getComponent();
    if (showingChanged && c instanceof JLabel) {
      if (c.isShowing()) {
        label = (JLabel) c;
        remaining = SECONDS;
        label.setText(createMessage(remaining));
        timer.restart();
      } else {
        // The dialog was closed (by the user or by dispose()) before the countdown ended
        timer.stop();
      }
    }
  }

  private void countDown() {
    remaining--;
    label.setText(createMessage(remaining));
    if (remaining <= 0) {
      timer.stop();
      // Window#dispose() makes JOptionPane.showConfirmDialog(...) return CLOSED_OPTION
      Window window = SwingUtilities.getWindowAncestor(label);
      if (window != null) {
        window.dispose();
      }
    }
  }

  public static String createMessage(int seconds) {
    return String.format("Closing in %d seconds", seconds);
  }
}
