// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.tree.TreePath;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout());
    JTree tree = new JTree();
    tree.setBorder(BorderFactory.createTitledBorder("Ctrl+T: toggle TreeNode"));

    InputMap im = tree.getInputMap(WHEN_FOCUSED);
    int ctrl = InputEvent.CTRL_DOWN_MASK;
    // "toggle" is the action name registered by BasicTreeUI (TreeToggleAction)
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_T, ctrl), "toggle");
    int ctrlShift = ctrl | InputEvent.SHIFT_DOWN_MASK;
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_T, ctrlShift), "toggleExpandedState");
    tree.getActionMap().put("toggleExpandedState", new AbstractAction() {
      @Override public void actionPerformed(ActionEvent e) {
        toggleExpandedState(tree);
      }
    });
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    add(new JScrollPane(tree));
    setPreferredSize(new Dimension(320, 240));
  }

  private static void toggleExpandedState(JTree tree) {
    // The path is null if there is no visible lead row, and JTree ignores null paths
    TreePath path = tree.getPathForRow(tree.getLeadSelectionRow());
    if (tree.isExpanded(path)) {
      tree.collapsePath(path);
    } else {
      tree.expandPath(path); // does nothing if the node is a leaf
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
