// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

public final class MainPanel extends JPanel {
  private static final int CLICK_DELAY = 500;
  private final JPopupMenu popup = new JPopupMenu();

  private MainPanel() {
    super(new BorderLayout());
    boolean supported = SystemTray.isSupported();
    add(new JScrollPane(new JTextArea("SystemTray.isSupported(): " + supported)));
    setPreferredSize(new Dimension(320, 240));
    EventQueue.invokeLater(() -> {
      Container top = getTopLevelAncestor();
      if (top instanceof Frame) {
        createPopupMenu((Frame) top);
      }
    });
  }

  private static void openLookAndFeelBox(JPopupMenu lnfPopup, JDialog tmp, Point pt) {
    Point p = TrayIconUtils.adjustPopupLocation(lnfPopup, pt);
    p.translate(-20, -20);
    tmp.setLocation(p);
    tmp.setVisible(true);
    tmp.toFront();
    lnfPopup.show(tmp, 0, 0);
  }

  private void createPopupMenu(Frame frame) {
    JDialog tmp = new JDialog();
    tmp.setUndecorated(true);
    tmp.setAlwaysOnTop(true);
    JPopupMenu lnfPopup = new JPopupMenu();
    lnfPopup.setLayout(new BorderLayout());
    lnfPopup.add(LookAndFeelUtils.createLookAndFeelBox(lnfPopup));
    lnfPopup.pack();
    // Hide the temporary parent window when the single-click window is closed
    lnfPopup.addPopupMenuListener(new TemporaryParentPopupListener(tmp));
    Point loc = new Point();
    TrayIcon icon = new TrayIcon(TrayIconUtils.createDefaultImage(), "TRAY", null);
    icon.addMouseListener(new TrayIconPopupMenuHandler(popup, tmp));
    icon.addMouseListener(new MouseAdapter() {
      // Wait a little to see if a second click follows before treating it as a single click
      private final Timer timer = createSingleClickTimer(
          () -> openLookAndFeelBox(lnfPopup, tmp, loc));

      @Override public void mousePressed(MouseEvent e) {
        loc.setLocation(e.getPoint());
        iconPressed(e, timer);
      }

      @Override public void mouseClicked(MouseEvent e) {
        iconClicked(e, timer, lnfPopup, frame);
      }
    });
    try {
      SystemTray.getSystemTray().add(icon);
    } catch (AWTException ex) {
      throw new IllegalStateException(ex);
    }

    // init JPopupMenu
    popup.addPopupMenuListener(new TemporaryParentPopupListener(tmp));
    popup.add(createLabel("Quick access", "Left-click")).addActionListener(e ->
        EventQueue.invokeLater(() -> openLookAndFeelBox(lnfPopup, tmp, loc)));
    popup.add(createLabel("Settings", "Double-click")).addActionListener(e -> showFrame(frame));
    popup.addSeparator();
    popup.add(createLabel("Documentation", null));
    popup.add(createLabel("Report bug", null));
    popup.addSeparator();
    popup.add(createLabel("Exit", "")).addActionListener(e -> {
      SystemTray tray = SystemTray.getSystemTray();
      for (TrayIcon ti : tray.getTrayIcons()) {
        tray.remove(ti);
      }
      for (Frame f : Frame.getFrames()) {
        f.dispose();
      }
    });
  }

  private static Timer createSingleClickTimer(Runnable singleClickAction) {
    Timer timer = new Timer(CLICK_DELAY, e -> singleClickAction.run());
    timer.setRepeats(false);
    return timer;
  }

  private static void iconPressed(MouseEvent e, Timer timer) {
    if (SwingUtilities.isLeftMouseButton(e)) {
      timer.start();
    }
  }

  private static void iconClicked(MouseEvent e, Timer timer, JPopupMenu lnfPopup, Frame frame) {
    boolean isDoubleClick = e.getClickCount() >= 2;
    if (SwingUtilities.isLeftMouseButton(e) && isDoubleClick) {
      timer.stop();
      lnfPopup.setVisible(false);
      showFrame(frame);
    }
  }

  private static void showFrame(Frame frame) {
    // The frame is disposed while still in the ICONIFIED state, so restore it first
    frame.setExtendedState(Frame.NORMAL);
    frame.setVisible(true);
  }

  private static String createLabel(String title, String help) {
    int width = 150;
    String table = String.format("<html><table width='%d'>", width);
    String left = Objects.toString(title, "");
    String td1 = String.format("<td style='text-align:left'>%s</td>", left);
    String right = Objects.toString(help, "");
    String td2 = String.format("<td style='text-align:right'>%s</td>", right);
    return table + td1 + td2;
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
    if (SystemTray.isSupported()) {
      frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
      frame.addWindowStateListener(e -> {
        if (e.getNewState() == Frame.ICONIFIED) {
          e.getWindow().dispose();
        }
      });
    } else {
      frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

final class TrayIconUtils {
  private TrayIconUtils() {
    /* Singleton */
  }

  // Try to find GraphicsConfiguration, that includes mouse pointer position
  private static GraphicsConfiguration getGraphicsConfiguration(Point p) {
    GraphicsConfiguration configuration = null;
    GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
    for (GraphicsDevice device : env.getScreenDevices()) {
      if (device.getType() == GraphicsDevice.TYPE_RASTER_SCREEN) {
        GraphicsConfiguration gc = device.getDefaultConfiguration();
        if (gc.getBounds().contains(p)) {
          configuration = gc;
          break;
        }
      }
    }
    return configuration;
  }

  private static Rectangle getScreenBounds(Component c, Point pt) {
    Rectangle screenBounds = new Rectangle();
    if (!GraphicsEnvironment.isHeadless()) {
      GraphicsConfiguration gc = getGraphicsConfiguration(pt);
      // If not found and popup have invoker, ask invoker about his gc
      if (Objects.isNull(gc) && Objects.nonNull(c)) {
        gc = c.getGraphicsConfiguration();
      }
      if (Objects.isNull(gc)) {
        // If we don't have GraphicsConfiguration use primary screen
        screenBounds.setSize(Toolkit.getDefaultToolkit().getScreenSize());
      } else {
        // If we have GraphicsConfiguration use it to get
        // screen bounds
        screenBounds.setBounds(gc.getBounds());
      }
    }
    return screenBounds;
  }

  // Copied from JPopupMenu.java: JPopupMenu#adjustPopupLocationToFitScreen(...)
  public static Point adjustPopupLocation(JPopupMenu popup, Point pt) {
    Rectangle screenBounds = getScreenBounds(popup.getInvoker(), pt);
    Point p = new Point(pt);
    if (!screenBounds.isEmpty()) {
      Dimension size = popup.getPreferredSize();
      // Use long variables to prevent overflow
      long px = p.x;
      long py = p.y;
      long pw = px + size.width;
      long ph = py + size.height;
      if (pw > screenBounds.x + screenBounds.width) {
        p.x -= size.width;
      }
      if (ph > screenBounds.y + screenBounds.height) {
        p.y -= size.height;
      }
      // Change is made to the desired (X, Y) values, when the
      // PopupMenu is too tall OR too wide for the screen
      p.x = Math.max(p.x, screenBounds.x);
      p.y = Math.max(p.y, screenBounds.y);
    }
    return p;
  }

  public static Image createDefaultImage() {
    Icon icon = UIManager.getIcon("InternalFrame.icon");
    int w = icon.getIconWidth();
    int h = icon.getIconHeight();
    BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = bi.createGraphics();
    icon.paintIcon(null, g2, 0, 0);
    g2.dispose();
    return bi;
  }
}

class TemporaryParentPopupListener implements PopupMenuListener {
  private final JDialog parent;

  protected TemporaryParentPopupListener(JDialog parent) {
    this.parent = parent;
  }

  @Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
    /* not needed */
  }

  @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
    parent.setVisible(false);
  }

  @Override public void popupMenuCanceled(PopupMenuEvent e) {
    parent.setVisible(false);
  }
}

class TrayIconPopupMenuHandler extends MouseAdapter {
  private final JPopupMenu popup;
  private final Window tmp;

  protected TrayIconPopupMenuHandler(JPopupMenu popup, Window tmp) {
    super();
    this.popup = popup;
    this.tmp = tmp;
  }

  private void showPopupMenu(MouseEvent e) {
    if (e.isPopupTrigger()) {
      Point p = TrayIconUtils.adjustPopupLocation(popup, e.getPoint());
      tmp.setLocation(p);
      tmp.setVisible(true);
      // tmp.toFront();
      popup.show(tmp, 0, 0);
    }
  }

  @Override public void mouseReleased(MouseEvent e) {
    showPopupMenu(e);
  }

  @Override public void mousePressed(MouseEvent e) {
    showPopupMenu(e);
  }
}

// @see SwingSet3/src/com/sun/swingset3/SwingSet3.java
final class LookAndFeelUtils {
  private static String lookAndFeel = UIManager.getLookAndFeel().getClass().getName();

  private LookAndFeelUtils() {
    /* Singleton */
  }

  // public static JMenu createLookAndFeelMenu() {
  //   JMenu menu = new JMenu("LookAndFeel");
  //   ButtonGroup buttonGroup = new ButtonGroup();
  //   for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
  //     AbstractButton b = createButton(info);
  //     initLookAndFeelAction(info, b);
  //     menu.add(b);
  //     buttonGroup.add(b);
  //   }
  //   return menu;
  // }

  // private static AbstractButton createButton(UIManager.LookAndFeelInfo info) {
  //   boolean selected = info.getClassName().equals(lookAndFeel);
  //   return new JRadioButtonMenuItem(info.getName(), selected);
  // }

  public static Component createLookAndFeelBox(JPopupMenu popup) {
    ButtonGroup bg = new ButtonGroup();
    Box box = Box.createVerticalBox();
    String lnfName = UIManager.getLookAndFeel().getClass().getName();
    Stream.of(UIManager.getInstalledLookAndFeels())
        .forEach(info -> {
          AbstractButton rb = createButton(info, lnfName);
          rb.addActionListener(e -> updatePopupMenu(popup));
          bg.add(rb);
          box.add(rb);
        });
    box.add(Box.createVerticalGlue());
    box.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    return box;
  }

  private static void updatePopupMenu(JPopupMenu popup) {
    EventQueue.invokeLater(() -> {
      SwingUtilities.updateComponentTreeUI(popup);
      popup.pack();
    });
  }

  private static JRadioButton createButton(UIManager.LookAndFeelInfo info, String laf) {
    boolean selected = info.getClassName().equals(laf);
    JRadioButton rb = new JRadioButton(info.getName(), selected);
    initLookAndFeelAction(info, rb);
    return rb;
  }

  private static void initLookAndFeelAction(UIManager.LookAndFeelInfo info, AbstractButton b) {
    String cmd = info.getClassName();
    b.setText(info.getName());
    b.setActionCommand(cmd);
    b.setHideActionText(true);
    b.addActionListener(e -> setLookAndFeel(cmd));
  }

  private static void setLookAndFeel(String newLookAndFeel) {
    String oldLookAndFeel = lookAndFeel;
    if (!oldLookAndFeel.equals(newLookAndFeel)) {
      try {
        UIManager.setLookAndFeel(newLookAndFeel);
        lookAndFeel = newLookAndFeel;
      } catch (UnsupportedLookAndFeelException ignored) {
        Toolkit.getDefaultToolkit().beep();
      } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
        Logger.getGlobal().severe(ex::getMessage);
        return;
      }
      updateLookAndFeel();
      // firePropertyChange("lookAndFeel", oldLookAndFeel, newLookAndFeel);
    }
  }

  private static void updateLookAndFeel() {
    for (Window window : Window.getWindows()) {
      SwingUtilities.updateComponentTreeUI(window);
    }
  }
}
