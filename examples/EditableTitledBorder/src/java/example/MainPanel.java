// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

public final class MainPanel extends JPanel {
  private static final String HELP = String.join("\n",
      " Start editing: Double-Click",
      " Commit rename: field-focusLost, Enter-Key",
      "Cancel editing: Esc-Key, title.isEmpty");

  private MainPanel() {
    super(new GridLayout(0, 1, 5, 5));
    JScrollPane c1 = new JScrollPane(new JTree()) {
      @Override public void updateUI() {
        Border b = getBorder();
        String title = "JTree 111111111111111";
        if (b instanceof EditableTitledBorder) {
          title = ((EditableTitledBorder) b).getTitle();
          ((EditableTitledBorder) b).uninstall();
        }
        setBorder(null);
        super.updateUI();
        setBorder(new EditableTitledBorder(title, this));
      }
    };

    JScrollPane c2 = new JScrollPane(new JTextArea(HELP)) {
      @Override public void updateUI() {
        Border b = getBorder();
        String title = "JTextArea";
        if (b instanceof EditableTitledBorder) {
          title = ((EditableTitledBorder) b).getTitle();
          ((EditableTitledBorder) b).uninstall();
        }
        setBorder(null);
        super.updateUI();
        setBorder(new EditableTitledBorder(
            null, title, TitledBorder.RIGHT, TitledBorder.BOTTOM, this));
      }
    };

    add(c1);
    add(c2);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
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

class EditableTitledBorder extends TitledBorder {
  private final JTextField editor = new JTextField();
  private final JLabel renderer = new JLabel();
  private final Container glassPane = new EditorGlassPane();
  private final Component comp;
  private final transient MouseListener titleClickHandler = new MouseAdapter() {
    @Override public void mouseClicked(MouseEvent e) {
      boolean isDoubleClick = e.getClickCount() >= 2;
      if (isDoubleClick && getTitleBounds(e.getComponent()).contains(e.getPoint())) {
        startEditing();
      }
    }
  };
  private final Action renameTitle = new AbstractAction() {
    @Override public void actionPerformed(ActionEvent e) {
      String str = editor.getText().trim();
      if (!str.isEmpty()) {
        setTitle(str);
      }
      glassPane.setVisible(false);
    }
  };

  protected EditableTitledBorder(String title, Component c) {
    this(null, title, LEADING, DEFAULT_POSITION, null, null, c);
  }

  protected EditableTitledBorder(
      Border border,
      String title,
      int justification,
      int pos,
      Component c) {
    this(border, title, justification, pos, null, null, c);
  }

  protected EditableTitledBorder(
      Border border,
      String title,
      int justification,
      int pos,
      Font font,
      Color color,
      Component c) {
    super(border, title, justification, pos, font, color);
    this.comp = c;
    comp.addMouseListener(titleClickHandler);
    glassPane.add(editor);

    InputMap im = editor.getInputMap(JComponent.WHEN_FOCUSED);
    ActionMap am = editor.getActionMap();
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "rename-title");
    am.put("rename-title", renameTitle);
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel-editing");
    Action cancelEditing = new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        glassPane.setVisible(false);
      }
    };
    am.put("cancel-editing", cancelEditing);
  }

  // Call this before replacing the border so that the component does not keep the old listener
  public void uninstall() {
    comp.removeMouseListener(titleClickHandler);
    glassPane.setVisible(false);
  }

  private void startEditing() {
    Optional.ofNullable(SwingUtilities.getRootPane(comp)).ifPresent(this::showEditor);
  }

  private void showEditor(JRootPane rootPane) {
    rootPane.setGlassPane(glassPane);
    rootPane.validate();
    Rectangle r = SwingUtilities.convertRectangle(comp, getTitleBounds(comp), glassPane);
    r.grow(2, 2);
    editor.setBounds(r);
    editor.setText(getTitle());
    // A newly installed glass pane is resized by the validate() call above, and its
    // componentResized event hides it, so show the editor after that event is dispatched
    EventQueue.invokeLater(() -> {
      glassPane.setVisible(true);
      editor.selectAll();
      editor.requestFocusInWindow();
    });
  }

  @Override public boolean isBorderOpaque() {
    return true;
  }

  private JLabel getTitleLabel(Component c) {
    renderer.setText(getTitle());
    renderer.setFont(getFont(c));
    renderer.setComponentOrientation(c.getComponentOrientation());
    renderer.setEnabled(c.isEnabled());
    return renderer;
  }

  private int resolvePosition() {
    int position = getTitlePosition();
    return position == DEFAULT_POSITION ? TOP : position;
  }

  private int resolveJustification(Component c) {
    int justification = getTitleJustification();
    if (justification == LEADING || justification == DEFAULT_JUSTIFICATION) {
      justification = c.getComponentOrientation().isLeftToRight() ? LEFT : RIGHT;
    } else if (justification == TRAILING) {
      justification = c.getComponentOrientation().isLeftToRight() ? RIGHT : LEFT;
    }
    return justification;
  }

  private Rectangle getLabelBounds(Component c) {
    // @see public void paintBorder(Component c, Graphics g, int x, int y, int w, int h)
    Border border = getBorder();
    int edge = border instanceof TitledBorder ? 0 : EDGE_SPACING;
    Insets i = getBorderInsets(border, c);
    JLabel label = getTitleLabel(c);
    Dimension size = label.getPreferredSize();
    Rectangle r = new Rectangle(c.getWidth() - i.left - i.right, size.height);
    calcPosition(c, edge, i, r);
    calcJustification(c, size, i, r);
    return r;
  }

  protected Rectangle getTitleBounds(Component c) {
    return Optional.ofNullable(getTitle())
        .filter(s -> !s.isEmpty())
        .map(s -> getLabelBounds(c))
        .orElseGet(Rectangle::new);
  }

  private void calcPosition(Component c, int edge, Insets insets, Rectangle labelRect) {
    switch (resolvePosition()) {
      case ABOVE_TOP:
        insets.left = 0;
        insets.right = 0;
        break;
      case TOP:
        insets.top = edge + insets.top / 2 - labelRect.height / 2;
        if (insets.top >= edge) {
          labelRect.y += insets.top;
        }
        break;
      case BELOW_TOP:
        labelRect.y += insets.top + edge;
        break;
      case ABOVE_BOTTOM:
        labelRect.y += c.getHeight() - labelRect.height - insets.bottom - edge;
        break;
      case BOTTOM:
        labelRect.y += c.getHeight() - labelRect.height;
        insets.bottom = edge + (insets.bottom - labelRect.height) / 2;
        if (insets.bottom >= edge) {
          labelRect.y -= insets.bottom;
        }
        break;
      case BELOW_BOTTOM:
        insets.left = 0;
        insets.right = 0;
        labelRect.y += c.getHeight() - labelRect.height;
        break;
      default:
        break;
    }
    insets.left += edge + TEXT_INSET_H;
    insets.right += edge + TEXT_INSET_H;
  }

  private void calcJustification(Component c, Dimension size, Insets insets, Rectangle labelRect) {
    if (labelRect.width > size.width) {
      labelRect.width = size.width;
    }
    switch (resolveJustification(c)) {
      case LEFT:
        labelRect.x += insets.left;
        break;
      case RIGHT:
        labelRect.x += c.getWidth() - insets.right - labelRect.width;
        break;
      case CENTER:
        labelRect.x += (c.getWidth() - labelRect.width) / 2;
        break;
      default:
        break;
    }
  }

  // @see private Insets getBorderInsets(Border border, Component c, Insets insets) {
  private static Insets getBorderInsets(Border border, Component c) {
    Insets insets = new Insets(0, 0, 0, 0);
    if (border instanceof AbstractBorder) {
      insets = ((AbstractBorder) border).getBorderInsets(c, insets);
    } else if (Objects.nonNull(border)) {
      Insets i = border.getBorderInsets(c);
      insets.set(i.top, i.left, i.bottom, i.right);
    }
    return insets;
  }

  // JLabel is used because the JComponent constructor does not call updateUI()
  private final class EditorGlassPane extends JLabel {
    private transient MouseListener listener;
    private transient ComponentListener componentHandler;

    @Override public void updateUI() {
      removeMouseListener(listener);
      removeComponentListener(componentHandler);
      super.updateUI();
      setOpaque(false);
      setFocusTraversalPolicy(new DefaultFocusTraversalPolicy() {
        @Override public boolean accept(Component c) {
          return Objects.equals(c, editor);
        }
      });
      listener = new MouseAdapter() {
        @Override public void mouseClicked(MouseEvent e) {
          if (!editor.getBounds().contains(e.getPoint())) {
            Component c = e.getComponent();
            renameTitle.actionPerformed(new ActionEvent(c, ActionEvent.ACTION_PERFORMED, ""));
          }
        }
      };
      addMouseListener(listener);
      componentHandler = new ComponentAdapter() {
        @Override public void componentResized(ComponentEvent e) {
          setVisible(false);
        }
      };
      addComponentListener(componentHandler);
    }

    @Override public void setVisible(boolean flag) {
      super.setVisible(flag);
      setFocusTraversalPolicyProvider(flag);
      setFocusCycleRoot(flag);
    }
  }
}
