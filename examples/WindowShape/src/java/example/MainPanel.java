// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private static final FontRenderContext FRC = new FontRenderContext(null, true, true);
  private static final Font FONT = new Font(Font.SERIF, Font.PLAIN, 300);

  private MainPanel() {
    super();
    JTextField textField = new JTextField("★", 20);
    JLabel label = new JLabel("", SwingConstants.CENTER);
    DragWindowListener dwl = new DragWindowListener();
    label.addMouseListener(dwl);
    label.addMouseMotionListener(dwl);
    JFrame frame = createFrame(label);
    JToggleButton button = new JToggleButton("show");
    button.addActionListener(e -> {
      String str = textField.getText().trim();
      boolean visible = button.isSelected() && !isBlank(str);
      if (visible) {
        setFrameShape(frame, createTextShape(str));
        frame.setLocationRelativeTo(textField.getRootPane());
      }
      button.setSelected(visible);
      frame.setVisible(visible);
    });
    // Keep the button in sync when the frame is closed with Alt+F4, etc.
    frame.addComponentListener(new ComponentAdapter() {
      @Override public void componentHidden(ComponentEvent e) {
        button.setSelected(false);
      }
    });
    add(textField);
    add(button);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JFrame createFrame(Container c) {
    JFrame frame = new JFrame();
    frame.setUndecorated(true);
    frame.setAlwaysOnTop(true);
    frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
    frame.getContentPane().add(c);
    frame.getContentPane().setBackground(Color.GREEN);
    frame.pack();
    return frame;
  }

  private static void setFrameShape(JFrame frame, Shape shape) {
    frame.setSize(shape.getBounds().getSize());
    frame.setShape(shape);
  }

  // TextLayout throws an IllegalArgumentException for an empty string, and
  // full-width spaces, which String#trim() does not remove, have no outline
  private static boolean isBlank(String str) {
    return str.chars().allMatch(Character::isWhitespace);
  }

  private static Shape createTextShape(String str) {
    TextLayout tl = new TextLayout(str, FONT, FRC);
    Rectangle2D b = tl.getBounds();
    // Move the top-left corner of the glyph outline to the origin of the window
    return tl.getOutline(AffineTransform.getTranslateInstance(-b.getX(), -b.getY()));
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

class DragWindowListener extends MouseAdapter {
  private final Point startPt = new Point();

  @Override public void mousePressed(MouseEvent e) {
    if (SwingUtilities.isLeftMouseButton(e)) {
      startPt.setLocation(e.getPoint());
    }
  }

  @Override public void mouseDragged(MouseEvent e) {
    Component c = SwingUtilities.getRoot(e.getComponent());
    if (c instanceof Window && SwingUtilities.isLeftMouseButton(e)) {
      Point pt = c.getLocation();
      c.setLocation(pt.x - startPt.x + e.getX(), pt.y - startPt.y + e.getY());
    }
  }
}
