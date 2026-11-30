// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.LayerUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(2, 1, 5, 5));
    JScrollPane scroll0 = new JScrollPane(new JTable(createModel()));
    add(new JLayer<>(scroll0, new TableHeaderRolloverLayerUI()));

    JTable table = new JTable(createModel());
    table.setShowGrid(false);
    table.setFillsViewportHeight(true);
    table.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 1, Color.GRAY));

    JTableHeader header = table.getTableHeader();
    header.setReorderingAllowed(false);
    header.setDefaultRenderer(new FlatHeaderCellRenderer());
    header.setBackground(table.getBackground());
    header.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Color.GRAY));

    JScrollPane scroll1 = new JScrollPane(table);
    scroll1.setBorder(BorderFactory.createEmptyBorder());
    scroll1.setViewportBorder(BorderFactory.createEmptyBorder());
    add(new JLayer<>(scroll1, new TableHeaderRolloverLayerUI()));

    JMenuBar menuBar = new JMenuBar();
    menuBar.add(LookAndFeelUtils.createLookAndFeelMenu());
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(menuBar));

    setOpaque(true);
    setBackground(scroll0.getViewport().getBackground());
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
  }

  private static TableModel createModel() {
    String[] columnNames = {"String", "Integer", "Boolean"};
    Object[][] data = {
        {"aaa", 12, true}, {"bbb", 5, false}, {"CCC", 92, true}, {"DDD", 0, false},
    };
    return new DefaultTableModel(data, columnNames) {
      @Override public Class<?> getColumnClass(int column) {
        return getValueAt(0, column).getClass();
      }
    };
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

class FlatHeaderCellRenderer extends DefaultTableCellRenderer {
  @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
    Component c = super.getTableCellRendererComponent(
        table, value, isSelected, hasFocus, row, column);
    if (c instanceof JLabel) {
      ((JLabel) c).setHorizontalAlignment(CENTER);
    }
    return c;
  }

  @Override public Dimension getPreferredSize() {
    Dimension d = super.getPreferredSize();
    d.height = 24;
    return d;
  }
}

class TableHeaderRolloverLayerUI extends LayerUI<JScrollPane> {
  // Each JLayer needs its own instance, because the rollover state is held per LayerUI
  private boolean rollover;

  @Override public void paint(Graphics g, JComponent c) {
    super.paint(g, c);
    JTableHeader header = c instanceof JLayer ? getTableHeader((JLayer<?>) c) : null;
    if (rollover && header != null) {
      Graphics2D g2 = (Graphics2D) g.create();
      // The header rectangles are in JTableHeader coordinates, so convert them to
      // JLayer coordinates and clip to the visible area of the column header viewport
      g2.clip(SwingUtilities.convertRectangle(header, header.getVisibleRect(), c));
      Point pt = SwingUtilities.convertPoint(header, 0, 0, c);
      g2.translate(pt.x, pt.y);
      g2.setPaint(Color.GRAY);
      Line2D line = new Line2D.Double();
      int columnCount = header.getColumnModel().getColumnCount();
      double gap = 2d;
      for (int i = 0; i < columnCount; i++) {
        Rectangle r = header.getHeaderRect(i);
        double y1 = r.getY() + gap;
        double y2 = r.getY() + r.getHeight() - gap - gap;
        if (i != 0) {
          line.setLine(r.getX(), y1, r.getX(), y2);
          g2.draw(line);
        }
        if (i < columnCount - 1) {
          double rightX = r.getX() + r.getWidth() - gap;
          line.setLine(rightX, y1, rightX, y2);
          g2.draw(line);
        }
      }
      g2.dispose();
    }
  }

  @Override public void installUI(JComponent c) {
    super.installUI(c);
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(
          AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }
  }

  @Override public void uninstallUI(JComponent c) {
    if (c instanceof JLayer) {
      ((JLayer<?>) c).setLayerEventMask(0);
    }
    super.uninstallUI(c);
  }

  @Override protected void processMouseEvent(MouseEvent e, JLayer<? extends JScrollPane> l) {
    super.processMouseEvent(e, l);
    Component c = e.getComponent();
    int id = e.getID();
    if (id == MouseEvent.MOUSE_RELEASED) {
      // e.getPoint() is in the source component coordinates, so use contains(...)
      // instead of getBounds().contains(...)
      setRollover(l, c instanceof JTableHeader && c.contains(e.getPoint()));
    } else if (id == MouseEvent.MOUSE_EXITED && c instanceof JTableHeader) {
      // Keep the separators while dragging (e.g. resizing a TableColumn)
      boolean dragging = (e.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) != 0;
      if (!dragging) {
        setRollover(l, false);
      }
    }
  }

  @Override protected void processMouseMotionEvent(MouseEvent e, JLayer<? extends JScrollPane> l) {
    super.processMouseMotionEvent(e, l);
    int id = e.getID();
    boolean moved = id == MouseEvent.MOUSE_MOVED || id == MouseEvent.MOUSE_DRAGGED;
    setRollover(l, moved && e.getComponent() instanceof JTableHeader);
  }

  private void setRollover(JLayer<?> layer, boolean newRollover) {
    // Repaint only when the rollover state changes
    if (rollover != newRollover) {
      rollover = newRollover;
      JTableHeader header = getTableHeader(layer);
      if (header != null) {
        header.repaint();
      }
    }
  }

  private static JTableHeader getTableHeader(JLayer<?> layer) {
    JTableHeader header = null;
    Component view = layer.getView();
    if (view instanceof JScrollPane) {
      JViewport columnHeader = ((JScrollPane) view).getColumnHeader();
      if (columnHeader != null && columnHeader.getView() instanceof JTableHeader) {
        header = (JTableHeader) columnHeader.getView();
      }
    }
    return header;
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
