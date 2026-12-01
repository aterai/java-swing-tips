// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    Color color = new Color(0x32_C8_32);
    List<Icon> activityIcons = Arrays.asList(
        new ContributionIcon(new Color(0xC8_C8_C8)),
        new ContributionIcon(color.brighter()),
        new ContributionIcon(color),
        new ContributionIcon(color.darker()),
        new ContributionIcon(color.darker().darker()));

    LocalDate date = LocalDate.now(ZoneId.systemDefault());
    JList<Contribution> weekList = new ContributionCalendarList(date, activityIcons);
    int height = ContributionIcon.CELL_SIZE.height;
    Font font = weekList.getFont().deriveFont(height - 1f);

    Box box = Box.createHorizontalBox();
    box.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
    box.add(createLabel("Less", font));
    box.add(Box.createHorizontalStrut(2));
    activityIcons.forEach(icon -> {
      box.add(new JLabel(icon));
      box.add(Box.createHorizontalStrut(2));
    });
    box.add(createLabel("More", font));

    JPanel p = createListBackgroundPanel();
    p.setBorder(BorderFactory.createEmptyBorder(10, 2, 10, 2));

    GridBagConstraints c = new GridBagConstraints();
    p.add(createWeekCalendar(weekList, font), c);

    c.gridy = 1;
    c.anchor = GridBagConstraints.LINE_END;
    p.add(box, c);

    add(p, BorderLayout.NORTH);
    add(new JScrollPane(new JTextArea()));
    setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createWeekCalendar(JList<Contribution> weekList, Font font) {
    JList<String> weekdayHeader = new JList<>(createWeekModel());
    weekdayHeader.setEnabled(false);
    weekdayHeader.setFont(font);
    weekdayHeader.setLayoutOrientation(JList.VERTICAL_WRAP);
    weekdayHeader.setVisibleRowCount(DayOfWeek.values().length);
    weekdayHeader.setFixedCellHeight(ContributionIcon.CELL_SIZE.height);

    JPanel monthHeader = createListBackgroundPanel();
    GridBagConstraints c = new GridBagConstraints();
    for (c.gridx = 0; c.gridx < CalendarViewListModel.WEEK_COUNT; c.gridx++) {
      // grid guides
      monthHeader.add(Box.createHorizontalStrut(ContributionIcon.CELL_SIZE.width), c);
    }
    c.anchor = GridBagConstraints.LINE_START;
    c.gridy = 1;
    c.gridwidth = 3; // use 3 columns to display the name of the month
    // The last (gridwidth - 1) columns cannot hold a 3-column month label
    int max = CalendarViewListModel.WEEK_COUNT - c.gridwidth + 1;
    Locale locale = Locale.getDefault();
    for (c.gridx = 0; c.gridx < max; c.gridx++) {
      int index = c.gridx * DayOfWeek.values().length;
      LocalDate date = weekList.getModel().getElementAt(index).getDate();
      boolean isFirstWeek = date.getMonth() != date.minusWeeks(1L).getMonth();
      if (isFirstWeek) {
        String displayName = date.getMonth().getDisplayName(TextStyle.SHORT, locale);
        monthHeader.add(createLabel(displayName, font), c);
      }
    }
    return createScrollPane(weekList, weekdayHeader, monthHeader);
  }

  private static ListModel<String> createWeekModel() {
    Locale locale = Locale.getDefault();
    DayOfWeek firstDayOfWeek = WeekFields.of(locale).getFirstDayOfWeek();
    DefaultListModel<String> weekModel = new DefaultListModel<>();
    for (int i = 0; i < DayOfWeek.values().length; i++) {
      // Label only every other row (Mon, Wed, Fri in the US locale) to save space
      boolean isEven = i % 2 == 0;
      String name = isEven
          ? ""
          : firstDayOfWeek.plus(i).getDisplayName(TextStyle.SHORT_STANDALONE, locale);
      weekModel.addElement(name);
    }
    return weekModel;
  }

  private static JScrollPane createScrollPane(
      Component view, Component weekdayHeader, Component monthHeader) {
    return new JScrollPane(view) {
      @Override public void updateUI() {
        super.updateUI();
        setBorder(BorderFactory.createEmptyBorder());
        // Note: do not name the parameters rowHeader / columnHeader, as they would be
        // shadowed by the protected JViewport fields inherited from JScrollPane
        setColumnHeaderView(monthHeader);
        setRowHeaderView(weekdayHeader);
        setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_NEVER);
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
        setBackground(getListBackground());
      }
    };
  }

  // Use the List.background of the current LookAndFeel instead of a fixed Color.WHITE,
  // so that the calendar area blends in with LookAndFeels such as Motif.
  // Copy it into a plain Color (not a UIResource), otherwise SynthLookAndFeel (Nimbus)
  // replaces it with its own Panel.background.
  private static Color getListBackground() {
    return new Color(UIManager.getColor("List.background").getRGB());
  }

  private static JPanel createListBackgroundPanel() {
    return new JPanel(new GridBagLayout()) {
      @Override public void updateUI() {
        super.updateUI();
        setBackground(getListBackground());
      }
    };
  }

  private static JLabel createLabel(String title, Font font) {
    JLabel label = new JLabel(title);
    label.setFont(font);
    label.setEnabled(false);
    return label;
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

class Contribution {
  private final LocalDate date;
  private final int activity;

  protected Contribution(LocalDate date, int activity) {
    this.date = date;
    this.activity = activity;
  }

  public LocalDate getDate() {
    return date;
  }

  public int getActivity() {
    return activity;
  }
}

class CalendarViewListModel extends AbstractListModel<Contribution> {
  public static final int WEEK_COUNT = 27;
  private final LocalDate startDate;
  private final int[] activities;

  protected CalendarViewListModel(LocalDate date) {
    super();
    // 1-based day-of-week index according to the first day of week of the default locale
    int dow = date.get(WeekFields.of(Locale.getDefault()).dayOfWeek());
    this.startDate = date.minusWeeks(WEEK_COUNT - 1L).minusDays(dow - 1L);
    // The last cell is today: (WEEK_COUNT - 1) full weeks + days elapsed in this week
    int dayCount = DayOfWeek.values().length * (WEEK_COUNT - 1) + dow;
    // Index the random activity levels by the offset from startDate instead of a Map
    this.activities = new Random().ints(dayCount, 0, 5).toArray();
  }

  @Override public int getSize() {
    return activities.length;
  }

  @Override public Contribution getElementAt(int index) {
    return new Contribution(startDate.plusDays(index), activities[index]);
  }
}

class ContributionIcon implements Icon {
  public static final Dimension CELL_SIZE = new Dimension(10, 10);
  private final Color color;

  protected ContributionIcon(Color color) {
    this.color = color;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    // JList#setLayoutOrientation(VERTICAL_WRAP) + SynthLookAndFeel(Nimbus, GTK) bug???
    // g2.translate(x, y);
    g2.setPaint(color);
    g2.fillRect(0, 0, getIconWidth(), getIconHeight());
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return CELL_SIZE.width - 2;
  }

  @Override public int getIconHeight() {
    return CELL_SIZE.height - 2;
  }
}

class ContributionCalendarList extends JList<Contribution> {
  // Fully transparent so that the list background shows through
  private static final Icon EMPTY_ICON = new ContributionIcon(new Color(0x0, true));
  private final List<Icon> activityIcons;
  private final LocalDate today;
  private transient JToolTip tip;

  protected ContributionCalendarList(LocalDate date, List<Icon> activityIcons) {
    super(new CalendarViewListModel(date));
    this.today = date;
    this.activityIcons = activityIcons;
  }

  @Override public void updateUI() {
    setCellRenderer(null);
    super.updateUI();
    setLayoutOrientation(VERTICAL_WRAP);
    setVisibleRowCount(DayOfWeek.values().length); // ensure 7 rows in the list
    setFixedCellWidth(ContributionIcon.CELL_SIZE.width);
    setFixedCellHeight(ContributionIcon.CELL_SIZE.height);
    ListCellRenderer<? super Contribution> renderer = getCellRenderer();
    setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
      Component c = renderer.getListCellRendererComponent(
          list, value, index, isSelected, cellHasFocus);
      if (c instanceof JLabel) {
        ((JLabel) c).setIcon(getActivityIcon(value));
      }
      return c;
    });
    getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
    setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
  }

  @Override public String getToolTipText(MouseEvent e) {
    Point p = e.getPoint();
    int i = locationToIndex(p);
    Rectangle r = getCellBounds(i, i);
    return r != null && r.contains(p) ? getActivityText(i) : null;
  }

  @Override public Point getToolTipLocation(MouseEvent e) {
    // Show the balloon centered just above the cell instead of below the mouse cursor
    return Optional.ofNullable(getToolTipText(e)).map(toolTipText -> {
      int i = locationToIndex(e.getPoint());
      JToolTip toolTip = createToolTip();
      toolTip.setTipText(toolTipText);
      Rectangle r = getCellBounds(i, i);
      Dimension d = toolTip.getPreferredSize();
      int x = (int) (r.getCenterX() - d.getWidth() / 2d);
      int y = r.y - d.height - 2;
      return new Point(x, y);
    }).orElse(null);
  }

  @Override public JToolTip createToolTip() {
    if (tip == null) {
      tip = new BalloonToolTip();
      tip.setComponent(this);
    }
    return tip;
  }

  private Icon getActivityIcon(Contribution value) {
    return value.getDate().isAfter(today)
        ? EMPTY_ICON
        : activityIcons.get(value.getActivity());
  }

  private String getActivityText(int index) {
    Contribution c = getModel().getElementAt(index);
    int activity = c.getActivity();
    String count = activity == 0 ? "No" : Integer.toString(activity);
    return String.format("%s contribution on %s", count, c.getDate());
  }
}

class BalloonToolTip extends JToolTip {
  private static final int TRI_HEIGHT = 4;
  private transient HierarchyListener listener;

  @Override public void updateUI() {
    removeHierarchyListener(listener);
    super.updateUI();
    listener = e -> {
      Component c = e.getComponent();
      if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && c.isShowing()) {
        Optional.ofNullable(SwingUtilities.getWindowAncestor(c))
            .filter(BalloonToolTip::isHeavyWeight)
            .ifPresent(w -> w.setBackground(new Color(0x0, true)));
      }
    };
    addHierarchyListener(listener);
    setOpaque(false);
    setForeground(Color.WHITE);
    setBackground(new Color(0xC8_00_00_00, true));
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5 + TRI_HEIGHT, 5));
  }

  @Override public Dimension getPreferredSize() {
    Dimension d = super.getPreferredSize();
    d.height = 32;
    return d;
  }

  @Override protected void paintComponent(Graphics g) {
    Shape s = createBalloonShape();
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(getBackground());
    g2.fill(s);
    g2.dispose();
    super.paintComponent(g);
  }

  private Shape createBalloonShape() {
    double h = getHeight() - TRI_HEIGHT - 1d;
    double cx = getWidth() * .5d;
    Path2D triangle = new Path2D.Double();
    triangle.moveTo(cx - TRI_HEIGHT, h);
    triangle.lineTo(cx, h + TRI_HEIGHT);
    triangle.lineTo(cx + TRI_HEIGHT, h);
    double arc = 10d;
    double w = getWidth() - 1d;
    Area area = new Area(new RoundRectangle2D.Double(0d, 0d, w, h, arc, arc));
    area.add(new Area(triangle));
    return area;
  }

  // A heavyweight popup window that supports per-pixel translucency
  private static boolean isHeavyWeight(Window w) {
    boolean isPopup = w.getType() == Window.Type.POPUP;
    GraphicsConfiguration gc = w.getGraphicsConfiguration();
    return isPopup && gc != null && gc.isTranslucencyCapable();
  }
}
