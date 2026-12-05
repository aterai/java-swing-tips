// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(1, 2));
    // UIManager.put("ScrollBar.alwaysShowThumb", Boolean.TRUE);
    JScrollPane scroll = new JScrollPane(new JTable(24, 3));
    // scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
    scroll.getVerticalScrollBar().addAdjustmentListener(
        e -> updateArrowButtons((JScrollBar) e.getAdjustable()));
    add(new JScrollPane(new JTable(24, 3)));
    add(scroll);
    setPreferredSize(new Dimension(320, 240));
  }

  @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
  private static void updateArrowButtons(JScrollBar scrollBar) {
    BoundedRangeModel m = scrollBar.getModel();
    int value = m.getValue();
    // BasicScrollBarUI adds incrButton first and decrButton second.
    // Container#getComponent(int) throws an exception instead of returning null,
    // so check the component count before accessing the arrow buttons.
    if (scrollBar.getComponentCount() >= 2) {
      scrollBar.getComponent(0).setEnabled(value < m.getMaximum() - m.getExtent());
      scrollBar.getComponent(1).setEnabled(value > m.getMinimum());
    }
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
