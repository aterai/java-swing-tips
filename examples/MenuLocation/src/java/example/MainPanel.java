// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    // System.out.println(UIManager.getInt("Menu.submenuPopupOffsetX"));
    UIManager.put("Menu.submenuPopupOffsetX", -16);
    // System.out.println(UIManager.getInt("Menu.submenuPopupOffsetY"));
    UIManager.put("Menu.submenuPopupOffsetY", -3);

    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(createMenuBar()));
    add(new JScrollPane(new JTextArea()));
    setPreferredSize(new Dimension(320, 240));
  }

  private static JMenuBar createMenuBar() {
    JMenuBar menuBar = new JMenuBar();
    menuBar.add(createMenu("File"));
    menuBar.add(Box.createHorizontalGlue());
    menuBar.add(createMenu("☰")); // \u2630
    return menuBar;
  }

  private static JMenu createMenu(String title) {
    JMenu menu = new JMenu(title) {
      @Override public void setPopupMenuVisible(boolean b) {
        if (b && isTopLevelMenu()) {
          Point p = getLocation();
          Rectangle r = getRootPane().getBounds();
          Dimension popupSize = getPopupMenu().getPreferredSize();
          Dimension menuSize = getSize();
          // The custom menu location cannot be cleared once it is set,
          // so it must also be reset to the default position (left-aligned)
          // when the JPopupMenu fits within the parent window.
          boolean overflow = p.x + popupSize.width > r.width;
          int x = overflow ? menuSize.width - popupSize.width : 0;
          setMenuLocation(x, menuSize.height);
        }
        super.setPopupMenuVisible(b);
      }
    };
    menu.add(Box.createHorizontalStrut(200));

    JMenu bookmarks = createTitledMenu("Bookmarks");
    bookmarks.add("Item 1");
    bookmarks.add("Item 2");
    bookmarks.add(Box.createHorizontalStrut(200));
    menu.add(bookmarks);

    JMenu offsetMenu = new JMenu("submenuPopupOffsetX");
    offsetMenu.add("Item 3");
    offsetMenu.add("Item 4");
    menu.add(offsetMenu);

    menu.add("Item 5");
    menu.add("Item 6");

    JMenu help = createTitledMenu("Help");
    help.add("Help 1");
    help.add("Help 2");
    help.add("Help 3");
    help.add("Help 4");
    menu.add(help);

    return menu;
  }

  private static JMenu createTitledMenu(String title) {
    JMenu menu = new TitledMenu(title);
    // The JPopupMenu of this menu is displayed exactly over the parent JPopupMenu.
    // A lightweight JPopupMenu skips the overlap check when repainting
    // (JPopupMenu#alwaysOnTop()), so the highlight of this JMenu in the parent
    // JPopupMenu may be painted over this popup. Use a heavyweight popup instead.
    menu.getPopupMenu().setLightWeightPopupEnabled(false);
    menu.setDelay(100_000);
    menu.addMouseListener(new MouseAdapter() {
      @Override public void mousePressed(MouseEvent e) {
        ((AbstractButton) e.getComponent()).doClick();
        menu.getPopupMenu().setVisible(true);
      }
    });
    JButton button = new JButton(" < ");
    button.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    button.setContentAreaFilled(false);
    button.setFocusPainted(false);
    button.setBackground(Color.WHITE);
    button.setOpaque(false);
    button.addMouseMotionListener(new MouseAdapter() {
      @Override public void mouseMoved(MouseEvent e) {
        e.getComponent().getParent().repaint();
      }
    });
    button.addActionListener(e -> menu.getPopupMenu().setVisible(false));
    JMenuItem titleBar = new JMenuItem();
    // titleBar.setBackground(new Color(0xAA_DD_FF));
    titleBar.setOpaque(true);
    titleBar.setEnabled(false);
    titleBar.setFocusable(false);
    titleBar.setLayout(new BorderLayout(0, 0));
    titleBar.add(button, BorderLayout.WEST);
    titleBar.add(new JLabel(title, SwingConstants.CENTER));
    titleBar.add(Box.createHorizontalStrut(button.getPreferredSize().width), BorderLayout.EAST);
    // titleBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY.darker()));
    titleBar.setPreferredSize(new Dimension(200, 24));
    menu.add(titleBar);
    // menu.addSeparator();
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

class TitledMenu extends JMenu {
  protected TitledMenu(String title) {
    super(title);
  }

  @Override public void setPopupMenuVisible(boolean b) {
    JPopupMenu popup = getPopupMenu();
    popup.setPopupSize(getParent().getPreferredSize());
    Point p = getLocation();
    setMenuLocation(-p.x, -p.y);
    super.setPopupMenuVisible(b);
  }

  @Override public JMenuItem add(JMenuItem item) {
    item.setMaximumSize(new Dimension(Short.MAX_VALUE, item.getPreferredSize().height));
    return super.add(item);
  }
}
