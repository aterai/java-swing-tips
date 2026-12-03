// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.BorderUIResource;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JComponent tree = new JTree();
    tree.setComponentPopupMenu(createPopupMenu());
    add(new JScrollPane(tree));
    setPreferredSize(new Dimension(320, 240));
  }

  // @Override public void updateUI() {
  //   super.updateUI();
  //   if (Objects.nonNull(tree) && System.getProperty("java.version").startsWith("1.6.0")) {
  //     System.out.println("???: 1.6.0_xx bug??? remake JPopupMenu");
  //     tree.setComponentPopupMenu(createPopupMenu());
  //   }
  // }

  private static JPopupMenu createPopupMenu() {
    JPopupMenu popup = new TranslucentPopupMenu();
    popup.add("Undo");
    popup.add("Redo");
    popup.addSeparator();
    popup.add("Cut");
    popup.add("Copy");
    popup.add("Paste");
    popup.add("Delete");
    return popup;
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

final class TranslucentPopupMenu extends JPopupMenu {
  private static final Color ALPHA_ZERO = new Color(0x0, true);
  private static final Paint POPUP_BACK = new Color(0xC8_FA_FA_FA, true);
  private static final Paint POPUP_LEFT = new Color(0xC8_E6_E6_E6, true);
  private static final int LEFT_WIDTH = 24;

  @Override public boolean isOpaque() {
    return false;
  }

  @Override public void updateUI() {
    super.updateUI();
    if (Objects.isNull(UIManager.getBorder("PopupMenu.border"))) {
      setBorder(new BorderUIResource(BorderFactory.createLineBorder(Color.GRAY)));
    }
  }

  // JPopupMenu#addSeparator() calls add(Component), so the component must be
  // actually added here, otherwise the separator is silently dropped.
  @Override public Component add(Component c) {
    if (c instanceof JComponent) {
      ((JComponent) c).setOpaque(false);
    }
    return super.add(c);
  }

  @Override public JMenuItem add(JMenuItem menuItem) {
    menuItem.setOpaque(false);
    // menuItem.setBackground(ALPHA_ZERO);
    return super.add(menuItem);
  }

  @Override public void show(Component c, int x, int y) {
    EventQueue.invokeLater(() -> {
      Container p = getTopLevelAncestor();
      // Heavy weight
      if (p instanceof JWindow && isTranslucencyCapable((JWindow) p)) {
        p.setBackground(ALPHA_ZERO);
      }
    });
    // // Java 1.6.0:
    // EventQueue.invokeLater(() -> {
    //   Container p = getTopLevelAncestor();
    //   if (p instanceof JWindow && isTranslucencyCapable((JWindow) p)) {
    //     JWindow w = (JWindow) p;
    //     w.dispose();
    //     if (AWTUtilities.isWindowOpaque(w)) {
    //       AWTUtilities.setWindowOpaque(w, false);
    //     }
    //     w.setVisible(true);
    //   }
    // });
    super.show(c, x, y);
  }

  @Override protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setPaint(POPUP_LEFT);
    g2.fillRect(0, 0, LEFT_WIDTH, getHeight());
    g2.setPaint(POPUP_BACK);
    g2.fillRect(LEFT_WIDTH, 0, getWidth() - LEFT_WIDTH, getHeight());
    g2.dispose();
    // super.paintComponent(g);
  }

  private static boolean isTranslucencyCapable(JWindow window) {
    GraphicsConfiguration gc = window.getGraphicsConfiguration();
    boolean isPopupType = window.getType() == Window.Type.POPUP;
    return isPopupType && gc != null && gc.isTranslucencyCapable();
  }
}
