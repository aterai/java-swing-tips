// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public final class MainPanel extends JPanel {
  private MainPanel() {
    super(new BorderLayout(5, 5));
    JSlider slider1 = createSlider();
    slider1.getModel().addChangeListener(new SliderLabelChangeListener(slider1));

    // @SuppressWarnings("JdkObsolete")
    // Dictionary<Integer, Component> labelTable = new Hashtable<>();
    // List<Component> list = Stream.of("A", "B", "C", "D", "E")
    //     .map(JLabel::new).collect(Collectors.toList());
    // IntStream.range(0, list.size()).boxed()
    //     .forEach(i -> labelTable.put(i, list.get(i)));
    List<String> texts = Arrays.asList("A", "B", "C", "D", "E");
    JSlider slider2 = new JSlider(0, texts.size() - 1, 0);
    SliderLabelChangeListener listener = new SliderLabelChangeListener(slider2);
    slider2.getModel().addChangeListener(listener);
    // slider2.setLabelTable(labelTable);
    slider2.setSnapToTicks(true);
    slider2.setPaintTicks(true);
    slider2.setPaintLabels(true);
    slider2.setMajorTickSpacing(1);
    Object labelTable = slider2.getLabelTable();
    if (labelTable instanceof Map) {
      ((Map<?, ?>) labelTable).forEach((key, value) -> {
        if (key instanceof Integer && value instanceof JLabel) {
          ((JLabel) value).setText(texts.get((Integer) key));
        }
      });
    }
    slider2.setLabelTable(slider2.getLabelTable()); // updateLabelUIs()
    // Highlight the label of the initial value
    listener.stateChanged(new ChangeEvent(slider2.getModel()));

    Box box = Box.createVerticalBox();
    box.add(Box.createVerticalStrut(5));
    box.add(createTitledPanel("Default", createSlider()));
    box.add(Box.createVerticalStrut(5));
    box.add(createTitledPanel("setMajorTickSpacing(10)", slider1));
    box.add(Box.createVerticalStrut(5));
    box.add(createTitledPanel("setMajorTickSpacing(0)", slider2));
    box.add(Box.createVerticalGlue());
    add(box);
    setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    setPreferredSize(new Dimension(320, 240));
    slider1.setValue(40);
  }

  private static JSlider createSlider() {
    JSlider slider = new JSlider(0, 100);
    slider.setMajorTickSpacing(10);
    // slider.setMinorTickSpacing(5);
    slider.setPaintLabels(true);
    slider.setSnapToTicks(true);
    slider.setPaintTicks(true);
    return slider;
  }

  private static Component createTitledPanel(String title, Component c) {
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder(title));
    p.add(c);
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

class SliderLabelChangeListener implements ChangeListener {
  private final JSlider slider;
  private Component prevLabel;
  private Color prevColor;

  protected SliderLabelChangeListener(JSlider slider) {
    this.slider = slider;
  }

  @Override public void stateChanged(ChangeEvent e) {
    BoundedRangeModel m = (BoundedRangeModel) e.getSource();
    Object labelTable = slider.getLabelTable();
    // Only switch the highlight when the knob reaches a value that has a label,
    // so the last passed label stays highlighted between labels.
    // This also works with any minimum value and any custom label table.
    Object label = labelTable instanceof Map ? ((Map<?, ?>) labelTable).get(m.getValue()) : null;
    if (label instanceof Component && !Objects.equals(label, prevLabel)) {
      if (prevLabel != null) {
        // Restore the original label color: JSlider#getForeground() cannot be used
        // because it can be the same as the background color (e.g. WindowsLookAndFeel)
        prevLabel.setForeground(prevColor);
      }
      Component c = (Component) label;
      prevColor = c.getForeground();
      c.setForeground(Color.RED);
      slider.repaint();
      prevLabel = c;
    }
  }
}
