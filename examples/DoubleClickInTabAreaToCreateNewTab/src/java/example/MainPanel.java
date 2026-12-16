// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTabbedPane tabbedPane = new JTabbedPane();
    tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
    Action addAction = new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        JTabbedPane tabs = (JTabbedPane) e.getSource();
        int count = tabs.getTabCount();
        tabs.addTab("Untitled-" + count, new JScrollPane(new JTextArea()));
        tabs.setSelectedIndex(count);
      }
    };
    InputMap im = tabbedPane.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    ActionMap am = tabbedPane.getActionMap();
    String addKey = "AddTab";
    addAction.putValue(Action.ACTION_COMMAND_KEY, addKey);
    im.put(KeyStroke.getKeyStroke("ctrl N"), addKey);
    am.put(addKey, addAction);

    String removeKey = "RemoveTab";
    Action removeAction = new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        JTabbedPane tabs = (JTabbedPane) e.getSource();
        int idx = tabs.getSelectedIndex();
        // The selected index is -1 when all tabs have already been closed
        if (idx >= 0) {
          tabs.removeTabAt(idx);
        }
      }
    };
    removeAction.putValue(Action.ACTION_COMMAND_KEY, removeKey);
    im.put(KeyStroke.getKeyStroke("ctrl W"), removeKey);
    am.put(removeKey, removeAction);
    tabbedPane.setComponentPopupMenu(new TabbedPanePopupMenu());
    String help = "Double-click in tab area to quickly create a new tab.";
    tabbedPane.addTab("Title", new JScrollPane(new JTextArea(help)));
    tabbedPane.addMouseListener(new MouseAdapter() {
      @Override public void mouseClicked(MouseEvent e) {
        boolean leftButton = SwingUtilities.isLeftMouseButton(e);
        boolean doubleClick = e.getClickCount() >= 2;
        if (leftButton && doubleClick) {
          JTabbedPane tabs = (JTabbedPane) e.getComponent();
          boolean onTab = tabs.indexAtLocation(e.getX(), e.getY()) >= 0;
          if (!onTab && getTabAreaBounds(tabs).contains(e.getPoint())) {
            performTabAction(tabs, addKey);
          }
        }
      }
    });
    add(tabbedPane);
    setPreferredSize(new Dimension(320, 240));
  }

  /* default */ static void performTabAction(JTabbedPane tabs, String key) {
    Optional.ofNullable(tabs.getActionMap().get(key)).ifPresent(a -> {
      ActionEvent ae = new ActionEvent(tabs, ActionEvent.ACTION_PERFORMED, key);
      a.actionPerformed(ae);
    });
  }

  private static Rectangle getTabAreaBounds(JTabbedPane tabbedPane) {
    Rectangle r = SwingUtilities.calculateInnerArea(tabbedPane, null);
    Component content = tabbedPane.getSelectedComponent();
    // If there are no tabs, the entire area is treated as the tab area
    if (content != null) {
      Rectangle cr = content.getBounds();
      // tabAreaInsets is defined for the TOP placement and is rotated by the UI,
      // so its top is always the outer edge and its bottom the content side
      Insets tabInsets = getUiInsets("TabbedPane.tabAreaInsets");
      Insets contentInsets = getUiInsets("TabbedPane.contentBorderInsets");
      int tabMargin = tabInsets.top + tabInsets.bottom;
      int placement = tabbedPane.getTabPlacement();
      if (placement == SwingConstants.TOP || placement == SwingConstants.BOTTOM) {
        r.height -= cr.height + tabMargin + contentInsets.top + contentInsets.bottom;
        r.y = placement == SwingConstants.TOP
            ? r.y + tabInsets.top
            : cr.y + cr.height + contentInsets.bottom + tabInsets.bottom;
      } else {
        r.width -= cr.width + tabMargin + contentInsets.left + contentInsets.right;
        r.x = placement == SwingConstants.LEFT
            ? r.x + tabInsets.top
            : cr.x + cr.width + contentInsets.right + tabInsets.bottom;
      }
    }
    return r;
  }

  // Synth-based LookAndFeels such as Nimbus may not define these insets
  private static Insets getUiInsets(String key) {
    return Optional.ofNullable(UIManager.getInsets(key))
        .orElseGet(() -> new Insets(0, 0, 0, 0));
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

final class TabbedPanePopupMenu extends JPopupMenu {
  private final JMenuItem removeTab;
  private final JMenuItem closeAll;
  private final JMenuItem closeAllButActive;

  /* default */ TabbedPanePopupMenu() {
    super();
    JMenuItem addTab = add("New tab");
    addTab.setActionCommand("AddTab");
    addTab.addActionListener(this::performTabAction);
    addSeparator();
    removeTab = add("Close");
    removeTab.setActionCommand("RemoveTab");
    removeTab.addActionListener(this::performTabAction);
    addSeparator();
    closeAll = add("Close all");
    closeAll.addActionListener(e -> {
      JTabbedPane tabs = (JTabbedPane) getInvoker();
      tabs.removeAll();
    });
    closeAllButActive = add("Close all but active");
    closeAllButActive.addActionListener(e -> {
      JTabbedPane tabs = (JTabbedPane) getInvoker();
      int idx = tabs.getSelectedIndex();
      String title = tabs.getTitleAt(idx);
      Component content = tabs.getComponentAt(idx);
      tabs.removeAll();
      tabs.addTab(title, content);
    });
  }

  private void performTabAction(ActionEvent e) {
    MainPanel.performTabAction((JTabbedPane) getInvoker(), e.getActionCommand());
  }

  @Override public void show(Component c, int x, int y) {
    if (c instanceof JTabbedPane) {
      JTabbedPane tabs = (JTabbedPane) c;
      removeTab.setEnabled(tabs.indexAtLocation(x, y) >= 0);
      closeAll.setEnabled(tabs.getTabCount() > 0);
      closeAllButActive.setEnabled(tabs.getTabCount() > 0);
      super.show(c, x, y);
    }
  }
}
