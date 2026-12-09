// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    Map<String, Color> map = createDefaultsMap();
    // for (Map.Entry<String, Color> entry: map.entrySet()) {
    //   UIManager.put(entry.getKey(), entry.getValue());
    // }
    map.forEach(UIManager::put);

    GridBagConstraints c = new GridBagConstraints();
    c.anchor = GridBagConstraints.LINE_START;
    c.gridx = GridBagConstraints.REMAINDER;

    JComboBox<String> combo = createComboBox(map);
    JCheckBox opaque = new JCheckBox("JTabbedPane#setOpaque", true);
    JPanel p = new JPanel(new GridBagLayout());
    p.add(opaque, c);
    p.add(combo, c);

    JTabbedPane tabs = createTabbedPane();
    opaque.addActionListener(e -> {
      tabs.setOpaque(opaque.isSelected());
      tabs.repaint();
    });
    combo.addItemListener(e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        highlightColorKey(map, e.getItem());
        // JComboBox: by UP/DOWN keys NullPointerException at
        // BasicComboBoxUI.selectNextPossibleValue(BasicComboBoxUI.java:1128)
        // SwingUtilities.updateComponentTreeUI(tabs);
        tabs.updateUI();
      }
    });

    tabs.addTab("JTree", new JScrollPane(new JTree()));
    tabs.addTab("JTextArea", new JScrollPane(new JTextArea()));
    tabs.addTab("JButton", new JButton("button"));
    tabs.addTab("JPanel", p);

    tabs.setMnemonicAt(0, KeyEvent.VK_T);
    tabs.setMnemonicAt(1, KeyEvent.VK_A);
    tabs.setMnemonicAt(2, KeyEvent.VK_B);
    tabs.setMnemonicAt(3, KeyEvent.VK_P);

    // The ChangeListener is fired only when the first tab is added,
    // so update the foreground colors of all tabs here
    updateTabColor(tabs, tabs.getSelectedIndex(), -1);
    add(tabs);
    setPreferredSize(new Dimension(320, 240));
  }

  private static void highlightColorKey(Map<String, Color> map, Object key) {
    // Restore the default colors, then highlight only the selected key
    map.forEach(UIManager::put);
    if (map.containsKey(key)) {
      UIManager.put(key, Color.GREEN);
    }
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private static Map<String, Color> createDefaultsMap() {
    // Insets
    // UIManager.put("TabbedPane.tabInsets", new Insets(8, 8, 8, 8));
    // UIManager.put("TabbedPane.tabAreaInsets", new Insets(8, 8, 8, 8));
    // UIManager.put("TabbedPane.contentBorderInsets", new Insets(8, 8, 8, 8));
    // UIManager.put("TabbedPane.selectedTabPadInsets", new Insets(8, 8, 8, 8));

    // Color
    // UIManager.put("TabbedPane.shadow", Color.GRAY);
    // UIManager.put("TabbedPane.darkShadow", Color.GRAY);
    // UIManager.put("TabbedPane.light", Color.GRAY);
    // UIManager.put("TabbedPane.highlight", Color.GRAY);
    // UIManager.put("TabbedPane.tabAreaBackground", Color.GRAY);
    // UIManager.put("TabbedPane.unselectedBackground", Color.GRAY);
    // UIManager.put("TabbedPane.background", Color.GRAY);
    // UIManager.put("TabbedPane.foreground", Color.WHITE);
    // UIManager.put("TabbedPane.focus", Color.WHITE);
    // UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
    // UIManager.put("TabbedPane.selected", Color.WHITE);
    // UIManager.put("TabbedPane.selectHighlight", Color.WHITE);
    // UIManager.put("TabbedPane.borderHightlightColor", Color.WHITE);

    // Opaque
    // UIManager.put("TabbedPane.tabsOpaque", Boolean.FALSE);
    // UIManager.put("TabbedPane.contentOpaque", Boolean.FALSE);

    // Keep the insertion order for the JComboBox items
    Map<String, Color> map = new LinkedHashMap<>();
    map.put("TabbedPane.darkShadow", Color.GRAY);
    map.put("TabbedPane.light", Color.GRAY);
    map.put("TabbedPane.tabAreaBackground", Color.GRAY);
    map.put("TabbedPane.unselectedBackground", Color.GRAY);
    map.put("TabbedPane.shadow", Color.GRAY);
    map.put("TabbedPane.highlight", Color.GRAY);
    // map.put("TabbedPane.background", Color.RED);
    // map.put("TabbedPane.foreground", Color.BLUE);
    map.put("TabbedPane.focus", Color.WHITE);
    map.put("TabbedPane.contentAreaColor", Color.WHITE);
    map.put("TabbedPane.selected", Color.WHITE);
    map.put("TabbedPane.selectHighlight", Color.WHITE);
    // map.put("TabbedPane.borderHighlightColor", Color.WHITE); // Do not work
    // Maybe "TabbedPane.borderHightlightColor" is a typo,
    // but this is defined in MetalTabbedPaneUI
    map.put("TabbedPane.borderHightlightColor", Color.WHITE);
    return map;
  }

  private static JTabbedPane createTabbedPane() {
    JTabbedPane tabs = new JTabbedPane();
    // tabs.setBackground(Color.GREEN);
    tabs.setOpaque(true);
    tabs.addChangeListener(e -> {
      JTabbedPane t = (JTabbedPane) e.getSource();
      updateTabColor(t, t.getSelectedIndex(), -1);
    });
    MouseAdapter handler = new MouseAdapter() {
      @Override public void mouseMoved(MouseEvent e) {
        JTabbedPane t = (JTabbedPane) e.getComponent();
        updateTabColor(t, t.getSelectedIndex(), t.indexAtLocation(e.getX(), e.getY()));
      }

      @Override public void mouseExited(MouseEvent e) {
        // Clear the rollover color when the mouse cursor leaves the JTabbedPane
        JTabbedPane t = (JTabbedPane) e.getComponent();
        updateTabColor(t, t.getSelectedIndex(), -1);
      }
    };
    tabs.addMouseListener(handler);
    tabs.addMouseMotionListener(handler);
    return tabs;
  }

  private static void updateTabColor(JTabbedPane tabs, int selectedIndex, int rolloverIndex) {
    for (int i = 0; i < tabs.getTabCount(); i++) {
      tabs.setForegroundAt(i, getTabForeground(i, selectedIndex, rolloverIndex));
    }
  }

  private static Color getTabForeground(int index, int selectedIndex, int rolloverIndex) {
    Color color;
    if (index == selectedIndex) {
      color = Color.BLACK;
    } else if (index == rolloverIndex) {
      color = Color.ORANGE;
    } else {
      color = Color.WHITE;
    }
    return color;
  }

  private static JComboBox<String> createComboBox(Map<String, Color> map) {
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    model.addElement("gray-white");
    map.forEach((key, value) -> model.addElement(key));
    return new JComboBox<>(model);
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    // try {
    //   UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    // } catch (UnsupportedLookAndFeelException ignored) {
    //   Toolkit.getDefaultToolkit().beep();
    // } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
    //   Logger.getGlobal().severe(ex::getMessage);
    //   return;
    // }
    JFrame frame = new JFrame("@title@");
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}
