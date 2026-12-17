// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.DefaultFormatter;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.NumberFormatter;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(3, 1));
    JSpinner spinner = new JSpinner(createSpinnerNumberModel());
    JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
    JFormattedTextField.AbstractFormatter formatter = editor.getTextField().getFormatter();
    if (formatter instanceof DefaultFormatter) {
      ((DefaultFormatter) formatter).setAllowsInvalid(false);
    }

    add(createTitledPanel(
        "Default", new JSpinner(createSpinnerNumberModel())));
    add(createTitledPanel(
        "NumberFormatter#setAllowsInvalid(false)", spinner));
    add(createTitledPanel(
        "BackgroundColor", createWarningSpinner(createSpinnerNumberModel())));
    setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JSpinner createWarningSpinner(SpinnerNumberModel model) {
    JSpinner spinner = new JSpinner(model);
    JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
    JFormattedTextField ftf = editor.getTextField();
    ftf.setFormatterFactory(createFormatterFactory(model));
    ftf.getDocument().addDocumentListener(new WarningDocumentListener(ftf));
    return spinner;
  }

  private static DefaultFormatterFactory createFormatterFactory(SpinnerNumberModel m) {
    NumberFormat format = new DecimalFormat("####0");
    NumberFormatter editFormatter = new NumberFormatter(format) {
      @Override public Object stringToValue(String text) throws ParseException {
        // DecimalFormat ignores trailing characters, e.g. "12abc" is parsed as 12,
        // so reject any text that is not entirely an integer first.
        try {
          Long.parseLong(text);
        } catch (NumberFormatException ex) {
          throw (ParseException) new ParseException(ex.getMessage(), 0).initCause(ex);
        }
        return super.stringToValue(text);
      }
    };
    editFormatter.setValueClass(Long.class);
    editFormatter.setMinimum(m.getMinimum());
    editFormatter.setMaximum(m.getMaximum());
    NumberFormatter displayFormatter = new NumberFormatter(format);
    return new DefaultFormatterFactory(displayFormatter, displayFormatter, editFormatter);
  }

  private static SpinnerNumberModel createSpinnerNumberModel() {
    // Primitive long arguments would be widened to double and create a Double model:
    // return new SpinnerNumberModel(10L, 0L, 99_999L, 1L);
    Long value = 10L;
    Long minimum = 0L;
    Long maximum = 99_999L;
    Long stepSize = 1L;
    return new SpinnerNumberModel(value, minimum, maximum, stepSize);
  }

  private static Component createTitledPanel(String title, Component cmp) {
    JPanel p = new JPanel(new GridBagLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    GridBagConstraints c = new GridBagConstraints();
    c.weightx = 1d;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.insets = new Insets(5, 5, 5, 5);
    p.add(cmp, c);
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

class WarningDocumentListener implements DocumentListener {
  private static final Color ERROR_BACKGROUND = new Color(0xFF_C8_C8);
  private final JFormattedTextField field;
  private final Color defaultBackground;

  protected WarningDocumentListener(JFormattedTextField field) {
    this.field = field;
    this.defaultBackground = field.getBackground();
  }

  @Override public void changedUpdate(DocumentEvent e) {
    updateEditValid();
  }

  @Override public void insertUpdate(DocumentEvent e) {
    updateEditValid();
  }

  @Override public void removeUpdate(DocumentEvent e) {
    updateEditValid();
  }

  private void updateEditValid() {
    // The editValid property is updated after the document change is notified.
    EventQueue.invokeLater(() -> {
      Color c = field.isEditValid() ? defaultBackground : ERROR_BACKGROUND;
      field.setBackground(c);
    });
  }
}
