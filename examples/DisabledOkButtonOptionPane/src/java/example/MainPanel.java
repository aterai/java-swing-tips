// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public final class MainPanel extends JPanel {
  private final JTextArea log = new JTextArea();

  private MainPanel() {
    super(new BorderLayout());
    JPanel p = new JPanel(new GridLayout(1, 2, 5, 5));

    JTextField tf = new JTextField();
    p.add(createTitledPanel("Default", new JButton(createAction(tf, tf))));

    JTextField field = new JTextField();
    JLabel label = new JLabel(" ");
    label.setForeground(Color.RED);
    JPanel panel = new JPanel(new GridLayout(2, 1));
    panel.add(field);
    panel.add(label);
    Border enabledBorder = field.getBorder();
    Insets i = enabledBorder.getBorderInsets(field);
    Border disabledBorder = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Color.RED),
        BorderFactory.createEmptyBorder(i.top - 1, i.left - 1, i.bottom - 1, i.right - 1));
    String disabledMessage = "Text is required to create ...";
    Runnable verifier = () -> {
      boolean verified = !field.getText().isEmpty();
      field.setBorder(verified ? enabledBorder : disabledBorder);
      label.setText(verified ? " " : disabledMessage);
      // The root pane is null until the field is added to the dialog
      Optional.ofNullable(field.getRootPane())
          .map(JRootPane::getDefaultButton)
          .ifPresent(b -> b.setEnabled(verified));
    };
    verifier.run();
    // The OK button becomes the default button when the dialog is created,
    // so it can be disabled here every time the dialog is shown
    field.addHierarchyListener(e -> {
      Component c = e.getComponent();
      if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && c.isShowing()) {
        EventQueue.invokeLater(() -> {
          c.requestFocusInWindow();
          verifier.run();
        });
      }
    });
    field.getDocument().addDocumentListener(new AbstractVerifyDocumentListener() {
      @Override protected void update() {
        verifier.run();
      }
    });
    JButton button = new JButton(createAction(field, panel));
    p.add(createTitledPanel("Disabled OK button", button));

    add(p, BorderLayout.NORTH);
    add(new JScrollPane(log));
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private AbstractAction createAction(JTextField field, Component c) {
    return new AbstractAction("show") {
      @Override public void actionPerformed(ActionEvent e) {
        Component p = log.getRootPane();
        int ret = JOptionPane.showConfirmDialog(
            p, c, "Input text", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ret == JOptionPane.OK_OPTION) {
          log.setText(field.getText());
        }
      }
    };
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

abstract class AbstractVerifyDocumentListener implements DocumentListener {
  protected abstract void update();

  @Override public void insertUpdate(DocumentEvent e) {
    update();
  }

  @Override public void removeUpdate(DocumentEvent e) {
    update();
  }

  @Override public void changedUpdate(DocumentEvent e) {
    update();
  }
}
