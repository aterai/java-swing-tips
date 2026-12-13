// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import com.sun.java.swing.plaf.windows.WindowsTabbedPaneUI;
import java.awt.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.TabbedPaneUI;
import javax.swing.plaf.metal.MetalTabbedPaneUI;
import javax.swing.plaf.synth.SynthTabbedPaneUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1));
    add(makeTitledPanel("Nimbus.Overrides", new CenteredTabbedPane()));
    add(makeTitledPanel("getTabAreaInsets(...)", new CenteredUiTabbedPane()));
    JMenuBar mb = new JMenuBar();
    mb.add(LookAndFeelUtils.createLookAndFeelMenu());
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(mb));
    setPreferredSize(new Dimension(320, 240));
  }

  private static Component makeTitledPanel(String title, JTabbedPane tabbedPane) {
    tabbedPane.addTab("JTree", new JScrollPane(new JTree()));
    tabbedPane.addTab("JSplitPane", new JSplitPane());
    tabbedPane.addTab("JTable", new JScrollPane(new JTable(5, 3)));
    tabbedPane.setComponentPopupMenu(new TabbedPanePopupMenu());
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createTitledBorder(title));
    panel.add(tabbedPane);
    return panel;
  }

  public static void main(String[] args) {
    EventQueue.invokeLater(MainPanel::createAndShowGui);
  }

  private static void createAndShowGui() {
    try {
      UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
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

class CenteredTabbedPane extends JTabbedPane {
  @Override public void updateUI() {
    // NimbusStyle merges inherited overrides into defaults shared by all components,
    // so clear them to keep the old margins from leaking into other JTabbedPanes
    putClientProperty("Nimbus.Overrides", null);
    super.updateUI();
  }

  @Override public void doLayout() {
    int placement = getTabPlacement();
    if (placement == TOP || placement == BOTTOM) {
      // Changing the margins revalidates this component,
      // so defer it until the current layout has finished
      EventQueue.invokeLater(this::updateTabAreaMargins);
    }
    super.doLayout();
  }

  private void updateTabAreaMargins() {
    int totalTabWidth = IntStream.range(0, getTabCount())
        .map(i -> getBoundsAt(i).width)
        .sum();
    Rectangle r = SwingUtilities.calculateInnerArea(this, null);
    int leftMargin = Math.max(0, (r.width - totalTabWidth) / 2);
    UIDefaults overrides = new UIDefaults();
    overrides.put(
        "TabbedPane:TabbedPaneTabArea.contentMargins",
        new Insets(3, leftMargin, 4, 0));
    // UIDefaults are compared by content, so setting the same margins again
    // fires no PropertyChangeEvent and does not cause an endless layout loop
    putClientProperty("Nimbus.Overrides", overrides);
    putClientProperty("Nimbus.Overrides.InheritDefaults", true);
  }
}

class CenteredUiTabbedPane extends JTabbedPane {
  @Override public void updateUI() {
    super.updateUI();
    if (getUI() instanceof SynthTabbedPaneUI) {
      setUI(new CenteredSynthTabbedPaneUI());
    } else if (getUI() instanceof MetalTabbedPaneUI) {
      setUI(new CenteredMetalTabbedPaneUI());
    } else if (UIManager.getLookAndFeel().getID().startsWith("Windows")) {
      // WindowsTabbedPaneUI does not exist on other platforms,
      // so refer to its subclass only when a Windows LookAndFeel is in use
      setUI((TabbedPaneUI) CenteredWindowsTabbedPaneUI.createUI(this));
    }
  }
}

class CenteredSynthTabbedPaneUI extends SynthTabbedPaneUI {
  @Override protected Insets getTabAreaInsets(int tabPlacement) {
    Insets insets = super.getTabAreaInsets(tabPlacement);
    return TabAreaUtils.centerTabs(tabPane, tabPlacement, insets,
        i -> calculateTabWidth(tabPlacement, i, getFontMetrics()));
  }
}

class CenteredMetalTabbedPaneUI extends MetalTabbedPaneUI {
  @Override protected Insets getTabAreaInsets(int tabPlacement) {
    Insets insets = super.getTabAreaInsets(tabPlacement);
    return TabAreaUtils.centerTabs(tabPane, tabPlacement, insets,
        i -> calculateTabWidth(tabPlacement, i, getFontMetrics()));
  }
}

class CenteredWindowsTabbedPaneUI extends WindowsTabbedPaneUI {
  public static ComponentUI createUI(JComponent c) {
    return new CenteredWindowsTabbedPaneUI();
  }

  @Override protected Insets getTabAreaInsets(int tabPlacement) {
    Insets insets = super.getTabAreaInsets(tabPlacement);
    return TabAreaUtils.centerTabs(tabPane, tabPlacement, insets,
        i -> calculateTabWidth(tabPlacement, i, getFontMetrics()));
  }
}

final class TabAreaUtils {
  private TabAreaUtils() {
    /* Singleton */
  }

  public static Insets centerTabs(
      JTabbedPane tabs, int tabPlacement, Insets insets, IntUnaryOperator tabWidth) {
    Insets areaInsets = insets;
    if (tabPlacement == SwingConstants.TOP || tabPlacement == SwingConstants.BOTTOM) {
      // The tab bounds are not available yet because these insets are used to
      // calculate them, so add up the widths calculated by the TabbedPaneUI
      int totalTabWidth = IntStream.range(0, tabs.getTabCount()).map(tabWidth).sum();
      Rectangle r = SwingUtilities.calculateInnerArea(tabs, null);
      int margin = (r.width - totalTabWidth) / 2;
      // Keep the default insets if there is not enough space to center the tabs
      if (margin > Math.max(insets.left, insets.right)) {
        areaInsets = new Insets(insets.top, margin, insets.bottom, 0);
      }
    }
    return areaInsets;
  }
}

final class TabbedPanePopupMenu extends JPopupMenu {
  private final JMenuItem closePage;
  private final JMenuItem closeAll;
  private final JMenuItem closeAllButActive;

  /* default */ TabbedPanePopupMenu() {
    super();
    AtomicInteger counter = new AtomicInteger();
    add("New tab").addActionListener(e -> {
      JTabbedPane tabbedPane = (JTabbedPane) getInvoker();
      int number = counter.getAndIncrement();
      tabbedPane.addTab("Title: " + number, new JLabel("Tab: " + number));
      tabbedPane.setSelectedIndex(tabbedPane.getTabCount() - 1);
    });
    addSeparator();
    closePage = add("Close");
    closePage.addActionListener(e -> {
      JTabbedPane tabbedPane = (JTabbedPane) getInvoker();
      tabbedPane.remove(tabbedPane.getSelectedIndex());
    });
    addSeparator();
    closeAll = add("Close all");
    closeAll.addActionListener(e -> {
      JTabbedPane tabbedPane = (JTabbedPane) getInvoker();
      tabbedPane.removeAll();
    });
    closeAllButActive = add("Close all but active");
    closeAllButActive.addActionListener(e -> {
      JTabbedPane tabbedPane = (JTabbedPane) getInvoker();
      int idx = tabbedPane.getSelectedIndex();
      String title = tabbedPane.getTitleAt(idx);
      Component component = tabbedPane.getComponentAt(idx);
      tabbedPane.removeAll();
      tabbedPane.addTab(title, component);
    });
  }

  @Override public void show(Component c, int x, int y) {
    if (c instanceof JTabbedPane) {
      JTabbedPane tabbedPane = (JTabbedPane) c;
      closePage.setEnabled(tabbedPane.indexAtLocation(x, y) >= 0);
      closeAll.setEnabled(tabbedPane.getTabCount() > 0);
      closeAllButActive.setEnabled(tabbedPane.getTabCount() > 0);
      super.show(c, x, y);
    }
  }
}

final class LookAndFeelUtils {
  private static String lookAndFeel = UIManager.getLookAndFeel().getClass().getName();

  private LookAndFeelUtils() {
    /* Singleton */
  }

  public static JMenu createLookAndFeelMenu() {
    JMenu menu = new JMenu("LookAndFeel");
    ButtonGroup buttonGroup = new ButtonGroup();
    for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
      AbstractButton b = makeButton(info);
      initLookAndFeelAction(info, b);
      menu.add(b);
      buttonGroup.add(b);
    }
    return menu;
  }

  private static AbstractButton makeButton(UIManager.LookAndFeelInfo info) {
    boolean selected = info.getClassName().equals(lookAndFeel);
    return new JRadioButtonMenuItem(info.getName(), selected);
  }

  public static void initLookAndFeelAction(UIManager.LookAndFeelInfo info, AbstractButton b) {
    String cmd = info.getClassName();
    b.setText(info.getName());
    b.setActionCommand(cmd);
    b.setHideActionText(true);
    b.addActionListener(e -> setLookAndFeel(cmd));
  }

  private static void setLookAndFeel(String newLookAndFeel) {
    String oldLookAndFeel = lookAndFeel;
    if (!oldLookAndFeel.equals(newLookAndFeel)) {
      try {
        UIManager.setLookAndFeel(newLookAndFeel);
        lookAndFeel = newLookAndFeel;
      } catch (UnsupportedLookAndFeelException ignored) {
        Toolkit.getDefaultToolkit().beep();
      } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
        Logger.getGlobal().severe(ex::getMessage);
        return;
      }
      updateLookAndFeel();
      // firePropertyChange("lookAndFeel", oldLookAndFeel, newLookAndFeel);
    }
  }

  private static void updateLookAndFeel() {
    for (Window window : Window.getWindows()) {
      SwingUtilities.updateComponentTreeUI(window);
    }
  }
}
