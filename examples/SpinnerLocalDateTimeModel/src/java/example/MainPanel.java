// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.text.ParseException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.chrono.ChronoLocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.DefaultFormatter;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.InternationalFormatter;

public final class MainPanel extends JPanel {
  private final JTextArea log = new JTextArea();

  @SuppressWarnings({"PMD.ReplaceJavaUtilDate", "PMD.ReplaceJavaUtilCalendar"})
  private MainPanel() {
    super(new BorderLayout());
    Calendar cal = Calendar.getInstance();
    cal.clear(Calendar.MILLISECOND);
    cal.clear(Calendar.SECOND);
    cal.clear(Calendar.MINUTE);
    cal.set(Calendar.HOUR_OF_DAY, 0);
    Date date = cal.getTime();
    cal.add(Calendar.DATE, -2);
    Date start = cal.getTime();
    cal.add(Calendar.DATE, 9);
    Date end = cal.getTime();

    appendLog(date, start, end);

    String dateFormat = "yyyy/MM/dd";
    JSpinner spinner0 = new JSpinner(createSpinnerDateModel(date, start, end));
    spinner0.setEditor(new JSpinner.DateEditor(spinner0, dateFormat));

    // Truncate the time because JSpinner.DateEditor("yyyy/MM/dd") commits midnight,
    // which would otherwise be earlier than the start value on the first day
    LocalDateTime d = LocalDateTime.now(ZoneId.systemDefault()).truncatedTo(ChronoUnit.DAYS);
    // LocalDateTime s = d.minus(2, ChronoUnit.DAYS);
    LocalDateTime s = d.minusDays(2);
    // LocalDateTime e = d.plus(7, ChronoUnit.DAYS);
    LocalDateTime e = d.plusDays(7);

    appendLog(d, s, e);

    JSpinner spinner1 = new JSpinner(createSpinnerDateModel(toDate(d), toDate(s), toDate(e)));
    spinner1.setEditor(new JSpinner.DateEditor(spinner1, dateFormat));

    JSpinner spinner2 = new JSpinner(new SpinnerLocalDateTimeModel(d, s, e, ChronoUnit.DAYS));
    spinner2.setEditor(new LocalDateTimeEditor(spinner2, dateFormat));

    // JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner2.getEditor();
    // Format format = DateTimeFormatter.ofPattern(dateFormat).toFormat();
    // DefaultFormatter formatter = new InternationalFormatter(format);
    // DefaultFormatterFactory factory = new DefaultFormatterFactory(formatter);
    // JFormattedTextField ftf = editor.getTextField();
    // ftf.setHorizontalAlignment(SwingConstants.LEFT);
    // ftf.setColumns(10);
    // ftf.setEditable(true);
    // ftf.setFormatterFactory(factory);

    JPanel p = new JPanel(new GridLayout(0, 1));
    p.add(createTitledPanel("SpinnerDateModel", spinner0));
    p.add(createTitledPanel("SpinnerDateModel / toInstant", spinner1));
    p.add(createTitledPanel("SpinnerLocalDateTimeModel", spinner2));
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(log));
    // setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    setPreferredSize(new Dimension(320, 240));
  }

  private void appendLog(Object value, Object start, Object end) {
    log.append(value + "\n");
    log.append(start + "\n");
    log.append(end + "\n");
  }

  @SuppressWarnings("PMD.ReplaceJavaUtilDate")
  private static SpinnerDateModel createSpinnerDateModel(Date date, Date start, Date end) {
    return new SpinnerDateModel(date, start, end, Calendar.DAY_OF_MONTH);
  }

  private static Date toDate(LocalDateTime localDateTime) {
    return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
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

class SpinnerLocalDateTimeModel extends AbstractSpinnerModel {
  private transient Comparable<ChronoLocalDateTime<?>> start;
  private transient Comparable<ChronoLocalDateTime<?>> end;
  private transient ChronoLocalDateTime<?> value;
  private transient TemporalUnit temporalUnit;

  protected SpinnerLocalDateTimeModel(
      ChronoLocalDateTime<?> value,
      Comparable<ChronoLocalDateTime<?>> start,
      Comparable<ChronoLocalDateTime<?>> end,
      TemporalUnit temporalUnit) {
    super();
    // if (Objects.nonNull(start) && start.compareTo(value) > 0 ||
    //     Objects.nonNull(end) && end.compareTo(value) < 0) {
    //   throw new IllegalArgumentException("(start <= value <= end) is false");
    // }
    this.value = Optional.ofNullable(value)
        .orElseThrow(() -> new IllegalArgumentException("value is null"));
    this.start = start;
    this.end = end;
    this.temporalUnit = temporalUnit;
  }

  public void setStart(Comparable<ChronoLocalDateTime<?>> startDate) {
    if (!Objects.equals(startDate, start)) {
      start = startDate;
      fireStateChanged();
    }
  }

  public Comparable<ChronoLocalDateTime<?>> getStart() {
    return start;
  }

  public void setEnd(Comparable<ChronoLocalDateTime<?>> endDate) {
    if (!Objects.equals(endDate, end)) {
      end = endDate;
      fireStateChanged();
    }
  }

  public Comparable<ChronoLocalDateTime<?>> getEnd() {
    return end;
  }

  public void setTemporalUnit(TemporalUnit unit) {
    if (!Objects.equals(unit, temporalUnit)) {
      temporalUnit = unit;
      fireStateChanged();
    }
  }

  public TemporalUnit getTemporalUnit() {
    return temporalUnit;
  }

  @Override public Object getNextValue() {
    // Calendar cal = Calendar.getInstance();
    // cal.setTime(value.getTime());
    // cal.add(calendarField, 1);
    // Date next = cal.getTime();
    ChronoLocalDateTime<?> next = value.plus(1, temporalUnit);
    return Objects.isNull(end) || end.compareTo(next) >= 0 ? next : null;
  }

  @Override public Object getPreviousValue() {
    // Calendar cal = Calendar.getInstance();
    // cal.setTime(value.getTime());
    // cal.add(calendarField, -1);
    // Date prev = cal.getTime();
    ChronoLocalDateTime<?> prev = value.minus(1, temporalUnit);
    return Objects.isNull(start) || start.compareTo(prev) <= 0 ? prev : null;
  }

  public ChronoLocalDateTime<?> getLocalDateTime() {
    return value;
  }

  @Override public Object getValue() {
    return getLocalDateTime();
  }

  @Override public void setValue(Object o) {
    if (!(o instanceof ChronoLocalDateTime<?>)) {
      throw new IllegalArgumentException("illegal o");
    }
    if (!o.equals(value)) {
      value = (ChronoLocalDateTime<?>) o;
      fireStateChanged();
    }
  }

  @Override public String toString() {
    return "LocalDateTime SpinnerModel";
  }
}

class LocalDateTimeEditor extends JSpinner.DefaultEditor {
  private final transient DateTimeFormatter dateTimeFormatter;
  private final SpinnerLocalDateTimeModel model;

  @SuppressWarnings("PMD.ConstructorCallsOverridableMethod")
  protected LocalDateTimeEditor(JSpinner spinner, String dateFormatPattern) {
    super(spinner);
    if (!(spinner.getModel() instanceof SpinnerLocalDateTimeModel)) {
      throw new IllegalArgumentException("model not a SpinnerLocalDateTimeModel");
    }
    dateTimeFormatter = DateTimeFormatter.ofPattern(dateFormatPattern);
    model = (SpinnerLocalDateTimeModel) spinner.getModel();
    initFormattedTextField();
  }

  public SpinnerLocalDateTimeModel getModel() {
    return model; // (SpinnerLocalDateTimeModel) getSpinner().getModel();
  }

  private void initFormattedTextField() {
    DefaultFormatter formatter = new LocalDateTimeFormatter();
    formatter.setValueClass(LocalDateTime.class);
    JFormattedTextField ftf = getTextField();
    try {
      String minString = formatter.valueToString(model.getStart());
      String maxString = formatter.valueToString(model.getEnd());
      ftf.setColumns(Math.max(minString.length(), maxString.length()));
    } catch (ParseException ex) {
      // PENDING: hmuller
      UIManager.getLookAndFeel().provideErrorFeedback(ftf);
    }
    ftf.setHorizontalAlignment(SwingConstants.LEFT);
    ftf.setEditable(true);
    ftf.setFormatterFactory(new DefaultFormatterFactory(formatter));
  }

  protected class LocalDateTimeFormatter extends InternationalFormatter {
    protected LocalDateTimeFormatter() {
      super(dateTimeFormatter.toFormat());
    }

    @Override public String valueToString(Object value) {
      // System.out.println(value.getClass().getName());
      String str = "";
      if (value instanceof TemporalAccessor) {
        // str = ((LocalDateTime) value).format(dateTimeFormatter);
        str = dateTimeFormatter.format((TemporalAccessor) value);
      }
      return str;
    }

    @Override public Object stringToValue(String text) throws ParseException {
      // System.out.println("stringToValue:" + text);
      SpinnerLocalDateTimeModel m = getModel();
      try {
        // LocalDateTime value = LocalDate.parse(text, dateTimeFormatter).atStartOfDay();
        TemporalAccessor ta = dateTimeFormatter.parse(text);
        ChronoLocalDateTime<?> value = adjustFields(m.getLocalDateTime(), ta);
        if (isOutOfRange(value, m)) {
          throw new ParseException(text + " is out of range", 0);
        }
        return value;
      } catch (DateTimeParseException ex) {
        String msg = ex.getMessage();
        int idx = ex.getErrorIndex();
        throw (ParseException) new ParseException(msg, idx).initCause(ex);
      } catch (DateTimeException ex) {
        // e.g. the pattern "MM/dd" and the text "02/29" in a non-leap year
        throw (ParseException) new ParseException(ex.getMessage(), 0).initCause(ex);
      }
    }

    // @see https://tips4java.wordpress.com/2015/04/09/temporal-spinners/
    private ChronoLocalDateTime<?> adjustFields(
        ChronoLocalDateTime<?> base, TemporalAccessor parsed) {
      ChronoLocalDateTime<?> value = base;
      // ChronoField is declared roughly from the smallest unit to the largest, so iterate
      // in reverse to set the year and month before the day. Otherwise, setting the day
      // to 31 while the current month is February throws a DateTimeException.
      ChronoField[] fields = ChronoField.values();
      for (int i = fields.length - 1; i >= 0; i--) {
        ChronoField field = fields[i];
        if (field.isSupportedBy(value) && parsed.isSupported(field)) {
          value = field.adjustInto(value, parsed.getLong(field));
        }
      }
      return value;
    }

    private boolean isOutOfRange(ChronoLocalDateTime<?> value, SpinnerLocalDateTimeModel m) {
      Comparable<ChronoLocalDateTime<?>> min = m.getStart();
      Comparable<ChronoLocalDateTime<?>> max = m.getEnd();
      boolean a = Objects.nonNull(min) && min.compareTo(value) > 0;
      boolean b = Objects.nonNull(max) && max.compareTo(value) < 0;
      return a || b;
    }
  }
}
