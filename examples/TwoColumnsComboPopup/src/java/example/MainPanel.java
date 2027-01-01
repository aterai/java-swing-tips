// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.accessibility.Accessible;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.ComboPopup;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super();
    add(new JComboBox<>(createModel()));
    add(new TwoColumnsComboBox<>(createModel()));

    JMenuBar mb = new JMenuBar();
    mb.add(LookAndFeelUtils.createLookAndFeelMenu());
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(mb));
    setPreferredSize(new Dimension(320, 240));
  }

  private static ComboBoxModel<String> createModel() {
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    model.addElement("111");
    model.addElement("2222");
    model.addElement("3");
    model.addElement("44444");
    model.addElement("55555");
    model.addElement("66");
    model.addElement("777");
    model.addElement("8");
    model.addElement("9999");
    return model;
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

class TwoColumnsComboBox<E> extends JComboBox<E> {
  private static final int COLUMN_COUNT = 2;
  private static final int MIN_WIDTH = 120;

  protected TwoColumnsComboBox(ComboBoxModel<E> model) {
    super(model);
  }

  @Override public Dimension getPreferredSize() {
    // The insets and the arrow button are already included in the super size
    Dimension d = super.getPreferredSize();
    d.width = Math.max(MIN_WIDTH, d.width);
    return d;
  }

  @Override public void updateUI() {
    super.updateUI();
    // The LookAndFeel creates a new popup list each time
    Accessible o = getAccessibleContext().getAccessibleChild(0);
    if (o instanceof ComboPopup) {
      JList<?> list = ((ComboPopup) o).getList();
      list.setLayoutOrientation(JList.VERTICAL_WRAP);
      Border b = BorderFactory.createCompoundBorder(
          list.getBorder(), new ColumnRulesBorder());
      list.setBorder(b);
      initCellWidth(list);
    }
  }

  // Fit the columns to the viewport, because its width depends on the LookAndFeel,
  // and a list wider than the viewport scrolls horizontally
  private static void initCellWidth(JList<?> list) {
    Container c = SwingUtilities.getAncestorOfClass(JViewport.class, list);
    if (c instanceof JViewport) {
      JViewport viewport = (JViewport) c;
      viewport.addChangeListener(
          e -> list.setFixedCellWidth(viewport.getWidth() / COLUMN_COUNT));
    }
  }

  // Called just before the popup size is calculated
  @Override public void firePopupMenuWillBecomeVisible() {
    int rowCount = (getItemCount() + COLUMN_COUNT - 1) / COLUMN_COUNT;
    setMaximumRowCount(rowCount);
    Accessible o = getAccessibleContext().getAccessibleChild(0);
    if (o instanceof ComboPopup) {
      ((ComboPopup) o).getList().setVisibleRowCount(rowCount);
    }
    super.firePopupMenuWillBecomeVisible();
  }
}

class ColumnRulesBorder implements Border {
  private final JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
  private final Container renderer = new JPanel();

  @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    int sw = separator.getPreferredSize().width;
    int sx = x + (width - sw) / 2;
    SwingUtilities.paintComponent(g, separator, renderer, sx, y, sw, height);
  }

  @Override public Insets getBorderInsets(Component c) {
    return new Insets(0, 0, 0, 0);
  }

  @Override public boolean isBorderOpaque() {
    return false;
  }
}

// @see SwingSet3/src/com/sun/swingset3/SwingSet3.java
final class LookAndFeelUtils {
  private static String lookAndFeel = UIManager.getLookAndFeel().getClass().getName();

  private LookAndFeelUtils() {
    /* Singleton */
  }

  public static JMenu createLookAndFeelMenu() {
    JMenu menu = new JMenu("LookAndFeel");
    ButtonGroup buttonGroup = new ButtonGroup();
    for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
      AbstractButton b = createButton(info);
      initLookAndFeelAction(info, b);
      menu.add(b);
      buttonGroup.add(b);
    }
    return menu;
  }

  private static AbstractButton createButton(UIManager.LookAndFeelInfo info) {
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
