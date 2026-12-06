// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.beans.PropertyChangeEvent;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import javax.swing.plaf.LayerUI;

@SuppressWarnings("PMD.TooManyMethods")
public final class MainPanel extends JPanel {
  private static final String USER_NAME = "admin";
  private static final String LOGIN = "Login";
  private static final String HINT = "user: admin / password: 1234";
  private final JLabel status = new JLabel(HINT);
  private final transient MotionSettings motion = new MotionSettings();

  private MainPanel() {
    super(new BorderLayout());
    Box box = Box.createVerticalBox();
    box.add(createFieldShakeDemo());
    box.add(createPanelShakeDemo());
    box.add(createDialogShakeDemo());
    box.add(createLayerShakeDemo());
    add(box, BorderLayout.NORTH);
    add(status, BorderLayout.SOUTH);
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(motion.createMenuBar()));
  }

  // 1. Shake only the JPasswordField
  private Component createFieldShakeDemo() {
    JPasswordField password = new JPasswordField(10);
    ShakeAnimator shaker = new ShakeAnimator(password);
    BooleanSupplier auth = () -> authenticate(USER_NAME, password.getPassword());
    ActionListener submit = createSubmitAction(
        "1. JPasswordField", auth, password, motion.createFeedback(shaker::start, password));
    password.addActionListener(submit);
    JButton button = new JButton(LOGIN);
    button.addActionListener(submit);

    // Use an hgap larger than the amplitude so the field does not overlap its neighbors
    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEADING, ShakeAnimator.AMPLITUDE + 2, 2));
    p.add(new JLabel("Password:"));
    p.add(password);
    p.add(button);
    p.setBorder(BorderFactory.createTitledBorder("1. JPasswordField"));
    return p;
  }

  // 2. Shake the JPanel that contains the user name and password fields
  private Component createPanelShakeDemo() {
    JTextField user = new JTextField(10);
    JPasswordField password = new JPasswordField(10);
    JPanel login = createLoginPanel(user, password);
    ShakeAnimator shaker = new ShakeAnimator(login);
    BooleanSupplier auth = () -> authenticate(user.getText(), password.getPassword());
    ActionListener submit = createSubmitAction(
        "2. JPanel", auth, password, motion.createFeedback(shaker::start, password));
    password.addActionListener(submit);
    JButton button = new JButton(LOGIN);
    button.addActionListener(submit);

    // Reserve horizontal margins so the shaking panel is not clipped by the outer TitledBorder
    JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, ShakeAnimator.AMPLITUDE + 2, 2));
    wrapper.add(login);
    wrapper.add(button);
    wrapper.setBorder(BorderFactory.createTitledBorder("2. JPanel"));
    return wrapper;
  }

  // 3. Shake the JDialog (JOptionPane) that contains the same login panel as 2
  private Component createDialogShakeDemo() {
    JButton button = new JButton("Open Login Dialog");
    button.addActionListener(e -> openLoginDialog(button));
    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEADING));
    p.add(button);
    p.setBorder(BorderFactory.createTitledBorder("3. JDialog(JOptionPane)"));
    return p;
  }

  // 4. Shake only the painting of the JPasswordField with a JLayer, keeping its bounds
  private Component createLayerShakeDemo() {
    JPasswordField password = new JPasswordField(10);
    ShakeLayerUI layerUI = new ShakeLayerUI();
    BooleanSupplier auth = () -> authenticate(USER_NAME, password.getPassword());
    ActionListener submit = createSubmitAction(
        "4. JLayer", auth, password, motion.createFeedback(layerUI::start, password));
    password.addActionListener(submit);
    JButton button = new JButton(LOGIN);
    button.addActionListener(submit);

    // The painting is clipped to the JLayer, so reserve the margins inside it
    JPanel view = new JPanel(new BorderLayout());
    int margin = ShakeAnimator.AMPLITUDE;
    view.setBorder(BorderFactory.createEmptyBorder(0, margin, 0, margin));
    view.add(password);

    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEADING, 2, 2));
    p.add(new JLabel("Password:"));
    p.add(new JLayer<>(view, layerUI));
    p.add(button);
    p.setBorder(BorderFactory.createTitledBorder("4. JLayer"));
    return p;
  }

  private void openLoginDialog(Component parent) {
    JTextField user = new JTextField(10);
    JPasswordField password = new JPasswordField(10);
    JPanel login = createLoginPanel(user, password);

    // When JButtons are passed as options, JOptionPane does not close automatically on click
    JButton ok = new JButton(UIManager.getString("OptionPane.okButtonText", getLocale()));
    JButton cancel = new JButton(UIManager.getString("OptionPane.cancelButtonText", getLocale()));
    Object[] options = {ok, cancel};
    JOptionPane pane = new JOptionPane(
        login, JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION, null, options, ok);
    JDialog dialog = pane.createDialog(parent, LOGIN);
    ShakeAnimator shaker = new ShakeAnimator(dialog);
    Runnable feedback = motion.createFeedback(shaker::start, password);

    ok.addActionListener(e -> {
      if (authenticate(user.getText(), password.getPassword())) {
        pane.setValue(ok);
      } else {
        rejectInput(password, feedback);
      }
    });
    cancel.addActionListener(e -> pane.setValue(cancel));
    // The password field has no ActionListener, so the Enter key goes to the default button (OK)
    dialog.getRootPane().setDefaultButton(ok);
    user.addHierarchyListener(e -> {
      boolean showingChanged = (e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0;
      if (showingChanged && e.getComponent().isShowing()) {
        EventQueue.invokeLater(user::requestFocusInWindow);
      }
    });

    dialog.setVisible(true); // modal
    shaker.stop();
    dialog.dispose();
    status.setText(Objects.equals(pane.getValue(), ok) ? "3. JDialog: OK" : "3. JDialog: Canceled");
  }

  private ActionListener createSubmitAction(
      String title, BooleanSupplier authenticator, JPasswordField password, Runnable feedback) {
    return e -> {
      if (authenticator.getAsBoolean()) {
        status.setText(title + ": OK");
      } else {
        status.setText(title + ": NG");
        rejectInput(password, feedback);
      }
    };
  }

  private static void rejectInput(JPasswordField password, Runnable feedback) {
    password.setText("");
    password.requestFocusInWindow();
    feedback.run();
  }

  private static JPanel createLoginPanel(JTextField user, JPasswordField password) {
    JPanel p = new JPanel(new GridLayout(2, 2, 5, 5));
    p.add(new JLabel("User name:"));
    p.add(user);
    p.add(new JLabel("Password:"));
    p.add(password);
    return p;
  }

  // The password is a single char array, not a variable number of arguments
  @SuppressWarnings("PMD.UseVarargs")
  private static boolean authenticate(String user, char[] password) {
    char[] expected = {'1', '2', '3', '4'};
    boolean result = USER_NAME.equals(user) && Arrays.equals(expected, password);
    Arrays.fill(password, '\0');
    Arrays.fill(expected, '\0');
    return result;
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

/**
 * Animator that shakes a component (including a Window) horizontally with a damped sine wave.
 */
final class ShakeAnimator {
  public static final int AMPLITUDE = 8; // px
  public static final int DELAY = 16; // about 60fps
  private static final long DURATION = TimeUnit.MILLISECONDS.toNanos(400);
  private static final double CYCLES = 4d;
  private final Component target;
  private final Point origin = new Point();
  private final Timer timer = new Timer(DELAY, e -> tick());
  private long startTime;

  /* default */ ShakeAnimator(Component target) {
    this.target = target;
  }

  public void start() {
    UIManager.getLookAndFeel().provideErrorFeedback(target);
    // If called while shaking, reset only the start time instead of re-capturing the shifted origin
    if (!timer.isRunning()) {
      origin.setLocation(target.getLocation());
      timer.start();
    }
    startTime = System.nanoTime();
  }

  public void stop() {
    if (timer.isRunning()) {
      timer.stop();
      restore();
    }
  }

  private void tick() {
    double t = getProgress(startTime);
    if (isFinished(t) || !target.isShowing()) {
      stop();
      return;
    }
    target.setLocation(origin.x + getOffset(t), origin.y);
  }

  // Elapsed ratio of the shake: 0.0 at the start and 1.0 or more at the end
  public static double getProgress(long startTime) {
    return (System.nanoTime() - startTime) / (double) DURATION;
  }

  public static boolean isFinished(double t) {
    return t >= 1d;
  }

  // Horizontal offset of the damped sine wave at the elapsed ratio t
  public static int getOffset(double t) {
    double decay = 1d - t;
    return (int) Math.round(AMPLITUDE * decay * Math.sin(2d * Math.PI * CYCLES * t));
  }

  private void restore() {
    target.setLocation(origin);
    // Let the LayoutManager recompute the location in case the parent was resized while shaking
    if (target instanceof JComponent) {
      ((JComponent) target).revalidate();
    }
  }
}

/**
 * LayerUI that shakes only the painting of its view, without moving any component.
 */
class ShakeLayerUI extends LayerUI<JComponent> {
  private static final String OFFSET = "shakeOffset";
  private final Timer timer = new Timer(ShakeAnimator.DELAY, e -> tick());
  private long startTime;
  private int offset;

  public void start() {
    UIManager.getLookAndFeel().provideErrorFeedback(null);
    startTime = System.nanoTime();
    timer.start();
  }

  public void stop() {
    timer.stop();
    setOffset(0);
  }

  private void tick() {
    double t = ShakeAnimator.getProgress(startTime);
    if (ShakeAnimator.isFinished(t)) {
      stop();
    } else {
      setOffset(ShakeAnimator.getOffset(t));
    }
  }

  private void setOffset(int dx) {
    int old = offset;
    offset = dx;
    firePropertyChange(OFFSET, old, dx);
  }

  @Override public void uninstallUI(JComponent c) {
    timer.stop();
    super.uninstallUI(c);
  }

  @Override public void applyPropertyChange(PropertyChangeEvent e, JLayer<? extends JComponent> l) {
    if (OFFSET.equals(e.getPropertyName())) {
      l.repaint();
    }
  }

  @Override public void paint(Graphics g, JComponent c) {
    // Only the painting position is shifted, so the bounds and the layout do not change
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(offset, 0);
    super.paint(g2, c);
    g2.dispose();
  }
}

/**
 * Holds the MotionPolicy selected in the "Motion" menu and switches the error feedback.
 */
final class MotionSettings {
  private MotionPolicy policy = ReducedMotion.isAvailable()
      ? MotionPolicy.FOLLOW_SYSTEM
      : MotionPolicy.ANIMATE;

  public JMenuBar createMenuBar() {
    JMenu menu = new JMenu("Motion");
    ButtonGroup group = new ButtonGroup();
    for (MotionPolicy p : MotionPolicy.values()) {
      JMenuItem item = createMenuItem(p);
      group.add(item);
      menu.add(item);
    }
    JMenuItem follow = menu.getItem(MotionPolicy.FOLLOW_SYSTEM.ordinal());
    menu.addMenuListener(new MenuListener() {
      @Override public void menuSelected(MenuEvent e) {
        // Show the current OS setting in the label of the "Follow OS setting" item
        if (follow.isEnabled()) {
          String current = ReducedMotion.prefersReducedMotion() ? "reduce" : "animate";
          String text = MotionPolicy.FOLLOW_SYSTEM.getText();
          follow.setText(String.format("%s (current: %s)", text, current));
        }
      }

      @Override public void menuDeselected(MenuEvent e) {
        /* not needed */
      }

      @Override public void menuCanceled(MenuEvent e) {
        /* not needed */
      }
    });
    JMenuBar mb = new JMenuBar();
    mb.add(menu);
    return mb;
  }

  private JMenuItem createMenuItem(MotionPolicy p) {
    JMenuItem item = new JRadioButtonMenuItem(p.getText(), p == policy);
    item.addActionListener(e -> policy = p);
    if (p == MotionPolicy.FOLLOW_SYSTEM) {
      ReducedMotion.Availability availability = ReducedMotion.availability();
      item.setEnabled(availability == ReducedMotion.Availability.AVAILABLE);
      item.setToolTipText(availability.getText());
    }
    return item;
  }

  // Return a Runnable that shakes, or highlights the field instead if motion should be reduced
  public Runnable createFeedback(Runnable shake, JComponent field) {
    ErrorHighlighter highlighter = new ErrorHighlighter(field);
    return () -> {
      if (policy.isReduced()) {
        highlighter.start();
      } else {
        shake.run();
      }
    };
  }
}

enum MotionPolicy {
  ANIMATE("Always animate"),
  FOLLOW_SYSTEM("Follow OS setting"),
  REDUCE("Always reduce");

  private final String text;

  MotionPolicy(String text) {
    this.text = text;
  }

  public String getText() {
    return text;
  }

  public boolean isReduced() {
    boolean reduced;
    switch (this) {
      case FOLLOW_SYSTEM:
        reduced = ReducedMotion.prefersReducedMotion();
        break;
      case REDUCE:
        reduced = true;
        break;
      default:
        reduced = false;
        break;
    }
    return reduced;
  }
}

/**
 * Reads the Windows "Animation effects" setting, which corresponds to prefers-reduced-motion
 * on the Web, by calling SystemParametersInfoW(SPI_GETCLIENTAREAANIMATION) with the FFM API.
 * The FFM API (Java 22+) is accessed via reflection so that this class compiles with Java 8.
 */
final class ReducedMotion {
  private static final double MIN_JAVA_VERSION = 22d;

  /* default */ enum Availability {
    AVAILABLE("Uses SystemParametersInfoW(SPI_GETCLIENTAREAANIMATION)"),
    NOT_WINDOWS("Windows only"),
    UNSUPPORTED_JAVA("Requires Java 22+"),
    ACCESS_FAILED("Failed to access SystemParametersInfoW");

    private final String text;

    Availability(String text) {
      this.text = text;
    }

    public String getText() {
      return text;
    }
  }

  private ReducedMotion() {
    /* Singleton */
  }

  // Lazy initialization holder: the native handle is created only once on the first access
  private static final class Holder {
    private static final Availability PLATFORM = checkPlatform();
    private static final Optional<SpiInvoker> INVOKER = PLATFORM == Availability.AVAILABLE
        ? SpiInvoker.create()
        : Optional.empty();
  }

  public static Availability availability() {
    Availability a = Holder.PLATFORM;
    return a == Availability.AVAILABLE && !Holder.INVOKER.isPresent()
        ? Availability.ACCESS_FAILED
        : a;
  }

  public static boolean isAvailable() {
    return availability() == Availability.AVAILABLE;
  }

  /**
   * Returns true if the "Animation effects" setting is turned off.
   * Calls the API every time, so a change of the OS setting is reflected immediately.
   */
  public static boolean prefersReducedMotion() {
    return Holder.INVOKER.map(SpiInvoker::isAnimationDisabled).orElse(false);
  }

  private static Availability checkPlatform() {
    String os = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH);
    String version = System.getProperty("java.specification.version", "0");
    Availability a;
    if (os.startsWith("windows")) {
      boolean supported = Double.parseDouble(version) >= MIN_JAVA_VERSION;
      a = supported ? Availability.AVAILABLE : Availability.UNSUPPORTED_JAVA;
    } else {
      a = Availability.NOT_WINDOWS;
    }
    return a;
  }

  private static final class SpiInvoker {
    @SuppressWarnings("PMD.LongVariable") // Same name as the Win32 API constant
    private static final int SPI_GETCLIENTAREAANIMATION = 0x1042;
    private static final String PKG = "java.lang.foreign.";
    // BOOL SystemParametersInfoW(UINT uiAction, UINT uiParam, PVOID pvParam, UINT fWinIni)
    private final MethodHandle spi;
    // void MemorySegment#set(ValueLayout.OfInt, 0L, int) bound to JAVA_INT and offset 0
    private final MethodHandle setter;
    // int MemorySegment#get(ValueLayout.OfInt, 0L) bound to JAVA_INT and offset 0
    private final MethodHandle getter;
    // 4-byte MemorySegment allocated once in the global Arena and reused
    private final Object result;

    private SpiInvoker(MethodHandle spi, MethodHandle setter, MethodHandle getter, Object result) {
      this.spi = spi;
      this.setter = setter;
      this.getter = getter;
      this.result = result;
    }

    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    public static Optional<SpiInvoker> create() {
      Optional<SpiInvoker> invoker;
      try {
        invoker = Optional.of(createInvoker());
      } catch (ReflectiveOperationException | RuntimeException ex) {
        // e.g. IllegalCallerException wrapped in an InvocationTargetException
        // when the native access is denied
        Throwable cause = Optional.ofNullable(ex.getCause()).orElse(ex);
        Logger.getGlobal().warning(cause::toString);
        invoker = Optional.empty();
      }
      return invoker;
    }

    private static SpiInvoker createInvoker() throws ReflectiveOperationException {
      Class<?> linkerClass = Class.forName(PKG + "Linker");
      Class<?> optionClass = Class.forName(PKG + "Linker$Option");
      Class<?> arenaClass = Class.forName(PKG + "Arena");
      Class<?> lookupClass = Class.forName(PKG + "SymbolLookup");
      Class<?> layoutClass = Class.forName(PKG + "MemoryLayout");
      Class<?> valueLayoutClass = Class.forName(PKG + "ValueLayout");
      Class<?> ofIntClass = Class.forName(PKG + "ValueLayout$OfInt");
      Class<?> segmentClass = Class.forName(PKG + "MemorySegment");
      Class<?> descriptorClass = Class.forName(PKG + "FunctionDescriptor");

      Object javaInt = valueLayoutClass.getField("JAVA_INT").get(null);
      Object address = valueLayoutClass.getField("ADDRESS").get(null);
      Object arena = arenaClass.getMethod("global").invoke(null);

      // SymbolLookup.libraryLookup("user32", Arena.global()).find("SystemParametersInfoW")
      Object user32 = lookupClass.getMethod("libraryLookup", String.class, arenaClass)
          .invoke(null, "user32", arena);
      Object symbol = ((Optional<?>) lookupClass.getMethod("find", String.class)
          .invoke(user32, "SystemParametersInfoW"))
          .orElseThrow(() -> new NoSuchMethodException("SystemParametersInfoW"));

      // FunctionDescriptor.of(JAVA_INT, JAVA_INT, JAVA_INT, ADDRESS, JAVA_INT)
      Object argLayouts = Array.newInstance(layoutClass, 4);
      Array.set(argLayouts, 0, javaInt);
      Array.set(argLayouts, 1, javaInt);
      Array.set(argLayouts, 2, address);
      Array.set(argLayouts, 3, javaInt);
      Object descriptor = descriptorClass.getMethod("of", layoutClass, argLayouts.getClass())
          .invoke(null, javaInt, argLayouts);

      // Linker.nativeLinker().downcallHandle(symbol, descriptor)
      Object linker = linkerClass.getMethod("nativeLinker").invoke(null);
      Object options = Array.newInstance(optionClass, 0);
      MethodHandle spi = (MethodHandle) linkerClass
          .getMethod("downcallHandle", segmentClass, descriptorClass, options.getClass())
          .invoke(linker, symbol, descriptor, options);

      Object result = arenaClass.getMethod("allocate", layoutClass).invoke(arena, javaInt);
      MethodHandles.Lookup lookup = MethodHandles.publicLookup();
      MethodType setType = MethodType.methodType(void.class, ofIntClass, long.class, int.class);
      MethodHandle setter = MethodHandles.insertArguments(
          lookup.findVirtual(segmentClass, "set", setType), 1, javaInt, 0L);
      MethodType getType = MethodType.methodType(int.class, ofIntClass, long.class);
      MethodHandle getter = MethodHandles.insertArguments(
          lookup.findVirtual(segmentClass, "get", getType), 1, javaInt, 0L);
      return new SpiInvoker(spi, setter, getter, result);
    }

    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    public boolean isAnimationDisabled() {
      boolean disabled;
      try {
        setter.invokeWithArguments(result, 1); // Treated as enabled if the call fails
        int ok = (int) spi.invokeWithArguments(SPI_GETCLIENTAREAANIMATION, 0, result, 0);
        disabled = ok != 0 && (int) getter.invokeWithArguments(result) == 0;
      } catch (Throwable ex) { // invokeWithArguments throws Throwable
        disabled = false;
      }
      return disabled;
    }
  }
}

/**
 * Alternative error feedback without motion: outline the component in red for a moment.
 */
final class ErrorHighlighter {
  private static final int DURATION = 400; // ms, same as the shake
  private final JComponent target;
  private final Timer timer = new Timer(DURATION, e -> stop());
  private Border original;

  /* default */ ErrorHighlighter(JComponent target) {
    this.target = target;
    timer.setRepeats(false);
  }

  public void start() {
    UIManager.getLookAndFeel().provideErrorFeedback(target);
    // If called while highlighting, only restart the timer to keep the original border
    if (!timer.isRunning()) {
      original = target.getBorder();
      target.setBorder(new ErrorHighlightBorder(original));
    }
    timer.restart();
  }

  public void stop() {
    if (target.getBorder() instanceof ErrorHighlightBorder) {
      target.setBorder(original);
    }
    timer.stop();
  }
}

/**
 * Border that paints a red outline over the original border, keeping its insets.
 */
final class ErrorHighlightBorder implements Border {
  private static final Insets DEFAULT_INSETS = new Insets(2, 2, 2, 2);
  private final Border delegate;

  /* default */ ErrorHighlightBorder(Border delegate) {
    this.delegate = delegate;
  }

  @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
    if (delegate != null) {
      delegate.paintBorder(c, g, x, y, w, h);
    }
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setPaint(Color.RED);
    g2.drawRect(x, y, w - 1, h - 1);
    g2.drawRect(x + 1, y + 1, w - 3, h - 3);
    g2.dispose();
  }

  @Override public Insets getBorderInsets(Component c) {
    return delegate == null ? (Insets) DEFAULT_INSETS.clone() : delegate.getBorderInsets(c);
  }

  @Override public boolean isBorderOpaque() {
    return false;
  }
}
