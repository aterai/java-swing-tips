// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.UIResource;

public final class MainPanel extends JPanel {
  private final JPanel panel = new JPanel(new GridBagLayout());
  private final JCheckBox check = new JCheckBox("color");

  private MainPanel() {
    super(new BorderLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
    check.setOpaque(false);
    check.addActionListener(e -> updateComboBoxes());
    updateComboBoxes();

    JMenuBar menuBar = new JMenuBar();
    menuBar.add(LookAndFeelUtils.createLookAndFeelMenu());
    menuBar.add(Box.createHorizontalStrut(2));
    menuBar.add(check);
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(menuBar));

    JScrollPane scroll = new JScrollPane(panel);
    scroll.setBorder(BorderFactory.createEmptyBorder());
    add(scroll);
    setPreferredSize(new Dimension(320, 240));
  }

  @Override public void updateUI() {
    super.updateUI();
    // Switching the LookAndFeel replaces the default editor (a UIResource) of
    // each JComboBox, so the paddings set on the editors are lost.
    // Recreate the JComboBoxes after the whole component tree has been updated.
    EventQueue.invokeLater(this::updateComboBoxes);
  }

  private void updateComboBoxes() {
    layoutComboBoxPanel(panel, initComboBoxes(check.isSelected()));
  }

  private static void layoutComboBoxPanel(JPanel p, List<JComboBox<?>> list) {
    p.removeAll();
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 0);
    c.anchor = GridBagConstraints.LINE_END;
    for (int i = 0; i < list.size(); i++) {
      c.gridx = 0;
      c.weightx = 0d;
      c.fill = GridBagConstraints.NONE;
      p.add(createLabel(i), c);
      c.gridx = 1;
      c.weightx = 1d;
      c.fill = GridBagConstraints.HORIZONTAL;
      p.add(list.get(i), c);
    }
    p.revalidate();
    p.repaint();
  }

  private static Component createLabel(int num) {
    return new JLabel(num + ":");
  }

  private static List<JComboBox<?>> initComboBoxes(boolean isColor) {
    List<JComboBox<?>> list = createComboBoxes();

    // ---- 0 ----
    JComboBox<?> cb0 = list.get(0);
    cb0.setEditable(false);
    cb0.setToolTipText("cb.setEditable(false)");

    // ---- 1 ----
    JComboBox<?> cb1 = list.get(1);
    // cb1.setEditable(true);
    JTextField ed1 = (JTextField) cb1.getEditor().getEditorComponent();
    ed1.setBorder(BorderFactory.createCompoundBorder(ed1.getBorder(), getPaddingBorder(isColor)));
    cb1.setToolTipText("ed.setBorder(BorderFactory.createCompoundBorder(ed.getBorder(), pad))");

    // ---- 2 ----
    JComboBox<?> cb2 = list.get(2);
    // cb2.setEditable(true);
    JTextField ed2 = (JTextField) cb2.getEditor().getEditorComponent();
    ed2.setBorder(getPaddingBorder(isColor));
    cb2.setToolTipText("ed.setBorder(pad)");

    // ---- 3 ----
    JComboBox<?> cb3 = list.get(3);
    // cb3.setEditable(true);
    JTextField ed3 = (JTextField) cb3.getEditor().getEditorComponent();
    Insets insets = ed3.getInsets();
    ed3.setMargin(new Insets(insets.top, insets.left + 5, insets.bottom, insets.right));
    cb3.setToolTipText("i = ed.getInsets(); ed.setMargin(new Insets(i.top, i.left + 5, ...))");

    // ---- 4 ----
    JComboBox<?> cb4 = list.get(4);
    // cb4.setEditable(true);
    JTextField ed4 = (JTextField) cb4.getEditor().getEditorComponent();
    Insets margin = ed4.getMargin();
    ed4.setMargin(new Insets(margin.top, margin.left + 5, margin.bottom, margin.right));
    cb4.setToolTipText("m = ed.getMargin(); ed.setMargin(new Insets(m.top, m.left + 5, ...))");

    // ---- 5 ----
    JComboBox<?> cb5 = list.get(5);
    // cb5.setEditable(true);
    cb5.setBorder(BorderFactory.createCompoundBorder(cb5.getBorder(), getPaddingBorder(isColor)));
    cb5.setToolTipText("cb.setBorder(BorderFactory.createCompoundBorder(cb.getBorder(), pad))");

    // ---- 6 ----
    JComboBox<?> cb6 = list.get(6);
    // cb6.setEditable(true);
    cb6.setBorder(BorderFactory.createCompoundBorder(getPaddingBorder(isColor), cb6.getBorder()));
    cb6.setToolTipText("cb.setBorder(BorderFactory.createCompoundBorder(pad, cb.getBorder()))");

    initColor(isColor, list);
    return list;
  }

  private static void initColor(boolean isColor, List<JComboBox<?>> list) {
    if (isColor) {
      Color c = new Color(.8f, 1f, .8f);
      for (JComboBox<?> cb : list) {
        cb.setOpaque(true);
        cb.setBackground(c);
        JTextField editor = (JTextField) cb.getEditor().getEditorComponent();
        editor.setOpaque(true);
        editor.setBackground(c);
      }
    }
  }

  private static Border getPaddingBorder(boolean isColor) {
    return isColor
        ? BorderFactory.createMatteBorder(0, 5, 0, 0, new Color(1f, .8f, .8f, .5f))
        : BorderFactory.createEmptyBorder(0, 5, 0, 0);
  }

  private static List<JComboBox<?>> createComboBoxes() {
    List<JComboBox<?>> list = new ArrayList<>();
    for (int i = 0; i < 7; i++) {
      list.add(createComboBox());
    }
    return list;
  }

  private static JComboBox<String> createComboBox() {
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    model.addElement("11111111111111111111111111111");
    model.addElement("222222222222");
    model.addElement("3333333333");
    model.addElement("444444");
    model.addElement("555");

    JComboBox<String> combo = new JComboBox<String>(model) {
      @Override public void updateUI() {
        // A border that is not a UIResource (e.g. a CompoundBorder wrapping
        // the SynthBorder of NimbusLookAndFeel) is not replaced by the new UI.
        if (!(getBorder() instanceof UIResource)) {
          setBorder(null);
        }
        setRenderer(null);
        super.updateUI();
        ListCellRenderer<? super String> renderer = getRenderer();
        setRenderer((list, value, index, isSelected, cellHasFocus) -> {
          Component c = renderer.getListCellRendererComponent(
              list, value, index, isSelected, cellHasFocus);
          if (c instanceof JComponent) {
            ((JComponent) c).setBorder(getPaddingBorder(false));
          }
          return c;
        });
      }
    };
    combo.setEditable(true);
    return combo;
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
