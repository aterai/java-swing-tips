// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

public final class MainPanel extends JPanel {
  private final JMenuBar mainMenuBar = createMenuBar();
  private final JMenuBar wrappingMenuBar = new JMenuBar();

  private MainPanel() {
    super(new BorderLayout());
    JButton button = createHamburgerMenuButton(mainMenuBar);
    wrappingMenuBar.add(createToolBar(button));
    EventQueue.invokeLater(() -> switchMenuBar(wrappingMenuBar));

    PopupMenuListener switchHandler = new PopupMenuListener() {
      @Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
        // not needed
      }

      @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
        EventQueue.invokeLater(() -> {
          if (MenuSelectionManager.defaultManager().getSelectedPath().length == 0) {
            switchMenuBar(wrappingMenuBar);
          }
        });
      }

      @Override public void popupMenuCanceled(PopupMenuEvent e) {
        EventQueue.invokeLater(() -> switchMenuBar(wrappingMenuBar));
      }
    };
    // Keep the JPopupMenu open when its top-level JMenu is pressed again
    MouseAdapter popupKeeper = new MouseAdapter() {
      @Override public void mousePressed(MouseEvent e) {
        Component c = e.getComponent();
        if (c instanceof JMenu) {
          ((JMenu) c).doClick();
        }
      }
    };
    for (int i = 0; i < mainMenuBar.getMenuCount(); i++) {
      JMenu menu = mainMenuBar.getMenu(i);
      menu.addMouseListener(popupKeeper);
      menu.getPopupMenu().addPopupMenuListener(switchHandler);
    }
    add(new JScrollPane(new JTextArea()));
    setPreferredSize(new Dimension(320, 240));
  }

  @Override public void updateUI() {
    super.updateUI();
    // The JMenuBar that is not currently set on the JRootPane is outside the
    // component tree, so SwingUtilities.updateComponentTreeUI(...) does not reach it.
    // JRootPane#setJMenuBar(...) only calls JMenuBar#updateUI() and does not update
    // its JMenus and their JPopupMenus, so update the detached JMenuBar here.
    // These fields are still null when called from the JPanel constructor.
    updateDetachedMenuBarUI(mainMenuBar);
    updateDetachedMenuBarUI(wrappingMenuBar);
  }

  private static void updateDetachedMenuBarUI(JMenuBar menuBar) {
    if (menuBar != null && menuBar.getParent() == null) {
      SwingUtilities.updateComponentTreeUI(menuBar);
    }
  }

  private void switchMenuBar(JMenuBar menuBar) {
    JRootPane rootPane = getRootPane();
    rootPane.setJMenuBar(menuBar);
    // JRootPane#setJMenuBar(...) only replaces the child component,
    // so the layout must be revalidated to resize the new JMenuBar
    rootPane.revalidate();
    rootPane.repaint();
  }

  private JButton createHamburgerMenuButton(JMenuBar menuBar) {
    JButton button = new JButton("Ξ") {
      @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.height = menuBar.getMenu(0).getPreferredSize().height;
        return d;
      }

      @Override public void updateUI() {
        super.updateUI();
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
      }
    };
    button.addActionListener(e -> {
      switchMenuBar(menuBar);
      EventQueue.invokeLater(() -> menuBar.getMenu(0).doClick());
    });
    button.setMnemonic('\\');
    button.setToolTipText("Main Menu(Alt+\\)");
    return button;
  }

  private static JToolBar createToolBar(JButton button) {
    JToolBar toolBar = new JToolBar();
    toolBar.setFloatable(false);
    toolBar.setOpaque(false);
    toolBar.add(button);
    toolBar.add(Box.createHorizontalStrut(5));
    toolBar.add(new JLabel("<- Switch to JMenuBar"));
    JCheckBox checkBox = new JCheckBox("JCheckBox");
    checkBox.setOpaque(false);
    toolBar.add(checkBox);
    return toolBar;
  }

  private static JMenuBar createMenuBar() {
    JMenuBar menuBar = new JMenuBar();
    menuBar.add(createMenu("JMenu1"));
    menuBar.add(createMenu("JMenu2"));
    menuBar.add(createMenu("JMenu3"));
    menuBar.add(createMenu("JMenu4"));
    menuBar.add(createMenu("JMenu5"));
    return menuBar;
  }

  private static JMenu createMenu(String title) {
    JMenu menu = new JMenu(title);
    menu.add("1");
    menu.add("22");
    menu.add("333");
    menu.addSeparator();
    menu.add("4444");
    menu.add("55555");
    JMenu subMenu = new JMenu("sub");
    subMenu.add("666");
    subMenu.add("777");
    menu.add(subMenu);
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
