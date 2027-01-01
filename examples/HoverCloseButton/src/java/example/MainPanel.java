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
    JTabbedPane tabbedPane = new HoverCloseButtonTabbedPane();
    tabbedPane.setComponentPopupMenu(new TabbedPanePopupMenu());
    tabbedPane.addTab("JTree", new JScrollPane(new JTree()));
    tabbedPane.addTab("JLabel", new JScrollPane(new JLabel("JLabel")));
    tabbedPane.addTab("JSplitPane", new JSplitPane());
    add(tabbedPane);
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

class HoverCloseButtonTabbedPane extends JTabbedPane {
  private transient MouseAdapter hoverHandler;

  protected HoverCloseButtonTabbedPane() {
    super(TOP, SCROLL_TAB_LAYOUT);
  }

  @Override public void updateUI() {
    removeMouseListener(hoverHandler);
    removeMouseMotionListener(hoverHandler);
    super.updateUI();
    hoverHandler = new MouseAdapter() {
      @Override public void mouseMoved(MouseEvent e) {
        updateCloseButtons(e.getPoint());
      }

      @Override public void mouseExited(MouseEvent e) {
        // Also fired when the cursor enters the close button, which is still inside the tab
        updateCloseButtons(e.getPoint());
      }
    };
    addMouseListener(hoverHandler);
    addMouseMotionListener(hoverHandler);
  }

  @Override public void insertTab(String title, Icon icon, Component c, String tip, int index) {
    super.insertTab(title, icon, c, tip, index);
    // The index may shift if the component has already been added
    setTabComponentAt(indexOfComponent(c), new TabPanel(this, title, icon));
  }

  private void updateCloseButtons(Point pt) {
    int hovered = indexAtLocation(pt.x, pt.y);
    for (int i = 0; i < getTabCount(); i++) {
      Component c = getTabComponentAt(i);
      if (c instanceof TabPanel) {
        ((TabPanel) c).setButtonVisible(i == hovered);
      }
    }
  }
}

class TabPanel extends JPanel {
  protected static final int TAB_WIDTH = 80;
  private final JButton button = new JButton(new CloseTabIcon()) {
    @Override public void updateUI() {
      super.updateUI();
      setBorder(BorderFactory.createEmptyBorder());
      setBorderPainted(false);
      setFocusPainted(false);
      setContentAreaFilled(false);
      setFocusable(false);
      setVisible(false);
    }
  };

  protected TabPanel(JTabbedPane tabs, String title, Icon icon) {
    super(new BorderLayout());
    JLabel label = new JLabel(title, icon, SwingConstants.LEADING) {
      @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        int buttonWidth = button.isVisible() ? button.getPreferredSize().width : 0;
        return new Dimension(TAB_WIDTH - buttonWidth, d.height);
      }
    };
    label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 1));

    button.addActionListener(e -> {
      int idx = tabs.indexOfTabComponent(this);
      tabs.removeTabAt(idx);
      if (tabs.getTabCount() > idx) {
        Component c = tabs.getTabComponentAt(idx);
        if (c instanceof TabPanel) {
          ((TabPanel) c).setButtonVisible(true);
        }
      }
    });
    add(label);
    add(button, BorderLayout.EAST);
  }

  @Override public final Component add(Component comp) {
    return super.add(comp);
  }

  @Override public final void add(Component comp, Object constraints) {
    super.add(comp, constraints);
  }

  @Override public void updateUI() {
    super.updateUI();
    setOpaque(false);
  }

  public void setButtonVisible(boolean flag) {
    button.setVisible(flag);
  }
}

class CloseTabIcon implements Icon {
  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    g2.setPaint(Color.ORANGE);
    g2.drawLine(2, 3, 9, 10);
    g2.drawLine(2, 4, 8, 10);
    g2.drawLine(3, 3, 9, 9);
    g2.drawLine(9, 3, 2, 10);
    g2.drawLine(9, 4, 3, 10);
    g2.drawLine(8, 3, 2, 9);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 12;
  }

  @Override public int getIconHeight() {
    return 12;
  }
}

final class TabbedPanePopupMenu extends JPopupMenu {
  private transient int count;
  private final JMenuItem closeAll;

  /* default */ TabbedPanePopupMenu() {
    super();
    add("Add").addActionListener(e -> {
      JTabbedPane tabbedPane = (JTabbedPane) getInvoker();
      tabbedPane.addTab("Title" + count, new JLabel("Tab" + count));
      tabbedPane.setSelectedIndex(tabbedPane.getTabCount() - 1);
      count++;
    });
    addSeparator();
    closeAll = add("Close All");
    closeAll.addActionListener(e -> ((JTabbedPane) getInvoker()).removeAll());
  }

  @Override public void show(Component c, int x, int y) {
    if (c instanceof JTabbedPane) {
      closeAll.setEnabled(((JTabbedPane) c).getTabCount() > 0);
      super.show(c, x, y);
    }
  }
}
