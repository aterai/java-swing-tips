// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;

public final class MainPanel extends JPanel {
  private static final String INITIAL_TEXT = "Hello";

  private MainPanel() {
    super(new BorderLayout());
    JTextArea log = new JTextArea();
    JPanel p = new JPanel(new GridLayout(2, 2, 5, 5));

    JTextField textField1 = new JTextField(INITIAL_TEXT);
    p.add(createTitledPanel("Default", createButton(textField1, log)));

    JTextField textField2 = new JTextField(INITIAL_TEXT);
    p.add(createTitledPanel("WindowListener", createWindowListenerButton(textField2, log)));

    JTextField textField3 = new JTextField(INITIAL_TEXT);
    textField3.addHierarchyListener(new FocusHierarchyListener());
    p.add(createTitledPanel("HierarchyListener", createButton(textField3, log)));

    JTextField textField4 = new JTextField(INITIAL_TEXT);
    textField4.addAncestorListener(new FocusAncestorListener());
    p.add(createTitledPanel("AncestorListener", createButton(textField4, log)));

    add(p, BorderLayout.NORTH);
    add(new JScrollPane(log));
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JButton createButton(JTextField textField, JTextArea log) {
    JButton button = new JButton("show");
    button.addActionListener(e -> {
      Component parent = log.getRootPane();
      int result = JOptionPane.showConfirmDialog(
          parent, textField, "Input Text", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
      if (result == JOptionPane.OK_OPTION) {
        log.setText(textField.getText());
      }
    });
    return button;
  }

  private static JButton createWindowListenerButton(JTextField textField, JTextArea log) {
    JButton button = new JButton("show");
    button.addActionListener(e -> {
      // getValue() returns null when the dialog is closed without pressing a button
      Object value = showOptionPane(textField, log.getRootPane());
      if (Objects.equals(value, JOptionPane.OK_OPTION)) {
        log.setText(textField.getText());
      }
    });
    return button;
  }

  private static Object showOptionPane(JTextField textField, Component parent) {
    JOptionPane pane = new JOptionPane(
        textField, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
    JDialog dialog = pane.createDialog(parent, "Input Text");
    dialog.addWindowListener(new WindowAdapter() {
      @Override public void windowOpened(WindowEvent e) {
        textField.requestFocusInWindow();
      }
    });
    dialog.setVisible(true);
    return pane.getValue();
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

class FocusHierarchyListener implements HierarchyListener {
  @Override public void hierarchyChanged(HierarchyEvent e) {
    Component c = e.getComponent();
    if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && c.isShowing()) {
      EventQueue.invokeLater(c::requestFocusInWindow);
    }
  }
}

// https://community.oracle.com/thread/1354218 Input focus
class FocusAncestorListener implements AncestorListener {
  @Override public void ancestorAdded(AncestorEvent e) {
    e.getComponent().requestFocusInWindow();
  }

  @Override public void ancestorMoved(AncestorEvent e) {
    /* not needed */
  }

  @Override public void ancestorRemoved(AncestorEvent e) {
    /* not needed */
  }
}
