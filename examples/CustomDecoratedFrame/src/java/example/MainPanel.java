// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.MouseInputListener;

public final class MainPanel extends JPanel {
  private static final int W = 4;
  private final SideLabel left = new SideLabel(Side.W);
  private final SideLabel right = new SideLabel(Side.E);
  private final SideLabel top = new SideLabel(Side.N);
  private final SideLabel bottom = new SideLabel(Side.S);
  private final SideLabel topLeft = new SideLabel(Side.NW);
  private final SideLabel topRight = new SideLabel(Side.NE);
  private final SideLabel bottomLeft = new SideLabel(Side.SW);
  private final SideLabel bottomRight = new SideLabel(Side.SE);
  private final JPanel contentPanel = new JPanel(new BorderLayout());
  private final JPanel resizePanel = new JPanel(new BorderLayout()) {
    private final Color borderColor = new Color(0x64_64_64);

    @Override protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      int w = getWidth();
      int h = getHeight();
      g2.setPaint(Color.ORANGE);
      g2.fillRect(0, 0, w, h);
      g2.setPaint(borderColor);
      g2.drawRect(0, 0, w - 1, h - 1);
      g2.drawLine(0, 2, 2, 0);
      g2.drawLine(w - 3, 0, w - 1, 2);
      g2.clearRect(0, 0, 2, 1);
      g2.clearRect(0, 0, 1, 2);
      g2.clearRect(w - 2, 0, 2, 1);
      g2.clearRect(w - 1, 0, 1, 2);
      g2.dispose();
    }
  };

  private MainPanel() {
    super(new BorderLayout());
    add(new JScrollPane(new JTree()));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JButton createCloseButton() {
    JButton button = new JButton(new CloseIcon());
    button.setContentAreaFilled(false);
    button.setFocusPainted(false);
    button.setBorder(BorderFactory.createEmptyBorder());
    button.setOpaque(true);
    button.setBackground(Color.ORANGE);
    button.addActionListener(e -> {
      JComponent b = (JComponent) e.getSource();
      Container c = b.getTopLevelAncestor();
      if (c instanceof Window) {
        Window w = (Window) c;
        w.dispatchEvent(new WindowEvent(w, WindowEvent.WINDOW_CLOSING));
      }
    });
    return button;
  }

  // private static JButton createIconifyButton() {
  //   JButton iconify = new JButton("_");
  //   iconify.setContentAreaFilled(false);
  //   iconify.setFocusPainted(false);
  //   iconify.setBorder(BorderFactory.createEmptyBorder());
  //   iconify.setOpaque(true);
  //   iconify.setBackground(Color.ORANGE);
  //   iconify.addActionListener(e -> frame.setExtendedState(state | Frame.ICONIFIED));
  // }

  public Container getMainContentPane() {
    return contentPanel;
  }

  public JFrame createFrame(String title) {
    JFrame frame = new JFrame(title) {
      @Override public Container getContentPane() {
        return getMainContentPane();
      }
    };
    frame.setUndecorated(true);
    GraphicsConfiguration gc = frame.getGraphicsConfiguration();
    if (gc != null && gc.isTranslucencyCapable()) {
      frame.setBackground(new Color(0x0, true));
    }
    JPanel titleBar = createTitleBar(title);

    MouseInputListener rwl = new ResizeWindowListener();
    Stream.of(left, right, top, bottom, topLeft, topRight, bottomLeft, bottomRight)
        .forEach(c -> {
          c.addMouseListener(rwl);
          c.addMouseMotionListener(rwl);
        });

    JPanel titlePanel = new JPanel(new BorderLayout());
    titlePanel.add(top, BorderLayout.NORTH);
    titlePanel.add(titleBar);

    JPanel northPanel = new JPanel(new BorderLayout());
    northPanel.add(topLeft, BorderLayout.WEST);
    northPanel.add(titlePanel);
    northPanel.add(topRight, BorderLayout.EAST);

    JPanel southPanel = new JPanel(new BorderLayout());
    southPanel.add(bottomLeft, BorderLayout.WEST);
    southPanel.add(bottom);
    southPanel.add(bottomRight, BorderLayout.EAST);

    resizePanel.add(left, BorderLayout.WEST);
    resizePanel.add(right, BorderLayout.EAST);
    resizePanel.add(northPanel, BorderLayout.NORTH);
    resizePanel.add(southPanel, BorderLayout.SOUTH);
    resizePanel.add(contentPanel);

    titlePanel.setOpaque(false);
    northPanel.setOpaque(false);
    southPanel.setOpaque(false);

    contentPanel.setOpaque(false);
    resizePanel.setOpaque(false);
    frame.setContentPane(resizePanel);
    return frame;
  }

  private static JPanel createTitleBar(String title) {
    JPanel titleBar = new JPanel(new BorderLayout());
    MouseInputListener dwl = new DragWindowListener();
    titleBar.addMouseListener(dwl);
    titleBar.addMouseMotionListener(dwl);
    titleBar.setOpaque(false);
    // titleBar.setBackground(Color.ORANGE);
    titleBar.setBorder(BorderFactory.createEmptyBorder(W, W, W, W));
    titleBar.add(new JLabel(title, SwingConstants.CENTER));
    titleBar.add(createCloseButton(), BorderLayout.EAST);
    // titleBar.add(iconify, BorderLayout.WEST);
    return titleBar;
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
    MainPanel p = new MainPanel();
    JFrame frame = p.createFrame("@title@");
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.getContentPane().add(p);
    frame.setMinimumSize(new Dimension(100, 100));
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

enum Side {
  N(Cursor.N_RESIZE_CURSOR, 0, 4) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.y += d.y;
      r.height -= d.y;
      return r;
    }
  },
  W(Cursor.W_RESIZE_CURSOR, 4, 0) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.x += d.x;
      r.width -= d.x;
      return r;
    }
  },
  E(Cursor.E_RESIZE_CURSOR, 4, 0) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.width += d.x;
      return r;
    }
  },
  S(Cursor.S_RESIZE_CURSOR, 0, 4) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.height += d.y;
      return r;
    }
  },
  NW(Cursor.NW_RESIZE_CURSOR, 4, 4) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.y += d.y;
      r.height -= d.y;
      r.x += d.x;
      r.width -= d.x;
      return r;
    }
  },
  NE(Cursor.NE_RESIZE_CURSOR, 4, 4) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.y += d.y;
      r.height -= d.y;
      r.width += d.x;
      return r;
    }
  },
  SW(Cursor.SW_RESIZE_CURSOR, 4, 4) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.height += d.y;
      r.x += d.x;
      r.width -= d.x;
      return r;
    }
  },
  SE(Cursor.SE_RESIZE_CURSOR, 4, 4) {
    @Override public Rectangle getBounds(Rectangle r, Point d) {
      r.height += d.y;
      r.width += d.x;
      return r;
    }
  };

  private final int cursor;
  private final int width;
  private final int height;

  Side(int cursor, int width, int height) {
    this.cursor = cursor;
    this.width = width;
    this.height = height;
  }

  public Cursor getCursor() {
    return Cursor.getPredefinedCursor(cursor);
  }

  public Dimension getSize() {
    return new Dimension(width, height);
  }

  /* default */ abstract Rectangle getBounds(Rectangle rect, Point delta);

  // public static Optional<Side> getByType(int cursor) {
  //   return EnumSet.allOf(Side.class).stream().filter(d -> d.cursor == cursor).findFirst();
  // }
}

class SideLabel extends JLabel {
  private final Side side;

  protected SideLabel(Side side) {
    super();
    this.side = side;
    setCursor(side.getCursor());
  }

  public Side getSide() {
    return side;
  }

  @Override public final void setCursor(Cursor cursor) {
    super.setCursor(cursor);
  }

  @Override public Dimension getPreferredSize() {
    return side.getSize();
  }

  @Override public Dimension getMinimumSize() {
    return getPreferredSize();
  }

  @Override public Dimension getMaximumSize() {
    return getPreferredSize();
  }
}

class ResizeWindowListener extends MouseInputAdapter {
  private final Rectangle startRect = new Rectangle();
  private final Point startPt = new Point();

  @Override public void mousePressed(MouseEvent e) {
    Component p = SwingUtilities.getRoot(e.getComponent());
    if (p instanceof Window) {
      startRect.setBounds(p.getBounds());
      startPt.setLocation(e.getLocationOnScreen());
      setDragCursor(p, e.getComponent().getCursor(), true);
    }
  }

  @Override public void mouseDragged(MouseEvent e) {
    Component c = e.getComponent();
    Component p = SwingUtilities.getRoot(c);
    if (!startRect.isEmpty() && c instanceof SideLabel && p instanceof Window) {
      Side side = ((SideLabel) c).getSide();
      // Use screen coordinates since the label itself moves while resizing
      Point delta = e.getLocationOnScreen();
      delta.translate(-startPt.x, -startPt.y);
      Rectangle r = side.getBounds(new Rectangle(startRect), delta);
      p.setBounds(ensureMinimumSize(r, p.getMinimumSize()));
    }
  }

  @Override public void mouseReleased(MouseEvent e) {
    Component p = SwingUtilities.getRoot(e.getComponent());
    setDragCursor(p, Cursor.getDefaultCursor(), false);
  }

  // Cover the frame with the glass pane to keep the same cursor while dragging
  private static void setDragCursor(Component root, Cursor cursor, boolean visible) {
    if (root instanceof RootPaneContainer) {
      Component glassPane = ((RootPaneContainer) root).getGlassPane();
      glassPane.setCursor(cursor);
      glassPane.setVisible(visible);
    }
  }

  private Rectangle ensureMinimumSize(Rectangle r, Dimension min) {
    int width = Math.max(r.width, min.width);
    int height = Math.max(r.height, min.height);
    // Keep the opposite edge fixed when dragging the left or top side
    if (r.x != startRect.x) {
      r.x += r.width - width;
    }
    if (r.y != startRect.y) {
      r.y += r.height - height;
    }
    r.setSize(width, height);
    return r;
  }
}

class DragWindowListener extends MouseInputAdapter {
  private final Point startPt = new Point();

  @Override public void mousePressed(MouseEvent e) {
    if (SwingUtilities.isLeftMouseButton(e)) {
      startPt.setLocation(e.getPoint());
    }
  }

  @Override public void mouseDragged(MouseEvent e) {
    Component c = SwingUtilities.getRoot(e.getComponent());
    if (c instanceof Window && SwingUtilities.isLeftMouseButton(e)) {
      Point pt = c.getLocation();
      c.setLocation(pt.x - startPt.x + e.getX(), pt.y - startPt.y + e.getY());
    }
  }
}

class CloseIcon implements Icon {
  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    g2.setPaint(Color.BLACK);
    g2.drawLine(4, 4, 11, 11);
    g2.drawLine(4, 5, 10, 11);
    g2.drawLine(5, 4, 11, 10);
    g2.drawLine(11, 4, 4, 11);
    g2.drawLine(11, 5, 5, 11);
    g2.drawLine(10, 4, 4, 10);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 16;
  }

  @Override public int getIconHeight() {
    return 16;
  }
}
