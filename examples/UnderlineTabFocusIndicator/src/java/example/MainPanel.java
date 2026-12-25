// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.ChangeListener;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    UIManager.put("TabbedPane.tabInsets", new Insets(1, 4, 0, 4));
    UIManager.put("TabbedPane.selectedTabPadInsets", new Insets(1, 1, 1, 1));
    UIManager.put("TabbedPane.tabAreaInsets", new Insets(3, 2, 0, 2));
    UIManager.put("TabbedPane.selectedLabelShift", 0);
    UIManager.put("TabbedPane.labelShift", 0);

    JTabbedPane tabs = new UnderlineFocusTabbedPane();
    tabs.addTab("JTree", new ColorIcon(Color.RED), new JScrollPane(new JTree()));
    tabs.addTab("JTextArea", new ColorIcon(Color.GREEN), new JScrollPane(new JTextArea()));
    tabs.addTab("JTable", new ColorIcon(Color.BLUE), new JScrollPane(new JTable(8, 3)));
    tabs.addTab("JSplitPane", new ColorIcon(Color.ORANGE), new JSplitPane());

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

class UnderlineFocusTabbedPane extends JTabbedPane {
  private static final Color ALPHA_ZERO = new Color(0x0, true);
  private static final Color SELECTION_COLOR = new Color(0x00_AA_FF);
  private transient ChangeListener tabChangeHandler;

  protected UnderlineFocusTabbedPane() {
    super();
  }

  @Override public void updateUI() {
    removeChangeListener(tabChangeHandler);
    // Hide the default dotted focus rectangle with a fully transparent color
    UIManager.put("TabbedPane.focus", ALPHA_ZERO);
    super.updateUI();
    tabChangeHandler = e -> updateTabBorder((JTabbedPane) e.getSource());
    addChangeListener(tabChangeHandler);
  }

  private static void updateTabBorder(JTabbedPane tabs) {
    int selectedIndex = tabs.getSelectedIndex();
    for (int i = 0; i < tabs.getTabCount(); i++) {
      Component c = tabs.getTabComponentAt(i);
      if (c instanceof JComponent) {
        Color color = i == selectedIndex ? SELECTION_COLOR : ALPHA_ZERO;
        Border b = BorderFactory.createMatteBorder(0, 0, 3, 0, color);
        ((JComponent) c).setBorder(b);
      }
    }
  }

  @Override public void insertTab(
      String title, Icon icon, Component component, String tip, int index) {
    super.insertTab(title, icon, component, tip, index);
    JLabel label = new JLabel(title, icon, CENTER);
    setTabComponentAt(index, label);
    // The first tab is selected inside super.insertTab(...) before its tab
    // component is set, so the border must also be updated here
    updateTabBorder(this);
  }
}

class ColorIcon implements Icon {
  private final Color color;

  protected ColorIcon(Color color) {
    this.color = color;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.translate(x, y);
    g2.setPaint(color);
    g2.fillRect(1, 1, getIconWidth() - 3, getIconHeight() - 3);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 16;
  }

  @Override public int getIconHeight() {
    return 16;
  }
}
