// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import javax.swing.*;
import javax.swing.plaf.LayerUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

public final class MainPanel extends JPanel {
  private final JPanel scrollBarPanel = new JPanel();
  private final Timer animator = new Timer(10, e -> scrollBarPanel.revalidate());
  private boolean willExpand;

  private MainPanel() {
    super(new GridLayout(1, 2));
    add(createAnimatedScrollBarScrollPane());
    JScrollPane scroll = createTranslucentScrollBar(createList());
    add(new JLayer<>(scroll, new StaticScrollBarHoverLayerUI()));
    setPreferredSize(new Dimension(320, 240));
  }

  private Component createAnimatedScrollBarScrollPane() {
    JScrollPane scroll = new JScrollPane(createList());
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

    scrollBarPanel.setLayout(new ScrollBarLayout());
    scrollBarPanel.add(scroll.getVerticalScrollBar());

    JPanel wrap = new JPanel(new BorderLayout());
    wrap.add(scrollBarPanel, BorderLayout.EAST);
    wrap.add(scroll);
    return new JLayer<>(wrap, new AnimatedScrollBarLayerUI());
  }

  private void startAnimation(boolean expand, int initialDelay) {
    willExpand = expand;
    animator.setInitialDelay(initialDelay);
    // restart() also cancels a pending animation in the opposite direction
    animator.restart();
  }

  private final class ScrollBarLayout extends BorderLayout {
    private static final int MIN_WIDTH = 6;
    private int controlsWidth = MIN_WIDTH;

    @Override public Dimension preferredLayoutSize(Container target) {
      Dimension ps = super.preferredLayoutSize(target);
      if (animator.isRunning()) {
        int targetWidth = willExpand ? ps.width : MIN_WIDTH;
        // move one pixel toward the target width, and stop once it is reached
        controlsWidth += Integer.signum(targetWidth - controlsWidth);
        if (controlsWidth == targetWidth) {
          animator.stop();
        }
      }
      ps.width = controlsWidth;
      return ps;
    }
  }

  private final class AnimatedScrollBarLayerUI extends LayerUI<JPanel> {
    private static final int COLLAPSE_DELAY = 500;
    private boolean dragging;

    @Override public void installUI(JComponent c) {
      super.installUI(c);
      if (c instanceof JLayer) {
        ((JLayer<?>) c).setLayerEventMask(
            AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
      }
    }

    @Override public void uninstallUI(JComponent c) {
      if (c instanceof JLayer) {
        ((JLayer<?>) c).setLayerEventMask(0);
      }
      super.uninstallUI(c);
    }

    @Override protected void processMouseMotionEvent(MouseEvent e, JLayer<? extends JPanel> l) {
      if (e.getID() == MouseEvent.MOUSE_DRAGGED && getScrollBar(e.getComponent()) != null) {
        dragging = true;
      }
    }

    @Override protected void processMouseEvent(MouseEvent e, JLayer<? extends JPanel> l) {
      Component c = e.getComponent();
      // The arrow buttons are also treated as a part of the JScrollBar
      JScrollBar bar = getScrollBar(c);
      if (bar != null) {
        switch (e.getID()) {
          case MouseEvent.MOUSE_ENTERED:
            if (!dragging) {
              startAnimation(true, 0);
            }
            break;
          case MouseEvent.MOUSE_EXITED:
            if (!dragging) {
              startAnimation(false, COLLAPSE_DELAY);
            }
            break;
          case MouseEvent.MOUSE_RELEASED:
            mouseReleased(bar, SwingUtilities.convertPoint(c, e.getPoint(), bar));
            break;
          default:
            break;
        }
        l.getView().repaint();
      }
    }

    private void mouseReleased(JScrollBar bar, Point pt) {
      // Keep the expanded width while the mouse cursor is still inside the JScrollBar
      if (dragging && !bar.contains(pt)) {
        startAnimation(false, COLLAPSE_DELAY);
      }
      dragging = false;
    }

    private JScrollBar getScrollBar(Component c) {
      return c instanceof JScrollBar
          ? (JScrollBar) c
          : (JScrollBar) SwingUtilities.getAncestorOfClass(JScrollBar.class, c);
    }
  }

  private static Component createList() {
    DefaultListModel<String> m = new DefaultListModel<>();
    IntStream.range(0, 50)
        .mapToObj(i -> String.format("%05d: %s", i, LocalDateTime.now(ZoneId.systemDefault())))
        .forEach(m::addElement);
    return new JList<>(m);
  }

  private static JScrollPane createTranslucentScrollBar(Component c) {
    return new JScrollPane(c) {
      @Override public boolean isOptimizedDrawingEnabled() {
        return false; // JScrollBar is overlap
      }

      @Override public void updateUI() {
        super.updateUI();
        EventQueue.invokeLater(() -> {
          getVerticalScrollBar().setUI(new TranslucentScrollBarUI());
          setComponentZOrder(getVerticalScrollBar(), 0);
          setComponentZOrder(getViewport(), 1);
          getVerticalScrollBar().setOpaque(false);
          getVerticalScrollBar().setPreferredSize(
              new Dimension(TranslucentScrollBarUI.MIN_WIDTH, 0));
        });
        setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_ALWAYS);
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
        setLayout(new TranslucentScrollPaneLayout());
      }
    };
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

class TranslucentScrollPaneLayout extends ScrollPaneLayout {
  @Override public void layoutContainer(Container parent) {
    if (parent instanceof JScrollPane) {
      JScrollPane scrollPane = (JScrollPane) parent;
      Rectangle availR = SwingUtilities.calculateInnerArea(scrollPane, null);
      if (Objects.nonNull(viewport)) {
        viewport.setBounds(availR);
      }
      if (Objects.nonNull(vsb)) {
        int barWidth = TranslucentScrollBarUI.MAX_WIDTH;
        vsb.setLocation(availR.x + availR.width - barWidth, availR.y);
        vsb.setSize(barWidth, availR.height);
        vsb.setVisible(true);
      }
    }
  }
}

class InvisibleButton extends JButton {
  private static final Dimension ZERO_SIZE = new Dimension();

  @Override public Dimension getPreferredSize() {
    return ZERO_SIZE;
  }
}

class TranslucentScrollBarUI extends BasicScrollBarUI {
  protected static final int MAX_WIDTH = 12;
  protected static final int MIN_WIDTH = 6;
  private static final Color DEFAULT_COLOR = new Color(100, 100, 100, 190);
  private static final Color DRAGGING_COLOR = new Color(100, 100, 100, 220);
  private static final Color ROLLOVER_COLOR = new Color(100, 100, 100, 220);

  @Override protected JButton createDecreaseButton(int orientation) {
    return new InvisibleButton();
  }

  @Override protected JButton createIncreaseButton(int orientation) {
    return new InvisibleButton();
  }

  @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
    // Graphics2D g2 = (Graphics2D) g.create();
    // g2.setPaint(new Color(100, 100, 100, 100));
    // g2.fillRect(r.x, r.y, r.width - 1, r.height - 1);
    // g2.dispose();
  }

  @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
    if (c != null && c.isEnabled() && r.width <= r.height) {
      Color color;
      if (isDragging) {
        color = DRAGGING_COLOR;
      } else if (isThumbRollover()) {
        color = ROLLOVER_COLOR;
      } else {
        color = DEFAULT_COLOR;
        // Narrow the thumb to the preferred width and align it to the right edge
        int dw = r.width - c.getPreferredSize().width;
        r.x += dw;
        r.width -= dw;
      }
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(
          RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setPaint(color);
      g2.fillRect(r.x, r.y, r.width - 2, r.height - 1);
      g2.dispose();
    }
  }
}

class StaticScrollBarHoverLayerUI extends LayerUI<JScrollPane> {
  private final Timer delayTimer = new Timer(2000, null);
  private transient ActionListener hoverListener;

  @Override public void installUI(JComponent c) {
    super.installUI(c);
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(AWTEvent.MOUSE_EVENT_MASK);
    }
    delayTimer.setRepeats(false);
  }

  @Override public void uninstallUI(JComponent c) {
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(0);
    }
    delayTimer.stop();
    super.uninstallUI(c);
  }

  @Override protected void processMouseEvent(MouseEvent e, JLayer<? extends JScrollPane> l) {
    int id = e.getID();
    Component c = e.getComponent();
    if (c instanceof JScrollBar) {
      if (id == MouseEvent.MOUSE_ENTERED) {
        // Cancel the pending shrink when the mouse cursor re-enters within the delay
        delayTimer.stop();
        c.setPreferredSize(new Dimension(TranslucentScrollBarUI.MAX_WIDTH, 0));
      } else if (id == MouseEvent.MOUSE_EXITED) {
        delayTimer.removeActionListener(hoverListener);
        hoverListener = ev -> {
          c.setPreferredSize(new Dimension(TranslucentScrollBarUI.MIN_WIDTH, 0));
          l.getView().revalidate();
          l.getView().repaint();
        };
        delayTimer.addActionListener(hoverListener);
        delayTimer.restart();
      }
      l.getView().repaint();
    }
  }
}
