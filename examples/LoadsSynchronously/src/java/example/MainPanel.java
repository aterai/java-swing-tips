// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.Element;
import javax.swing.text.View;
import javax.swing.text.ViewFactory;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.ImageView;

public final class MainPanel extends JPanel {
  private static final String TEXT = "1111111111111111111111111";
  private static final String LINE = "<span style='background-color:red'>" + TEXT + "</span><br/>";
  private static final float THUMBNAIL_SCALE = .02f;
  private final JLabel label = new JLabel("screenshot");

  private MainPanel() {
    super(new BorderLayout());
    label.setVerticalAlignment(SwingConstants.CENTER);
    label.setVerticalTextPosition(SwingConstants.BOTTOM);
    label.setHorizontalAlignment(SwingConstants.CENTER);
    label.setHorizontalTextPosition(SwingConstants.CENTER);

    // String path = "https://raw.githubusercontent.com/aterai/java-swing-tips/master/LoadsSynchronously/src/java/example/GIANT_TCR1_2013.jpg";
    ClassLoader cl = Thread.currentThread().getContextClassLoader();
    String path = Objects.toString(cl.getResource("example/GIANT_TCR1_2013.jpg"));
    String header = String.join("\n", Collections.nCopies(50, LINE));
    String footer = String.join("\n", Collections.nCopies(3, LINE));
    String html = createHtml(path, header, footer);
    String sizedHtml = createSizedImageHtml(path, header, footer);

    // ImageView incorrectly calculates size when synchronously loaded - Java Bug System
    // https://bugs.openjdk.org/browse/JDK-8223384
    JEditorPane[] editors = {
        createEditorPane(new HTMLEditorKit()),
        createEditorPane(new HTMLEditorKit()),
        createEditorPane(new ImageLoadSynchronouslyHtmlEditorKit())
    };
    String[] texts = {html, sizedHtml, html};
    editors[0].setText(texts[0]);

    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("default", new JScrollPane(editors[0]));
    tabs.addTab("<img width='%d' ...", new JScrollPane(editors[1]));
    tabs.addTab("LoadsSynchronously", new JScrollPane(editors[2]));
    tabs.addChangeListener(e -> {
      int i = tabs.getSelectedIndex();
      if (i >= 0) {
        JEditorPane editor = editors[i];
        // Reload the HTML every time so that the images are loaded again
        editor.setText(texts[i]);
        // Take the screenshot after the editor has been laid out with the new text
        EventQueue.invokeLater(() -> label.setIcon(createThumbnail(editor)));
      }
    });

    add(tabs);
    add(label, BorderLayout.EAST);
    setPreferredSize(new Dimension(320, 240));
  }

  private static JEditorPane createEditorPane(HTMLEditorKit kit) {
    JEditorPane editor = new JEditorPane();
    editor.setEditorKit(kit);
    return editor;
  }

  private static String createHtml(String path, String header, String footer) {
    String img = String.format("<p><img src='%s'></p>", path);
    return header + img + footer;
  }

  private static String createSizedImageHtml(String path, String header, String footer) {
    // The actual size of the GIANT_TCR1_2013.jpg image
    int w = 2048;
    int h = 1360;
    String img = String.format("<p><img src='%s' width='%d' height='%d'></p>", path, w, h);
    return header + img + footer;
  }

  private static Icon createThumbnail(JComponent c) {
    // Avoid IllegalArgumentException from BufferedImage when the scaled size is 0
    int w = Math.max(1, Math.round(c.getWidth() * THUMBNAIL_SCALE));
    int h = Math.max(1, Math.round(c.getHeight() * THUMBNAIL_SCALE));
    BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    Graphics2D g2 = image.createGraphics();
    g2.scale(THUMBNAIL_SCALE, THUMBNAIL_SCALE);
    c.print(g2);
    g2.dispose();
    return new ImageIcon(image);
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

class ImageLoadSynchronouslyHtmlEditorKit extends HTMLEditorKit {
  @Override public ViewFactory getViewFactory() {
    return new HTMLEditorKit.HTMLFactory() {
      @Override public View create(Element elem) {
        View view = super.create(elem);
        if (view instanceof ImageView) {
          ((ImageView) view).setLoadsSynchronously(true);
        }
        return view;
      }
    };
  }

  // @Override public Document createDefaultDocument() {
  //   Document doc = super.createDefaultDocument();
  //   ((HTMLDocument) doc).setAsynchronousLoadPriority(-1);
  //   return doc;
  // }
}
