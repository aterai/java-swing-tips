// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EventObject;
import java.util.List;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  public static final int AVERAGE_COLUMN = 1;
  public static final int RATING_COLUMN = 2;

  private MainPanel() {
    super(new BorderLayout());
    StarIcons stars = new StarIcons();
    JTable table = new JTable(createModel()) {
      private transient RolloverHandler handler;

      @Override public void updateUI() {
        removeMouseListener(handler);
        removeMouseMotionListener(handler);
        super.updateUI();
        setAutoCreateRowSorter(true);
        setRowHeight(26);
        handler = new RolloverHandler();
        addMouseListener(handler);
        addMouseMotionListener(handler);
        installColumns(this, stars);
      }
    };
    installKeyBindings(table);
    add(new JScrollPane(table));
    JLabel help = new JLabel(" Click: rate (click same star again: clear) / Keys 0-5: rate");
    add(help, BorderLayout.SOUTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private static TableModel createModel() {
    String[] columnNames = {"Title", "Average", "Your rating"};
    Object[][] data = {
        {"Apple", 3.5, 0}, {"Banana", 4.3, 3}, {"Cherry", 5d, 5},
        {"Durian", 1.8, 1}, {"Elderberry", 2.75, 0}, {"Fig", 0.4, 2},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        return getValueAt(0, column).getClass();
      }

      @Override public boolean isCellEditable(int row, int column) {
        return column == RATING_COLUMN;
      }
    };
  }

  private static void installColumns(JTable table, StarIcons stars) {
    TableColumn c1 = table.getColumnModel().getColumn(AVERAGE_COLUMN);
    c1.setCellRenderer(new FiveStarRatingRenderer());
    c1.setPreferredWidth(150);
    TableColumn c2 = table.getColumnModel().getColumn(RATING_COLUMN);
    c2.setCellRenderer(new RatingRenderer(stars, 1));
    c2.setCellEditor(new RatingEditor(stars, 1));
    c2.setPreferredWidth(130);
  }

  // Keyboard: 0-5 set the rating of the lead selection row directly
  @SuppressWarnings("PMD.AvoidInstantiatingObjectsInLoops")
  private static void installKeyBindings(JTable table) {
    InputMap im = table.getInputMap(WHEN_FOCUSED);
    ActionMap am = table.getActionMap();
    for (int i = 0; i <= RatingBar.MAX; i++) {
      String key = "rate" + i;
      im.put(KeyStroke.getKeyStroke(KeyEvent.VK_0 + i, 0), key);
      im.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + i, 0), key);
      int level = i;
      am.put(key, new AbstractAction() {
        @Override public void actionPerformed(ActionEvent e) {
          int row = table.getSelectionModel().getLeadSelectionIndex();
          int col = table.convertColumnIndexToView(RATING_COLUMN);
          if (row >= 0 && col >= 0 && !table.isEditing()) {
            table.setValueAt(level, row, col);
          }
        }
      });
    }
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
 * Creates the star shape of the "Icon(R=20,40)" in the GeneralPath example:
 * the outer and inner vertices are connected alternately while rotating by PI / 5.
 */
final class StarShape {
  public static final int VERTEX_COUNT = 5;

  private StarShape() {
    /* Singleton */
  }

  /**
   * Returns a star whose center is (cx, cy) and whose first outer vertex points up.
   * The inner radius is half the outer radius, as in the GeneralPath example.
   */
  public static Shape create(double cx, double cy, double outerRadius) {
    double innerRadius = outerRadius / 2d;
    double step = Math.PI / VERTEX_COUNT;
    // start at -PI / 2 instead of rotating the path with an AffineTransform afterward
    double start = -Math.PI / 2d;
    Path2D path = new Path2D.Double();
    path.moveTo(cx, cy - outerRadius);
    for (int i = 1; i < VERTEX_COUNT * 2; i++) {
      // odd indices are the inner (concave) vertices
      double r = i % 2 == 0 ? outerRadius : innerRadius;
      double angle = start + step * i;
      path.lineTo(cx + r * Math.cos(angle), cy + r * Math.sin(angle));
    }
    path.closePath();
    return path;
  }
}

/**
 * Star icon painted with a Path2D shape instead of an image.
 */
class StarIcon implements Icon {
  private final int size;
  private final Color fillColor;
  private final Color lineColor;
  private final Shape star;

  protected StarIcon(int size, Color fillColor, Color lineColor) {
    this.size = size;
    this.fillColor = fillColor;
    this.lineColor = lineColor;
    // shrink by a half pixel so that the outline stroke is not clipped at the icon edges
    double c = size / 2d;
    star = StarShape.create(c, c, c - .5);
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.translate(x, y);
    g2.setPaint(fillColor);
    g2.fill(star);
    g2.setPaint(lineColor);
    g2.draw(star);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return size;
  }

  @Override public int getIconHeight() {
    return size;
  }
}

/**
 * Star icons shared by the rating renderer and editor: a gray default icon
 * and yellow icons that get brighter as the level goes up.
 */
final class StarIcons {
  public static final int SIZE = 18;
  private final Icon defaultIcon;
  private final List<Icon> levelIcons;

  @SuppressWarnings("PMD.AvoidInstantiatingObjectsInLoops")
  /* default */ StarIcons() {
    defaultIcon = new StarIcon(SIZE, Color.LIGHT_GRAY, Color.GRAY);
    List<Icon> icons = new ArrayList<>(RatingBar.MAX);
    for (int i = 0; i < RatingBar.MAX; i++) {
      float f = .6f + .1f * i;
      Color color = new Color(f, f, 0f);
      icons.add(new StarIcon(SIZE, color, color.darker()));
    }
    levelIcons = Collections.unmodifiableList(icons);
  }

  public Icon getDefaultIcon() {
    return defaultIcon;
  }

  public Icon getLevelIcon(int index) {
    return levelIcons.get(index);
  }
}

/**
 * Read-only renderer: draws a fractional 5-star value (e.g. 3.5, 4.3)
 * using five star shapes created by StarShape (based on FiveStarRatingLabel).
 */
class FiveStarRatingRenderer extends JComponent implements TableCellRenderer {
  private static final Color STAR_COLOR = new Color(0xFF_4F_00);
  private static final int GAP = 2;
  private double rating;

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    rating = value instanceof Number ? ((Number) value).doubleValue() : 0d;
    rating = Math.max(0d, Math.min(RatingBar.MAX, rating));
    setFont(table.getFont());
    setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
    setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
    setToolTipText(String.format("%.2f", rating));
    return this;
  }

  @Override protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setPaint(getBackground());
    g2.fillRect(0, 0, getWidth(), getHeight());
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    double radius = StarIcons.SIZE / 2d - .5;
    double pitch = StarIcons.SIZE + GAP;
    double cx = 4d + StarIcons.SIZE / 2d;
    double cy = getHeight() / 2d;
    Path2D stars = new Path2D.Double();
    for (int i = 0; i < RatingBar.MAX; i++) {
      stars.append(StarShape.create(cx + pitch * i, cy, radius), false);
    }
    g2.setPaint(Color.LIGHT_GRAY);
    g2.draw(stars);

    // A pentagram is narrower than its circumscribed circle,
    // so the fill width is measured from the visual bounds of a single star
    Rectangle2D r = StarShape.create(cx, cy, radius).getBounds2D();
    double fillWidth = getFillWidth(r.getWidth(), pitch);
    Rectangle2D clip = new Rectangle2D.Double(r.getX(), r.getY(), fillWidth, r.getHeight());
    g2.setPaint(STAR_COLOR);
    Shape oldClip = g2.getClip();
    g2.clip(clip);
    g2.fill(stars);
    g2.setClip(oldClip);

    // numeric value on the right side of the stars
    paintValue(g2, (float) (r.getX() + pitch * (RatingBar.MAX - 1) + r.getWidth() + 6d));
    g2.dispose();
  }

  /**
   * Returns the width to be filled, measured from the left edge of the first star:
   * whole stars (pitch) for the integer part,
   * and a fraction of the star width for the decimal part.
   */
  private double getFillWidth(double starWidth, double pitch) {
    int ip = (int) rating;
    return pitch * ip + starWidth * (rating - ip);
  }

  private void paintValue(Graphics2D g2, float x) {
    g2.setPaint(getForeground());
    g2.setFont(getFont());
    FontMetrics fm = g2.getFontMetrics();
    float y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2f;
    g2.drawString(String.format("%.1f", rating), x, y);
  }
}

/**
 * Single painted component that shows 5 star icons (based on RatingLabel#LevelBar).
 * It has no child JLabels, so that JTable can repost mouse events to it directly
 * when it is used as a cell editor.
 */
final class RatingBar extends JComponent {
  public static final int MAX = 5;
  private final transient StarIcons stars;
  private final int gap;
  private int level;
  private int rolloverLevel = -1;

  /* default */ RatingBar(StarIcons stars, int gap) {
    super();
    this.stars = stars;
    this.gap = gap;
    setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
  }

  public int getLevel() {
    return level;
  }

  public void setLevel(int level) {
    this.level = Math.max(0, Math.min(MAX, level));
    repaint();
  }

  public void setRolloverLevel(int rolloverLevel) {
    this.rolloverLevel = rolloverLevel;
    repaint();
  }

  @Override public Dimension getPreferredSize() {
    Insets i = getInsets();
    Icon icon = stars.getDefaultIcon();
    int w = icon.getIconWidth() * MAX + gap * 2 * (MAX - 1);
    return new Dimension(w + i.left + i.right, icon.getIconHeight() + i.top + i.bottom);
  }

  private int iconX(int index) {
    return getInsets().left + index * (stars.getDefaultIcon().getIconWidth() + gap * 2);
  }

  /**
   * Returns the level (1-5) under the specified point, or -1.
   */
  public int getLevelAt(Point p) {
    int iw = stars.getDefaultIcon().getIconWidth();
    int found = -1;
    for (int i = 0; i < MAX && found < 0; i++) {
      int x = iconX(i);
      if (x - gap <= p.x && p.x < x + iw + gap) {
        found = i + 1;
      }
    }
    return found;
  }

  @Override protected void paintComponent(Graphics g) {
    if (isOpaque()) {
      g.setColor(getBackground());
      g.fillRect(0, 0, getWidth(), getHeight());
    }
    int current = rolloverLevel >= 0 ? rolloverLevel : level;
    Icon defaultIcon = stars.getDefaultIcon();
    int y = (getHeight() - defaultIcon.getIconHeight()) / 2;
    for (int i = 0; i < MAX; i++) {
      Icon icon = i < current ? stars.getLevelIcon(i) : defaultIcon;
      icon.paintIcon(this, g, iconX(i), y);
    }
  }
}

/**
 * Tracks the mouse location over the JTable and stores it as a client property,
 * so that RatingRenderer can paint the hover preview without starting edit.
 */
class RolloverHandler extends MouseAdapter {
  public static final String KEY = "RatingRolloverPoint";
  private int prevRow = -1;
  private int prevCol = -1;

  @Override public void mouseMoved(MouseEvent e) {
    JTable table = (JTable) e.getComponent();
    Point pt = e.getPoint();
    int col = table.columnAtPoint(pt);
    boolean isRating = col >= 0 && table.convertColumnIndexToModel(col) == MainPanel.RATING_COLUMN;
    table.putClientProperty(KEY, isRating ? pt : null);
    table.setCursor(isRating ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : null);
    repaintCell(table, prevRow, prevCol);
    if (isRating) {
      int row = table.rowAtPoint(pt);
      repaintCell(table, row, col);
      prevRow = row;
      prevCol = col;
    } else {
      prevRow = -1;
      prevCol = -1;
    }
  }

  @Override public void mouseDragged(MouseEvent e) {
    mouseMoved(e);
  }

  @Override public void mouseExited(MouseEvent e) {
    JTable table = (JTable) e.getComponent();
    table.putClientProperty(KEY, null);
    table.setCursor(null);
    repaintCell(table, prevRow, prevCol);
    prevRow = -1;
    prevCol = -1;
  }

  private static void repaintCell(JTable table, int row, int col) {
    if (row >= 0 && col >= 0) {
      table.repaint(table.getCellRect(row, col, false));
    }
  }
}

class RatingRenderer implements TableCellRenderer {
  private final RatingBar renderer;

  protected RatingRenderer(StarIcons stars, int gap) {
    renderer = new RatingBar(stars, gap);
    renderer.setOpaque(true);
  }

  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    renderer.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
    renderer.setLevel(value instanceof Integer ? (Integer) value : 0);
    int rollover = -1;
    Object o = table.getClientProperty(RolloverHandler.KEY);
    if (o instanceof Point) {
      Point pt = (Point) o;
      if (table.rowAtPoint(pt) == row && table.columnAtPoint(pt) == column) {
        Rectangle r = table.getCellRect(row, column, false);
        pt = new Point(pt.x - r.x, pt.y - r.y);
        rollover = renderer.getLevelAt(pt);
      }
    }
    renderer.setRolloverLevel(rollover);
    return renderer;
  }
}

/**
 * One-click cell editor: JTable reposts the mousePressed/mouseReleased events
 * to the editor component, and the level is committed on mouseReleased.
 * Clicking the current level again clears the rating (level 0).
 */
class RatingEditor extends AbstractCellEditor implements TableCellEditor {
  private final RatingBar editor;
  private int prev;

  protected RatingEditor(StarIcons stars, int gap) {
    super();
    editor = new RatingBar(stars, gap);
    editor.setOpaque(true);
    editor.addMouseListener(new MouseAdapter() {
      @Override public void mouseReleased(MouseEvent e) {
        int lv = editor.getLevelAt(e.getPoint());
        boolean inside = editor.contains(e.getPoint());
        if (SwingUtilities.isLeftMouseButton(e) && inside && lv > 0) {
          editor.setLevel(lv == prev ? 0 : lv);
          stopCellEditing();
        } else {
          cancelCellEditing();
        }
      }
    });
  }

  @Override public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
    prev = value instanceof Integer ? (Integer) value : 0;
    editor.setLevel(prev);
    editor.setRolloverLevel(-1);
    editor.setBackground(table.getSelectionBackground());
    return editor;
  }

  @Override public Object getCellEditorValue() {
    return editor.getLevel();
  }

  // start editing only by left mouse click (F2 and typing keys are ignored)
  @Override public boolean isCellEditable(EventObject e) {
    return e instanceof MouseEvent && SwingUtilities.isLeftMouseButton((MouseEvent) e)
        && ((MouseEvent) e).getID() == MouseEvent.MOUSE_PRESSED;
  }
}
