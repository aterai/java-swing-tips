// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.InsetsUIResource;

public final class MainPanel extends JPanel {
  private final SpinnerNumberModel padding = new SpinnerNumberModel(0, 0, 50, 1);
  private final SpinnerNumberModel margin = new SpinnerNumberModel(15, 0, 50, 1);

  private MainPanel() {
    super(new BorderLayout());
    JPanel p = new JPanel();
    p.add(createDefaultButton());
    p.add(createCustomButton());
    add(p);
    add(createSpinnerPanel(), BorderLayout.NORTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private JButton createDefaultButton() {
    JOptionPane op = createOptionPane();
    String title = "Default";
    JButton button = new JButton(title);
    button.addActionListener(e -> {
      JDialog dialog = op.createDialog(getRootPane(), title);
      dialog.setVisible(true);
      // The dialog is modal, so it is already closed here
      dialog.dispose();
    });
    return button;
  }

  private JButton createCustomButton() {
    JButton button = new JButton("separatorPadding");
    button.addActionListener(e -> {
      JDialog dialog = createCustomDialog();
      dialog.setVisible(true);
      // The dialog is modal, so it is already closed here
      dialog.dispose();
    });
    return button;
  }

  private static JOptionPane createOptionPane() {
    JLabel label = new JLabel("message1");
    label.setBorder(BorderFactory.createLineBorder(Color.RED));
    Component[] msg = {label, new JTextField("22"), new JButton("333")};
    return new JOptionPane(
        msg, JOptionPane.QUESTION_MESSAGE, JOptionPane.YES_NO_CANCEL_OPTION);
  }

  private JDialog createCustomDialog() {
    JOptionPane op = createOptionPane();
    UIDefaults d = new UIDefaults();
    int p = padding.getNumber().intValue();
    d.put("OptionPane.separatorPadding", p);
    int m = margin.getNumber().intValue();
    d.put("OptionPane.contentMargins", new InsetsUIResource(m, m, m, m));
    op.putClientProperty("Nimbus.Overrides", d);
    op.putClientProperty("Nimbus.Overrides.InheritDefaults", true);
    SwingUtilities.updateComponentTreeUI(op);
    String t1 = "separatorPadding: " + p;
    String t2 = "contentMargins: " + m;
    return op.createDialog(getRootPane(), t1 + " / " + t2);
  }

  private Component createSpinnerPanel() {
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.insets = new Insets(2, 2, 2, 0);
    c.anchor = GridBagConstraints.LINE_END;
    JPanel p = new JPanel(new GridBagLayout());
    p.setBorder(BorderFactory.createTitledBorder("OptionPane"));
    p.add(new JLabel("contentMargins:"), c);
    p.add(new JLabel("separatorPadding:"), c);
    c.gridx = 1;
    c.weightx = 1d;
    c.fill = GridBagConstraints.HORIZONTAL;
    p.add(new JSpinner(margin), c);
    p.add(new JSpinner(padding), c);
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
