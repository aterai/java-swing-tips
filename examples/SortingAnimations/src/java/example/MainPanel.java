// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private static final int MIN_NUMBER = 50;
  private static final int MAX_NUMBER = 500;
  private final Rectangle plotArea = new Rectangle(5, 5, 310, 170);
  // The list is modified by the SwingWorker thread and read by the EDT
  private final List<Double> array = Collections.synchronizedList(new ArrayList<>(MAX_NUMBER));
  private final JComboBox<InputDistribution> distributionCombo =
      new JComboBox<>(InputDistribution.values());
  private final JComboBox<SortAlgorithm> algorithmCombo = new JComboBox<>(SortAlgorithm.values());
  private final SpinnerNumberModel numberModel =
      new SpinnerNumberModel(150, MIN_NUMBER, MAX_NUMBER, 10);
  private final JSpinner numberSpinner = new JSpinner(numberModel);
  private final JButton startButton = new JButton("Start");
  private final JButton cancelButton = new JButton("Cancel");
  private final SortingCanvas canvas = new SortingCanvas(plotArea, array);
  private transient SwingWorker<String, DotTrail> worker;
  private boolean needsRegeneration;

  private MainPanel() {
    super(new BorderLayout());
    generateArray();
    setComponentsEnabled(true);

    startButton.addActionListener(e -> startSorting());

    cancelButton.addActionListener(e -> {
      if (Objects.nonNull(worker) && !worker.isDone()) {
        worker.cancel(true);
      }
    });

    ItemListener listener = e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        resetArray();
      }
    };
    distributionCombo.addItemListener(listener);
    algorithmCombo.addItemListener(listener);
    numberSpinner.addChangeListener(e -> resetArray());

    Box box1 = Box.createHorizontalBox();
    box1.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    box1.add(new JLabel(" Number:"));
    box1.add(numberSpinner);
    box1.add(new JLabel(" Input:"));
    box1.add(distributionCombo);

    Box box2 = Box.createHorizontalBox();
    box2.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    box2.add(new JLabel(" Algorithm:"));
    box2.add(algorithmCombo);
    box2.add(startButton);
    box2.add(cancelButton);

    JPanel p = new JPanel(new GridLayout(2, 1));
    p.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
    p.add(box1);
    p.add(box2);
    add(p, BorderLayout.NORTH);
    add(canvas);
    setPreferredSize(new Dimension(320, 240));
  }

  private void setComponentsEnabled(boolean enabled) {
    cancelButton.setEnabled(!enabled);
    startButton.setEnabled(enabled);
    numberSpinner.setEnabled(enabled);
    distributionCombo.setEnabled(enabled);
    algorithmCombo.setEnabled(enabled);
  }

  private void generateArray() {
    int idx = distributionCombo.getSelectedIndex();
    InputDistribution distribution = distributionCombo.getItemAt(idx);
    array.clear();
    distribution.generate(array, numberModel.getNumber().intValue());
    needsRegeneration = false;
  }

  private void resetArray() {
    generateArray();
    canvas.setToolTipText(null);
    canvas.clearEffects();
  }

  private void startSorting() {
    // The previous run has already sorted (or partially sorted) the array
    if (needsRegeneration) {
      generateArray();
    }
    canvas.clearEffects();
    needsRegeneration = true;
    setComponentsEnabled(false);
    canvas.setToolTipText(null);
    SortAlgorithm algorithm = algorithmCombo.getItemAt(algorithmCombo.getSelectedIndex());
    worker = new SortingTask(algorithm, array, plotArea) {
      @Override protected void process(List<DotTrail> chunks) {
        if (isDisplayable() && !isCancelled()) {
          canvas.addTrails(chunks);
        } else {
          cancel(true);
        }
      }

      @Override protected void done() {
        if (isDisplayable()) {
          setComponentsEnabled(true);
          canvas.setToolTipText(getDoneMessage());
          canvas.repaint();
          if (!isCancelled()) {
            canvas.startWave();
          }
        }
      }
    };
    worker.execute();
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
    frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    // frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.setResizable(false);
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

class SortingCanvas extends JPanel {
  private static final int FRAME_DELAY = 16;
  private static final double WAVE_STEP = .02;
  private static final double WAVE_RADIUS = .15;
  private static final double WAVE_START = -WAVE_RADIUS;
  private static final double WAVE_END = 1d + WAVE_RADIUS;
  private static final int WAVE_GROWTH = 6;
  private final Rectangle plotArea;
  private final transient List<Double> array;
  private final transient List<DotTrail> trails = new ArrayList<>();
  private final Timer animator = new Timer(FRAME_DELAY, e -> updateEffects());
  // Position of the light wave relative to the width of the plot area
  private double waveCenter = WAVE_END;

  protected SortingCanvas(Rectangle plotArea, List<Double> array) {
    super();
    this.plotArea = plotArea;
    this.array = array;
  }

  @Override public void updateUI() {
    super.updateUI();
    setBackground(Color.BLACK);
  }

  @Override protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    trails.forEach(trail -> trail.paint(g2));
    drawDots(g2);
    g2.dispose();
  }

  private void drawDots(Graphics2D g2) {
    int size = array.size();
    for (int i = 0; i < size; i++) {
      double value = array.get(i);
      Rectangle r = SortingTask.getDotBounds(plotArea, size, i, value);
      double intensity = getWaveIntensity(i / (double) size);
      int grow = (int) Math.round(intensity * WAVE_GROWTH / 2d);
      r.grow(grow, grow);
      g2.setColor(getDotColor(value, intensity));
      g2.fillOval(r.x, r.y, r.width, r.height);
    }
  }

  // 1.0 at the center of the wave, 0.0 outside its radius
  private double getWaveIntensity(double position) {
    double d = Math.abs(position - waveCenter) / WAVE_RADIUS;
    return d < 1d ? (1d + Math.cos(Math.PI * d)) / 2d : 0d;
  }

  public static Color getDotColor(double value, double whiteness) {
    // Limit the hue range so that the minimum and maximum values are not both red
    float hue = (float) (value * .8);
    float saturation = (float) (.8 * (1d - whiteness));
    return Color.getHSBColor(hue, saturation, 1f);
  }

  public void addTrails(List<DotTrail> list) {
    trails.addAll(list);
    list.forEach(trail -> repaint(trail.getBounds()));
    animator.start();
  }

  public void startWave() {
    waveCenter = WAVE_START;
    animator.start();
  }

  public void clearEffects() {
    animator.stop();
    trails.clear();
    waveCenter = WAVE_END;
    repaint();
  }

  private void updateEffects() {
    // Repaint the expired trails as well to erase them
    trails.forEach(trail -> repaint(trail.getBounds()));
    trails.removeIf(DotTrail::fade);
    boolean waving = waveCenter < WAVE_END;
    if (waving) {
      waveCenter += WAVE_STEP;
      repaint();
    }
    if (!waving && trails.isEmpty()) {
      animator.stop();
    }
  }
}

// A streak of light left behind by a dot that moved horizontally
class DotTrail {
  private static final int LIFETIME = 25;
  private final Rectangle from;
  private final Rectangle to;
  private final Color color;
  private int life = LIFETIME;

  protected DotTrail(Rectangle from, Rectangle to, Color color) {
    this.from = from;
    this.to = to;
    this.color = color;
  }

  public Rectangle getBounds() {
    Rectangle r = from.union(to);
    // Margin for antialiasing
    r.grow(1, 1);
    return r;
  }

  // Returns true when the trail has completely faded out
  public boolean fade() {
    life--;
    return life <= 0;
  }

  public void paint(Graphics2D g2) {
    int rgb = color.getRGB() & 0xFF_FF_FF;
    int alpha = 255 * life / LIFETIME;
    Color head = new Color(alpha << 24 | rgb, true);
    Color tail = new Color(rgb, true);
    g2.setPaint(new GradientPaint(from.x, from.y, tail, to.x, to.y, head));
    g2.fill(from.union(to));
  }
}

enum SortAlgorithm {
  INSERTION("Insertion Sort"),
  SELECTION("Selection Sort"),
  SHELL("Shell Sort"),
  HEAP("Heap Sort"),
  QUICK("Quicksort"),
  TWO_WAY_QUICK("2-way Quicksort");
  private final String description;

  SortAlgorithm(String description) {
    this.description = description;
  }

  @Override public String toString() {
    return description;
  }
}

enum InputDistribution {
  RANDOM {
    @Override public void generate(List<Double> array, int n) {
      for (int i = 0; i < n; i++) {
        array.add(Math.random());
      }
    }
  },
  ASCENDING {
    @Override public void generate(List<Double> array, int n) {
      for (int i = 0; i < n; i++) {
        array.add(i / (double) n);
      }
    }
  },
  DESCENDING {
    @Override public void generate(List<Double> array, int n) {
      for (int i = 0; i < n; i++) {
        array.add(1d - i / (double) n);
      }
    }
  };

  public abstract void generate(List<Double> array, int n);
}
