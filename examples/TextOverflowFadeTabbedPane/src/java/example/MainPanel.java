// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.synth.Region;
import javax.swing.plaf.synth.SynthConstants;
import javax.swing.plaf.synth.SynthContext;
import javax.swing.plaf.synth.SynthLookAndFeel;
import javax.swing.plaf.synth.SynthStyle;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    List<? extends JTabbedPane> list = Arrays.asList(
        createTestTabbedPane(new ClippedTitleTabbedPane()),
        createTestTabbedPane(new TextOverflowFadeTabbedPane()));

    JPanel p = new JPanel(new GridLayout(list.size(), 1));
    list.forEach(p::add);

    JCheckBox check = new JCheckBox("LEFT");
    check.addActionListener(e -> {
      boolean b = ((JCheckBox) e.getSource()).isSelected();
      list.forEach(t -> t.setTabPlacement(b ? SwingConstants.LEFT : SwingConstants.TOP));
    });

    add(check, BorderLayout.NORTH);
    add(p);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JTabbedPane createTestTabbedPane(JTabbedPane jtp) {
    jtp.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
    jtp.addTab("1111111111111111111", new ColorIcon(Color.RED), new JScrollPane(new JTree()));
    jtp.addTab("2", new ColorIcon(Color.GREEN), new JLabel("666666666"));
    jtp.addTab("33333333333333", new ColorIcon(Color.BLUE), new JScrollPane(new JTree()));
    jtp.addTab("444444444444444", new ColorIcon(Color.ORANGE), new JLabel("7777777777"));
    jtp.addTab("55555555555555555555555555555555", new ColorIcon(Color.CYAN), new JLabel("8"));
    return jtp;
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
    frame.setMinimumSize(new Dimension(256, 200));
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

class ClippedTitleTabbedPane extends JTabbedPane {
  protected ClippedTitleTabbedPane() {
    super();
  }

  // protected ClippedTitleTabbedPane(int tabPlacement) {
  //   super(tabPlacement);
  // }

  private Insets getSynthInsets(Region region) {
    SynthStyle style = SynthLookAndFeel.getStyle(this, region);
    SynthContext ctx = new SynthContext(this, region, style, SynthConstants.ENABLED);
    return style.getInsets(ctx, null);
  }

  private Insets getTabInsets() {
    return Optional.ofNullable(UIManager.getInsets("TabbedPane.tabInsets"))
        .orElseGet(() -> getSynthInsets(Region.TABBED_PANE_TAB));
  }

  private Insets getTabAreaInsets() {
    return Optional.ofNullable(UIManager.getInsets("TabbedPane.tabAreaInsets"))
        .orElseGet(() -> getSynthInsets(Region.TABBED_PANE_TAB_AREA));
  }

  @Override public void doLayout() {
    int tabCount = getTabCount();
    if (tabCount > 0 && isVisible()) {
      Insets tabAreaIns = getTabAreaInsets();
      Insets i = getInsets();
      int areaWidth = getWidth() - tabAreaIns.left - tabAreaIns.right - i.left - i.right;
      int tabPlacement = getTabPlacement();
      boolean isTopBottom = tabPlacement == TOP || tabPlacement == BOTTOM;
      int tabWidth = isTopBottom ? areaWidth / tabCount : areaWidth / 4;
      int gap = isTopBottom ? areaWidth - tabWidth * tabCount : 0;
      Insets tabIns = getTabInsets();
      // This 3 is the magic number defined in BasicTabbedPaneUI#calculateTabWidth(...)
      tabWidth -= tabIns.left + tabIns.right + 3;
      updateAllTabWidths(tabWidth, gap);
    }
    super.doLayout();
  }

  @Override public void insertTab(String title, Icon icon, Component component, String tip, int index) {
    super.insertTab(title, icon, component, Objects.toString(tip, title), index);
    setTabComponentAt(index, new JLabel(title, icon, LEADING));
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

class TextOverflowFadeTabbedPane extends ClippedTitleTabbedPane {
  protected TextOverflowFadeTabbedPane() {
    super();
  }

  @Override public void insertTab(String title, Icon icon, Component component, String tip, int index) {
    // The super class already falls back to the title when the tip is null
    super.insertTab(title, icon, component, tip, index);
    // TextOverflowFadeLabel only paints the text, so the icon is shown by a separate JLabel
    JPanel p = new JPanel(new BorderLayout(2, 0));
    p.setOpaque(false);
    p.add(new JLabel(icon), BorderLayout.WEST);
    p.add(new TextOverflowFadeLabel(title));
    setTabComponentAt(index, p);
  }
}

class TextOverflowFadeLabel extends JLabel {
  private static final int LENGTH = 20;

  protected TextOverflowFadeLabel(String text) {
    super(text);
  }

  @Override protected void paintComponent(Graphics g) {
    String text = getText();
    if (text == null || text.isEmpty()) {
      // TextLayout throws IllegalArgumentException for an empty string
      super.paintComponent(g);
      return;
    }
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setFont(g.getFont());
    g2.setPaint(getForeground());

    FontRenderContext frc = g2.getFontRenderContext();
    TextLayout tl = new TextLayout(text, getFont(), frc);
    int baseline = getBaseline(getWidth(), getHeight());
    Rectangle r = SwingUtilities.calculateInnerArea(this, null);
    r.width -= LENGTH;
    int textX = r.x;
    g2.setClip(r);
    tl.draw(g2, textX, baseline);

    // The fade-out area starts at the right edge of the opaque area (not at x = width)
    int fadeX = r.x + r.width;
    r.width = 1;
    for (int i = 0; i < LENGTH; i++) {
      r.x = fadeX + i;
      float alpha = Math.max(0f, 1f - (i + 1) / (float) LENGTH);
      g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
      g2.setClip(r);
      tl.draw(g2, textX, baseline);
    }
    g2.dispose();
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
    g2.fillRect(1, 2, getIconWidth() - 2, getIconHeight() - 2);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 16;
  }

  @Override public int getIconHeight() {
    return 16;
  }
}
