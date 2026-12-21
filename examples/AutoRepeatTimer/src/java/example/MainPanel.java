// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigInteger;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.JTextComponent;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridBagLayout());
    JTextField field = new JTextField("0") {
      @Override public Dimension getMaximumSize() {
        return getPreferredSize();
      }

      @Override public Dimension getPreferredSize() {
        return new Dimension(100, 50);
      }
    };
    field.setHorizontalAlignment(SwingConstants.CENTER);
    field.setFont(field.getFont().deriveFont(30f));
    field.setEditable(false);

    Box box = Box.createHorizontalBox();
    box.add(Box.createHorizontalGlue());
    box.add(createButton(-5, field));
    box.add(createButton(-1, field));
    box.add(field);
    box.add(createButton(+1, field));
    box.add(createButton(+5, field));
    box.add(Box.createHorizontalGlue());

    add(box);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JButton createButton(int step, JTextField view) {
    String title = String.format("%+d", step);
    JButton button = new JButton(title) {
      @Override public Dimension getMaximumSize() {
        return new Dimension(50, 50);
      }
    };
    AutoRepeatHandler handler = new AutoRepeatHandler(step, view);
    button.addActionListener(handler);
    button.addMouseListener(handler);
    return button;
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

class AutoRepeatHandler extends MouseAdapter implements ActionListener {
  private final Timer autoRepeatTimer;
  private final BigInteger step;
  private final JTextComponent view;
  private AbstractButton pressedButton;

  protected AutoRepeatHandler(int step, JTextComponent view) {
    super();
    this.step = BigInteger.valueOf(step);
    this.view = view;
    autoRepeatTimer = new Timer(60, this);
    autoRepeatTimer.setInitialDelay(300);
  }

  @Override public void actionPerformed(ActionEvent e) {
    if (e.getSource() instanceof Timer && isReleased()) {
      // The button has already been released: stop repeating without updating the value
      autoRepeatTimer.stop();
      return;
    }
    BigInteger i = new BigInteger(view.getText());
    view.setText(i.add(step).toString());
  }

  private boolean isReleased() {
    return Objects.isNull(pressedButton) || !pressedButton.getModel().isPressed();
  }

  @Override public void mousePressed(MouseEvent e) {
    Component c = e.getComponent();
    boolean pressed = SwingUtilities.isLeftMouseButton(e) && c.isEnabled();
    if (pressed && c instanceof AbstractButton) {
      pressedButton = (AbstractButton) c;
      autoRepeatTimer.start();
    }
  }

  @Override public void mouseReleased(MouseEvent e) {
    autoRepeatTimer.stop();
  }

  @Override public void mouseExited(MouseEvent e) {
    autoRepeatTimer.stop();
  }
}
