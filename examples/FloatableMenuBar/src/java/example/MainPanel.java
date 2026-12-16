// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import javax.swing.plaf.basic.BasicToolBarUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JMenuBar menuBar = new JMenuBar();
    menuBar.add(createMenu("JMenu 1"));
    JMenu menu2 = createMenu("JMenu 2");
    menu2.addMenuListener(new InsideMenuListener());
    menuBar.add(menu2);
    JToolBar toolBar = new JToolBar() {
      @Override public void updateUI() {
        super.updateUI();
        setLayout(new BorderLayout());
        // Color bgc = UIManager.getLookAndFeelDefaults().getColor("MenuBar.background");
        // setBackground(bgc);
        // setBorderPainted(false);
      }
    };
    toolBar.add(menuBar);

    add(toolBar, BorderLayout.NORTH);
    add(Box.createRigidArea(new Dimension()), BorderLayout.WEST);
    add(Box.createRigidArea(new Dimension()), BorderLayout.EAST);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JMenu createMenu(String title) {
    JMenu menu = new JMenu(title);
    menu.add("1");
    menu.add("22");
    menu.add("333");
    menu.addSeparator();
    menu.add("4444");
    menu.add("55555");
    return menu;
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

class InsideMenuListener implements MenuListener {
  private static boolean isFloating(Component c) {
    Container p = SwingUtilities.getAncestorOfClass(JToolBar.class, c);
    // The ToolBarUI is not always a BasicToolBarUI, so check it before casting
    return p instanceof JToolBar
        && ((JToolBar) p).getUI() instanceof BasicToolBarUI
        && ((BasicToolBarUI) ((JToolBar) p).getUI()).isFloating();
  }

  @Override public void menuSelected(MenuEvent e) {
    JMenu menu = (JMenu) e.getSource();
    if (menu.isTopLevelMenu() && !isFloating(menu)) {
      Container cp = menu.getRootPane().getContentPane();
      // A point one menu height below the bottom of the JMenu, in content pane coordinates
      Point pt = SwingUtilities.convertPoint(menu, 0, menu.getHeight() * 2, cp);
      // Use Component#contains(Point) instead of getBounds().contains(...) because
      // the bounds are in the parent (JLayeredPane) coordinate system
      if (!cp.contains(pt)) {
        EventQueue.invokeLater(() -> {
          JPopupMenu popup = menu.getPopupMenu();
          Rectangle bounds = popup.getBounds();
          Point loc = menu.getLocationOnScreen();
          loc.y -= bounds.height + UIManager.getInt("Menu.menuPopupOffsetY");
          popup.setLocation(loc);
        });
      }
    }
  }

  @Override public void menuDeselected(MenuEvent e) {
    // Do nothing
  }

  @Override public void menuCanceled(MenuEvent e) {
    // Do nothing
  }
}
