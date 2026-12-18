// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.FlatteningPathIterator;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super();
    setPreferredSize(new Dimension(320, 240));
  }

  @Override protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    String text = "protected void paint";
    Font font = g2.getFont().deriveFont(32f);
    GlyphVector gv = font.createGlyphVector(g2.getFontRenderContext(), text);
    if (gv.getNumGlyphs() > 0) {
      Arc2D path = new Arc2D.Double(50d, 50d, 200d, 150d, 180d, -180d, Arc2D.OPEN);
      g2.setPaint(Color.RED);
      g2.draw(path);
      g2.setPaint(Color.BLACK);
      g2.fill(createTextOnPath(path, gv));
    }
    g2.dispose();
  }

  // Mutable state shared while walking along the flattened path
  private static final class PathState {
    // index of the next glyph to place
    private int idx;
    // distance from prevPt to the center of the next glyph
    private double next;
    // half the advance of the next glyph
    private double nextAdvance;
    // start point of the current subpath, used for SEG_CLOSE
    private final Point2D startPt = new Point2D.Double();
    private final Point2D prevPt = new Point2D.Double();
  }

  // Based on ShapeStroke.java from "Fun with Java2D - Strokes"
  // http://www.jhlabs.com/java/java2d/strokes/
  // (no repetition, no extra character spacing)
  public static Shape createTextOnPath(Shape shape, GlyphVector gv) {
    Path2D result = new Path2D.Double();
    PathState state = new PathState();
    int length = gv.getNumGlyphs();
    double[] points = new double[6];
    PathIterator pi = new FlatteningPathIterator(shape.getPathIterator(null), 1d);
    while (state.idx < length && !pi.isDone()) {
      int type = pi.currentSegment(points);
      if (type == PathIterator.SEG_MOVETO) {
        state.startPt.setLocation(points[0], points[1]);
        state.prevPt.setLocation(points[0], points[1]);
        state.nextAdvance = gv.getGlyphMetrics(state.idx).getAdvance() * .5;
        state.next = state.nextAdvance;
      } else if (type == PathIterator.SEG_LINETO) {
        appendGlyphsOnLine(result, state, points[0], points[1], gv);
      } else if (type == PathIterator.SEG_CLOSE) {
        // SEG_CLOSE has no coordinates, so treat it as a line
        // back to the start point of the current subpath
        appendGlyphsOnLine(result, state, state.startPt.getX(), state.startPt.getY(), gv);
      }
      pi.next();
    }
    return result;
  }

  private static void appendGlyphsOnLine(
      Path2D result, PathState state, double toX, double toY, GlyphVector gv) {
    double dx = toX - state.prevPt.getX();
    double dy = toY - state.prevPt.getY();
    double distance = Math.hypot(dx, dy);
    // Skip zero-length segments to avoid division by zero
    if (distance > 0d && distance >= state.next) {
      double angle = Math.atan2(dy, dx);
      int length = gv.getNumGlyphs();
      while (state.idx < length && distance >= state.next) {
        double ratio = state.next / distance;
        double x = state.prevPt.getX() + dx * ratio;
        double y = state.prevPt.getY() + dy * ratio;
        double advance = state.nextAdvance;
        state.nextAdvance = getNextAdvance(gv, state.idx);
        // Rotate the glyph around its horizontal center
        AffineTransform at = AffineTransform.getTranslateInstance(x, y);
        at.rotate(angle);
        Point2D pt = gv.getGlyphPosition(state.idx);
        at.translate(-pt.getX() - advance, -pt.getY());
        result.append(at.createTransformedShape(gv.getGlyphOutline(state.idx)), false);
        state.next += advance + state.nextAdvance;
        state.idx++;
      }
    }
    state.next -= distance;
    state.prevPt.setLocation(toX, toY);
  }

  // Returns half the advance of the glyph following idx, or 0 for the last glyph
  private static double getNextAdvance(GlyphVector gv, int idx) {
    int nextIdx = idx + 1;
    return nextIdx < gv.getNumGlyphs() ? gv.getGlyphMetrics(nextIdx).getAdvance() * .5 : 0d;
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
