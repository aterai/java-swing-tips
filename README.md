java-swing-tips
===============
Introduce the `GUI` program of `Java Swing` using **small source code examples**.

<img src="https://lh3.ggpht.com/_9Z4BYR88imo/TQslJy3MxYI/AAAAAAAAAts/xrxOCvbp-0A/s800/screenshots.png" />

- https://ateraimemo.com/Swing.html
- https://ateraimemo.com/en/Swing.html
- https://ateraimemo.com/ja/Swing.html
- https://java-swing-tips.blogspot.com/

What is Swing?
---------------
[About the JFC and Swing (The Java™ Tutorials)][0]

Licence
---------------
- The source code is released under the MIT license.
    - https://github.com/aterai/java-swing-tips/blob/main/LICENSE.txt

Policy
---------------
- **What we want most are samples** [Memories of a Tutorial - Backnumbers: Steps to Phantasien][1]
- **`SSCCE`** [Short, Self Contained, Correct Example][2]
- **`MCVE`** [How to create a Minimal, Complete, and Verifiable example - Help Center - Stack Overflow][3]

javax.swing.JComponent
---------------
- [JTable](https://ateraimemo.com/en/Swing/_JTable.html)
    - [CellEditor CellRenderer](https://ateraimemo.com/en/Swing/_CellEditor.html)
    - [JTableHeader TableColumn](https://ateraimemo.com/en/Swing/_JTableHeader.html)
    - [TableRowSorter RowFilter](https://ateraimemo.com/en/Swing/_TableRowSorter.html)
    - [JDK1.5.0](https://ateraimemo.com/en/Swing/_JTable1.5.0.html)
- [JTree](https://ateraimemo.com/en/Swing/_JTree.html)
    - [TreeCellEditor](https://ateraimemo.com/en/Swing/_TreeCellEditor.html)
    - [TreeCellRenderer](https://ateraimemo.com/en/Swing/_TreeCellRenderer.html)
- [JTextComponent](https://ateraimemo.com/en/Swing/_JTextComponent.html)
    - [JTextField JPasswordField JFormattedTextField](https://ateraimemo.com/en/Swing/_JTextField.html)
    - [JTextPane JEditorPane](https://ateraimemo.com/en/Swing/_JTextPane.html)
    - [JTextArea](https://ateraimemo.com/en/Swing/_JTextArea.html)
- [JButton AbstractButton](https://ateraimemo.com/en/Swing/_JButton.html)
    - [JCheckBox JCheckBoxMenuItem](https://ateraimemo.com/en/Swing/_JCheckBox.html)
    - [JRadioButton JToggleButton ButtonGroup](https://ateraimemo.com/en/Swing/_JRadioButton.html)
- [JComboBox](https://ateraimemo.com/en/Swing/_JComboBox.html)
- [JTabbedPane](https://ateraimemo.com/en/Swing/_JTabbedPane.html)
- [JScrollPane JViewport JScrollBar](https://ateraimemo.com/en/Swing/_JScrollPane.html)
- [JMenuBar JToolBar JMenu JMenuItem JSeparator](https://ateraimemo.com/en/Swing/_JMenuBar.html)
- [JPopupMenu](https://ateraimemo.com/en/Swing/_JPopupMenu.html)
- [JLayer](https://ateraimemo.com/en/Swing/_JLayer.html)
- [JList](https://ateraimemo.com/en/Swing/_JList.html)
- [JLabel](https://ateraimemo.com/en/Swing/_JLabel.html)
- [JFrame JDialog JWindow](https://ateraimemo.com/en/Swing/_JFrame.html)
- [JSlider](https://ateraimemo.com/en/Swing/_JSlider.html)
- [JToolTip](https://ateraimemo.com/en/Swing/_JToolTip.html)
- [JInternalFrame JLayeredPane JDesktopPane](https://ateraimemo.com/en/Swing/_JInternalFrame.html)
- [JProgressBar ProgressMonitor](https://ateraimemo.com/en/Swing/_JProgressBar.html)
- [JFileChooser](https://ateraimemo.com/en/Swing/_JFileChooser.html)
- [JSpinner](https://ateraimemo.com/en/Swing/_JSpinner.html)
- [JPanel](https://ateraimemo.com/en/Swing/_JPanel.html)
- [JSplitPane](https://ateraimemo.com/en/Swing/_JSplitPane.html)
- [JOptionPane](https://ateraimemo.com/en/Swing/_JOptionPane.html)
- [JColorChooser](https://ateraimemo.com/en/Swing/_JColorChooser.html)

Others
---------------
- [Graphics](https://ateraimemo.com/en/Swing/_Graphics.html)
- [Animation](https://ateraimemo.com/en/Swing/_Animation.html)
- [LayoutManager](https://ateraimemo.com/en/Swing/_Layout.html)
- [Border](https://ateraimemo.com/en/Swing/_Border.html)
- [Focus](https://ateraimemo.com/en/Swing/_Focus.html)
- [LookAndFeel](https://ateraimemo.com/en/Swing/_LookAndFeel.html)
- [Hyperlink Html](https://ateraimemo.com/en/Swing/_Hyperlink.html)
- [DragAndDrop](https://ateraimemo.com/en/Swing/_DnD.html)
- [Font](https://ateraimemo.com/en/Swing/_Font.html)
- [Calendar](https://ateraimemo.com/en/Swing/_Calendar.html)
- [SwingWorker](https://ateraimemo.com/en/Swing/_SwingWorker.html)
- [File](https://ateraimemo.com/en/Swing/_File.html)
- [Cursor](https://ateraimemo.com/en/Swing/_Cursor.html)
- [TrayIcon](https://ateraimemo.com/en/Swing/_TrayIcon.html)
- [Clock](https://ateraimemo.com/en/Swing/_Clock.html)
- [Sound](https://ateraimemo.com/en/Swing/_Sound.html)
- [Others](https://ateraimemo.com/en/Swing/_Others.html)

[0]: https://docs.oracle.com/javase/tutorial/uiswing/start/about.html
[1]: https://steps.dodgson.org/bn/2007/07/06/
[2]: https://sscce.org/
[3]: https://stackoverflow.com/help/mcve

## AI coding agents

- [AGENTS.md](AGENTS.md): instructions for AI coding agents (Japanese, with an English summary).
- `.claude/`: shared [Claude Code](https://code.claude.com/docs) settings.
    - A `PostToolUse` hook runs `ant clean compile pmd checkstyle` for the edited example. It needs `sh`, `jq` and `ant` on `PATH`, and does nothing if any of them is missing. PMD and Checkstyle run only when `PMD_HOME` and `CHECKSTYLE_HOME` are set.
    - `/refactor-example <Name>` skill: debug and refactor one example and sync its `index.wiki`.
