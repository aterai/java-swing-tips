// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTabbedPane tabbedPane = new JTabbedPane();
    tabbedPane.addTab("SpringLayout", createSpringLayoutPanel());
    tabbedPane.addTab("Custom BorderLayout", createBorderLayoutPanel());
    add(tabbedPane);
    setPreferredSize(new Dimension(320, 240));
  }

  private static <E> void move(JList<E> from, JList<E> to) {
    List<E> selectedValues = from.getSelectedValuesList();
    if (!selectedValues.isEmpty()) {
      DefaultListModel<E> toModel = (DefaultListModel<E>) to.getModel();
      selectedValues.forEach(toModel::addElement);
      // Replacing the model is faster than removing many items one by one
      ListModel<E> fromModel = from.getModel();
      DefaultListModel<E> model = new DefaultListModel<>();
      IntStream.range(0, fromModel.getSize())
          .filter(i -> !from.isSelectedIndex(i))
          .mapToObj(fromModel::getElementAt)
          .forEach(model::addElement);
      from.setModel(model);
    }
  }

  private static <E> JList<E> createList(ListModel<E> model) {
    JList<E> list = new JList<>(model);
    JPopupMenu popup = new JPopupMenu();
    popup.add("reverse").addActionListener(e -> {
      ListSelectionModel sm = list.getSelectionModel();
      for (int i = 0; i < list.getModel().getSize(); i++) {
        if (sm.isSelectedIndex(i)) {
          sm.removeSelectionInterval(i, i);
        } else {
          sm.addSelectionInterval(i, i);
        }
      }
    });
    list.setComponentPopupMenu(popup);
    return list;
  }

  private static JScrollPane createScrollPane(Component view) {
    JScrollPane scroll = new JScrollPane(view);
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    return scroll;
  }

  private static JButton createButton(String title) {
    JButton button = new JButton(title);
    button.setFocusable(false);
    button.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
    return button;
  }

  private static <E> Component createCenterBox(JList<E> leftList, JList<E> rightList) {
    JButton button1 = createButton(">");
    button1.addActionListener(e -> move(leftList, rightList));

    JButton button2 = createButton("<");
    button2.addActionListener(e -> move(rightList, leftList));

    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
    box.add(Box.createVerticalGlue());
    box.add(button1);
    box.add(Box.createVerticalStrut(20));
    box.add(button2);
    box.add(Box.createVerticalGlue());
    return box;
  }

  private static Component createSpringLayoutPanel() {
    JList<String> leftList = createList(createModel());
    JScrollPane lsp = createScrollPane(leftList);
    JList<String> rightList = createList(new DefaultListModel<>());
    JScrollPane rsp = createScrollPane(rightList);

    Component box = createCenterBox(leftList, rightList);

    SpringLayout layout = new SpringLayout();
    JPanel panel = new JPanel(layout);
    panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

    SpringLayout.Constraints centerConstraints = layout.getConstraints(box);
    centerConstraints.setWidth(Spring.constant(box.getPreferredSize().width));

    SpringLayout.Constraints leftConstraints = layout.getConstraints(lsp);
    SpringLayout.Constraints rightConstraints = layout.getConstraints(rsp);

    Spring width = Spring.max(
        leftConstraints.getWidth(), rightConstraints.getWidth());
    leftConstraints.setWidth(width);
    rightConstraints.setWidth(width);

    panel.add(lsp, leftConstraints);
    panel.add(box, centerConstraints);
    panel.add(rsp, rightConstraints);

    // TEST1:
    // Spring height = Spring.max(leftConstraints.getHeight(), rightConstraints.getHeight());
    Spring height = layout.getConstraint(SpringLayout.HEIGHT, panel);
    leftConstraints.setHeight(height);
    rightConstraints.setHeight(height);
    centerConstraints.setHeight(height);

    centerConstraints.setConstraint(
        SpringLayout.WEST, leftConstraints.getConstraint(SpringLayout.EAST));
    rightConstraints.setConstraint(
        SpringLayout.WEST, centerConstraints.getConstraint(SpringLayout.EAST));

    layout.putConstraint(SpringLayout.EAST, panel, 0, SpringLayout.EAST, rsp);
    // TEST1:
    // layout.putConstraint(SpringLayout.SOUTH, panel, 0, SpringLayout.SOUTH, rsp);

    return panel;
  }

  private static Component createBorderLayoutPanel() {
    JList<String> leftList = createList(createModel());
    JScrollPane lsp = createScrollPane(leftList);
    JList<String> rightList = createList(new DefaultListModel<>());
    JScrollPane rsp = createScrollPane(rightList);

    Component box = createCenterBox(leftList, rightList);

    JPanel panel = new JPanel(new ThreeColumnLayout(0, 0));
    panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    panel.add(lsp, BorderLayout.WEST);
    panel.add(box, BorderLayout.CENTER);
    panel.add(rsp, BorderLayout.EAST);
    return panel;
  }

  private static ListModel<String> createModel() {
    DefaultListModel<String> model = new DefaultListModel<>();
    model.addElement("loooooooooooooooooooooooooooooooooooong");
    IntStream.range(0, 5000).mapToObj(Objects::toString).forEach(model::addElement);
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

class ThreeColumnLayout extends BorderLayout {
  protected ThreeColumnLayout(int hgap, int vgap) {
    super(hgap, vgap);
  }

  @SuppressWarnings("PMD.AvoidSynchronizedStatement")
  @Override public void layoutContainer(Container target) {
    synchronized (target.getTreeLock()) {
      Rectangle r = SwingUtilities.calculateInnerArea((JComponent) target, null);
      int sideWidth = r.width;
      Component center = getLayoutComponent(CENTER);
      if (Objects.nonNull(center)) {
        int centerWidth = center.getPreferredSize().width;
        int hgap = getHgap();
        sideWidth = Math.max(0, r.width - centerWidth - hgap * 2);
        int westWidth = sideWidth - sideWidth / 2;
        center.setBounds(r.x + westWidth + hgap, r.y, centerWidth, r.height);
      }
      int eastWidth = sideWidth / 2;
      Component east = getLayoutComponent(EAST);
      if (Objects.nonNull(east)) {
        east.setBounds(r.x + r.width - eastWidth, r.y, eastWidth, r.height);
      }
      Component west = getLayoutComponent(WEST);
      if (Objects.nonNull(west)) {
        west.setBounds(r.x, r.y, sideWidth - eastWidth, r.height);
      }
    }
  }
}
