// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JCheckBox check = new JCheckBox("Simulate failure");
    Callable<String> task = () -> {
      // Simulate a time-consuming operation on the worker thread
      TimeUnit.MILLISECONDS.sleep(2000);
      if (check.isSelected()) {
        throw new IllegalStateException("Failed to save");
      }
      return "Saved";
    };
    JTextArea log = new JTextArea();
    log.setEditable(false);

    StatefulButton button = new StatefulButton("Save", task);
    button.setStateText(StatefulButton.ButtonState.SUCCESS, "Saved!");
    button.setStateText(StatefulButton.ButtonState.FAILURE, "Failed");
    button.addPropertyChangeListener(StatefulButton.STATE_PROPERTY, e ->
        log.append(String.format("%s -> %s%n", e.getOldValue(), e.getNewValue())));

    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    p.add(button);
    p.add(check);
    add(p, BorderLayout.NORTH);
    add(new JScrollPane(log));
    setPreferredSize(new Dimension(320, 240));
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

@SuppressWarnings("PMD.TooManyMethods")
class StatefulButton extends JButton {
  public static final String STATE_PROPERTY = "statefulButtonState";
  private static final int ICON_SIZE = 16;
  private static final int RESET_DELAY = 1500;
  private static final int SLIDE_DURATION = 300;
  private static final double SLIDE_END = 1d;
  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private final Map<ButtonState, String> stateTexts = new EnumMap<>(ButtonState.class);
  private final transient CometSpinnerIcon spinnerIcon = new CometSpinnerIcon(ICON_SIZE);
  private final transient Icon checkIcon = new CheckIcon(ICON_SIZE);
  private final transient Icon crossIcon = new CrossIcon(ICON_SIZE);
  // An off-screen button used only to measure the preferred size of each state
  private final JButton prototype = new JButton();
  private final Timer spinnerTimer = new Timer(16, e -> {
    spinnerIcon.next();
    repaint();
  });
  private final Timer slideTimer = new Timer(16, e -> updateSlide());
  private final Timer resetTimer = new Timer(RESET_DELAY, e -> setState(ButtonState.IDLE, false));
  private final transient Callable<?> task;
  private ButtonState state = ButtonState.IDLE;
  private ButtonState prevState = ButtonState.IDLE;
  // System.nanoTime() of the start of the slide animation
  private long slideStart;
  private double slideProgress = SLIDE_END;

  public enum ButtonState {
    IDLE, LOADING, SUCCESS, FAILURE
  }

  protected StatefulButton(String text, Callable<?> task) {
    // The text and icon are painted in paintComponent(...) instead of the ButtonUI
    super();
    this.task = Objects.requireNonNull(task);
    stateTexts.put(ButtonState.IDLE, Objects.toString(text, ""));
    resetTimer.setRepeats(false);
  }

  // Start the task when the button is clicked (or doClick() is called)
  @Override protected void fireActionPerformed(ActionEvent event) {
    start();
    super.fireActionPerformed(event);
  }

  public void setStateText(ButtonState s, String text) {
    stateTexts.put(s, Objects.toString(text, ""));
    revalidate();
    repaint();
  }

  public ButtonState getState() {
    return state;
  }

  // Run the task in a SwingWorker, the done() method is called on the EDT
  // so the button state can be updated safely there
  private void start() {
    if (state != ButtonState.IDLE) {
      // Ignore clicks while loading or showing the result.
      // The button is not disabled so that the spinner icon is not grayed out.
      return;
    }
    setState(ButtonState.LOADING, true);
    new SwingWorker<Object, Void>() {
      @Override protected Object doInBackground() throws Exception {
        return task.call();
      }

      @Override protected void done() {
        try {
          get();
          setState(ButtonState.SUCCESS, true);
        } catch (InterruptedException ex) {
          setState(ButtonState.FAILURE, true);
          Thread.currentThread().interrupt();
        } catch (ExecutionException ex) {
          setState(ButtonState.FAILURE, true);
          // Show the reason for the failure until the button is reset
          setToolTipText(ex.getCause().getMessage());
        }
        resetTimer.restart();
      }
    }.execute();
  }

  // If slide is true, the content of the previous state slides up and out,
  // and the content of the new state slides in from the bottom
  protected void setState(ButtonState newState, boolean slide) {
    final ButtonState oldState = state;
    prevState = oldState;
    state = newState;
    setToolTipText(null);
    if (newState == ButtonState.LOADING) {
      spinnerTimer.start();
    } else {
      spinnerTimer.stop();
    }
    if (slide) {
      slideStart = System.nanoTime();
      slideProgress = 0d;
      slideTimer.start();
    } else {
      slideTimer.stop();
      slideProgress = SLIDE_END;
    }
    repaint();
    firePropertyChange(STATE_PROPERTY, oldState, newState);
  }

  private void updateSlide() {
    // Use the monotonic System.nanoTime() so that the animation is not affected
    // by changes of the system clock
    long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - slideStart);
    double p = elapsed / (double) SLIDE_DURATION;
    if (p >= SLIDE_END) {
      p = SLIDE_END;
      slideTimer.stop();
    }
    slideProgress = p;
    repaint();
  }

  // Ease-out cubic: starts fast and decelerates towards the end
  private static double easeOutCubic(double t) {
    double u = 1d - t;
    return 1d - u * u * u;
  }

  // The text of the LOADING state is not displayed, only the spinner is centered
  private String getStateText(ButtonState s) {
    return s == ButtonState.LOADING
        ? ""
        : stateTexts.getOrDefault(s, stateTexts.get(ButtonState.IDLE));
  }

  private Icon getStateIcon(ButtonState s) {
    Icon icon;
    switch (s) {
      case LOADING:
        icon = spinnerIcon;
        break;
      case SUCCESS:
        icon = checkIcon;
        break;
      case FAILURE:
        icon = crossIcon;
        break;
      default:
        icon = null;
        break;
    }
    return icon;
  }

  @Override protected void paintComponent(Graphics g) {
    // The ButtonUI paints only the background and border because the text is empty
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g.create();
    Object hints = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
    if (hints instanceof Map) {
      g2.addRenderingHints((Map<?, ?>) hints);
    }
    g2.setFont(getFont());
    // Clip so that the sliding content is not drawn over the border
    Rectangle r = SwingUtilities.calculateInnerArea(this, null);
    g2.clip(r);
    if (slideProgress < SLIDE_END) {
      int dy = (int) Math.round(r.height * easeOutCubic(slideProgress));
      paintContent(g2, prevState, r, -dy);
      paintContent(g2, state, r, r.height - dy);
    } else {
      paintContent(g2, state, r, 0);
    }
    g2.dispose();
  }

  // Paint the icon and text of the state centered in the rectangle,
  // shifted vertically by dy
  private void paintContent(Graphics2D g2, ButtonState s, Rectangle r, int dy) {
    String text = getStateText(s);
    Icon icon = getStateIcon(s);
    FontMetrics fm = g2.getFontMetrics();
    int textWidth = text.isEmpty() ? 0 : fm.stringWidth(text);
    int iconWidth = icon == null ? 0 : icon.getIconWidth();
    int gap = textWidth > 0 && iconWidth > 0 ? getIconTextGap() : 0;
    int x = r.x + (r.width - iconWidth - gap - textWidth) / 2;
    int cy = r.y + r.height / 2 + dy;
    if (icon != null) {
      icon.paintIcon(this, g2, x, cy - icon.getIconHeight() / 2);
      x += iconWidth + gap;
    }
    if (textWidth > 0) {
      g2.setPaint(isEnabled() ? getForeground() : UIManager.getColor("Button.disabledText"));
      g2.drawString(text, x, cy + (fm.getAscent() - fm.getDescent()) / 2f);
    }
  }

  @Override public void updateUI() {
    super.updateUI();
    // updateUI() is called from the JButton constructor before the field is initialized
    if (prototype != null) {
      prototype.updateUI();
    }
  }

  // Use the largest size of all states so that the button size does not
  // change when the text and icon are switched.
  // The size is measured with the prototype button instead of calculating it
  // from the FontMetrics, because some LookAndFeels adjust the preferred size
  // (e.g. WindowsButtonUI makes the width and height odd numbers).
  @Override public Dimension getPreferredSize() {
    Dimension d = super.getPreferredSize();
    // Respect the size explicitly set by setPreferredSize(...)
    if (!isPreferredSizeSet()) {
      prototype.setFont(getFont());
      prototype.setMargin(getMargin());
      prototype.setIconTextGap(getIconTextGap());
      for (ButtonState s : ButtonState.values()) {
        prototype.setText(getStateText(s));
        prototype.setIcon(getStateIcon(s));
        Dimension p = prototype.getPreferredSize();
        d.width = Math.max(d.width, p.width);
        d.height = Math.max(d.height, p.height);
      }
    }
    return d;
  }

  // Restart the spinner if the button is added again while the task is running
  @Override public void addNotify() {
    super.addNotify();
    if (state == ButtonState.LOADING) {
      spinnerTimer.start();
    }
  }

  // Only the animations are stopped here. The one-shot resetTimer is kept
  // running, otherwise the button would stay in the SUCCESS or FAILURE state
  // and ignore all clicks after it is added again.
  @Override public void removeNotify() {
    spinnerTimer.stop();
    slideTimer.stop();
    slideProgress = SLIDE_END;
    super.removeNotify();
  }
}

// A spinner with a comet-like tail rotating clockwise: the arc has a round
// head, and the tail becomes thinner and fades out towards its end
class CometSpinnerIcon implements Icon {
  private static final double TAIL_EXTENT = 270d;
  private static final int STEPS = 60;
  private static final int CAP_STEPS = 12;
  private static final double SPEED = 8d;
  // Width of the end of the tail relative to the width of the head
  private static final double TAIL_WIDTH_RATIO = .2;
  private final Path2D comet = new Path2D.Double();
  private final Arc2D wedge = new Arc2D.Double(Arc2D.PIE);
  private final int size;
  private double headAngle = 90d;

  protected CometSpinnerIcon(int size) {
    this.size = size;
  }

  public void next() {
    // Arc2D angles increase counterclockwise, so decrease the angle to rotate clockwise
    headAngle = (headAngle - SPEED + 360d) % 360d;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setPaint(c.getForeground());
    double cx = x + size / 2d;
    double cy = y + size / 2d;
    double halfWidth = size / 14d;
    updateComet(cx, cy, size / 2d - halfWidth, halfWidth);

    // Fill the whole comet shape once for each fan-shaped (pie) clip with a
    // different alpha. A non-rectangular clip is not antialiased, so each pixel
    // belongs to exactly one wedge and no seams appear between the wedges,
    // while the outline of the comet shape itself is still antialiased.
    Shape baseClip = g2.getClip();
    double d = size * 2d;
    double extent = TAIL_EXTENT / STEPS;
    for (int i = 0; i < STEPS; i++) {
      // i = 0 is the end of the tail and i = STEPS - 1 is next to the head
      double start = headAngle + TAIL_EXTENT - (i + 1) * extent;
      wedge.setArc(cx - size, cy - size, d, d, start, extent, Arc2D.PIE);
      g2.setClip(baseClip);
      g2.clip(wedge);
      float alpha = alphaAt((i + .5) / STEPS);
      g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
      g2.fill(comet);
    }
    // The round head in front of the arc is opaque
    double front = 360d - TAIL_EXTENT;
    wedge.setArc(cx - size, cy - size, d, d, headAngle - front, front, Arc2D.PIE);
    g2.setClip(baseClip);
    g2.clip(wedge);
    g2.setComposite(AlphaComposite.SrcOver);
    g2.fill(comet);
    g2.dispose();
  }

  // t = 0 is the end of the tail and t = 1 is the head.
  // The head side is opaque and the alpha decreases smoothly (smoothstep)
  // towards the end of the tail, so that there is no visible boundary.
  private static float alphaAt(double t) {
    double a = Math.min(1d, t * 1.6);
    return (float) (a * a * (3d - 2d * a));
  }

  // Create a closed shape whose width decreases from the head to the end of the tail
  private void updateComet(double cx, double cy, double r, double halfWidth) {
    comet.reset();
    // Outer edge from the end of the tail to the head
    for (int i = 0; i <= STEPS; i++) {
      double t = i / (double) STEPS;
      double a = Math.toRadians(headAngle + TAIL_EXTENT * (1d - t));
      double rr = r + widthAt(t, halfWidth);
      if (i == 0) {
        comet.moveTo(cx + rr * Math.cos(a), cy - rr * Math.sin(a));
      } else {
        comet.lineTo(cx + rr * Math.cos(a), cy - rr * Math.sin(a));
      }
    }
    // Round cap: a half circle from the outer side to the inner side through the front
    double h = Math.toRadians(headAngle);
    double hx = cx + r * Math.cos(h);
    double hy = cy - r * Math.sin(h);
    for (int i = 1; i < CAP_STEPS; i++) {
      double a = h - Math.PI * i / CAP_STEPS;
      comet.lineTo(hx + halfWidth * Math.cos(a), hy - halfWidth * Math.sin(a));
    }
    // Inner edge from the head back to the end of the tail
    for (int i = STEPS; i >= 0; i--) {
      double t = i / (double) STEPS;
      double a = Math.toRadians(headAngle + TAIL_EXTENT * (1d - t));
      double rr = r - widthAt(t, halfWidth);
      comet.lineTo(cx + rr * Math.cos(a), cy - rr * Math.sin(a));
    }
    comet.closePath();
  }

  private static double widthAt(double t, double halfWidth) {
    return halfWidth * (TAIL_WIDTH_RATIO + (1d - TAIL_WIDTH_RATIO) * t);
  }

  @Override public int getIconWidth() {
    return size;
  }

  @Override public int getIconHeight() {
    return size;
  }
}

class CheckIcon implements Icon {
  private static final Color COLOR = new Color(0x2E_A0_43);
  private final int size;

  protected CheckIcon(int size) {
    this.size = size;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.translate(x, y);
    g2.setPaint(COLOR);
    g2.fillOval(0, 0, size, size);
    Path2D check = new Path2D.Double();
    check.moveTo(size * .25, size * .52);
    check.lineTo(size * .43, size * .70);
    check.lineTo(size * .75, size * .32);
    g2.setPaint(Color.WHITE);
    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g2.draw(check);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return size;
  }

  @Override public int getIconHeight() {
    return size;
  }
}

class CrossIcon implements Icon {
  private static final Color COLOR = new Color(0xD0_3A_2F);
  private final int size;

  protected CrossIcon(int size) {
    this.size = size;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.translate(x, y);
    g2.setPaint(COLOR);
    g2.fillOval(0, 0, size, size);
    Path2D cross = new Path2D.Double();
    double a = size * .32;
    double b = size * .68;
    cross.moveTo(a, a);
    cross.lineTo(b, b);
    cross.moveTo(b, a);
    cross.lineTo(a, b);
    g2.setPaint(Color.WHITE);
    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g2.draw(cross);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return size;
  }

  @Override public int getIconHeight() {
    return size;
  }
}
