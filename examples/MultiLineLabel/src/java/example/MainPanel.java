// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyleContext;

public final class MainPanel extends JPanel {
  private static final String TEXT = "Quartz glyph job vex'd cwm finks.";

  private MainPanel() {
    super(new GridLayout(3, 1));
    Icon icon = createIcon("example/wi0124-32.png");

    JTextPane textPane = new JTextPane();
    // Every paragraph inherits from the default style, so changing it is enough
    // to reduce the line spacing of the whole document
    Style style = textPane.getStyle(StyleContext.DEFAULT_STYLE);
    StyleConstants.setLineSpacing(style, -.2f);
    textPane.setText("JTextPane\n" + TEXT);
    add(createIconTextBox(icon, textPane));

    JTextArea textArea = new JTextArea("JTextArea\n" + TEXT);
    add(createIconTextBox(icon, textArea));

    JLabel label = new JLabel("<html>JLabel+html<br>" + TEXT);
    label.setIcon(icon);
    add(label);

    setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    setPreferredSize(new Dimension(320, 240));
  }

  // [XP Style Icons - Download](https://xp-style-icons.en.softonic.com/)
  private static Icon createIcon(String path) {
    ClassLoader cl = Thread.currentThread().getContextClassLoader();
    return Optional.ofNullable(cl.getResource(path))
        .<Icon>map(ImageIcon::new)
        .orElseGet(() -> UIManager.getIcon("OptionPane.errorIcon"));
  }

  private static Box createIconTextBox(Icon icon, JTextComponent text) {
    text.setForeground(UIManager.getColor("Label.foreground"));
    text.setOpaque(false);
    text.setEditable(false);
    text.setFocusable(false);
    // Fix the size so that BoxLayout centers the text vertically beside the icon
    Dimension size = text.getPreferredSize();
    text.setMaximumSize(size);
    text.setMinimumSize(size);

    Box box = Box.createHorizontalBox();
    box.add(new JLabel(icon));
    box.add(Box.createHorizontalStrut(2));
    box.add(text);
    box.add(Box.createHorizontalGlue());
    return box;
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
