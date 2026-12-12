// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.MouseInputListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public final class MainPanel extends JPanel {
  private static final Color THUMB_COLOR = new Color(0x32_00_00_FF, true);
  private static final String PATTERN = "Swing";
  private final Set<Integer> highlightedRows = new HashSet<>();
  private final DefaultTableModel model = new DefaultTableModel(0, 2);
  private final JTable table = new JTable(model) {
    @Override public void updateUI() {
      setDefaultRenderer(Object.class, null);
      super.updateUI();
      TableCellRenderer renderer = new DefaultTableCellRenderer();
      setDefaultRenderer(Object.class, (tbl, value, isSelected, hasFocus, row, column) -> {
        Component c = renderer.getTableCellRendererComponent(
            tbl, value, isSelected, hasFocus, row, column);
        if (highlightedRows.contains(row)) {
          c.setBackground(Color.YELLOW);
        } else {
          c.setBackground(isSelected ? tbl.getSelectionBackground() : tbl.getBackground());
        }
        return c;
      });
      setFillsViewportHeight(true);
    }
  };
  private final JScrollPane scroll = new JScrollPane(table);
  private final JLabel label = new JLabel();
  // The default scroll bar of JScrollPane uses the unit increment of the JTable,
  // whereas a plain JScrollBar would scroll by only one pixel
  private final JScrollBar scrollbar = scroll.getVerticalScrollBar();

  private MainPanel() {
    super(new BorderLayout());
    IntStream.range(0, 100)
        .mapToObj(i -> i % 19 == 0 || i % 17 == 0 ? PATTERN : "Java")
        .map(s -> new Object[] {s, ""})
        .forEach(model::addRow);

    scrollbar.getModel().addChangeListener(e -> label.repaint());

    label.setIcon(new HighlightIcon());
    Border in = BorderFactory.createLineBorder(Color.BLACK);
    Border out = BorderFactory.createEmptyBorder(5, 5, 5, 5);
    label.setBorder(BorderFactory.createCompoundBorder(out, in));
    MouseInputListener handler = new HighlightBarHandler();
    label.addMouseListener(handler);
    label.addMouseMotionListener(handler);

    JToggleButton button = new JToggleButton("highlight");
    button.addActionListener(e -> {
      highlightedRows.clear();
      if (button.isSelected()) {
        updateHighlightedRows();
      }
      repaint();
    });

    Box box = Box.createHorizontalBox();
    box.add(Box.createHorizontalGlue());
    box.add(button);
    add(scroll);
    add(label, BorderLayout.EAST);
    add(box, BorderLayout.SOUTH);
    setPreferredSize(new Dimension(320, 240));
  }

  private final class HighlightBarHandler extends MouseInputAdapter {
    @Override public void mousePressed(MouseEvent e) {
      processHighlightBarMouseEvent(e);
    }

    @Override public void mouseDragged(MouseEvent e) {
      processHighlightBarMouseEvent(e);
    }

    private void processHighlightBarMouseEvent(MouseEvent e) {
      BoundedRangeModel m = scrollbar.getModel();
      int range = m.getMaximum() - m.getMinimum();
      // The icon is painted inside the border, so exclude the insets
      Rectangle r = SwingUtilities.calculateInnerArea(label, null);
      double v = m.getMinimum() + (e.getY() - r.y) / r.getHeight() * range;
      // Center the thumb on the mouse pointer
      m.setValue((int) Math.round(v - m.getExtent() / 2d));
    }
  }

  private void updateHighlightedRows() {
    for (int i = 0; i < table.getRowCount(); i++) {
      if (Objects.equals(PATTERN, table.getValueAt(i, 0))) {
        highlightedRows.add(i);
      }
    }
  }

  private final class HighlightIcon implements Icon {
    @Override public void paintIcon(Component c, Graphics g, int x, int y) {
      // Paint the background
      Rectangle innerRect = SwingUtilities.calculateInnerArea(label, null);
      g.setColor(Color.WHITE);
      g.fillRect(innerRect.x, innerRect.y, innerRect.width, innerRect.height);

      JViewport viewport = scroll.getViewport();
      Rectangle viewRect = viewport.getBounds();
      Rectangle tableRect = table.getBounds();

      double sy = innerRect.getHeight() / tableRect.getHeight();
      AffineTransform at = AffineTransform.getScaleInstance(1d, sy);
      // Paint the highlighted rows
      g.setColor(Color.YELLOW);
      highlightedRows.forEach(viewIndex -> {
        Rectangle r = table.getCellRect(viewIndex, 0, true);
        Rectangle s = at.createTransformedShape(r).getBounds();
        g.fillRect(x, innerRect.y + s.y, getIconWidth(), Math.max(2, s.height - 2));
      });
      // Paint the thumb
      if (scrollbar.isVisible()) {
        Rectangle thumbRect = new Rectangle(viewRect);
        thumbRect.y = viewport.getViewPosition().y;
        g.setColor(THUMB_COLOR);
        Rectangle r = at.createTransformedShape(thumbRect).getBounds();
        g.fillRect(x, innerRect.y + r.y, getIconWidth(), r.height);
        g.setColor(THUMB_COLOR.darker());
        g.drawRect(x, innerRect.y + r.y, getIconWidth() - 1, r.height - 1);
      }
    }

    @Override public int getIconWidth() {
      return 14;
    }

    @Override public int getIconHeight() {
      return scroll.getHeight();
    }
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
