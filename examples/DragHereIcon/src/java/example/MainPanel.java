// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super();
    DragHereIcon icon = new DragHereIcon();
    JLabel label = new JLabel(icon);
    label.setText("<html>Drag <b>Files</b> Here");
    label.setVerticalTextPosition(SwingConstants.BOTTOM);
    label.setHorizontalTextPosition(SwingConstants.CENTER);
    label.setForeground(Color.GRAY);
    label.setFont(new Font(Font.SERIF, Font.PLAIN, 24));
    DropTargetListener listener = new FileDropListener(new ArrowAnimator(label, icon));
    label.setDropTarget(new DropTarget(label, DnDConstants.ACTION_COPY, listener, true));
    // Test: label.setTransferHandler(new FileTransferHandler());
    add(label);
    setPreferredSize(new Dimension(320, 240));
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

class DragHereIcon implements Icon {
  private static final int ICON_WIDTH = 100;
  private static final int ICON_HEIGHT = 100;
  private static final float BORDER_SIZE = 8f;
  private static final float SLIT_WIDTH = 8f;
  private static final float ARROW_STROKE = 4f;
  private static final int ARC_SIZE = 16;
  private static final int SLIT_NUM = 3;
  private static final Shape BORDER = new RoundRectangle2D.Double(
      BORDER_SIZE, BORDER_SIZE,
      ICON_WIDTH - 2 * BORDER_SIZE - 1, ICON_HEIGHT - 2 * BORDER_SIZE - 1,
      ARC_SIZE, ARC_SIZE);
  private static final Shape ARROW = createArrow(40d, 46d);
  private static final Color LINE_COLOR = Color.GRAY;
  private double arrowOffset;

  // Creates a downward arrow centered at the origin
  private static Shape createArrow(double width, double height) {
    double headX = width / 2d;
    double shaftX = width / 4d;
    double tipY = height / 2d;
    Path2D path = new Path2D.Double();
    path.moveTo(-shaftX, -tipY);
    path.lineTo(shaftX, -tipY);
    path.lineTo(shaftX, 0d);
    path.lineTo(headX, 0d);
    path.lineTo(0d, tipY);
    path.lineTo(-headX, 0d);
    path.lineTo(-shaftX, 0d);
    path.closePath();
    return path;
  }

  public void setArrowOffset(double offset) {
    arrowOffset = offset;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.translate(x, y);

    g2.setStroke(new BasicStroke(BORDER_SIZE));
    g2.setPaint(LINE_COLOR);
    g2.draw(BORDER);

    g2.setStroke(new BasicStroke(SLIT_WIDTH));
    g2.setPaint(UIManager.getColor("Panel.background"));

    int n = SLIT_NUM + 1;
    int v = ICON_WIDTH / n;
    int m = n * v;
    for (int i = 1; i < n; i++) {
      int a = i * v;
      g2.drawLine(a, 0, a, m);
      g2.drawLine(0, a, m, a);
    }

    // Prevent the outline from snapping to whole pixels during the animation
    g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    g2.translate(ICON_WIDTH / 2d, ICON_HEIGHT / 2d + arrowOffset);
    g2.setStroke(new BasicStroke(ARROW_STROKE));
    g2.setPaint(LINE_COLOR);
    g2.draw(ARROW);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return ICON_WIDTH;
  }

  @Override public int getIconHeight() {
    return ICON_HEIGHT;
  }
}

class ArrowAnimator {
  private static final int DELAY = 20;
  private static final int FRAMES_PER_CYCLE = 40;
  private static final double AMPLITUDE = 6d;
  private final Component component;
  private final DragHereIcon icon;
  private final Timer timer = new Timer(DELAY, e -> nextFrame());
  private int frame;

  protected ArrowAnimator(Component component, DragHereIcon icon) {
    this.component = component;
    this.icon = icon;
  }

  public void start() {
    // Do nothing if already running, since dragOver is called repeatedly
    timer.start();
  }

  public void stop() {
    timer.stop();
    moveArrow(0);
  }

  private void nextFrame() {
    moveArrow((frame + 1) % FRAMES_PER_CYCLE);
  }

  private void moveArrow(int nextFrame) {
    frame = nextFrame;
    icon.setArrowOffset(AMPLITUDE * Math.sin(2d * Math.PI * frame / FRAMES_PER_CYCLE));
    component.repaint();
  }
}

class FileDropListener extends DropTargetAdapter {
  private final ArrowAnimator animator;

  protected FileDropListener(ArrowAnimator animator) {
    super();
    this.animator = animator;
  }

  @Override public void dragEnter(DropTargetDragEvent e) {
    updateDragStatus(e);
  }

  @Override public void dragOver(DropTargetDragEvent e) {
    updateDragStatus(e);
  }

  @Override public void dragExit(DropTargetEvent e) {
    animator.stop();
  }

  @Override public void drop(DropTargetDropEvent e) {
    // dragExit is not called when the files are dropped
    animator.stop();
    if (e.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
      e.acceptDrop(DnDConstants.ACTION_COPY);
      String paths = getFilePaths(e.getTransferable());
      // Complete the drop before opening the modal dialog so as not to block the drag source
      e.dropComplete(!paths.isEmpty());
      if (!paths.isEmpty()) {
        Component c = e.getDropTargetContext().getComponent();
        JOptionPane.showMessageDialog(c.getParent(), paths);
      }
    } else {
      e.rejectDrop();
    }
  }

  private void updateDragStatus(DropTargetDragEvent e) {
    if (e.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
      e.acceptDrag(DnDConstants.ACTION_COPY);
      animator.start();
    } else {
      e.rejectDrag();
      animator.stop();
    }
  }

  private static String getFilePaths(Transferable transferable) {
    String paths;
    try {
      List<?> list = (List<?>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
      paths = list.stream()
          .filter(File.class::isInstance)
          .map(o -> ((File) o).getAbsolutePath())
          .collect(Collectors.joining("\n"));
    } catch (UnsupportedFlavorException | IOException ex) {
      paths = "";
    }
    return paths;
  }
}

// class FileTransferHandler extends TransferHandler {
//   @Override public boolean importData(TransferSupport support) {
//     Transferable t = support.getTransferable();
//     try {
//       for (Object o : (List<?>) t.getTransferData(DataFlavor.javaFileListFlavor)) {
//         if (o instanceof File) {
//           File file = (File) o;
//           System.out.println(file.getAbsolutePath());
//         }
//       }
//       return true;
//     } catch (Exception ex) {
//       ex.printStackTrace();
//     }
//     return false;
//   }
//
//   @Override public boolean canImport(TransferSupport support) {
//     return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
//   }
// }
