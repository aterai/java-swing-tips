// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.TreeSelectionListener;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout(5, 5));
    JTree tree = new JTree();
    tree.setEditable(true);
    // DefaultTreeCellEditor registers itself as a TreeSelectionListener of the JTree,
    // so remove the previous one whenever the cell editor is replaced
    tree.addPropertyChangeListener(JTree.CELL_EDITOR_PROPERTY, e -> {
      Object editor = e.getOldValue();
      if (editor instanceof TreeSelectionListener) {
        tree.removeTreeSelectionListener((TreeSelectionListener) editor);
      }
    });

    JCheckBox check = new JCheckBox("InvokesStopCellEditing");
    check.addActionListener(e -> tree.setInvokesStopCellEditing(check.isSelected()));

    add(check, BorderLayout.NORTH);
    add(new JScrollPane(tree));
    add(new JTextField(), BorderLayout.SOUTH);
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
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
