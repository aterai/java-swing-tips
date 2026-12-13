// -*- mode:java; encoding:utf-8 -*-
// vim:set fileencoding=utf-8:
// @homepage@

package example;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.Locale;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public final class MainPanel extends JPanel {
  private final JPasswordField passwordField = new JPasswordField(24);
  private final StrengthMeter meter = new StrengthMeter();
  private final JLabel info = new JLabel(" ");

  private MainPanel() {
    super(new BorderLayout());
    char defaultEchoChar = passwordField.getEchoChar();
    JCheckBox showPassword = new JCheckBox("Show password");
    showPassword.addActionListener(e -> {
      boolean show = showPassword.isSelected();
      passwordField.setEchoChar(show ? (char) 0 : defaultEchoChar);
    });
    passwordField.getDocument().addDocumentListener(new DocumentListener() {
      @Override public void insertUpdate(DocumentEvent e) {
        updateStrength();
      }

      @Override public void removeUpdate(DocumentEvent e) {
        updateStrength();
      }

      @Override public void changedUpdate(DocumentEvent e) {
        // not needed: a plain document does not fire attribute changes
      }
    });
    info.setFont(info.getFont().deriveFont(Font.PLAIN));

    JPanel p = new JPanel(new GridBagLayout());
    p.setBorder(BorderFactory.createTitledBorder("Password"));
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.weightx = 1d;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.insets = new Insets(4, 8, 4, 8);
    p.add(passwordField, c);
    p.add(meter, c);
    p.add(showPassword, c);
    p.add(info, c);

    add(p, BorderLayout.NORTH);
    setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    setPreferredSize(new Dimension(320, 240));
  }

  private void updateStrength() {
    char[] password = passwordField.getPassword();
    try {
      PasswordScore score = PasswordScorer.evaluate(password);
      meter.setStrength(score.getStrength());
      info.setText(password.length == 0 ? " " : score.toString());
    } finally {
      // Clear the copy of the password as soon as it has been evaluated
      Arrays.fill(password, '\0');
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

enum Strength {
  NONE("", Color.GRAY),
  WEAK("Weak", new Color(0xE5_39_35)),
  FAIR("Fair", new Color(0xFB_C0_2D)),
  GOOD("Good", new Color(0x1E_88_E5)),
  STRONG("Strong", new Color(0x43_A0_47));

  private final String label;
  private final Color color;

  Strength(String label, Color color) {
    this.label = label;
    this.color = color;
  }

  public String getLabel() {
    return label;
  }

  public Color getColor() {
    return color;
  }
}

final class PasswordScore {
  private final Strength strength;
  private final double bits;
  private final int length;
  private final double effectiveLength;
  private final int poolSize;

  /* default */ PasswordScore(
      Strength strength, double bits, int length, double effectiveLength, int poolSize) {
    this.strength = strength;
    this.bits = bits;
    this.length = length;
    this.effectiveLength = effectiveLength;
    this.poolSize = poolSize;
  }

  public Strength getStrength() {
    return strength;
  }

  @Override public String toString() {
    String fmt = "%.1f bits (length: %d, effective: %.1f, pool: %d)";
    return String.format(Locale.ENGLISH, fmt, bits, length, effectiveLength, poolSize);
  }
}

// A simplified entropy estimate: effective length * log2(pool size)
// See also NIST SP 800-63B and zxcvbn for more realistic estimates
final class PasswordScorer {
  public static final int MIN_LENGTH = 8;
  public static final double FAIR_BITS = 40d;
  public static final double GOOD_BITS = 60d;
  public static final double STRONG_BITS = 80d;
  // The weight of a character that is predictable from the previous ones
  private static final double PENALTY = .2;
  private static final int LOWER = 26;
  private static final int UPPER = 26;
  private static final int DIGIT = 10;
  private static final int SYMBOL = 33;
  private static final int OTHER = 100;
  // A tiny blocklist for the demo, a real application should check a list of
  // commonly used, expected, or compromised passwords
  private static final String[] BLOCKLIST = {
      "password", "qwerty", "asdfgh", "zxcvbn", "letmein", "welcome", "admin",
      "iloveyou", "monkey", "dragon", "football", "baseball", "sunshine",
      "princess", "trustno1", "master", "shadow", "superman"
  };

  private PasswordScorer() {
    /* Singleton */
  }

  public static PasswordScore evaluate(char[] password) {
    int[] cps = toLowerCodePoints(password);
    try {
      int length = cps.length;
      int pool = poolSize(password);
      double effective = effectiveLength(cps);
      double bits = pool > 0 ? effective * Math.log(pool) / Math.log(2d) : 0d;
      return new PasswordScore(toStrength(length, bits), bits, length, effective, pool);
    } finally {
      Arrays.fill(cps, 0);
    }
  }

  private static Strength toStrength(int length, double bits) {
    Strength strength;
    if (length == 0) {
      strength = Strength.NONE;
    } else if (length < MIN_LENGTH || bits < FAIR_BITS) {
      strength = Strength.WEAK;
    } else if (bits < GOOD_BITS) {
      strength = Strength.FAIR;
    } else if (bits < STRONG_BITS) {
      strength = Strength.GOOD;
    } else {
      strength = Strength.STRONG;
    }
    return strength;
  }

  private static int[] toLowerCodePoints(char[] password) {
    int[] cps = new int[Character.codePointCount(password, 0, password.length)];
    int i = 0;
    int j = 0;
    while (i < password.length) {
      int cp = Character.codePointAt(password, i);
      cps[j++] = Character.toLowerCase(cp);
      i += Character.charCount(cp);
    }
    return cps;
  }

  private static int poolSize(char[] password) {
    boolean lower = false;
    boolean upper = false;
    boolean digit = false;
    boolean symbol = false;
    boolean other = false;
    int i = 0;
    while (i < password.length) {
      int cp = Character.codePointAt(password, i);
      if (cp >= 'a' && cp <= 'z') {
        lower = true;
      } else if (cp >= 'A' && cp <= 'Z') {
        upper = true;
      } else if (cp >= '0' && cp <= '9') {
        digit = true;
      } else if (cp >= ' ' && cp <= '~') {
        symbol = true;
      } else {
        other = true;
      }
      i += Character.charCount(cp);
    }
    return (lower ? LOWER : 0) + (upper ? UPPER : 0) + (digit ? DIGIT : 0)
        + (symbol ? SYMBOL : 0) + (other ? OTHER : 0);
  }

  private static double effectiveLength(int[] cps) {
    boolean[] inWord = markBlocklistWords(cps);
    double total = 0d;
    int prevDelta = 0;
    for (int i = 0; i < cps.length; i++) {
      int cp = cps[i];
      double weight = 1d;
      int delta = 0;
      if (i > 0) {
        int prev = cps[i - 1];
        boolean sameKind = isSequenceKind(prev, cp);
        delta = sameKind ? cp - prev : 0;
        if (inWord[i]) {
          // The rest of a blocklisted word, only its first character counts
          weight = PENALTY;
        } else if (cp == prev) {
          // A repeated character: aa, 11
          weight = PENALTY;
        } else if (Math.abs(delta) == 1 && delta == prevDelta) {
          // The third or later character of a sequence: abc, 321
          weight = PENALTY;
        }
      }
      prevDelta = delta;
      total += weight;
    }
    return total;
  }

  private static boolean isSequenceKind(int a, int b) {
    boolean letters = Character.isLetter(a) && Character.isLetter(b);
    boolean digits = Character.isDigit(a) && Character.isDigit(b);
    return letters || digits;
  }

  // Marks the characters of a blocklisted word except for its first character
  private static boolean[] markBlocklistWords(int[] cps) {
    boolean[] inWord = new boolean[cps.length];
    for (String word : BLOCKLIST) {
      int len = word.length();
      for (int start = 0; start + len <= cps.length; start++) {
        if (matches(cps, start, word)) {
          Arrays.fill(inWord, start + 1, start + len, true);
        }
      }
    }
    return inWord;
  }

  private static boolean matches(int[] cps, int start, String word) {
    boolean match = true;
    for (int k = 0; k < word.length() && match; k++) {
      match = cps[start + k] == word.charAt(k);
    }
    return match;
  }
}

final class StrengthMeter extends JPanel {
  private static final Strength[] LEVELS = {
      Strength.WEAK, Strength.FAIR, Strength.GOOD, Strength.STRONG
  };
  private final Segment[] segments = new Segment[LEVELS.length];
  private Strength strength = Strength.NONE;

  /* default */ StrengthMeter() {
    super(new GridLayout(1, LEVELS.length, 4, 0));
    setOpaque(false);
    for (int i = 0; i < LEVELS.length; i++) {
      segments[i] = new Segment(LEVELS[i]);
      add(segments[i]);
    }
    setStrength(Strength.NONE);
  }

  public Strength getStrength() {
    return strength;
  }

  public void setStrength(Strength strength) {
    this.strength = strength;
    // NONE lights no segment, WEAK lights the first one, ..., STRONG lights all
    int level = strength.ordinal();
    for (int i = 0; i < segments.length; i++) {
      segments[i].setState(i < level, i == level - 1);
    }
    String text = strength == Strength.NONE ? "None" : strength.getLabel();
    getAccessibleContext().setAccessibleDescription("Password strength: " + text);
  }
}

// A label with a rounded bar above the text
final class Segment extends JLabel {
  private static final Color OFF = new Color(0xD0_D0_D0);
  private static final int BAR_HEIGHT = 6;
  private static final int BAR_GAP = 4;
  private final Color litColor;
  private boolean lit;
  private boolean current;

  /* default */ Segment(Strength strength) {
    super(strength.getLabel(), CENTER);
    this.litColor = strength.getColor();
    setBorder(BorderFactory.createEmptyBorder(BAR_HEIGHT + BAR_GAP, 0, 0, 0));
  }

  @Override public void updateUI() {
    super.updateUI();
    applyState();
  }

  public void setState(boolean isLit, boolean isCurrent) {
    this.lit = isLit;
    this.current = isCurrent;
    applyState();
    repaint();
  }

  private void applyState() {
    Font font = UIManager.getFont("Label.font");
    if (font != null) {
      setFont(font.deriveFont(current ? Font.BOLD : Font.PLAIN));
    }
    Color fg = UIManager.getColor(current ? "Label.foreground" : "Label.disabledForeground");
    setForeground(fg == null ? Color.GRAY : fg);
  }

  @Override protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setPaint(lit ? litColor : OFF);
    double h = BAR_HEIGHT;
    g2.fill(new RoundRectangle2D.Double(0d, 0d, getWidth(), h, h, h));
    g2.dispose();
    super.paintComponent(g);
  }
}
