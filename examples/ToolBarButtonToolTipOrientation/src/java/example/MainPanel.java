// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.ToolBarUI;
import javax.swing.plaf.basic.BasicToolBarUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JToolBar toolBar = new JToolBar("ToolBarButton");
    boolean leftToRight = toolBar.getComponentOrientation().isLeftToRight();
    JCheckBox check = new JCheckBox("", leftToRight);
    check.setToolTipText("isLeftToRight");
    check.addActionListener(e -> {
      ComponentOrientation orientation = ((JCheckBox) e.getSource()).isSelected()
          ? ComponentOrientation.LEFT_TO_RIGHT
          : ComponentOrientation.RIGHT_TO_LEFT;
      toolBar.setComponentOrientation(orientation);
      toolBar.revalidate();
    });
    createList().forEach(i -> toolBar.add(createToolBarButton(i)));
    toolBar.add(check);
    add(toolBar, BorderLayout.NORTH);
    add(new JScrollPane(new JTree()));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createToolBarButton(ColorItem item) {
    JButton button = new ToolBarButton(item);
    button.setOpaque(false);
    button.setToolTipText(item.getTitle());
    button.setFocusPainted(false);
    return button;
  }

  private static List<ColorItem> createList() {
    return Arrays.asList(
        new ColorItem("red", new ColorIcon(Color.RED)),
        new ColorItem("green", new ColorIcon(Color.GREEN)),
        new ColorItem("blue", new ColorIcon(Color.BLUE)),
        new ColorItem("cyan", new ColorIcon(Color.CYAN)),
        new ColorItem("magenta", new ColorIcon(Color.MAGENTA)),
        new ColorItem("orange", new ColorIcon(Color.ORANGE)),
        new ColorItem("pink", new ColorIcon(Color.PINK)),
        new ColorItem("yellow", new ColorIcon(Color.YELLOW))
    );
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

class ToolBarButton extends JButton {
  private transient BalloonToolTip tip;

  protected ToolBarButton(ColorItem item) {
    super(item.getIcon());
  }

  @Override public Point getToolTipLocation(MouseEvent e) {
    String txt = getToolTipText(e);
    Container bar = SwingUtilities.getAncestorOfClass(JToolBar.class, this);
    Point pt = null;
    if (txt != null && bar instanceof JToolBar) {
      String placement = getToolBarPlacement((JToolBar) bar);
      // ToolTipManager calls this before createToolTip() and setTipText(...),
      // so set the text here to get the size of the balloon for this button.
      tip.setTipText(txt);
      tip.setTailPlacement(placement);
      Dimension tipSize = tip.getPreferredSize();
      pt = getTipLocation(getSize(), tipSize, placement);
      if (!getComponentOrientation().isLeftToRight()) {
        // ToolTipManager shifts the tip to the left by its width
        // when the orientation of this button is right-to-left.
        pt.x += tipSize.width;
      }
    }
    return pt;
  }

  @Override public JToolTip createToolTip() {
    return tip;
  }

  @Override public void updateUI() {
    super.updateUI();
    // The cached tip is not a child of this button, so recreate it for the new LookAndFeel
    tip = new BalloonToolTip();
    tip.setComponent(this);
  }

  private static String getToolBarPlacement(JToolBar bar) {
    String placement = BorderLayout.NORTH;
    if (isFloating(bar)) {
      if (bar.getOrientation() == VERTICAL) {
        boolean leftToRight = bar.getComponentOrientation().isLeftToRight();
        placement = leftToRight ? BorderLayout.WEST : BorderLayout.EAST;
      }
    } else {
      LayoutManager lm = bar.getParent().getLayout();
      if (lm instanceof BorderLayout) {
        Object constraints = ((BorderLayout) lm).getConstraints(bar);
        placement = Objects.toString(constraints, BorderLayout.NORTH);
      }
    }
    return placement;
  }

  private static boolean isFloating(JToolBar bar) {
    ToolBarUI ui = bar.getUI();
    return ui instanceof BasicToolBarUI && ((BasicToolBarUI) ui).isFloating();
  }

  // Place the tip of the tail at the center of the button edge facing the content.
  private static Point getTipLocation(Dimension btnSize, Dimension tipSize, String placement) {
    double dx;
    double dy;
    switch (placement) {
      case BorderLayout.WEST:
        dx = btnSize.getWidth();
        dy = (btnSize.getHeight() - tipSize.getHeight()) / 2d;
        break;
      case BorderLayout.EAST:
        dx = -tipSize.getWidth();
        dy = (btnSize.getHeight() - tipSize.getHeight()) / 2d;
        break;
      case BorderLayout.SOUTH:
        dx = (btnSize.getWidth() - tipSize.getWidth()) / 2d;
        dy = -tipSize.getHeight();
        break;
      default: // case BorderLayout.NORTH:
        dx = (btnSize.getWidth() - tipSize.getWidth()) / 2d;
        dy = btnSize.getHeight();
    }
    return new Point((int) Math.round(dx), (int) Math.round(dy));
  }
}

class BalloonToolTip extends JToolTip {
  private static final int TAIL_SIZE = 4;
  private static final double ARC = 4d;
  private JLabel label;
  private transient HierarchyListener listener;
  private String tailPlacement = BorderLayout.NORTH;

  @Override public void updateUI() {
    removeHierarchyListener(listener);
    super.updateUI();
    if (label == null) {
      // The text is painted by the JLabel instead of the ToolTipUI so that
      // the LookAndFeel (e.g. NimbusLookAndFeel) does not paint its own background
      label = new JLabel("", SwingConstants.CENTER);
      label.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
      setLayout(new BorderLayout());
      add(label);
    }
    LookAndFeel.installColorsAndFont(
        label, "ToolTip.background", "ToolTip.foreground", "ToolTip.font");
    listener = e -> {
      Component c = e.getComponent();
      if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && c.isShowing()) {
        Window w = SwingUtilities.getWindowAncestor(c);
        if (isTranslucencyCapablePopup(w)) {
          // Popup$HeavyWeightWindow: make the area outside the balloon transparent
          w.setBackground(new Color(0x0, true));
        }
      }
    };
    addHierarchyListener(listener);
    setOpaque(false);
    // Leave room for the tail on every side
    setBorder(BorderFactory.createEmptyBorder(TAIL_SIZE, TAIL_SIZE, TAIL_SIZE, TAIL_SIZE));
  }

  private static boolean isTranslucencyCapablePopup(Window w) {
    GraphicsConfiguration gc = w == null ? null : w.getGraphicsConfiguration();
    return gc != null && gc.isTranslucencyCapable() && w.getType() == Window.Type.POPUP;
  }

  @Override public void setTipText(String tipText) {
    super.setTipText(tipText);
    label.setText(tipText);
  }

  /**
   * Sets the side of the balloon on which the tail is drawn.
   *
   * @param placement one of {@code BorderLayout.NORTH}, {@code WEST},
   *                  {@code SOUTH} or {@code EAST}
   */
  public void setTailPlacement(String placement) {
    if (!tailPlacement.equals(placement)) {
      tailPlacement = placement;
      repaint();
    }
  }

  @Override public Dimension getPreferredSize() {
    return getLayout().preferredLayoutSize(this);
  }

  @Override protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    Shape balloon = createBalloonShape();
    g2.setPaint(getBackground());
    g2.fill(balloon);
    g2.setPaint(getForeground());
    g2.draw(balloon);
    g2.dispose();
  }

  private Shape createBalloonShape() {
    Insets i = getInsets();
    // -1: keep the 1px outline inside the component bounds
    double w = getWidth() - i.left - i.right - 1d;
    double h = getHeight() - i.top - i.bottom - 1d;
    double cx = w / 2d;
    double cy = h / 2d;
    Path2D tail = new Path2D.Double();
    switch (tailPlacement) {
      case BorderLayout.WEST:
        tail.moveTo(0, cy - TAIL_SIZE);
        tail.lineTo(-TAIL_SIZE, cy);
        tail.lineTo(0, cy + TAIL_SIZE);
        break;
      case BorderLayout.EAST:
        tail.moveTo(w, cy - TAIL_SIZE);
        tail.lineTo(w + TAIL_SIZE, cy);
        tail.lineTo(w, cy + TAIL_SIZE);
        break;
      case BorderLayout.SOUTH:
        tail.moveTo(cx - TAIL_SIZE, h);
        tail.lineTo(cx, h + TAIL_SIZE);
        tail.lineTo(cx + TAIL_SIZE, h);
        break;
      default: // case BorderLayout.NORTH:
        tail.moveTo(cx - TAIL_SIZE, 0);
        tail.lineTo(cx, -TAIL_SIZE);
        tail.lineTo(cx + TAIL_SIZE, 0);
    }
    Area area = new Area(new RoundRectangle2D.Double(0, 0, w, h, ARC, ARC));
    area.add(new Area(tail));
    AffineTransform at = AffineTransform.getTranslateInstance(i.left, i.top);
    return at.createTransformedShape(area);
  }
}

class ColorIcon implements Icon {
  private final Color color;

  protected ColorIcon(Color color) {
    this.color = color;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    g2.setPaint(color);
    g2.fillRect(1, 1, getIconWidth() - 2, getIconHeight() - 2);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 16;
  }

  @Override public int getIconHeight() {
    return 16;
  }
}

class ColorItem {
  private final String title;
  private final Icon icon;

  protected ColorItem(String title, Icon icon) {
    this.title = title;
    this.icon = icon;
  }

  public String getTitle() {
    return title;
  }

  public Icon getIcon() {
    return icon;
  }
}
