// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import com.sun.java.swing.plaf.windows.WindowsComboBoxUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.metal.MetalComboBoxUI;

public final class MainPanel extends JPanel {
  public static final Color BACKGROUND = Color.BLACK; // RED;
  public static final Color FOREGROUND = Color.WHITE; // YELLOW;
  public static final Color SELECTION_COLOR = Color.CYAN;

  private MainPanel() {
    super(new BorderLayout());
    Container windowsBox = createWindowsBox();
    Container basicBox = createBasicBox();

    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("Basic, Metal", SwingUtils.createTitledPanel(null, basicBox, BACKGROUND));
    tabs.addTab("Windows", SwingUtils.createTitledPanel(null, windowsBox, null));

    JCheckBox check = new JCheckBox("editable");
    check.addActionListener(e -> {
      boolean flag = ((JCheckBox) e.getSource()).isSelected();
      Stream.of(basicBox, windowsBox)
          .flatMap(SwingUtils::descendants)
          .filter(JComboBox.class::isInstance)
          .map(JComboBox.class::cast)
          .forEach(c -> c.setEditable(flag));
      repaint();
    });

    add(tabs);
    add(check, BorderLayout.SOUTH);
    // setOpaque(true);
    // setBackground(BACKGROUND);
    setPreferredSize(new Dimension(320, 240));
  }

  private static String[] createModel() {
    return new String[] {
        "1234",
        "5555555555555555555555",
        "6789000000000",
    };
  }

  private static Container createWindowsBox() {
    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

    JComboBox<String> combo0 = new JComboBox<>(createModel());
    combo0.setBorder(new RoundedCornerBorder());
    box.add(SwingUtils.createTitledPanel("RoundRectangle2D:", combo0, null));
    box.add(Box.createVerticalStrut(5));

    JComboBox<String> combo1 = new JComboBox<>(createModel());
    combo1.setBorder(new KamabokoBorder());
    box.add(SwingUtils.createTitledPanel("Path2D:", combo1, null));
    box.add(Box.createVerticalStrut(5));

    JComboBox<String> combo2 = new JComboBox<String>(createModel()) {
      @Override public void updateUI() {
        super.updateUI();
        if (getUI() instanceof WindowsComboBoxUI) {
          setUI(new WindowsComboBoxUI() {
            @Override protected JButton createArrowButton() {
              return makeArrowButton(new ArrowIcon(Color.BLACK, Color.BLUE));
            }
          });
        }
        setBorder(new KamabokoBorder());
      }
    };
    String title = "WindowsComboBoxUI#createArrowButton():";
    box.add(SwingUtils.createTitledPanel(title, combo2, null));
    return box;
  }

  private static Container createBasicBox() {
    Box box = Box.createVerticalBox();
    box.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    // UIManager.put("TitledBorder.titleColor", FOREGROUND);
    // UIManager.put("TitledBorder.border", BorderFactory.createEmptyBorder());

    UIManager.put("ComboBox.foreground", FOREGROUND);
    UIManager.put("ComboBox.background", BACKGROUND);
    UIManager.put("ComboBox.selectionForeground", SELECTION_COLOR);
    UIManager.put("ComboBox.selectionBackground", BACKGROUND);

    UIManager.put("ComboBox.buttonDarkShadow", BACKGROUND);
    UIManager.put("ComboBox.buttonBackground", FOREGROUND);
    UIManager.put("ComboBox.buttonHighlight", FOREGROUND);
    UIManager.put("ComboBox.buttonShadow", FOREGROUND);

    // UIManager.put("ComboBox.border", BorderFactory.createLineBorder(Color.WHITE));
    // UIManager.put("ComboBox.editorBorder", BorderFactory.createLineBorder(Color.GREEN));
    UIManager.put("ComboBox.border", new KamabokoBorder());

    JComboBox<String> combo0 = new JComboBox<String>(createModel()) {
      @Override public void updateUI() {
        super.updateUI();
        // Clear the EmptyBorder set by WindowsComboBoxUI (XP style) so that
        // installBorder() applies the ComboBox.border of UIManager
        setBorder(null);
        setUI(new MetalComboBoxUI());
        // The first accessible child of a JComboBox is its ComboPopup
        Object o = getAccessibleContext().getAccessibleChild(0);
        ((JComponent) o).setBorder(BorderFactory.createMatteBorder(0, 1, 1, 1, FOREGROUND));
      }
    };
    box.add(SwingUtils.createTitledPanel("MetalComboBoxUI:", combo0, BACKGROUND));
    box.add(Box.createVerticalStrut(10));

    JComboBox<String> combo1 = new JComboBox<String>(createModel()) {
      @Override public void updateUI() {
        super.updateUI();
        // Clear the EmptyBorder set by WindowsComboBoxUI (XP style) so that
        // installBorder() applies the ComboBox.border of UIManager
        setBorder(null);
        setUI(new BasicComboBoxUI());
        // The first accessible child of a JComboBox is its ComboPopup
        Object o = getAccessibleContext().getAccessibleChild(0);
        ((JComponent) o).setBorder(BorderFactory.createMatteBorder(0, 1, 1, 1, FOREGROUND));
      }
    };
    box.add(SwingUtils.createTitledPanel("BasicComboBoxUI:", combo1, BACKGROUND));
    box.add(Box.createVerticalStrut(10));

    JComboBox<String> combo2 = new JComboBox<String>(createModel()) {
      private transient MouseAdapter handler;
      @Override public void updateUI() {
        removeMouseListener(handler);
        super.updateUI();
        // Clear the EmptyBorder set by WindowsComboBoxUI (XP style) so that
        // installBorder() applies the ComboBox.border of UIManager
        setBorder(null);
        setUI(new BasicComboBoxUI() {
          @Override protected JButton createArrowButton() {
            return makeArrowButton(new ArrowIcon(BACKGROUND, FOREGROUND));
          }
        });
        // The first accessible child of a JComboBox is its ComboPopup
        Object o = getAccessibleContext().getAccessibleChild(0);
        ((JComponent) o).setBorder(BorderFactory.createMatteBorder(0, 1, 1, 1, FOREGROUND));
        handler = new ComboRolloverHandler();
        addMouseListener(handler);
      }
    };
    String title = "BasicComboBoxUI#createArrowButton():";
    box.add(SwingUtils.createTitledPanel(title, combo2, BACKGROUND));
    return box;
  }

  private static JButton makeArrowButton(Icon icon) {
    JButton b = new JButton(icon);
    b.setContentAreaFilled(false);
    b.setFocusPainted(false);
    b.setBorder(BorderFactory.createEmptyBorder());
    return b;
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

class ComboRolloverHandler extends MouseAdapter {
  private static ButtonModel getButtonModel(MouseEvent e) {
    Container c = (Container) e.getComponent();
    JButton b = (JButton) c.getComponent(0);
    return b.getModel();
  }

  @Override public void mouseEntered(MouseEvent e) {
    getButtonModel(e).setRollover(true);
  }

  @Override public void mouseExited(MouseEvent e) {
    getButtonModel(e).setRollover(false);
  }

  @Override public void mousePressed(MouseEvent e) {
    getButtonModel(e).setPressed(true);
  }

  @Override public void mouseReleased(MouseEvent e) {
    getButtonModel(e).setPressed(false);
  }
}

class ArrowIcon implements Icon {
  private final Color color;
  private final Color rolloverColor;

  protected ArrowIcon(Color color, Color rolloverColor) {
    this.color = color;
    this.rolloverColor = rolloverColor;
  }

  @Override public void paintIcon(Component c, Graphics g, int x, int y) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setPaint(color);
    int shift = 0;
    if (c instanceof AbstractButton) {
      ButtonModel m = ((AbstractButton) c).getModel();
      if (m.isPressed()) {
        shift = 1;
      } else {
        g2.setPaint(m.isRollover() ? rolloverColor : color);
      }
    }
    g2.translate(x, y + shift);
    g2.drawLine(2, 3, 6, 3);
    g2.drawLine(3, 4, 5, 4);
    g2.drawLine(4, 5, 4, 5);
    g2.dispose();
  }

  @Override public int getIconWidth() {
    return 9;
  }

  @Override public int getIconHeight() {
    return 9;
  }
}

class RoundedCornerBorder extends AbstractBorder {
  protected static final double ARC = 12d;

  @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    Area round = new Area(createBorderShape(x, y, width - 1d, height - 1d));
    Container parent = c.getParent();
    if (Objects.nonNull(parent)) {
      // Fill the area outside the rounded shape with the parent background
      g2.setPaint(parent.getBackground());
      Area corner = new Area(new Rectangle2D.Double(x, y, width, height));
      corner.subtract(round);
      g2.fill(corner);
    }
    g2.setPaint(c.getForeground());
    g2.draw(round);
    g2.dispose();
  }

  protected Shape createBorderShape(double x, double y, double w, double h) {
    return new RoundRectangle2D.Double(x, y, w, h, ARC, ARC);
  }

  @Override public Insets getBorderInsets(Component c) {
    return new Insets(4, 8, 4, 8);
  }

  @Override public Insets getBorderInsets(Component c, Insets insets) {
    insets.set(4, 8, 4, 8);
    return insets;
  }
}

class KamabokoBorder extends RoundedCornerBorder {
  @Override protected Shape createBorderShape(double x, double y, double w, double h) {
    double r = ARC / 2d;
    // Control point offset to approximate a quarter circle with a cubic Bezier curve
    double rr = r * 4d * (Math.sqrt(2d) - 1d) / 3d; // = r * .5522;
    Path2D p = new Path2D.Double();
    p.moveTo(x, y + h);
    p.lineTo(x, y + r);
    p.curveTo(x, y + r - rr, x + r - rr, y, x + r, y);
    p.lineTo(x + w - r, y);
    p.curveTo(x + w - r + rr, y, x + w, y + r - rr, x + w, y + r);
    p.lineTo(x + w, y + h);
    p.closePath();
    return p;
  }
}

final class SwingUtils {
  private SwingUtils() {
    /* Singleton */
  }

  public static Stream<Component> descendants(Container parent) {
    return Stream.of(parent.getComponents())
        .filter(Container.class::isInstance).map(Container.class::cast)
        .flatMap(c -> Stream.concat(Stream.of(c), descendants(c)));
  }

  public static Component createTitledPanel(String title, Container cmp, Color bgc) {
    JPanel p = new JPanel(new BorderLayout());
    if (cmp.getLayout() instanceof BoxLayout) {
      p.add(cmp, BorderLayout.NORTH);
    } else {
      p.add(cmp);
    }
    if (Objects.nonNull(title)) {
      Border emptyBorder = BorderFactory.createEmptyBorder();
      TitledBorder titledBorder = BorderFactory.createTitledBorder(emptyBorder, title);
      if (Objects.nonNull(bgc)) {
        titledBorder.setTitleColor(new Color(~bgc.getRGB()));
      }
      p.setBorder(titledBorder);
    }
    if (Objects.nonNull(bgc)) {
      p.setOpaque(true);
      p.setBackground(bgc);
    }
    return p;
  }
}
