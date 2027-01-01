// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.TextAttribute;
import java.awt.geom.Rectangle2D;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    AlignedLabel l0 = new AlignedLabel("Default:");
    AlignedLabel l1 = new AlignedLabel("MONOSPACED:");
    AlignedLabel l2 = new AlignedLabel("TRACKING-.011f:");
    AlignedLabel l3 = new AlignedLabel("PreferredSize+2:");
    AlignedLabel l4 = new AlignedLabel("Columns+1:");
    AlignedLabel.groupLabels(l0, l1, l2, l3, l4);

    Box box = Box.createVerticalBox();
    String code = "BC89FE5A";
    JTextField field0 = createTextField(code, 8);
    box.add(createTitledPanel(l0, field0));

    JTextField field1 = createTextField(code, 8);
    Font mono = new Font(Font.MONOSPACED, Font.PLAIN, field1.getFont().getSize());
    field1.setFont(mono);
    box.add(createTitledPanel(l1, field1));

    JTextField field2 = createTextField(code, 8);
    Map<TextAttribute, Float> attr = Collections.singletonMap(TextAttribute.TRACKING, -.011f);
    field2.setFont(mono.deriveFont(attr));
    box.add(createTitledPanel(l2, field2));

    JTextField field3 = createWideTextField(code, 8);
    field3.setFont(mono);
    box.add(createTitledPanel(l3, field3));

    JTextField field4 = createTextField(code, 8 + 1);
    field4.setFont(mono);
    box.add(createTitledPanel(l4, field4));

    JPanel p = new JPanel(new BorderLayout());
    p.add(box, BorderLayout.WEST);
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(createInfoTextArea(code, field0, field1, field2)));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JTextField createTextField(String code, int columns) {
    JTextField field = new JFormattedTextField(code);
    field.setHorizontalAlignment(SwingConstants.RIGHT);
    field.setColumns(columns);
    return field;
  }

  private static JTextField createWideTextField(String code, int columns) {
    JTextField field = new JFormattedTextField(code) {
      @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        // Adding only the caret width (1px) still scrolls the text by 1px
        d.width += 2;
        return d;
      }
    };
    field.setHorizontalAlignment(SwingConstants.RIGHT);
    field.setColumns(columns);
    return field;
  }

  private static JTextArea createInfoTextArea(String code, JTextField... fields) {
    JTextArea log = new JTextArea();
    EventQueue.invokeLater(() -> {
      for (JTextField field : fields) {
        Font font = field.getFont();
        FontRenderContext frc = field.getFontMetrics(font).getFontRenderContext();
        Rectangle2D r2 = font.getStringBounds(code, frc);
        Rectangle r = SwingUtilities.calculateInnerArea(field, null);
        log.append(String.format("%s%n  %s%n  %s%n", font, r, r2));
      }
    });
    return log;
  }

  private static Container createTitledPanel(Component title, Component c) {
    JPanel box = new JPanel();
    box.add(title);
    box.add(c);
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

class AlignedLabel extends JLabel {
  private static final int INDENT = 10;
  // An ungrouped label is aligned only with itself.
  private List<AlignedLabel> group = Collections.singletonList(this);

  protected AlignedLabel(String text) {
    super(text, RIGHT);
  }

  @Override public Dimension getPreferredSize() {
    Dimension d = super.getPreferredSize();
    // Align the width with all other labels in group.
    d.width = getMaxWidth() + INDENT;
    return d;
  }

  // The width is not cached so that changes of the text or font are reflected.
  private int getMaxWidth() {
    return group.stream()
        .mapToInt(AlignedLabel::getSuperPreferredWidth)
        .max()
        .orElse(0);
  }

  private int getSuperPreferredWidth() {
    return super.getPreferredSize().width;
  }

  public static void groupLabels(AlignedLabel... labels) {
    List<AlignedLabel> group = Arrays.asList(labels);
    group.forEach(al -> al.group = group);
  }
}
