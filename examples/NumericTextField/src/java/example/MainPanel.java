// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import javax.swing.text.NumberFormatter;
import javax.swing.text.PlainDocument;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createTitledBorder("TextField"));
    box.add(new JLabel("InputVerifier"));
    box.add(createInputVerifierField());
    box.add(Box.createVerticalStrut(10));

    box.add(new JLabel("Custom Document"));
    box.add(createIntegerDocumentField());
    box.add(Box.createVerticalStrut(10));

    box.add(new JLabel("DocumentFilter"));
    box.add(createDocumentFilterField());
    box.add(Box.createVerticalStrut(10));

    box.add(new JLabel("FormatterFactory"));
    box.add(createFormattedTextField());
    box.add(Box.createVerticalStrut(10));

    JPanel p = new JPanel(new BorderLayout(5, 5));
    p.setBorder(BorderFactory.createTitledBorder("Spinner"));
    p.add(new JLabel("SpinnerNumberModel"), BorderLayout.NORTH);
    p.add(createSpinner());

    add(box, BorderLayout.NORTH);
    add(Box.createRigidArea(new Dimension(320, 16)));
    add(p, BorderLayout.SOUTH);
  }

  private static JTextField createInputVerifierField() {
    JTextField field = new JTextField("1000");
    field.setHorizontalAlignment(SwingConstants.RIGHT);
    field.setInputVerifier(new IntegerInputVerifier());
    return field;
  }

  private static JTextField createIntegerDocumentField() {
    JTextField field = new JTextField();
    field.setDocument(new IntegerDocument());
    field.setText("2000");
    return field;
  }

  private static JTextField createDocumentFilterField() {
    JTextField field = new JTextField();
    Document doc = field.getDocument();
    if (doc instanceof AbstractDocument) {
      ((AbstractDocument) doc).setDocumentFilter(new IntegerDocumentFilter());
    }
    field.setText("3000");
    return field;
  }

  private static JFormattedTextField createFormattedTextField() {
    JFormattedTextField field = new JFormattedTextField();
    field.setFormatterFactory(new NumberFormatterFactory());
    field.setHorizontalAlignment(SwingConstants.RIGHT);
    field.setValue(4000);
    return field;
  }

  private static JSpinner createSpinner() {
    // Use Long so that an input larger than Integer.MAX_VALUE is rejected instead of overflowing
    Long value = 5000L;
    Long min = 0L;
    Long max = (long) Integer.MAX_VALUE;
    Long step = 1L;
    JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
    ((JSpinner.NumberEditor) spinner.getEditor()).getFormat().setGroupingUsed(false);
    return spinner;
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

// Validating Text and Filtering Documents and Accessibility and the Java Access Bridge Tech Tips
// https://web.archive.org/web/20050523001117/http://java.sun.com/developer/JDCTechTips/2005/tt0518.html
// Validating with Input Verifiers
class IntegerInputVerifier extends InputVerifier {
  @Override public boolean verify(JComponent c) {
    boolean verified = false;
    if (c instanceof JTextComponent) {
      JTextComponent textField = (JTextComponent) c;
      try {
        Integer.parseInt(textField.getText());
        verified = true;
      } catch (NumberFormatException ex) {
        UIManager.getLookAndFeel().provideErrorFeedback(c);
        // Toolkit.getDefaultToolkit().beep();
      }
    }
    return verified;
  }
}

// Validating Text and Filtering Documents and Accessibility and the Java Access Bridge Tech Tips
// https://web.archive.org/web/20050523001117/http://java.sun.com/developer/JDCTechTips/2005/tt0518.html
// Validating with a Custom Document
class IntegerDocument extends PlainDocument {
  @Override public void insertString(int offset, String str, AttributeSet attr) throws BadLocationException {
    replace(offset, 0, str, attr);
  }

  @Override public void remove(int offset, int length) throws BadLocationException {
    replace(offset, length, "", null);
  }

  // AbstractDocument#replace(...) calls remove(...) and then insertString(...), so validating them
  // separately would delete the selected text even if the replacement text is rejected
  @Override public void replace(int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
    int end = offset + length;
    String before = getText(0, offset);
    String after = getText(end, getLength() - end);
    checkInput(before + Objects.toString(text, "") + after, offset);
    super.remove(offset, length);
    super.insertString(offset, text, attrs);
  }

  private static void checkInput(String value, int offset) throws BadLocationException {
    if (!value.isEmpty()) {
      try {
        Integer.parseInt(value);
      } catch (NumberFormatException ex) {
        throw (BadLocationException) new BadLocationException(value, offset).initCause(ex);
      }
    }
  }
}

// Validating Text and Filtering Documents and Accessibility and the Java Access Bridge Tech Tips
// https://web.archive.org/web/20050523001117/http://java.sun.com/developer/JDCTechTips/2005/tt0518.html
// Validating with a Document Filter
class IntegerDocumentFilter extends DocumentFilter {
  @Override public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException {
    if (Objects.nonNull(text)) {
      replace(fb, offset, 0, text, attr);
    }
  }

  @Override public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
    replace(fb, offset, length, "", null);
  }

  @Override public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
    Document doc = fb.getDocument();
    int end = offset + length;
    String before = doc.getText(0, offset);
    String after = doc.getText(end, doc.getLength() - end);
    checkInput(before + Objects.toString(text, "") + after, offset);
    fb.replace(offset, length, text, attrs);
  }

  private static void checkInput(String value, int offset) throws BadLocationException {
    if (!value.isEmpty()) {
      try {
        Integer.parseInt(value);
      } catch (NumberFormatException ex) {
        throw (BadLocationException) new BadLocationException(value, offset).initCause(ex);
      }
    }
  }
}

// How to Use Formatted Text Fields (The Java™ Tutorials > ... > Using Swing Components)
// https://docs.oracle.com/javase/tutorial/uiswing/components/formattedtextfield.html
class NumberFormatterFactory extends DefaultFormatterFactory {
  protected NumberFormatterFactory() {
    // A formatter must not be shared between multiple JFormattedTextFields
    super(createFormatter());
  }

  private static NumberFormatter createFormatter() {
    NumberFormat format = NumberFormat.getIntegerInstance();
    format.setGroupingUsed(false);
    NumberFormatter formatter = new ClampedIntegerFormatter(format);
    formatter.setValueClass(Long.class);
    return formatter;
  }
}

class ClampedIntegerFormatter extends NumberFormatter {
  protected ClampedIntegerFormatter(NumberFormat format) {
    super(format);
  }

  // If the value class is Integer, NumberFormatter converts the parsed number with
  // Number#intValue(), which overflows, so parse it as Long and clamp it to the int range
  @Override public Object stringToValue(String text) throws ParseException {
    long value = ((Number) super.stringToValue(text)).longValue();
    return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
  }
}
