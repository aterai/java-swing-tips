// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import com.sun.java.swing.plaf.windows.WindowsSliderUI;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.LayerUI;
import javax.swing.plaf.basic.BasicSliderUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    String key = "Slider.paintThumbArrowShape";
    JSlider slider0 = new JSlider();
    slider0.putClientProperty(key, true);

    JSlider slider1 = new JSlider() {
      @Override public void updateUI() {
        super.updateUI();
        if (getUI() instanceof WindowsSliderUI) {
          setUI(new DisableTrackScrollWindowsSliderUI(this));
        } else {
          setUI(new DisableTrackScrollBasicSliderUI(this));
        }
      }
    };
    slider1.putClientProperty(key, true);

    // https://ateraimemo.com/Swing/OnlyLeftMouseButtonDrag.html
    UIManager.put("Slider.onlyLeftMouseButtonDrag", false);
    JSlider slider2 = new JSlider();
    slider2.putClientProperty(key, true);
    JLayer<Component> layer = new JLayer<>(slider2, new DisableLeftPressedLayerUI<>());

    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    box.add(createTitledPanel("Default", slider0));
    box.add(Box.createVerticalStrut(20));
    box.add(new JLabel(" disable scroll due to click in track"));
    box.add(Box.createVerticalStrut(10));
    box.add(createTitledPanel("Override TrackListener#shouldScroll(...): false", slider1));
    box.add(Box.createVerticalStrut(10));
    box.add(createTitledPanel("JLayer + Slider.onlyLeftMouseButtonDrag: false", layer));
    box.add(Box.createVerticalGlue());
    for (Component c : box.getComponents()) {
      ((JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
    }
    add(box, BorderLayout.NORTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component createTitledPanel(String title, Component c) {
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    p.add(c, BorderLayout.NORTH);
    return p;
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

class DisableTrackScrollWindowsSliderUI extends WindowsSliderUI {
  protected DisableTrackScrollWindowsSliderUI(JSlider slider) {
    super(slider);
  }

  @Override protected TrackListener createTrackListener(JSlider slider) {
    return new TrackListener() {
      @Override public boolean shouldScroll(int direction) {
        return false;
      }
    };
  }
}

class DisableTrackScrollBasicSliderUI extends BasicSliderUI {
  protected DisableTrackScrollBasicSliderUI(JSlider slider) {
    super(slider);
  }

  @Override protected TrackListener createTrackListener(JSlider slider) {
    return new TrackListener() {
      @Override public boolean shouldScroll(int direction) {
        return false;
      }
    };
  }
}

class DisableLeftPressedLayerUI<V extends Component> extends LayerUI<V> {
  @Override public void installUI(JComponent c) {
    super.installUI(c);
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(AWTEvent.MOUSE_EVENT_MASK);
    }
  }

  @Override public void uninstallUI(JComponent c) {
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(0);
    }
    super.uninstallUI(c);
  }

  @Override protected void processMouseEvent(MouseEvent e, JLayer<? extends V> l) {
    if (e.getID() == MouseEvent.MOUSE_PRESSED && SwingUtilities.isLeftMouseButton(e)) {
      // Keep the keyboard modifiers and replace only the left button with the right button
      int modifiers = e.getModifiersEx() & ~InputEvent.BUTTON1_DOWN_MASK
          | InputEvent.BUTTON3_DOWN_MASK;
      e.getComponent().dispatchEvent(new MouseEvent(
          e.getComponent(),
          e.getID(), e.getWhen(),
          modifiers,
          e.getX(), e.getY(),
          e.getXOnScreen(), e.getYOnScreen(),
          e.getClickCount(),
          e.isPopupTrigger(),
          MouseEvent.BUTTON3));
      e.consume();
    }
  }
}
