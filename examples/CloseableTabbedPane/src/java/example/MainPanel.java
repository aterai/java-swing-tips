// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.plaf.LayerUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTabbedPane tabs1 = new CloseableTabbedPane();
    JTabbedPane tabs2 = new JTabbedPane();
    Stream.of(tabs1, tabs2).forEach(t -> {
      t.addTab("JLabel: 111111111111111111111", new JLabel("JLabel1"));
      t.addTab("JLabel: 22222", new JLabel("JLabel2"));
      t.addTab("333", new JLabel("JLabel3"));
      t.addTab("4", new JLabel("JLabel4"));
    });

    JButton addTabButton = new JButton("add tab");
    addTabButton.addActionListener(e -> {
      String title = LocalTime.now(ZoneId.systemDefault()).toString();
      Stream.of(tabs1, tabs2).forEach(t -> t.addTab(title, new JLabel(title)));
    });

    JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
    sp.setTopComponent(tabs1);
    sp.setBottomComponent(new JLayer<>(tabs2, new CloseableTabbedPaneLayerUI()));

    add(sp);
    add(addTabButton, BorderLayout.SOUTH);
    setPreferredSize(new Dimension(320, 240));
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      int g = CloseableTabbedPaneLayerUI.GAP;
      UIManager.put("TabbedPane.tabInsets", new Insets(g, 16 + g, g, 16 + g));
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

class CloseTabIcon implements Icon {
  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    if (c instanceof AbstractButton && ((AbstractButton) c).getModel().isRollover()) {
      g2.setPaint(Color.ORANGE);
    } else {
      g2.setPaint(Color.BLACK);
    }
    g2.drawLine(4, 4, 11, 11);
    g2.drawLine(4, 5, 10, 11);
    g2.drawLine(5, 4, 11, 10);
    g2.drawLine(11, 4, 4, 11);
    g2.drawLine(11, 5, 5, 11);
    g2.drawLine(10, 4, 4, 10);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 16;
  }

  @Override public int getIconHeight() {
    return 16;
  }
}

class CloseableTabbedPane extends JTabbedPane {
  private static final Icon CLOSE_ICON = new CloseTabIcon();

  @Override public void insertTab(String title, Icon icon, Component c, String tip, int index) {
    super.insertTab(title, icon, c, tip, index);
    JPanel tab = new JPanel(new BorderLayout());
    tab.setOpaque(false);
    JLabel label = new JLabel(title, icon, LEADING);
    label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
    JButton button = new JButton(CLOSE_ICON);
    button.setBorder(BorderFactory.createEmptyBorder());
    button.setContentAreaFilled(false);
    button.addActionListener(e -> removeTabAt(indexOfTabComponent(tab)));
    tab.add(label, BorderLayout.WEST);
    tab.add(button, BorderLayout.EAST);
    tab.setBorder(BorderFactory.createEmptyBorder(2, 1, 1, 1));
    // The index may shift if the component has already been added
    setTabComponentAt(indexOfComponent(c), tab);
  }
}

class CloseableTabbedPaneLayerUI extends LayerUI<JTabbedPane> {
  public static final int GAP = 2;
  private final Container rubberStamp = new JPanel();
  private final JButton button = new JButton(new CloseTabIcon()) {
    @Override public void updateUI() {
      super.updateUI();
      setBorder(BorderFactory.createEmptyBorder());
      setFocusPainted(false);
      setBorderPainted(false);
      setContentAreaFilled(false);
      setRolloverEnabled(false);
    }
  };
  private final Dimension dim = button.getPreferredSize();
  private int rolloverIndex = -1;

  private Rectangle getTabButtonRect(JTabbedPane tabbedPane, int index) {
    Rectangle r = tabbedPane.getBoundsAt(index);
    r.translate(r.width - dim.width - GAP, (r.height - dim.height) / 2);
    r.setSize(dim);
    return r;
  }

  @Override public void updateUI(JLayer<? extends JTabbedPane> l) {
    super.updateUI(l);
    SwingUtilities.updateComponentTreeUI(button);
  }

  @Override public void paint(Graphics g, JComponent c) {
    super.paint(g, c);
    if (c instanceof JLayer) {
      JTabbedPane tabbedPane = (JTabbedPane) ((JLayer<?>) c).getView();
      for (int i = 0; i < tabbedPane.getTabCount(); i++) {
        Rectangle r = getTabButtonRect(tabbedPane, i);
        button.getModel().setRollover(i == rolloverIndex);
        SwingUtilities.paintComponent(g, button, rubberStamp, r);
      }
    }
  }

  @Override public void installUI(JComponent c) {
    super.installUI(c);
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(
          AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }
  }

  @Override public void uninstallUI(JComponent c) {
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(0);
    }
    super.uninstallUI(c);
  }

  @Override protected void processMouseEvent(MouseEvent e, JLayer<? extends JTabbedPane> l) {
    int index = getCloseButtonIndex(e, l.getView());
    if (e.getID() == MouseEvent.MOUSE_CLICKED && index >= 0) {
      l.getView().removeTabAt(index);
      // Another tab may have moved under the mouse cursor
      index = getCloseButtonIndex(e, l.getView());
    }
    updateRollover(index, l);
  }

  @Override protected void processMouseMotionEvent(MouseEvent e, JLayer<? extends JTabbedPane> l) {
    updateRollover(getCloseButtonIndex(e, l.getView()), l);
  }

  private int getCloseButtonIndex(MouseEvent e, JTabbedPane tabbedPane) {
    // The event source may be a child component of the JTabbedPane
    Point pt = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), tabbedPane);
    int index = tabbedPane.indexAtLocation(pt.x, pt.y);
    return index >= 0 && getTabButtonRect(tabbedPane, index).contains(pt) ? index : -1;
  }

  private void updateRollover(int index, JLayer<? extends JTabbedPane> l) {
    if (index != rolloverIndex) {
      rolloverIndex = index;
      l.repaint();
    }
  }
}
