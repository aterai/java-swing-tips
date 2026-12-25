// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTextField field1 = createTextField("Animated Border 1");
    field1.setBorder(new AnimatedBorder(field1));

    JTextField field2 = createTextField("Animated Border 2");
    field2.setBorder(new AnimatedBorder(field2));

    JTextField field3 = createTextField("Animated Border 3");
    field3.setEnabled(false);
    field3.setBorder(new AnimatedBorder(field3));

    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    box.add(createTextField("Default Border"));
    box.add(Box.createVerticalStrut(30));
    box.add(field1);
    box.add(Box.createVerticalStrut(10));
    box.add(field2);
    box.add(Box.createVerticalStrut(10));
    box.add(field3);
    add(box, BorderLayout.NORTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JTextField createTextField(String text) {
    JTextField field = new JTextField(text, 32);
    field.setOpaque(false);
    return field;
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

class AnimatedBorder extends EmptyBorder {
  private static final int BOTTOM_SPACE = 20;
  private static final double PLAY_TIME = 300d;
  private static final int BORDER = 4;
  private static final int DIVISIONS = 50;
  private final Timer animator;
  private final transient Stroke stroke = new BasicStroke(BORDER);
  private final transient Stroke bottomStroke = new BasicStroke(BORDER / 2f);
  private long startTime;
  private double progress;

  protected AnimatedBorder(JComponent c) {
    super(BORDER, BORDER, BORDER + BOTTOM_SPACE, BORDER);
    animator = new Timer(10, e -> updateProgress(c));
    c.addFocusListener(new FocusListener() {
      @Override public void focusGained(FocusEvent e) {
        startTime = System.currentTimeMillis();
        progress = 0d;
        animator.restart();
      }

      @Override public void focusLost(FocusEvent e) {
        animator.stop();
        progress = 0d;
        c.repaint();
      }
    });
  }

  private void updateProgress(Component c) {
    long playTime = System.currentTimeMillis() - startTime;
    // Clamp to 1.0 so that the last frame always draws the whole path
    progress = Math.min(playTime / PLAY_TIME, 1d);
    if (playTime >= PLAY_TIME) {
      animator.stop();
    }
    c.repaint();
  }

  @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
    super.paintBorder(c, g, x, y, w, h);
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setPaint(c.isEnabled() ? Color.ORANGE : Color.GRAY);
    g2.translate(x, y);
    g2.setStroke(bottomStroke);
    g2.drawLine(0, h - BOTTOM_SPACE, w - 1, h - BOTTOM_SPACE);
    boolean started = progress > 0d;
    if (started) {
      // Create the path from the current size to follow the component resizing
      g2.setStroke(stroke);
      g2.draw(createBorderPath(w, h - BOTTOM_SPACE - 1d, progress));
    }
    g2.dispose();
  }

  private static Path2D createBorderPath(double w, double h, double progress) {
    Path2D edges = new Path2D.Double();
    edges.moveTo(w, h);
    edges.lineTo(w, 0d);
    edges.lineTo(0d, 0d);
    edges.lineTo(0d, h);
    List<Point2D> points = createPointList(edges);
    int lastIndex = (int) ((points.size() - 1) * progress);
    Path2D path = new Path2D.Double();
    path.moveTo(w, h);
    points.subList(0, lastIndex + 1).forEach(p -> path.lineTo(p.getX(), p.getY()));
    return path;
  }

  private static List<Point2D> createPointList(Shape shape) {
    List<Point2D> points = new ArrayList<>();
    PathIterator pi = shape.getPathIterator(null, .01);
    Point2D prev = new Point2D.Double();
    double[] coords = new double[6];
    while (!pi.isDone()) {
      int segmentType = pi.currentSegment(coords);
      Point2D current = createPoint(coords[0], coords[1]);
      if (segmentType == PathIterator.SEG_MOVETO) {
        points.add(current);
      } else if (segmentType == PathIterator.SEG_LINETO) {
        // Each edge has the same number of points, including its end point
        for (int i = 1; i <= DIVISIONS; i++) {
          points.add(interpolate(prev, current, i / (double) DIVISIONS));
        }
      }
      prev.setLocation(current);
      pi.next();
    }
    return points;
  }

  private static Point2D createPoint(double x, double y) {
    return new Point2D.Double(x, y);
  }

  private static Point2D interpolate(Point2D start, Point2D end, double fraction) {
    double dx = end.getX() - start.getX();
    double dy = end.getY() - start.getY();
    double nx = start.getX() + dx * fraction;
    double ny = start.getY() + dy * fraction;
    return new Point2D.Double(nx, ny);
  }
}
