// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.ParagraphView;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.text.StyledEditorKit;
import javax.swing.text.ViewFactory;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    MutableAttributeSet charAttr = new SimpleAttributeSet();
    StyleConstants.setForeground(charAttr, Color.RED);
    StyleConstants.setFontSize(charAttr, 32);

    // The line spacing is a factor of the row height, so larger fonts get wider gaps
    MutableAttributeSet paragraphAttr = new SimpleAttributeSet();
    StyleConstants.setLineSpacing(paragraphAttr, .5f);
    // StyleConstants.setSpaceAbove(paragraphAttr, 5f);
    // StyleConstants.setSpaceBelow(paragraphAttr, 5f);
    // StyleConstants.setLeftIndent(paragraphAttr, 5f);
    // StyleConstants.setRightIndent(paragraphAttr, 5f);
    JTextPane editor1 = new JTextPane();
    // Paragraphs inserted later inherit the attributes of the initial empty paragraph
    editor1.setParagraphAttributes(paragraphAttr, false);
    setSampleText(editor1, charAttr);

    // StyleSheet styleSheet = new StyleSheet();
    // styleSheet.addRule("body {font-size: 24pt; line-height: 2.0}"); // XXX
    // HTMLEditorKit htmlEditorKit = new HTMLEditorKit();
    // htmlEditorKit.setStyleSheet(styleSheet);
    // editor1.setEditorKit(htmlEditorKit);
    // editor1.setText("<html><body>123<br />***<br />111<font size='32'>123<br />999</font>");

    JTextPane editor2 = new JTextPane();
    editor2.setEditorKit(new BottomInsetEditorKit());
    setSampleText(editor2, charAttr);

    JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
    sp.setTopComponent(new JScrollPane(editor1));
    sp.setBottomComponent(new JScrollPane(editor2));
    sp.setResizeWeight(.5);
    add(sp);
    setPreferredSize(new Dimension(320, 240));
  }

  private static void setSampleText(JTextPane textPane, AttributeSet attr) {
    textPane.setText("12341234\n1234 567890 5555 66666 77777\n88 999999 ");
    try {
      StyledDocument doc = textPane.getStyledDocument();
      doc.insertString(doc.getLength(), "134500698\n", attr);
    } catch (BadLocationException ex) {
      // should never happen
      RuntimeException wrap = new StringIndexOutOfBoundsException(ex.offsetRequested());
      wrap.initCause(ex);
      throw wrap;
    }
    // StyledDocument doc = new DefaultStyledDocument();
    // MutableAttributeSet a = new SimpleAttributeSet();
    // StyleConstants.setLineSpacing(a, .5f);
    // doc.setParagraphAttributes(0, doc.getLength() - 1, a, false);
    // textPane.setStyledDocument(doc);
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

class BottomInsetEditorKit extends StyledEditorKit {
  @Override public ViewFactory getViewFactory() {
    ViewFactory defaultFactory = super.getViewFactory();
    return elem -> AbstractDocument.ParagraphElementName.equals(elem.getName())
        ? new BottomInsetParagraphView(elem)
        : defaultFactory.create(elem);
  }
}

class BottomInsetParagraphView extends ParagraphView {
  protected BottomInsetParagraphView(Element element) {
    super(element);
  }

  // This inset is added once per paragraph, not between its wrapped rows
  @Override protected short getBottomInset() {
    return 5;
  }
}
