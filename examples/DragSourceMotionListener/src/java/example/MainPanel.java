// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DragSource;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;

public final class MainPanel {
  private MainPanel() {
    /* Singleton */
  }

  private static void addLabels(JPanel p) {
    p.add(new JLabel(UIManager.getIcon("OptionPane.warningIcon")));
    p.add(new JLabel(UIManager.getIcon("OptionPane.questionIcon")));
    p.add(new JLabel(UIManager.getIcon("OptionPane.informationIcon")));
    p.add(new JLabel(UIManager.getIcon("OptionPane.errorIcon")));
    p.add(new JLabel("Text"));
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
    JFrame f1 = new JFrame("@title@");
    JFrame f2 = new JFrame();
    Stream.of(f1, f2).forEach(f -> {
      f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
      f.setSize(320, 240);
    });

    DragPanel p1 = new DragPanel();
    addLabels(p1);
    DragPanel p2 = new DragPanel();
    MouseListener handler = new DragStartHandler();
    LabelTransferHandler th = new LabelTransferHandler();
    Stream.of(p1, p2).forEach(p -> {
      p.addMouseListener(handler);
      p.setTransferHandler(th);
      p.setBorder(BorderFactory.createLineBorder(Color.BLACK));
    });

    JPanel p = new JPanel(new GridLayout(2, 1));
    p.add(new JScrollPane(new JTextArea()));
    p.add(p2);
    f1.getContentPane().add(p1);
    f2.getContentPane().add(p);
    f1.setLocationRelativeTo(null);
    Point pt = f1.getLocation();
    pt.translate(340, 0);
    f2.setLocation(pt);
    f1.setVisible(true);
    f2.setVisible(true);
  }
}

class DragPanel extends JPanel {
  private JLabel draggingLabel;

  public JLabel getDraggingLabel() {
    return draggingLabel;
  }

  public void setDraggingLabel(JLabel label) {
    this.draggingLabel = label;
  }
}

class DragStartHandler extends MouseAdapter {
  @Override public void mousePressed(MouseEvent e) {
    DragPanel p = (DragPanel) e.getComponent();
    Component c = SwingUtilities.getDeepestComponentAt(p, e.getX(), e.getY());
    if (c instanceof JLabel) {
      p.setDraggingLabel((JLabel) c);
      p.getTransferHandler().exportAsDrag(p, e, TransferHandler.MOVE);
    }
  }
}

class LabelTransferHandler extends TransferHandler {
  private final DataFlavor localObjectFlavor = new DataFlavor(DragPanel.class, "DragPanel");
  private final JLabel label = new JLabel() {
    @Override public boolean contains(int x, int y) {
      return false;
    }
  };
  private final JWindow window = new JWindow();

  protected LabelTransferHandler() {
    super();
    window.add(label);
    // AccessControlException: access denied ("java.awt.AWTPermission" "setWindowAlwaysOnTop")
    // window.setAlwaysOnTop(true);
    GraphicsConfiguration gc = window.getGraphicsConfiguration();
    if (gc != null && gc.isTranslucencyCapable()) {
      window.setBackground(new Color(0x0, true));
    }
    // MouseMotionListener receives no events during a drag started by a TransferHandler,
    // so track the cursor with a DragSourceMotionListener instead.
    DragSource.getDefaultDragSource().addDragSourceMotionListener(e -> {
      Point pt = e.getLocation(); // in screen coordinates
      // pt.translate(5, 5); // offset
      window.setLocation(pt);
    });
  }

  @Override protected Transferable createTransferable(JComponent c) {
    return new LabelTransferable(localObjectFlavor, (DragPanel) c);
  }

  @Override public boolean canImport(TransferSupport support) {
    return support.isDrop() && support.isDataFlavorSupported(localObjectFlavor);
  }

  // Called once by exportAsDrag(...) when a drag starts, so the drag window is shown here
  @Override public int getSourceActions(JComponent c) {
    JLabel l = c instanceof DragPanel ? ((DragPanel) c).getDraggingLabel() : null;
    int actions = NONE;
    if (l != null) {
      label.setIcon(l.getIcon());
      label.setText(l.getText());
      window.pack();
      window.setLocation(l.getLocationOnScreen());
      window.setVisible(true);
      actions = MOVE;
    }
    return actions;
  }

  @Override public boolean importData(TransferSupport support) {
    return getDragSourcePanel(support.getTransferable())
        .map(src -> copyDraggingLabel(src, support.getComponent()))
        .orElse(false);
  }

  private static boolean copyDraggingLabel(DragPanel src, Component tgt) {
    boolean b = tgt instanceof DragPanel;
    if (b) {
      JLabel l = new JLabel();
      l.setIcon(src.getDraggingLabel().getIcon());
      l.setText(src.getDraggingLabel().getText());
      DragPanel tgtPanel = (DragPanel) tgt;
      tgtPanel.add(l);
      tgtPanel.revalidate();
    }
    return b;
  }

  private Optional<DragPanel> getDragSourcePanel(Transferable transferable) {
    Optional<DragPanel> src;
    try {
      src = Optional.of((DragPanel) transferable.getTransferData(localObjectFlavor));
    } catch (UnsupportedFlavorException | IOException ex) {
      src = Optional.empty();
    }
    return src;
  }

  @Override protected void exportDone(JComponent c, Transferable data, int action) {
    DragPanel src = (DragPanel) c;
    if (action == MOVE) {
      src.remove(src.getDraggingLabel());
      src.revalidate();
      src.repaint();
    }
    src.setDraggingLabel(null);
    window.setVisible(false);
  }
}

class LabelTransferable implements Transferable {
  private final DataFlavor localObjectFlavor;
  private final StringSelection selection; // null if the label has no text
  private final DragPanel panel;

  protected LabelTransferable(DataFlavor localObjectFlavor, DragPanel panel) {
    this.localObjectFlavor = localObjectFlavor;
    this.panel = panel;
    this.selection = Optional.ofNullable(panel.getDraggingLabel().getText())
        .map(s -> new StringSelection(s + "\n"))
        .orElse(null);
  }

  @Override public DataFlavor[] getTransferDataFlavors() {
    List<DataFlavor> list = new ArrayList<>();
    if (Objects.nonNull(selection)) {
      Collections.addAll(list, selection.getTransferDataFlavors());
    }
    list.add(localObjectFlavor);
    return list.toArray(new DataFlavor[0]);
  }

  @Override public boolean isDataFlavorSupported(DataFlavor flavor) {
    return Arrays.asList(getTransferDataFlavors()).contains(flavor);
  }

  @Override public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
    if (!isDataFlavorSupported(flavor)) {
      throw new UnsupportedFlavorException(flavor);
    }
    return localObjectFlavor.equals(flavor) ? panel : selection.getTransferData(flavor);
  }
}
