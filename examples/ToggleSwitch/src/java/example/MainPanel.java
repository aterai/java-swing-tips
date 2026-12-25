// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.LayerUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super();
    // Nimbus merges "Nimbus.Overrides" into defaults shared by all sliders, so
    // pass the full defaults to keep the painters set below out of this slider
    UIDefaults def = UIManager.getLookAndFeelDefaults();
    def.put("Slider.thumbWidth", 40);
    def.put("Slider.thumbHeight", 40);
    JSlider slider0 = createToggleSlider(def);

    UIDefaults d = createSliderDefaults();
    JSlider slider1 = createToggleSlider(d);
    slider1.addMouseMotionListener(new MouseAdapter() {
      @Override public void mouseDragged(MouseEvent e) {
        super.mouseDragged(e);
        e.getComponent().repaint();
      }
    });

    add(createTitledPanel("Default", createToggleSlider(null)));
    add(createTitledPanel("Thumb size", slider0));
    add(createTitledPanel("SliderTrack", slider1));
    add(createTitledPanel("JSlider + JLayer", createToggleSliderLayer(d)));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JSlider createToggleSlider(UIDefaults d) {
    JSlider slider = new JSlider(0, 1, 0) {
      @Override public Dimension getPreferredSize() {
        return new Dimension(100, 40);
      }
    };
    slider.setFont(slider.getFont().deriveFont(Font.BOLD, 32f));
    if (d != null) {
      slider.putClientProperty("Nimbus.Overrides", d);
    }
    return slider;
  }

  private static JLayer<JSlider> createToggleSliderLayer(UIDefaults d) {
    JSlider slider = createToggleSlider(d);
    return new JLayer<>(slider, new ToggleSwitchLayerUI());
  }

  private static UIDefaults createSliderDefaults() {
    UIDefaults d = new UIDefaults();
    d.put("Slider.thumbWidth", 40);
    d.put("Slider.thumbHeight", 40);
    d.put("Slider:SliderTrack[Enabled].backgroundPainter", new ToggleSwitchPainter());
    Painter<JSlider> thumbPainter = (g, c, w, h) -> {
      int gap = 8;
      g.setRenderingHint(
          RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setPaint(Color.WHITE);
      g.fillOval(gap, gap, w - gap * 2, h - gap * 2);
    };
    d.put("Slider:SliderThumb[Disabled].backgroundPainter", thumbPainter);
    d.put("Slider:SliderThumb[Enabled].backgroundPainter", thumbPainter);
    d.put("Slider:SliderThumb[Focused+MouseOver].backgroundPainter", thumbPainter);
    d.put("Slider:SliderThumb[Focused+Pressed].backgroundPainter", thumbPainter);
    d.put("Slider:SliderThumb[Focused].backgroundPainter", thumbPainter);
    d.put("Slider:SliderThumb[MouseOver].backgroundPainter", thumbPainter);
    d.put("Slider:SliderThumb[Pressed].backgroundPainter", thumbPainter);
    return d;
  }

  private static Component createTitledPanel(String title, Component c) {
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    p.add(c);
    return p;
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    try {
      UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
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

class ToggleSwitchLayerUI extends LayerUI<JSlider> {
  @Override public void installUI(JComponent c) {
    super.installUI(c);
    if (c instanceof JLayer) {
      JLayer<?> l = (JLayer<?>) c;
      l.setLayerEventMask(AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }
  }

  @Override public void uninstallUI(JComponent c) {
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(0);
    }
    super.uninstallUI(c);
  }

  @Override protected void processMouseEvent(MouseEvent e, JLayer<? extends JSlider> l) {
    JSlider slider = l.getView();
    if (!slider.isEnabled() || !SwingUtilities.isLeftMouseButton(e)) {
      return;
    }
    if (e.getID() == MouseEvent.MOUSE_PRESSED) {
      // Replace the left button press with a right button press so that pressing
      // the track does not change the value, while the thumb can still be dragged
      e.getComponent().dispatchEvent(new MouseEvent(
          e.getComponent(),
          e.getID(), e.getWhen(),
          InputEvent.BUTTON3_DOWN_MASK,
          e.getX(), e.getY(),
          e.getXOnScreen(), e.getYOnScreen(),
          e.getClickCount(),
          e.isPopupTrigger(),
          MouseEvent.BUTTON3));
      e.consume();
    } else if (e.getID() == MouseEvent.MOUSE_CLICKED) {
      int min = slider.getMinimum();
      slider.setValue(slider.getValue() == min ? slider.getMaximum() : min);
    }
  }

  @Override protected void processMouseMotionEvent(MouseEvent e, JLayer<? extends JSlider> l) {
    if (e.getID() == MouseEvent.MOUSE_DRAGGED) {
      l.getView().repaint();
    }
  }
}

class ToggleSwitchPainter implements Painter<JSlider> {
  @Override public void paint(Graphics2D g, JSlider c, int width, int height) {
    int fillLeft = 2;
    int fillTop = 2;
    int trackWidth = width - fillLeft - fillLeft;
    int trackHeight = height - fillTop - fillTop;
    int arc = 40;
    int baseline = trackHeight - fillTop - fillTop;

    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(Color.GRAY);
    g.fillRoundRect(fillLeft, fillTop, trackWidth, trackHeight, arc, arc);
    g.setPaint(Color.WHITE);
    String off = "Off";
    g.drawString(off, width - g.getFontMetrics().stringWidth(off) - fillLeft * 5, baseline);

    Rectangle r = new Rectangle(fillLeft, fillTop, trackWidth, trackHeight);
    int fillRight = getPositionForValue(c, r);
    g.setColor(Color.ORANGE);
    g.fillRoundRect(fillLeft + 1, fillTop, fillRight - fillLeft, trackHeight, arc, arc);

    g.setPaint(Color.WHITE);
    if (fillRight - fillLeft > 0) {
      g.drawString("On", fillLeft * 5, baseline);
    }
    g.setStroke(new BasicStroke(2.5f));
    g.drawRoundRect(fillLeft, fillTop, trackWidth, trackHeight, arc, arc);
  }

  // @see javax/swing/plaf/basic/BasicSliderUI#xPositionForValue(int value)
  private static int getPositionForValue(JSlider slider, Rectangle trackRect) {
    int min = slider.getMinimum();
    int max = slider.getMaximum();
    int trackLength = trackRect.width;
    int valueRange = max - min;
    int trackLeft = trackRect.x;
    int trackRight = trackRect.x + trackRect.width - 1;
    float pixelsPerValue = trackLength / (float) valueRange;
    int value = slider.getValue();
    int xp = trackLeft + Math.round(pixelsPerValue * ((float) value - min));
    // Java 21: xp = Math.clamp(xp, trackLeft, trackRight);
    xp = Math.min(Math.max(xp, trackLeft), trackRight);
    return xp;
  }
}
