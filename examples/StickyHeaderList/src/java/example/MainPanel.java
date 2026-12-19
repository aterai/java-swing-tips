// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.plaf.LayerUI;
import javax.swing.text.Position;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new GridLayout(1, 2));
    UIManager.put("ScrollBar.minimumThumbSize", new Dimension(12, 20));
    UIManager.put("List.lockToPositionOnScroll", false);
    ListModel<String> model = createModel();
    add(createScrollPane(createList(model)));
    add(new JLayer<>(createScrollPane(createList(model)), new StickyLayerUI()));
    setPreferredSize(new Dimension(320, 240));
  }

  private static ListModel<String> createModel() {
    DefaultListModel<String> model = new DefaultListModel<>();
    LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
    for (int i = 0; i < 100; i++) {
      String indent = i % 10 == 0 ? "" : "    ";
      model.addElement(String.format("%s%04d: %s", indent, i, now));
    }
    return model;
  }

  private static Component createList(ListModel<String> m) {
    JList<String> list = new JList<>(m);
    list.setFixedCellHeight(32);
    return list;
  }

  private static JScrollPane createScrollPane(Component c) {
    return new JScrollPane(c) {
      @Override public void updateUI() {
        super.updateUI();
        setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_ALWAYS);
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
        getVerticalScrollBar().setUnitIncrement(4);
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

class StickyLayerUI extends LayerUI<JScrollPane> {
  // Rows whose text starts with this prefix (not indented) are headers.
  private static final String HEADER_PREFIX = "0";
  private final JPanel renderer = new JPanel();

  // The header indices are computed while painting, so the sticky header
  // stays in sync with every kind of scrolling (mouse wheel, scroll bar,
  // keyboard, etc.) without listening to the mouse events.
  @Override public void paint(Graphics g, JComponent c) {
    super.paint(g, c);
    JList<?> list = getList(c);
    int firstVisibleIdx = list == null ? -1 : list.getFirstVisibleIndex();
    if (firstVisibleIdx >= 0) {
      int headerIdx = getHeaderIndex(list, firstVisibleIdx);
      int nextHeaderIdx = getNextHeaderIndex(list, firstVisibleIdx);
      JViewport viewport = list.getParent() instanceof JViewport
          ? (JViewport) list.getParent() : null;
      if (headerIdx >= 0 && viewport != null) {
        paintHeader(g, c, list, viewport, headerIdx, nextHeaderIdx, firstVisibleIdx);
      }
    }
  }

  private void paintHeader(
      Graphics g, JComponent c, JList<?> list, JViewport viewport,
      int headerIdx, int nextHeaderIdx, int firstVisibleIdx) {
    Rectangle headerRect = SwingUtilities.convertRectangle(
        viewport.getParent(), viewport.getBounds(), c);
    headerRect.height = list.getFixedCellHeight();
    Graphics2D g2 = (Graphics2D) g.create();
    if (firstVisibleIdx + 1 == nextHeaderIdx) {
      // The next header is pushing the current header out of the viewport,
      // so paint both headers at the positions of their cells.
      Dimension d = headerRect.getSize();
      Component c1 = getHeaderComponent(list, headerIdx);
      Rectangle r1 = getHeaderRect(list, firstVisibleIdx, c, d);
      SwingUtilities.paintComponent(g2, c1, renderer, r1);
      Component c2 = getHeaderComponent(list, nextHeaderIdx);
      Rectangle r2 = getHeaderRect(list, nextHeaderIdx, c, d);
      SwingUtilities.paintComponent(g2, c2, renderer, r2);
    } else {
      Component c1 = getHeaderComponent(list, headerIdx);
      SwingUtilities.paintComponent(g2, c1, renderer, headerRect);
    }
    g2.dispose();
  }

  private static JList<?> getList(JComponent layer) {
    Component c = null;
    if (layer instanceof JLayer) {
      JScrollPane scroll = (JScrollPane) ((JLayer<?>) layer).getView();
      c = scroll.getViewport().getView();
    }
    return c instanceof JList ? (JList<?>) c : null;
  }

  // JList#getNextMatch(...) also checks the start index itself,
  // so a header row that is the first visible row is its own header.
  // It also wraps around the end of the list, so an index found on the
  // wrong side of the start index is treated as "not found".
  private static int getHeaderIndex(JList<?> list, int start) {
    int idx = list.getNextMatch(HEADER_PREFIX, start, Position.Bias.Backward);
    return idx <= start ? idx : -1;
  }

  private static int getNextHeaderIndex(JList<?> list, int start) {
    int idx = list.getNextMatch(HEADER_PREFIX, start, Position.Bias.Forward);
    return idx >= start ? idx : -1;
  }

  private static Rectangle getHeaderRect(JList<?> list, int i, Component dst, Dimension d) {
    Rectangle r = SwingUtilities.convertRectangle(list, list.getCellBounds(i, i), dst);
    r.setSize(d);
    return r;
  }

  private static <E> Component getHeaderComponent(JList<E> list, int idx) {
    E value = list.getModel().getElementAt(idx);
    ListCellRenderer<? super E> r = list.getCellRenderer();
    Component c = r.getListCellRendererComponent(list, value, idx, false, false);
    c.setBackground(Color.GRAY);
    c.setForeground(Color.WHITE);
    return c;
  }
}
