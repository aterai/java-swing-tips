// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import javax.swing.*;

public final class MainPanel extends JPanel {
  private final JFileChooser fileChooser = new JFileChooser() {
    private ImagePreview preview;

    @Override public void updateUI() {
      // Remove the previous listener so that it does not pile up on every LookAndFeel change
      removePropertyChangeListener(preview);
      super.updateUI();
      preview = new ImagePreview(this);
      setAccessory(preview);
    }
  };

  private MainPanel() {
    super(new GridBagLayout());
    JButton button = new JButton("Open JFileChooser");
    button.addActionListener(e -> fileChooser.showOpenDialog(getRootPane()));

    JMenuBar mb = new JMenuBar();
    mb.add(LookAndFeelUtils.createLookAndFeelMenu());
    EventQueue.invokeLater(() -> getRootPane().setJMenuBar(mb));

    add(button);
    setPreferredSize(new Dimension(320, 240));
  }

  @Override public void updateUI() {
    super.updateUI();
    if (Objects.nonNull(fileChooser)) {
      SwingUtilities.updateComponentTreeUI(fileChooser);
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

// How to Use File Choosers (The Java™ Tutorials > ... > Using Swing Components)
// https://docs.oracle.com/javase/tutorial/uiswing/components/filechooser.html
// https://docs.oracle.com/javase/tutorial/uiswing/examples/components/index.html#FileChooserDemo2
// https://docs.oracle.com/javase/tutorial/uiswing/examples/components/FileChooserDemo2Project/src/components/ImagePreview.java
class ImagePreview extends JComponent implements PropertyChangeListener {
  private static final int PREVIEW_WIDTH = 90;
  private static final int PREVIEW_MARGIN = 5;
  private ImageIcon thumbnail;

  protected ImagePreview(JFileChooser chooser) {
    super();
    // Keep showing the preview of the selected file after the LookAndFeel is changed
    thumbnail = createThumbnail(chooser.getSelectedFile());
    chooser.addPropertyChangeListener(this);
  }

  @Override public Dimension getPreferredSize() {
    return new Dimension(PREVIEW_WIDTH + PREVIEW_MARGIN * 2, 50);
  }

  private static ImageIcon createThumbnail(File file) {
    return Optional.ofNullable(file)
        .map(File::getPath)
        .map(ImageIcon::new)
        .map(i -> i.getIconWidth() > PREVIEW_WIDTH ? createScaledIcon(i) : i)
        .orElse(null);
  }

  // The Perils of Image.getScaledInstance() Blog | Oracle Community
  // https://community.oracle.com/docs/DOC-983611
  private static ImageIcon createScaledIcon(ImageIcon icon) {
    float scale = PREVIEW_WIDTH / (float) icon.getIconWidth();
    int newW = PREVIEW_WIDTH;
    // The height of a very wide image may be rounded to 0
    int newH = Math.max(1, Math.round(icon.getIconHeight() * scale));
    BufferedImage img = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    g2.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    g2.drawImage(icon.getImage(), 0, 0, newW, newH, null);
    g2.dispose();
    return new ImageIcon(img);
  }

  @Override public void propertyChange(PropertyChangeEvent e) {
    String name = e.getPropertyName();
    if (JFileChooser.SELECTED_FILE_CHANGED_PROPERTY.equals(name)) {
      updateThumbnail((File) e.getNewValue());
    } else if (JFileChooser.DIRECTORY_CHANGED_PROPERTY.equals(name)) {
      updateThumbnail(null);
    }
  }

  private void updateThumbnail(File file) {
    thumbnail = createThumbnail(file);
    repaint();
  }

  @Override protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (Objects.nonNull(thumbnail)) {
      int x = Math.max(PREVIEW_MARGIN, (getWidth() - thumbnail.getIconWidth()) / 2);
      int y = Math.max(0, (getHeight() - thumbnail.getIconHeight()) / 2);
      thumbnail.paintIcon(this, g, x, y);
    }
  }
}

// @see SwingSet3/src/com/sun/swingset3/SwingSet3.java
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
