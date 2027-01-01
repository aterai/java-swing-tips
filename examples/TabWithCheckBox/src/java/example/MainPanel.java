// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTabbedPane tabs = new JTabbedPane() {
      @Override public void insertTab(String title, Icon icon, Component c, String tip, int index) {
        super.insertTab(title, icon, c, tip, index);
        JCheckBox check = new JCheckBox();
        check.setOpaque(false);
        check.setFocusable(false);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        p.setOpaque(false);
        p.add(check);
        p.add(new JLabel(title, icon, LEADING));
        // The index may shift if the component has already been added
        setTabComponentAt(indexOfComponent(c), p);
      }
    };
    tabs.addTab("JTree", new JScrollPane(new JTree()));
    tabs.addTab("JLabel", new JLabel("JLabel"));

    AtomicInteger counter = new AtomicInteger(0);
    JButton button = new JButton("Add");
    button.addActionListener(e -> {
      int i = counter.getAndIncrement();
      Component tab = i % 2 == 0 ? new JTree() : new JLabel("JLabel: " + i);
      tabs.addTab("Tab" + i, tab);
      tabs.setSelectedIndex(tabs.getTabCount() - 1);
    });

    add(tabs);
    add(button, BorderLayout.SOUTH);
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
