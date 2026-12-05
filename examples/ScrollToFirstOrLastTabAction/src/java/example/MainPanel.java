// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTabbedPane tabs = new JTabbedPane(SwingConstants.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
    String help = "Ctrl + ScrollButton Click: scroll to first/last tabs";
    tabs.addTab("title0", new JLabel(help));
    IntStream.range(1, 100).forEach(i -> tabs.addTab("title" + i, new JLabel("label" + i)));

    ActionMap am = tabs.getActionMap();
    String forward = "scrollTabsForwardAction";
    am.put(forward, new ScrollTabsAction(tabs, am.get(forward)));

    String backward = "scrollTabsBackwardAction";
    am.put(backward, new ScrollTabsAction(tabs, am.get(backward)));

    add(tabs);
    setPreferredSize(new Dimension(320, 240));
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

class ScrollTabsAction extends AbstractAction {
  private static final String FORWARD = "scrollTabsForwardAction";
  private final JTabbedPane tabbedPane;
  private final transient Action action;
  private final boolean forward;

  protected ScrollTabsAction(JTabbedPane tabbedPane, Action action) {
    super();
    this.tabbedPane = tabbedPane;
    this.action = action;
    this.forward = Objects.equals(action.getValue(NAME), FORWARD);
  }

  @Override public void actionPerformed(ActionEvent e) {
    if (action != null && action.isEnabled()) {
      boolean isCtrlDown = (e.getModifiers() & ActionEvent.CTRL_MASK) != 0;
      int tabCount = tabbedPane.getTabCount();
      if (isCtrlDown && tabCount > 0) {
        // Resolve the last index at the time of the action,
        // since tabs may have been added or removed after construction
        scrollTabAt(tabbedPane, forward ? tabCount - 1 : 0);
      } else {
        // The source of this event is already the JTabbedPane
        // (see BasicTabbedPaneUI.ScrollableTabSupport#actionPerformed)
        action.actionPerformed(e);
      }
    }
  }

  public static void scrollTabAt(JTabbedPane tabbedPane, int index) {
    for (Component c : tabbedPane.getComponents()) {
      if (c instanceof JViewport
          && Objects.equals("TabbedPane.scrollableViewport", c.getName())) {
        Rectangle r = tabbedPane.getBoundsAt(index);
        // Expand the tab bounds horizontally to the width of the JTabbedPane
        // so that the target tab is scrolled as close to the center as possible
        int gw = (tabbedPane.getWidth() - r.width) / 2;
        r.grow(gw, 0);
        ((JViewport) c).scrollRectToVisible(r);
        break;
      }
    }
  }
}
