// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.DefaultEditorKit;
import javax.swing.text.JTextComponent;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTextComponent textArea = createTextArea();
    MouseAdapter handler = new TextComponentMouseHandler(textArea);
    textArea.addMouseListener(handler);
    textArea.addMouseMotionListener(handler);

    Component c1 = createTitledPanel("Default", createTextArea());
    Component c2 = createTitledPanel("MouseListener", textArea);
    JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, c1, c2);
    split.setResizeWeight(.5);
    add(split);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JTextComponent createTextArea() {
    String txt = "AAA BBB CCC\nAAa bbb cCC aa1111111111111111 bb2 cc3\naa bb cc\n11 22 33";
    JTextArea textArea = new JTextArea(txt);
    textArea.setLineWrap(true);
    textArea.setComponentPopupMenu(new TextFieldPopupMenu());
    return textArea;
  }

  private static Component createTitledPanel(String title, Component c) {
    JPanel p = new JPanel(new BorderLayout());
    p.add(new JLabel(title), BorderLayout.NORTH);
    p.add(new JScrollPane(c));
    return p;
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

class TextComponentMouseHandler extends MouseAdapter {
  private static final List<String> SELECT_ACTIONS = Arrays.asList(
      DefaultEditorKit.selectWordAction,
      DefaultEditorKit.selectLineAction,
      DefaultEditorKit.selectParagraphAction,
      DefaultEditorKit.selectAllAction);
  private final Timer holdTimer = new Timer(1000, null);
  // Only accessed on the EDT (mouse events and Swing Timer), so no synchronization is needed
  private int selectionLevel;

  /* default */ TextComponentMouseHandler(JTextComponent textArea) {
    super();
    holdTimer.setInitialDelay(500);
    holdTimer.addActionListener(e -> expandSelection(textArea));
  }

  private void expandSelection(JTextComponent textArea) {
    if (selectionLevel < SELECT_ACTIONS.size()) {
      String cmd = SELECT_ACTIONS.get(selectionLevel);
      selectionLevel++;
      // Use the text component as the event source so that TextAction#getTextComponent(...)
      // does not fall back to the focused component
      ActionEvent ev = new ActionEvent(textArea, ActionEvent.ACTION_PERFORMED, cmd);
      textArea.getActionMap().get(cmd).actionPerformed(ev);
    } else {
      stopHoldTimer();
    }
  }

  private void stopHoldTimer() {
    holdTimer.stop();
    selectionLevel = 0;
  }

  @Override public void mousePressed(MouseEvent e) {
    boolean isSingleClick = e.getClickCount() == 1;
    if (isSingleClick) {
      JTextComponent textArea = (JTextComponent) e.getComponent();
      if (!textArea.hasFocus()) {
        textArea.requestFocusInWindow();
      }
      if (textArea.getSelectedText() == null) {
        // Java 9: int pos = textArea.viewToModel2D(e.getPoint());
        int pos = textArea.viewToModel(e.getPoint());
        textArea.setCaretPosition(pos);
      }
      if (SwingUtilities.isLeftMouseButton(e)) {
        holdTimer.start();
      }
    }
  }

  @Override public void mouseReleased(MouseEvent e) {
    stopHoldTimer();
  }

  @Override public void mouseDragged(MouseEvent e) {
    stopHoldTimer();
  }
}

final class TextFieldPopupMenu extends JPopupMenu {
  /* default */ TextFieldPopupMenu() {
    super();
    add(new DefaultEditorKit.CutAction());
    add(new DefaultEditorKit.CopyAction());
    add(new DefaultEditorKit.PasteAction());
    add("delete").addActionListener(e -> {
      Component c = getInvoker();
      if (c instanceof JTextComponent) {
        ((JTextComponent) c).replaceSelection(null);
      }
    });
    addSeparator();
    add("cut2").addActionListener(e -> {
      Component c = getInvoker();
      if (c instanceof JTextComponent) {
        ((JTextComponent) c).cut();
      }
    });
  }

  @Override public void show(Component c, int x, int y) {
    if (c instanceof JTextComponent) {
      JTextComponent tc = (JTextComponent) c;
      boolean hasSelectedText = Objects.nonNull(tc.getSelectedText());
      for (MenuElement menuElement : getSubElements()) {
        Component m = menuElement.getComponent();
        Action a = m instanceof JMenuItem ? ((JMenuItem) m).getAction() : null;
        if (a instanceof DefaultEditorKit.PasteAction) {
          continue;
        }
        m.setEnabled(hasSelectedText);
      }
      super.show(c, x, y);
    }
  }
}
