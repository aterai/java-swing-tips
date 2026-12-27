// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DragSource;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.TooManyListenersException;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.plaf.LayerUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.metal.MetalTabbedPaneUI;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    TabTransferHandler handler = new TabTransferHandler();

    DnDTabbedPane sub = DockingUtils.createTabbedPane(handler);
    sub.addTab("Title aa", new JLabel("aaa"));
    sub.addTab("Title bb", new JScrollPane(new JTree()));
    sub.addTab("Title cc", new JScrollPane(new JTextArea("JTextArea cc")));

    DnDTabbedPane tabbedPane = DockingUtils.createTabbedPane(handler);
    tabbedPane.addTab("JTree 00", new JScrollPane(new JTree()));
    tabbedPane.addTab("JLabel 01", new JLabel("Test"));
    tabbedPane.addTab("JTable 02", new JScrollPane(new JTable(10, 3)));
    tabbedPane.addTab("JTextArea 03", new JScrollPane(new JTextArea("JTextArea 03")));
    tabbedPane.addTab("JLabel 04", new JLabel("<html>11111111<br>13412341234123446745"));
    tabbedPane.addTab("JTabbedPane 05", DockingUtils.createDockable(sub));
    tabbedPane.addTab("Title 000000000000000006", new JScrollPane(new JTree()));

    Stream.of(tabbedPane, sub).forEach(tabs -> IntStream.range(0, tabs.getTabCount())
        .forEach(i -> tabs.setTabComponentAt(i, new ButtonTabComponent(tabs))));

    add(DockingUtils.createDockable(tabbedPane));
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
    frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    frame.getContentPane().add(new MainPanel());
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}

enum DropZone {
  NONE, TAB_AREA, CENTER, NORTH, SOUTH, EAST, WEST;

  private static final double EDGE_RATIO = .25;
  private static final int MIN_SPLIT_SZ = 40;

  // Finds the zone of the content area of a JTabbedPane that contains the point
  public static DropZone fromPoint(Rectangle content, Point p) {
    DropZone zone = NONE;
    if (content.contains(p)) {
      double west = (p.x - content.x) / (double) content.width;
      double north = (p.y - content.y) / (double) content.height;
      double east = 1d - west;
      double south = 1d - north;
      // The nearest edge wins, so the four corners are divided by the diagonal lines
      double min = Math.min(Math.min(west, east), Math.min(north, south));
      if (min >= EDGE_RATIO) {
        zone = CENTER;
      } else if (min == west) {
        zone = WEST;
      } else if (min == east) {
        zone = EAST;
      } else if (min == north) {
        zone = NORTH;
      } else {
        zone = SOUTH;
      }
    }
    return zone;
  }

  // Each of the two JTabbedPanes needs the minimum size after the split
  public boolean canSplit(Rectangle content) {
    int length = isHorizontalSplit() ? content.width : content.height;
    return isSplit() && length >= MIN_SPLIT_SZ * 2;
  }

  // Returns the highlight area: the whole content area for CENTER, or the half of it
  public Rectangle getBounds(Rectangle content) {
    Rectangle r = new Rectangle(content);
    if (isHorizontalSplit()) {
      r.width /= 2;
      r.x += this == EAST ? content.width - r.width : 0;
    } else if (isSplit()) {
      r.height /= 2;
      r.y += this == SOUTH ? content.height - r.height : 0;
    }
    return r;
  }

  public boolean isSplit() {
    return this == NORTH || this == SOUTH || this == EAST || this == WEST;
  }

  public boolean isHorizontalSplit() {
    return this == EAST || this == WEST;
  }

  // The dropped tab is placed on the left or top side of the JSplitPane
  public boolean isLeading() {
    return this == NORTH || this == WEST;
  }
}

class DnDTabbedPane extends JTabbedPane {
  private static final int SCROLL_SZ = 20; // the width of the auto-scroll area
  private static final int BUTTON_SZ = 30; // XXX 30 is magic number of scroll button size
  private final TransferHandler tabHandler;
  private int dragTabIndex = -1;
  private transient DnDTabbedPane.DropLocation dropLocation;
  private transient Handler handler;

  protected DnDTabbedPane(TransferHandler tabHandler) {
    super();
    this.tabHandler = tabHandler;
  }

  // The TransferHandler is not set with setTransferHandler(...) that installs a DropTarget,
  // because every drop is received by the glass pane of the parent JLayer.
  // The drag source side of TransferHandler gets it from JComponent#getTransferHandler()
  @Override public TransferHandler getTransferHandler() {
    return tabHandler;
  }

  public int getDragTabIndex() {
    return dragTabIndex;
  }

  public static final class DropLocation extends TransferHandler.DropLocation {
    private final int index;
    private final DropZone zone;

    private DropLocation(Point p, int index, DropZone zone) {
      super(p);
      this.index = index;
      this.zone = zone;
    }

    public int getIndex() {
      return index;
    }

    public DropZone getZone() {
      return zone;
    }
  }

  private void clickArrowButton(String actionKey) {
    JButton forwardButton = null;
    JButton backwardButton = null;
    for (Component c : getComponents()) {
      if (c instanceof JButton) {
        if (Objects.isNull(forwardButton)) {
          forwardButton = (JButton) c;
        } else if (Objects.isNull(backwardButton)) {
          backwardButton = (JButton) c;
        }
      }
    }
    JButton button = "scrollTabsForwardAction".equals(actionKey)
        ? forwardButton
        : backwardButton;
    Optional.ofNullable(button).filter(JButton::isEnabled).ifPresent(JButton::doClick);
  }

  // Scrolls the tabs while the cursor is on either end of the tab area
  public void autoScroll(Point pt) {
    Rectangle r = getTabAreaBounds();
    Rectangle backward = new Rectangle(r);
    Rectangle forward = new Rectangle(r);
    int arrowBoxSize = SCROLL_SZ + BUTTON_SZ;
    if (isTopBottomTabPlacement(getTabPlacement())) {
      backward.width = SCROLL_SZ;
      forward.x += r.width - arrowBoxSize;
      forward.width = arrowBoxSize;
    } else { // if (tabPlacement == LEFT || tabPlacement == RIGHT) {
      backward.height = SCROLL_SZ;
      forward.y += r.height - arrowBoxSize;
      forward.height = arrowBoxSize;
    }
    if (backward.contains(pt)) {
      clickArrowButton("scrollTabsBackwardAction");
    } else if (forward.contains(pt)) {
      clickArrowButton("scrollTabsForwardAction");
    }
  }

  @Override public void updateUI() {
    removeMouseListener(handler);
    removeMouseMotionListener(handler);
    removePropertyChangeListener(handler);
    super.updateUI();
    handler = new Handler();
    addMouseListener(handler);
    addMouseMotionListener(handler);
    addPropertyChangeListener(handler);
  }

  public DnDTabbedPane.DropLocation tabDropLocationForPoint(Point p) {
    int count = getTabCount();
    DropZone zone;
    int idx;
    if (count == 0) {
      // An empty JTabbedPane accepts a tab anywhere
      zone = DropZone.CENTER;
      idx = 0;
    } else if (getTabAreaBounds().contains(p)) {
      zone = DropZone.TAB_AREA;
      idx = IntStream.range(0, count)
          .filter(i -> getBoundsAt(i).contains(p))
          .findFirst()
          .orElse(count);
    } else {
      zone = DropZone.fromPoint(getContentBounds(), p);
      idx = count;
    }
    return new DnDTabbedPane.DropLocation(p, idx, zone);
  }

  public final DnDTabbedPane.DropLocation getDropLocation() {
    return dropLocation;
  }

  public void updateTabDropLocation(DnDTabbedPane.DropLocation location, boolean forDrop) {
    DnDTabbedPane.DropLocation old = dropLocation;
    if (Objects.isNull(location) || !forDrop) {
      dropLocation = new DnDTabbedPane.DropLocation(new Point(), -1, DropZone.NONE);
    } else {
      dropLocation = location;
    }
    firePropertyChange("dropLocation", old, dropLocation);
  }

  public void exportTab(int dragIndex, JTabbedPane target, int targetIndex) {
    final Component cmp = getComponentAt(dragIndex);
    final String title = getTitleAt(dragIndex);
    final Icon icon = getIconAt(dragIndex);
    final String toolTipText = getToolTipTextAt(dragIndex);
    final boolean isEnabled = isEnabledAt(dragIndex);
    Component tab = getTabComponentAt(dragIndex);
    if (tab instanceof ButtonTabComponent) {
      tab = new ButtonTabComponent(target);
    }

    remove(dragIndex);
    target.insertTab(title, icon, cmp, toolTipText, targetIndex);
    target.setEnabledAt(targetIndex, isEnabled);
    target.setTabComponentAt(targetIndex, tab);
    target.setSelectedIndex(targetIndex);
    Optional.ofNullable(SwingUtilities.getWindowAncestor(target))
        .ifPresent(Window::toFront);
    target.requestFocusInWindow();
  }

  public void convertTab(int prev, int next) {
    final Component cmp = getComponentAt(prev);
    final Component tab = getTabComponentAt(prev);
    final String title = getTitleAt(prev);
    final Icon icon = getIconAt(prev);
    final String tip = getToolTipTextAt(prev);
    final boolean isEnabled = isEnabledAt(prev);
    int tgtIndex = prev > next ? next : next - 1;
    remove(prev);
    insertTab(title, icon, cmp, tip, tgtIndex);
    setEnabledAt(tgtIndex, isEnabled);
    // When you drag and drop a disabled tab, it finishes enabled and selected.
    // pointed out by dlorde
    if (isEnabled) {
      setSelectedIndex(tgtIndex);
    }
    // I have a component in all tabs (JLabel with an X to close the tab)
    // and when I move a tab the component disappear.
    // pointed out by Daniel Dario Morales Salas
    setTabComponentAt(tgtIndex, tab);
  }

  public Rectangle getTabAreaBounds() {
    Rectangle tabbedRect = new Rectangle(getSize());
    Rectangle compRect = Optional.ofNullable(getSelectedComponent())
        .map(Component::getBounds)
        .orElseGet(Rectangle::new);
    int tabPlacement = getTabPlacement();
    if (isTopBottomTabPlacement(tabPlacement)) {
      tabbedRect.height -= compRect.height;
      if (tabPlacement == BOTTOM) {
        tabbedRect.y += compRect.y + compRect.height;
      }
    } else {
      tabbedRect.width -= compRect.width;
      if (tabPlacement == RIGHT) {
        tabbedRect.x += compRect.x + compRect.width;
      }
    }
    return tabbedRect;
  }

  // The area other than the tab area
  public Rectangle getContentBounds() {
    Rectangle r = new Rectangle(getSize());
    // An empty JTabbedPane has no tab area
    Rectangle tabArea = getTabCount() > 0 ? getTabAreaBounds() : new Rectangle();
    int tabPlacement = getTabPlacement();
    if (isTopBottomTabPlacement(tabPlacement)) {
      r.height -= tabArea.height;
      r.y += tabPlacement == TOP ? tabArea.height : 0;
    } else {
      r.width -= tabArea.width;
      r.x += tabPlacement == LEFT ? tabArea.width : 0;
    }
    return r;
  }

  public static boolean isTopBottomTabPlacement(int tabPlacement) {
    return tabPlacement == TOP || tabPlacement == BOTTOM;
  }

  private final class Handler extends MouseAdapter implements PropertyChangeListener {
    private final Point startPt = new Point(-1, -1);
    private final int dragThreshold = DragSource.getDragThreshold();

    // PropertyChangeListener
    @Override public void propertyChange(PropertyChangeEvent e) {
      if (Objects.equals("dropLocation", e.getPropertyName())) {
        repaint();
      }
    }

    // MouseListener
    @Override public void mousePressed(MouseEvent e) {
      DnDTabbedPane src = (DnDTabbedPane) e.getComponent();
      Point tabPt = e.getPoint();
      int idx = src.indexAtLocation(tabPt.x, tabPt.y);
      // disabled tab, null component problem.
      // pointed out by daryl. NullPointerException: i.e. addTab("Tab", null)
      boolean b = idx < 0 || !src.isEnabledAt(idx) || Objects.isNull(src.getComponentAt(idx));
      startPt.setLocation(b ? new Point(-1, -1) : tabPt);
    }

    @Override public void mouseDragged(MouseEvent e) {
      Point tabPt = e.getPoint();
      if (startPt.x >= 0 && startPt.distance(tabPt) > dragThreshold) {
        DnDTabbedPane src = (DnDTabbedPane) e.getComponent();
        // When a tab runs rotation occurs, a tab that is not the target is dragged.
        // pointed out by Arjen
        int idx = src.indexAtLocation(startPt.x, startPt.y);
        int selIdx = src.getSelectedIndex();
        boolean isRotateTabRuns = !(src.getUI() instanceof MetalTabbedPaneUI)
            && src.getTabLayoutPolicy() == WRAP_TAB_LAYOUT && idx != selIdx;
        dragTabIndex = isRotateTabRuns ? selIdx : idx;
        src.getTransferHandler().exportAsDrag(src, e, TransferHandler.MOVE);
        startPt.setLocation(-1, -1);
      }
    }
  }
}

// A drop receiver that is visible only while a tab is being dragged.
// It covers the child components that have their own DropTarget, e.g. JTextArea, JTree
class DropGlassPane extends JPanel {
  @Override public void updateUI() {
    super.updateUI();
    setOpaque(false);
  }

  // The glass pane of a nested JTabbedPane takes precedence over this one,
  // otherwise a tab could not be dropped on the nested JTabbedPane
  @Override public boolean contains(int x, int y) {
    return super.contains(x, y) && !isNestedGlassPaneAt(x, y);
  }

  private boolean isNestedGlassPaneAt(int x, int y) {
    Container parent = getParent();
    return parent instanceof JLayer && SwingUtilities.getDeepestComponentAt(
        ((JLayer<?>) parent).getView(), x, y) instanceof DropGlassPane;
  }
}

class TabDropTargetAdapter extends DropTargetAdapter {
  private void clearDropLocationPaint(Component c) {
    DockingUtils.getTabbedPane(c).ifPresent(t -> t.updateTabDropLocation(null, false));
    c.setCursor(null);
  }

  @Override public void drop(DropTargetDropEvent e) {
    clearDropLocationPaint(e.getDropTargetContext().getComponent());
  }

  @Override public void dragExit(DropTargetEvent e) {
    clearDropLocationPaint(e.getDropTargetContext().getComponent());
  }
}

class DnDTabData {
  private final DnDTabbedPane tabbedPane;

  protected DnDTabData(DnDTabbedPane tabbedPane) {
    this.tabbedPane = tabbedPane;
  }

  public DnDTabbedPane getTabbedPane() {
    return tabbedPane;
  }
}

// What to do in TransferHandler#exportDone(...), recorded by TransferHandler#importData(...)
class DockRequest {
  public static final DockRequest EMPTY = new DockRequest(null, DropZone.NONE, -1);
  private final DnDTabbedPane target;
  private final DropZone zone;
  private final int index;

  protected DockRequest(DnDTabbedPane target, DropZone zone, int index) {
    this.target = target;
    this.zone = zone;
    this.index = index;
  }

  public boolean isEmpty() {
    return zone == DropZone.NONE;
  }

  // Moves the dragged tab of the source JTabbedPane to the recorded drop location
  public void dock(DnDTabbedPane src, int dragIndex) {
    if (zone.isSplit()) {
      DnDTabbedPane tabs = DockingUtils.createTabbedPane(src.getTransferHandler());
      src.exportTab(dragIndex, tabs, 0);
      DockingUtils.split(target, tabs, zone);
    } else if (zone == DropZone.CENTER) {
      src.exportTab(dragIndex, target, target.getTabCount());
    } else if (target.equals(src)) {
      src.convertTab(dragIndex, index);
    } else {
      src.exportTab(dragIndex, target, index);
    }
  }
}

class TabTransferHandler extends TransferHandler {
  private final DataFlavor localObjectFlavor = new DataFlavor(DnDTabData.class, "DnDTabData");
  private final Point pointOnScreen = new Point();
  private final JLabel label = new JLabel() {
    // Free the pixel: GHOST drag and drop, over multiple windows
    // https://free-the-pixel.blogspot.com/2010/04/ghost-drag-and-drop-over-multiple.html
    @Override public boolean contains(int x, int y) {
      return false;
    }
  };
  private DnDTabbedPane source;
  private transient DockRequest request = DockRequest.EMPTY;
  private JWindow ghost;

  protected TabTransferHandler() {
    super();
    DragSource.getDefaultDragSource().addDragSourceMotionListener(e -> {
      Point pt = e.getLocation();
      pointOnScreen.setLocation(pt);
      pt.translate(5, 5); // offset
      if (ghost != null) {
        ghost.setLocation(pt);
      }
    });
  }

  @Override protected Transferable createTransferable(JComponent c) {
    if (c instanceof DnDTabbedPane) {
      source = (DnDTabbedPane) c;
    }
    Optional.ofNullable(MouseInfo.getPointerInfo())
        .ifPresent(pi -> pointOnScreen.setLocation(pi.getLocation()));
    // Show the glass panes to receive the drop instead of the child components
    Component draggedTab = source.getComponentAt(source.getDragTabIndex());
    DockingUtils.setGlassPanesVisible(true, draggedTab);
    return new TabTransferable(source, localObjectFlavor);
  }

  @Override public boolean canImport(TransferSupport support) {
    Component c = support.getComponent();
    DnDTabbedPane target = DockingUtils.getTabbedPane(c).orElse(null);
    boolean canDrop = false;
    boolean isTabDrop = support.isDrop() && support.isDataFlavorSupported(localObjectFlavor);
    if (isTabDrop && target != null && source != null) {
      support.setDropAction(MOVE);
      Point pt = SwingUtilities.convertPoint(c, support.getDropLocation().getDropPoint(), target);
      target.autoScroll(pt);
      DnDTabbedPane.DropLocation dl = target.tabDropLocationForPoint(pt);
      canDrop = canDrop(target, dl);

      // [JDK-6700748]
      // Cursor flickering during D&D when using CellRendererPane with validation
      // https://bugs.openjdk.org/browse/JDK-6700748
      c.setCursor(canDrop ? DragSource.DefaultMoveDrop : DragSource.DefaultMoveNoDrop);

      support.setShowDropLocation(canDrop);
      target.updateTabDropLocation(dl, canDrop);
    }
    return canDrop;
  }

  private boolean canDrop(DnDTabbedPane target, DnDTabbedPane.DropLocation dl) {
    int dragIndex = source.getDragTabIndex();
    boolean isSame = target.equals(source);
    DropZone zone = dl.getZone();
    int idx = dl.getIndex();
    boolean canDrop;
    if (zone == DropZone.TAB_AREA) {
      canDrop = !isSame || idx != dragIndex && idx != dragIndex + 1;
    } else if (zone == DropZone.CENTER) {
      canDrop = !isSame;
    } else {
      // Splitting a JTabbedPane with its only tab would leave an empty JTabbedPane
      boolean canSplit = zone.canSplit(target.getContentBounds());
      canDrop = canSplit && (!isSame || source.getTabCount() > 1);
    }
    return canDrop;
  }

  @Override public int getSourceActions(JComponent c) {
    int action = NONE;
    if (c instanceof DnDTabbedPane) {
      DnDTabbedPane src = (DnDTabbedPane) c;
      int idx = src.getDragTabIndex();
      if (idx >= 0) {
        label.setIcon(new ImageIcon(ImageUtils.getTabImage(src, idx)));
        ghost = new JWindow();
        ghost.setOpacity(.5f);
        ghost.add(label);
        ghost.pack();
        ghost.setVisible(true);
        // COPY is for the empty file list that other applications accept,
        // a tab is always moved with MOVE inside this application
        action = COPY_OR_MOVE;
      }
    }
    return action;
  }

  // The component tree is not modified here, only the request is recorded.
  // The tab is moved in exportDone(...) after the drag and drop operation is finished
  @Override public boolean importData(TransferSupport support) {
    Optional<DockRequest> req = DockingUtils.getTabbedPane(support.getComponent())
        .filter(t -> support.isDataFlavorSupported(localObjectFlavor))
        .filter(t -> Objects.nonNull(t.getDropLocation()))
        .filter(t -> t.getDropLocation().getZone() != DropZone.NONE)
        .map(t -> {
          DnDTabbedPane.DropLocation dl = t.getDropLocation();
          return new DockRequest(t, dl.getZone(), dl.getIndex());
        });
    req.ifPresent(r -> request = r);
    return req.isPresent();
  }

  @Override protected void exportDone(JComponent c, Transferable data, int action) {
    DockingUtils.setGlassPanesVisible(false, null);
    Optional.ofNullable(ghost).ifPresent(Window::dispose);
    if (c instanceof DnDTabbedPane) {
      moveTab((DnDTabbedPane) c, action);
    }
    request = DockRequest.EMPTY;
  }

  private void moveTab(DnDTabbedPane src, int action) {
    int idx = src.getDragTabIndex();
    // The action is NONE if the drop is canceled with the ESC key or the right click,
    // or if the tab is dropped on a place that does not accept the drop
    boolean isDropped = action != NONE && idx >= 0 && idx < src.getTabCount();
    if (isDropped && !request.isEmpty()) {
      request.dock(src, idx);
    } else if (isDropped && DockingUtils.isOutsideWindows(pointOnScreen)) {
      // The empty file list was accepted outside all windows of this application,
      // e.g. on the desktop or on another application that accepts files
      undock(src, idx);
    }
    DockingUtils.collapseIfEmpty(src);
    src.updateTabDropLocation(null, false);
    src.repaint();
  }

  private void undock(DnDTabbedPane src, int dragIndex) {
    Window window = SwingUtilities.getWindowAncestor(src);
    if (src.getTabCount() == 1 && DockingUtils.isRoot(src) && window != null) {
      // Moving the window is enough if it has only this tab
      window.setLocation(pointOnScreen);
    } else {
      JFrame frame = new JFrame();
      frame.setSize(src.getSize());
      DnDTabbedPane tabs = DockingUtils.createTabbedPane(this);
      src.exportTab(dragIndex, tabs, 0);
      frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
      frame.getContentPane().add(DockingUtils.createDockable(tabs));
      frame.setLocation(pointOnScreen);
      frame.setVisible(true);
      EventQueue.invokeLater(frame::toFront);
    }
  }
}

class TabTransferable implements Transferable {
  private final DnDTabbedPane tabs;
  private final DataFlavor localObjectFlavor;

  protected TabTransferable(DnDTabbedPane tabs, DataFlavor localObjectFlavor) {
    this.tabs = tabs;
    this.localObjectFlavor = localObjectFlavor;
  }

  // The empty file list makes a drop outside the windows of this application succeed,
  // so that it can be distinguished from a canceled drop
  @Override public DataFlavor[] getTransferDataFlavors() {
    return new DataFlavor[] {
        localObjectFlavor,
        DataFlavor.javaFileListFlavor,
    };
  }

  @Override public boolean isDataFlavorSupported(DataFlavor flavor) {
    return Arrays.asList(getTransferDataFlavors()).contains(flavor);
  }

  @Override public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
    if (!isDataFlavorSupported(flavor)) {
      throw new UnsupportedFlavorException(flavor);
    }
    return flavor.equals(localObjectFlavor)
        ? new DnDTabData(tabs)
        : Collections.emptyList();
  }
}

final class DockingUtils {
  private DockingUtils() {
    /* Singleton */
  }

  public static DnDTabbedPane createTabbedPane(TransferHandler handler) {
    DnDTabbedPane tabs = new DnDTabbedPane(handler);
    tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
    return tabs;
  }

  // Wraps the JTabbedPane in a JLayer that highlights the drop zone
  // and has a glass pane that receives the drop
  public static JLayer<DnDTabbedPane> createDockable(DnDTabbedPane tabs) {
    DropGlassPane glassPane = new DropGlassPane();
    glassPane.setTransferHandler(tabs.getTransferHandler());
    try {
      glassPane.getDropTarget().addDropTargetListener(new TabDropTargetAdapter());
    } catch (TooManyListenersException ex) {
      Logger.getGlobal().severe(ex::getMessage);
      UIManager.getLookAndFeel().provideErrorFeedback(tabs);
    }
    JLayer<DnDTabbedPane> layer = new JLayer<>(tabs, new DropLocationLayerUI());
    layer.setGlassPane(glassPane);
    glassPane.setVisible(false);
    return layer;
  }

  // Returns the JTabbedPane covered with the glass pane
  public static Optional<DnDTabbedPane> getTabbedPane(Component glassPane) {
    return Optional.ofNullable(SwingUtilities.getAncestorOfClass(JLayer.class, glassPane))
        .map(c -> ((JLayer<?>) c).getView())
        .filter(DnDTabbedPane.class::isInstance)
        .map(DnDTabbedPane.class::cast);
  }

  // The glass panes inside the dragged tab stay hidden,
  // because a tab cannot be moved into its own descendant JTabbedPane
  public static void setGlassPanesVisible(boolean visible, Component draggedTab) {
    Stream.of(Window.getWindows())
        .flatMap(DockingUtils::descendants)
        .filter(DropGlassPane.class::isInstance)
        .forEach(c -> {
          c.setCursor(null);
          c.setVisible(visible && !SwingUtilities.isDescendingFrom(c, draggedTab));
        });
  }

  public static Stream<Component> descendants(Container parent) {
    return Stream.of(parent.getComponents())
        .filter(Container.class::isInstance)
        .map(Container.class::cast)
        .flatMap(c -> Stream.concat(Stream.of(c), descendants(c)));
  }

  public static boolean isOutsideWindows(Point screenPt) {
    return Stream.of(Window.getWindows())
        .filter(Window::isShowing)
        .noneMatch(w -> w.getBounds().contains(screenPt));
  }

  // true if the JTabbedPane is neither split nor nested in another JTabbedPane
  public static boolean isRoot(JTabbedPane tabs) {
    Container layer = tabs.getParent();
    return layer != null
        && !(layer.getParent() instanceof JSplitPane)
        && SwingUtilities.getAncestorOfClass(JTabbedPane.class, tabs) == null;
  }

  // Replaces the target JTabbedPane with a JSplitPane
  // that contains the new JTabbedPane and the target JTabbedPane
  public static void split(DnDTabbedPane target, DnDTabbedPane newTabs, DropZone zone) {
    Container layer = target.getParent();
    boolean horizontal = zone.isHorizontalSplit();
    int length = horizontal ? layer.getWidth() : layer.getHeight();
    int orientation = horizontal ? JSplitPane.HORIZONTAL_SPLIT : JSplitPane.VERTICAL_SPLIT;
    JSplitPane sp = new JSplitPane(orientation);
    sp.setBorder(BorderFactory.createEmptyBorder());
    sp.setResizeWeight(.5);
    sp.setDividerLocation((length - sp.getDividerSize()) / 2);
    replace(layer.getParent(), layer, sp);
    Component newLayer = createDockable(newTabs);
    sp.setLeftComponent(zone.isLeading() ? newLayer : layer);
    sp.setRightComponent(zone.isLeading() ? layer : newLayer);
    sp.revalidate();
  }

  // Removes the empty JTabbedPane:
  // its sibling takes the place of the parent JSplitPane, or the empty window is disposed
  public static void collapseIfEmpty(JTabbedPane tabs) {
    Container layer = tabs.getParent();
    if (tabs.getTabCount() == 0 && layer instanceof JLayer) {
      Container parent = layer.getParent();
      if (parent instanceof JSplitPane) {
        JSplitPane sp = (JSplitPane) parent;
        Component left = sp.getLeftComponent();
        Component sibling = Objects.equals(left, layer) ? sp.getRightComponent() : left;
        replace(sp.getParent(), sp, sibling);
      } else if (isRoot(tabs) && countShowingFrames() > 1) {
        // The last window is kept even if it is empty
        Optional.ofNullable(SwingUtilities.getWindowAncestor(tabs)).ifPresent(Window::dispose);
      }
    }
  }

  private static long countShowingFrames() {
    return Stream.of(Frame.getFrames()).filter(Frame::isShowing).count();
  }

  private static void replace(Container parent, Component oldCmp, Component newCmp) {
    if (parent instanceof JSplitPane) {
      JSplitPane sp = (JSplitPane) parent;
      int loc = sp.getDividerLocation();
      if (Objects.equals(sp.getLeftComponent(), oldCmp)) {
        sp.setLeftComponent(newCmp);
      } else {
        sp.setRightComponent(newCmp);
      }
      sp.setDividerLocation(loc);
    } else if (parent instanceof JTabbedPane) {
      JTabbedPane tabs = (JTabbedPane) parent;
      int idx = tabs.indexOfComponent(oldCmp);
      if (idx >= 0) {
        tabs.setComponentAt(idx, newCmp);
        // The JTabbedPane hides the replaced component,
        // but it is still displayed as a child of the new JSplitPane after the split
        oldCmp.setVisible(true);
      }
    } else if (parent != null) {
      LayoutManager lm = parent.getLayout();
      Object constraints = lm instanceof BorderLayout
          ? ((BorderLayout) lm).getConstraints(oldCmp)
          : null;
      int idx = parent.getComponentZOrder(oldCmp);
      parent.remove(oldCmp);
      parent.add(newCmp, constraints, idx);
    }
    if (parent != null) {
      parent.revalidate();
      parent.repaint();
    }
  }
}

class DropLocationLayerUI extends LayerUI<DnDTabbedPane> {
  private static final int LINE_SZ = 3;
  private static final Color ZONE_COLOR = new Color(0x64_00_64_FF, true);

  @Override public void paint(Graphics g, JComponent c) {
    super.paint(g, c);
    if (c instanceof JLayer) {
      JLayer<?> layer = (JLayer<?>) c;
      DnDTabbedPane tabbedPane = (DnDTabbedPane) layer.getView();
      Optional.ofNullable(tabbedPane.getDropLocation())
          .filter(loc -> loc.getZone() != DropZone.NONE)
          .ifPresent(loc -> {
            Graphics2D g2 = (Graphics2D) g.create();
            paintDropLocation(g2, tabbedPane, loc);
            g2.dispose();
          });
    }
  }

  private static void paintDropLocation(
      Graphics2D g2, DnDTabbedPane tabbedPane, DnDTabbedPane.DropLocation loc) {
    if (loc.getZone() == DropZone.TAB_AREA) {
      // The insertion line between the tabs
      g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, .5f));
      g2.setPaint(Color.RED);
      g2.fill(getLineRect(tabbedPane, loc));
    } else {
      // CENTER: the whole content area, NORTH, SOUTH, EAST, WEST: the half of it
      Rectangle r = loc.getZone().getBounds(tabbedPane.getContentBounds());
      g2.setPaint(ZONE_COLOR);
      g2.fill(r);
      g2.setPaint(ZONE_COLOR.darker());
      g2.drawRect(r.x, r.y, r.width - 1, r.height - 1);
    }
  }

  private static Rectangle getLineRect(JTabbedPane tabbedPane, DnDTabbedPane.DropLocation loc) {
    int index = loc.getIndex();
    int a = Math.min(index, 1); // index == 0 ? 0 : 1;
    Rectangle r = tabbedPane.getBoundsAt(a * (index - 1));
    Rectangle lineRect = new Rectangle();
    if (DnDTabbedPane.isTopBottomTabPlacement(tabbedPane.getTabPlacement())) {
      lineRect.setBounds(r.x - LINE_SZ / 2 + r.width * a, r.y, LINE_SZ, r.height);
    } else {
      lineRect.setBounds(r.x, r.y - LINE_SZ / 2 + r.height * a, r.width, LINE_SZ);
    }
    return lineRect;
  }
}

// How to Use Tabbed Panes (The Java™ Tutorials > ... > Using Swing Components)
// https://docs.oracle.com/javase/tutorial/uiswing/components/tabbedpane.html
class ButtonTabComponent extends JPanel {
  private final JTabbedPane tabbedPane;

  protected ButtonTabComponent(JTabbedPane tabbedPane) {
    super(new FlowLayout(FlowLayout.LEFT, 0, 0));
    this.tabbedPane = Objects.requireNonNull(tabbedPane, "TabbedPane cannot be null");
    JLabel label = new JLabel() {
      @Override public String getText() {
        String txt = null;
        int i = tabbedPane.indexOfTabComponent(ButtonTabComponent.this);
        if (i != -1) {
          txt = tabbedPane.getTitleAt(i);
        }
        return txt;
      }

      @Override public Icon getIcon() {
        Icon icn = null;
        int i = tabbedPane.indexOfTabComponent(ButtonTabComponent.this);
        if (i != -1) {
          icn = tabbedPane.getIconAt(i);
        }
        return icn;
      }
    };
    label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));

    JButton button = new TabButton();
    TabButtonHandler handler = new TabButtonHandler();
    button.addActionListener(handler);
    button.addMouseListener(handler);

    add(label);
    add(button);
  }

  @Override public final Component add(Component comp) {
    return super.add(comp);
  }

  @Override public void updateUI() {
    super.updateUI();
    setOpaque(false);
    setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
  }

  private final class TabButtonHandler extends MouseAdapter implements ActionListener {
    @Override public void actionPerformed(ActionEvent e) {
      int i = tabbedPane.indexOfTabComponent(ButtonTabComponent.this);
      if (i != -1) {
        tabbedPane.remove(i);
        // Closing the last tab also removes the empty JTabbedPane
        DockingUtils.collapseIfEmpty(tabbedPane);
      }
    }

    @Override public void mouseEntered(MouseEvent e) {
      Component component = e.getComponent();
      if (component instanceof AbstractButton) {
        AbstractButton button = (AbstractButton) component;
        button.setBorderPainted(true);
      }
    }

    @Override public void mouseExited(MouseEvent e) {
      Component component = e.getComponent();
      if (component instanceof AbstractButton) {
        AbstractButton button = (AbstractButton) component;
        button.setBorderPainted(false);
      }
    }
  }
}

final class TabButton extends JButton {
  private static final int SIZE = 17;
  private static final int DELTA = 6;

  @Override public void updateUI() {
    // we don't want to update UI for this button
    // super.updateUI();
    setUI(new BasicButtonUI());
    setToolTipText("close this tab");
    setContentAreaFilled(false);
    setFocusable(false);
    setBorder(BorderFactory.createEtchedBorder());
    setBorderPainted(false);
    setRolloverEnabled(true);
  }

  @Override public Dimension getPreferredSize() {
    return new Dimension(SIZE, SIZE);
  }

  @Override protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setStroke(new BasicStroke(2));
    g2.setPaint(Color.BLACK);
    if (getModel().isRollover()) {
      g2.setPaint(Color.ORANGE);
    }
    if (getModel().isPressed()) {
      g2.setPaint(Color.BLUE);
    }
    g2.drawLine(DELTA, DELTA, getWidth() - DELTA - 1, getHeight() - DELTA - 1);
    g2.drawLine(getWidth() - DELTA - 1, DELTA, DELTA, getHeight() - DELTA - 1);
    g2.dispose();
  }
}

final class ImageUtils {
  private ImageUtils() {
    /* Singleton */
  }

  public static BufferedImage getTabImage(JTabbedPane tabs, int index) {
    // The visible part of the tab, a scrolled tab may stick out of the JTabbedPane
    Rectangle rect = tabs.getBoundsAt(index).intersection(new Rectangle(tabs.getSize()));
    int w = Math.max(1, rect.width);
    int h = Math.max(1, rect.height);
    BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.translate(-rect.x, -rect.y);
    tabs.paint(g2);
    g2.dispose();
    return img;
  }
}
