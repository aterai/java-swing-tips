// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseWheelEvent;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.LayerUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.synth.Region;
import javax.swing.plaf.synth.SynthConstants;
import javax.swing.plaf.synth.SynthContext;
import javax.swing.plaf.synth.SynthLookAndFeel;
import javax.swing.plaf.synth.SynthStyle;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1));
    add(createOverlayTabbedPane());
    add(createCardLayoutTabbedPane());
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private Component createCardLayoutTabbedPane() {
    CardLayoutTabbedPane tabs = new CardLayoutTabbedPane();
    tabs.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
    tabs.setBackground(new Color(16, 16, 16));
    TabbedPaneUtils.createIconTabs()
        .forEach(t -> tabs.addTab(t.getTitle(), t.getIcon(), t.getComponent()));
    EventQueue.invokeLater(() -> tabs.getTabArea().getHorizontalScrollBar().setVisible(false));
    JPopupMenu popup = new JPopupMenu();
    popup.add("add Tab");
    popup.add("delete Tab");
    tabs.getTabArea().setComponentPopupMenu(popup);
    return tabs;
  }

  private Component createOverlayTabbedPane() {
    int buttonSize = 20;
    JTabbedPane tabs = new ClippedTitleTabbedPane() {
      @Override public void updateUI() {
        String key = "TabbedPane.tabAreaInsets";
        UIManager.put(key, null); // uninstall
        super.updateUI();
        UIManager.put(key, getButtonPadding(this, buttonSize));
        super.updateUI(); // reinstall
      }

      @Override public float getAlignmentX() {
        return LEFT_ALIGNMENT;
      }

      @Override public float getAlignmentY() {
        return TOP_ALIGNMENT;
      }
    };
    TabbedPaneUtils.createIconTabs()
        .forEach(t -> tabs.addTab(t.getTitle(), t.getIcon(), t.getComponent()));
    Box box = Box.createHorizontalBox();
    box.setAlignmentX(LEFT_ALIGNMENT);
    // TEST: box.setOpaque(true);
    box.add(Box.createHorizontalGlue());
    box.add(createDropdownButton(tabs, buttonSize));

    JPanel p = new JPanel();
    p.setLayout(new OverlayLayout(p));
    p.add(box);
    p.add(tabs);
    return p;
  }

  private static Insets getButtonPadding(JTabbedPane tabs, int buttonSize) {
    Insets ti = TabbedPaneUtils.getTabInsets(tabs);
    Insets ai = TabbedPaneUtils.getTabAreaInsets(tabs);
    FontMetrics fm = tabs.getFontMetrics(tabs.getFont());
    // Enlarge the top inset so that the tab area is at least as high as the button
    int top = buttonSize - fm.getHeight() - ti.top - ti.bottom - ai.bottom;
    // Reserve space for the button at the right edge of the tab area
    return new Insets(Math.max(ai.top, top), ai.left, ai.bottom, ai.left + buttonSize);
  }

  private static JButton createDropdownButton(JTabbedPane tabs, int buttonSize) {
    DropdownButton button = new DropdownButton("⊽") {
      @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.width = buttonSize;
        return d;
      }
    };
    button.addActionListener(e -> button.showPopup(createTabListPopup(tabs)));
    return button;
  }

  private static JPopupMenu createTabListPopup(JTabbedPane tabs) {
    JPopupMenu popup = new JPopupMenu();
    int selected = tabs.getSelectedIndex();
    for (int i = 0; i < tabs.getTabCount(); i++) {
      popup.add(createRadioMenuItem(tabs, i, i == selected));
    }
    return popup;
  }

  private static JMenuItem createRadioMenuItem(JTabbedPane tabs, int index, boolean selected) {
    JMenuItem item = new JRadioButtonMenuItem(tabs.getTitleAt(index), selected);
    item.addActionListener(e -> tabs.setSelectedIndex(index));
    return item;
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

class CardLayoutTabbedPane extends JPanel {
  private final CardLayout cardLayout = new CardLayout();
  private final JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
  private final JPanel contentsPanel = new JPanel(cardLayout);
  private final JButton hiddenTabsButton = new CardDropdownButton("⊽", this);
  private final ButtonGroup group = new ButtonGroup();
  private final JScrollPane tabArea = new ScrollableTabArea(tabPanel);

  protected CardLayoutTabbedPane() {
    super(new BorderLayout());
    tabPanel.setInheritsPopupMenu(true);
    JPanel buttons = new JPanel(new GridBagLayout());
    buttons.add(hiddenTabsButton);
    JPanel header = new JPanel(new BorderLayout());
    header.add(new JLayer<>(tabArea, new HorizontalScrollLayerUI()));
    header.add(buttons, BorderLayout.EAST);
    add(header, BorderLayout.NORTH);
    add(contentsPanel);
  }

  @Override public void doLayout() {
    BoundedRangeModel m = tabArea.getHorizontalScrollBar().getModel();
    hiddenTabsButton.setVisible(m.getMaximum() - m.getExtent() > 0);
    super.doLayout();
  }

  @Override public final Component add(Component comp) {
    return super.add(comp);
  }

  @Override public final void add(Component comp, Object constraints) {
    super.add(comp, constraints);
  }

  protected JComponent createTabComponent(String title, Icon icon, Component comp) {
    JToggleButton tab = new TabButton();
    tab.setInheritsPopupMenu(true);
    group.add(tab);
    tab.addMouseListener(new MouseAdapter() {
      @Override public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
          ((AbstractButton) e.getComponent()).setSelected(true);
          cardLayout.show(contentsPanel, title);
        }
      }
    });
    EventQueue.invokeLater(() -> tab.setSelected(true));

    JLabel label = new JLabel(title, icon, SwingConstants.LEADING);
    label.setForeground(Color.WHITE);
    label.setOpaque(false);

    tab.add(label);
    tab.add(createCloseButton(comp, tab), BorderLayout.EAST);
    return tab;
  }

  private JButton createCloseButton(Component comp, JToggleButton tab) {
    JButton close = new JButton(new CloseTabIcon(new Color(0xB0_B0_B0))) {
      @Override public Dimension getPreferredSize() {
        return new Dimension(12, 12);
      }
    };
    close.addActionListener(e -> removeTab(tab, comp));
    close.setBorder(BorderFactory.createEmptyBorder());
    close.setFocusable(false);
    close.setOpaque(false);
    close.setContentAreaFilled(false);
    close.setPressedIcon(new CloseTabIcon(new Color(0xFE_FE_FE)));
    close.setRolloverIcon(new CloseTabIcon(new Color(0xA0_A0_A0)));
    return close;
  }

  private void removeTab(AbstractButton tab, Component comp) {
    final boolean wasSelected = tab.isSelected();
    group.remove(tab);
    tabPanel.remove(tab);
    contentsPanel.remove(comp);
    // If the selected tab was closed, select the first remaining tab
    // (the last remaining tab must also be selected, hence "> 0")
    if (wasSelected && tabPanel.getComponentCount() > 0) {
      ((AbstractButton) tabPanel.getComponent(0)).setSelected(true);
      cardLayout.first(contentsPanel);
    }
    tabPanel.revalidate();
    tabPanel.repaint();
  }

  public void addTab(String title, Icon icon, Component comp) {
    JComponent tab = createTabComponent(title, icon, comp);
    tabPanel.add(tab);
    contentsPanel.add(comp, title);
    cardLayout.show(contentsPanel, title);
    EventQueue.invokeLater(() -> tabPanel.scrollRectToVisible(tab.getBounds()));
  }

  public JPanel getTabPanel() {
    return tabPanel;
  }

  public void selectTab(AbstractButton tab, String title) {
    tab.setSelected(true);
    cardLayout.show(contentsPanel, title);
    tabPanel.scrollRectToVisible(tab.getBounds());
  }

  public JScrollPane getTabArea() {
    return tabArea;
  }
}

class DropdownButton extends JButton {
  private transient MouseListener handler;

  protected DropdownButton(String text) {
    super(text);
  }

  @Override public void updateUI() {
    removeMouseListener(handler);
    super.updateUI();
    setFocusable(false);
    setContentAreaFilled(false);
    setFocusPainted(false);
    setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
    handler = new MouseAdapter() {
      @Override public void mouseEntered(MouseEvent e) {
        setContentAreaFilled(true);
      }

      @Override public void mouseExited(MouseEvent e) {
        setContentAreaFilled(false);
      }
    };
    addMouseListener(handler);
  }

  @Override public float getAlignmentY() {
    return TOP_ALIGNMENT;
  }

  // Show the popup menu right-aligned just below this button
  public void showPopup(JPopupMenu popup) {
    int x = getX() + getWidth() - popup.getPreferredSize().width - 1;
    int y = getY() + getHeight();
    popup.show(getParent(), x, y);
  }
}

class CardDropdownButton extends DropdownButton {
  private final CardLayoutTabbedPane tabs;
  private transient ActionListener popupListener;

  protected CardDropdownButton(String text, CardLayoutTabbedPane tabs) {
    super(text);
    this.tabs = tabs;
  }

  @Override public void updateUI() {
    removeActionListener(popupListener);
    super.updateUI();
    popupListener = e -> showPopup(createHiddenTabsPopup());
    addActionListener(popupListener);
  }

  private JPopupMenu createHiddenTabsPopup() {
    JPopupMenu popup = new JPopupMenu();
    // The tab panel is the view of the viewport, so the tab bounds and
    // the view rectangle share the same coordinate system
    Rectangle viewRect = tabs.getTabArea().getViewport().getViewRect();
    for (Component c : tabs.getTabPanel().getComponents()) {
      if (c instanceof AbstractButton && !viewRect.contains(c.getBounds())) {
        popup.add(createHiddenTabMenuItem((AbstractButton) c));
      }
    }
    return popup;
  }

  private JMenuItem createHiddenTabMenuItem(AbstractButton tab) {
    Component c = tab.getComponent(0);
    String title = c instanceof JLabel ? ((JLabel) c).getText() : "";
    JMenuItem item = new JRadioButtonMenuItem(title);
    item.addActionListener(e -> tabs.selectTab(tab, title));
    return item;
  }
}

class ScrollableTabArea extends JScrollPane {
  public static final int TAB_AREA_SIZE = 28;

  protected ScrollableTabArea(Component view) {
    super(view);
  }

  @Override public boolean isOptimizedDrawingEnabled() {
    return false; // JScrollBar is overlap
  }

  @Override public void updateUI() {
    super.updateUI();
    EventQueue.invokeLater(() -> {
      getVerticalScrollBar().setUI(new OverlappedScrollBarUI());
      getHorizontalScrollBar().setUI(new OverlappedScrollBarUI());
      setLayout(new OverlapScrollPaneLayout());
      setComponentZOrder(getVerticalScrollBar(), 0);
      setComponentZOrder(getHorizontalScrollBar(), 1);
      setComponentZOrder(getViewport(), 2);
    });
    setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_NEVER);
    setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_ALWAYS);
    getVerticalScrollBar().setOpaque(false);
    getHorizontalScrollBar().setOpaque(false);
    setBackground(Color.DARK_GRAY);
    setViewportBorder(BorderFactory.createEmptyBorder());
    setBorder(BorderFactory.createEmptyBorder());
  }

  @Override public Dimension getPreferredSize() {
    Dimension d = super.getPreferredSize();
    d.height = TAB_AREA_SIZE;
    return d;
  }
}

class TabButton extends JToggleButton {
  private static final Border EMPTY_BORDER = BorderFactory.createEmptyBorder(2, 4, 4, 4);
  private static final Border SELECTED_BORDER = BorderFactory.createCompoundBorder(
      BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(0xFA_00_AA_FF, true)),
      BorderFactory.createEmptyBorder(2, 4, 1, 4));
  private static final Color PRESSED_COLOR = new Color(32, 32, 32);
  private static final Color SELECTED_COLOR = new Color(48, 32, 32);
  private static final Color ROLLOVER_COLOR = new Color(48, 48, 48);

  protected TabButton() {
    super();
    setLayout(new BorderLayout());
  }

  @Override public void updateUI() {
    super.updateUI();
    setBorder(EMPTY_BORDER);
    setContentAreaFilled(false);
    setFocusPainted(false);
    setOpaque(true);
  }

  @Override public final void setLayout(LayoutManager mgr) {
    super.setLayout(mgr);
  }

  @Override public Dimension getPreferredSize() {
    Dimension d = super.getPreferredSize();
    d.height = ScrollableTabArea.TAB_AREA_SIZE;
    return d;
  }

  @Override protected void fireStateChanged() {
    ButtonModel model = getModel();
    if (model.isEnabled()) {
      if (model.isPressed() || model.isArmed()) {
        setBackground(PRESSED_COLOR);
        setBorder(SELECTED_BORDER);
      } else if (model.isSelected()) {
        setBackground(SELECTED_COLOR);
        setBorder(SELECTED_BORDER);
      } else if (isRolloverEnabled() && model.isRollover()) {
        setBackground(ROLLOVER_COLOR);
        setBorder(EMPTY_BORDER);
      } else {
        setBackground(Color.GRAY);
        setBorder(EMPTY_BORDER);
      }
    } else {
      setBackground(Color.GRAY);
      setBorder(EMPTY_BORDER);
    }
    super.fireStateChanged();
  }
}

class CloseTabIcon implements Icon {
  private final Color color;

  protected CloseTabIcon(Color color) {
    this.color = color;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.translate(x, y);
    g2.setPaint(color);
    g2.drawLine(3, 3, 9, 9);
    g2.drawLine(9, 3, 3, 9);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 12;
  }

  @Override public int getIconHeight() {
    return 12;
  }
}

class ColorIcon implements Icon {
  private final Color color;

  protected ColorIcon(Color color) {
    this.color = color;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.translate(x, y);
    g2.setPaint(color);
    g2.fillOval(1, 1, getIconWidth() - 2, getIconHeight() - 2);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 16;
  }

  @Override public int getIconHeight() {
    return 16;
  }
}

class OverlapScrollPaneLayout extends ScrollPaneLayout {
  private static final int BAR_SIZE = 5;

  @Override public void layoutContainer(Container parent) {
    if (parent instanceof JScrollPane) {
      JScrollPane scrollPane = (JScrollPane) parent;
      Rectangle availR = SwingUtilities.calculateInnerArea(scrollPane, null);

      if (Objects.nonNull(colHead) && colHead.isVisible()) {
        int colHeadHeight = Math.min(availR.height, colHead.getPreferredSize().height);
        colHead.setBounds(availR.x, availR.y, availR.width, colHeadHeight);
        availR.y += colHeadHeight;
        availR.height -= colHeadHeight;
      }

      Optional.ofNullable(viewport).ifPresent(v -> v.setBounds(availR));

      Optional.ofNullable(vsb).ifPresent(sb -> {
        sb.setLocation(availR.x + availR.width - BAR_SIZE, availR.y);
        sb.setSize(BAR_SIZE, availR.height - BAR_SIZE);
        // sb.setVisible(true);
      });

      Optional.ofNullable(hsb).ifPresent(sb -> {
        sb.setLocation(availR.x, availR.y + availR.height - BAR_SIZE);
        sb.setSize(availR.width, BAR_SIZE);
        // sb.setVisible(true);
      });
    }
  }
}

class InvisibleButton extends JButton {
  private static final Dimension ZERO_SIZE = new Dimension();

  @Override public Dimension getPreferredSize() {
    return ZERO_SIZE;
  }
}

class OverlappedScrollBarUI extends BasicScrollBarUI {
  private static final Color DEFAULT_COLOR = new Color(0xAA_16_32_64, true);
  // private static final Color DRAGGING_COLOR = new Color(0xFA_FA_FA_FA, true);

  @Override protected JButton createDecreaseButton(int orientation) {
    return new InvisibleButton();
  }

  @Override protected JButton createIncreaseButton(int orientation) {
    return new InvisibleButton();
  }

  @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
    // Graphics2D g2 = (Graphics2D) g.create();
    // g2.setPaint(new Color(100, 100, 100, 100));
    // g2.fillRect(r.x, r.y, r.width - 1, r.height - 1);
    // g2.dispose();
  }

  @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
    if (c.isEnabled() && !r.isEmpty()) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setPaint(DEFAULT_COLOR);
      g2.fillRect(r.x, r.y, r.width - 1, r.height - 1);
      g2.dispose();
    }
  }
}

class HorizontalScrollLayerUI extends LayerUI<JScrollPane> {
  private boolean isDragging;

  @Override public void installUI(JComponent c) {
    super.installUI(c);
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(AWTEvent.MOUSE_EVENT_MASK
          | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK);
    }
  }

  @Override public void uninstallUI(JComponent c) {
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(0);
    }
    super.uninstallUI(c);
  }

  @Override protected void processMouseEvent(MouseEvent e, JLayer<? extends JScrollPane> l) {
    JScrollBar hsb = l.getView().getHorizontalScrollBar();
    switch (e.getID()) {
      case MouseEvent.MOUSE_ENTERED:
        hsb.setVisible(true);
        break;
      case MouseEvent.MOUSE_EXITED:
        if (!isDragging) {
          hsb.setVisible(false);
        }
        break;
      case MouseEvent.MOUSE_RELEASED:
        if (isDragging) {
          isDragging = false;
          hsb.setVisible(false);
        }
        break;
      default:
        break;
    }
  }

  @Override protected void processMouseMotionEvent(MouseEvent e, JLayer<? extends JScrollPane> l) {
    if (e.getID() == MouseEvent.MOUSE_DRAGGED) {
      isDragging = true;
    }
  }

  @Override protected void processMouseWheelEvent(MouseWheelEvent e, JLayer<? extends JScrollPane> l) {
    JScrollPane scroll = l.getView();
    JScrollBar hsb = scroll.getHorizontalScrollBar();
    JViewport viewport = scroll.getViewport();
    Rectangle rect = viewport.getViewRect();
    rect.translate(hsb.getBlockIncrement() * e.getWheelRotation(), 0);
    JComponent v = (JComponent) SwingUtilities.getUnwrappedView(viewport);
    v.scrollRectToVisible(rect);
  }
}

class ClippedTitleTabbedPane extends JTabbedPane {
  private static final int MAX_TAB_WIDTH = 80;

  protected ClippedTitleTabbedPane() {
    super();
  }

  // protected ClippedTitleTabbedPane(int tabPlacement) {
  //   super(tabPlacement);
  // }

  @Override public void doLayout() {
    int tabCount = getTabCount();
    if (tabCount > 0 && isVisible()) {
      Insets tabAreaIns = TabbedPaneUtils.getTabAreaInsets(this);
      Insets i = getInsets();
      int areaWidth = getWidth() - tabAreaIns.left - tabAreaIns.right - i.left - i.right;
      int tabPlacement = getTabPlacement();
      boolean isTopBottom = tabPlacement == TOP || tabPlacement == BOTTOM;
      int tabWidth = isTopBottom ? areaWidth / tabCount : areaWidth / 4;
      int gap = isTopBottom ? areaWidth - tabWidth * tabCount : 0;
      if (tabWidth > MAX_TAB_WIDTH) {
        tabWidth = MAX_TAB_WIDTH;
        gap = 0;
      }
      Insets tabIns = TabbedPaneUtils.getTabInsets(this);
      // This 3 is the magic number defined in BasicTabbedPaneUI#calculateTabWidth(...)
      tabWidth -= tabIns.left + tabIns.right + 3;
      updateAllTabWidths(tabWidth, gap);
    }
    super.doLayout();
  }

  @Override public void insertTab(String title, Icon icon, Component component, String tip, int index) {
    super.insertTab(title, icon, component, Objects.toString(tip, title), index);
    setTabComponentAt(index, new JLabel(title, icon, CENTER));
  }

  private void updateAllTabWidths(int tabWidth, int gap) {
    for (int i = 0; i < getTabCount(); i++) {
      Component c = getTabComponentAt(i);
      if (c instanceof JComponent) {
        JComponent tab = (JComponent) c;
        Dimension d = tab.getPreferredSize();
        d.width = i < gap ? tabWidth + 1 : tabWidth;
        tab.setPreferredSize(d);
      }
    }
  }
}

class ColorIconTab {
  private final String title;
  private final Icon icon;
  private final Component component;

  protected ColorIconTab(String title, Color color, Component component) {
    this.title = title;
    this.icon = new ColorIcon(color);
    this.component = component;
  }

  public String getTitle() {
    return title;
  }

  public Icon getIcon() {
    return icon;
  }

  public Component getComponent() {
    return component;
  }
}

final class TabbedPaneUtils {
  private TabbedPaneUtils() {
    /* Singleton */
  }

  public static List<ColorIconTab> createIconTabs() {
    return Arrays.asList(
        new ColorIconTab("1:JTree", Color.RED, new JScrollPane(new JTree())),
        new ColorIconTab("2:JTable", Color.GREEN, new JScrollPane(new JTable(10, 3))),
        new ColorIconTab("3:JTextArea", Color.BLUE, new JScrollPane(new JTextArea())),
        new ColorIconTab("4:JButton", Color.CYAN, new JButton("JButton")),
        new ColorIconTab("5:JCheckBox", Color.ORANGE, new JCheckBox("JCheckBox")),
        new ColorIconTab("6:JRadioButton", Color.PINK, new JRadioButton("JRadioButton")),
        new ColorIconTab("7:JSplitPane", Color.YELLOW, new JSplitPane()));
  }

  public static Insets getSynthInsets(JTabbedPane tabs, Region region) {
    SynthStyle style = SynthLookAndFeel.getStyle(tabs, region);
    SynthContext context = new SynthContext(tabs, region, style, SynthConstants.ENABLED);
    return style.getInsets(context, null);
  }

  public static Insets getTabInsets(JTabbedPane tabs) {
    return Optional.ofNullable(UIManager.getInsets("TabbedPane.tabInsets"))
        .orElseGet(() -> getSynthInsets(tabs, Region.TABBED_PANE_TAB));
  }

  public static Insets getTabAreaInsets(JTabbedPane tabs) {
    return Optional.ofNullable(UIManager.getInsets("TabbedPane.tabAreaInsets"))
        .orElseGet(() -> getSynthInsets(tabs, Region.TABBED_PANE_TAB_AREA));
  }
}
