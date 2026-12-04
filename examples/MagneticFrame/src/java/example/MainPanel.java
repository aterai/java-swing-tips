// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JDesktopPane desktop = new JDesktopPane();
    desktop.setBackground(Color.GRAY.brighter());
    desktop.setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
    desktop.setDesktopManager(new MagneticDesktopManager());

    JInternalFrame magneticFrame1 = createFrame("Frame1");
    desktop.add(magneticFrame1);
    magneticFrame1.setLocation(30, 10);
    magneticFrame1.setVisible(true);

    JInternalFrame magneticFrame2 = createFrame("Frame2");
    desktop.add(magneticFrame2);
    magneticFrame2.setLocation(50, 30);
    magneticFrame2.setVisible(true);

    add(desktop);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JInternalFrame createFrame(String title) {
    // title, resizable, closable, maximizable, iconifiable
    JInternalFrame frame = new JInternalFrame(title, false, false, true, true);
    frame.setSize(200, 100);
    return frame;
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
    frame.setResizable(false);
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

class MagneticDesktopManager extends DefaultDesktopManager {
  private static final int SNAP_DISTANCE = 10;

  @Override public void dragFrame(JComponent frame, int x, int y) {
    Container c = SwingUtilities.getAncestorOfClass(JDesktopPane.class, frame);
    if (c instanceof JDesktopPane) {
      // the largest x and y at which the frame touches the right and bottom edges
      int maxX = c.getWidth() - frame.getWidth();
      int maxY = c.getHeight() - frame.getHeight();
      super.dragFrame(frame, snap(x, maxX), snap(y, maxY));
    } else {
      super.dragFrame(frame, x, y);
    }
  }

  // Snap the position to the nearer edge (0 or max) if the gap is small enough
  private static int snap(int pos, int max) {
    int gap = max - pos;
    int v = pos;
    if (pos < gap) {
      if (isNear(pos)) {
        v = 0;
      }
    } else if (isNear(gap)) {
      v = max;
    }
    return v;
  }

  private static boolean isNear(int gap) {
    return Math.abs(gap) < SNAP_DISTANCE;
  }
}
