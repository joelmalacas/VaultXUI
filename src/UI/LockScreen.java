package UI;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import Theme.Theme;

public class LockScreen extends JFrame {

    private JPasswordField passwordField;
    private JButton unlockBtn;
    private JLabel errorLabel;
    private static final String MASTER = "admin123"; // placeholder

    public LockScreen() {
        setTitle("VAULT — Gestor de Palavras-passe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(1920, 1080);
        setLocationRelativeTo(null);
        setBackground(Theme.BG_DARK);

        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Background gradient
                GradientPaint gp = new GradientPaint(0, 0, Theme.BG_DARK, getWidth(), getHeight(),
                        new Color(12, 20, 35));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Subtle grid
                g2.setColor(new Color(255,255,255, 6));
                for (int x = 0; x < getWidth(); x += 30)
                    g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 30)
                    g2.drawLine(0, y, getWidth(), y);
                // Glow circle behind lock icon
                RadialGradientPaint rp = new RadialGradientPaint(
                        new Point2D.Float(getWidth()/2f, 200),
                        160,
                        new float[]{0f, 1f},
                        new Color[]{new Color(0,210,180,30), new Color(0,210,180,0)}
                );
                g2.setPaint(rp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setOpaque(false);

        // Close + drag
        JPanel titleBar = buildTitleBar();
        root.add(titleBar, BorderLayout.NORTH);

        // Center form
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(20, 60, 40, 60));

        // Lock icon (drawn)
        JPanel lockIcon = buildLockIcon();
        lockIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(lockIcon);
        center.add(Box.createVerticalStrut(24));

        // Title
        JLabel title = new JLabel("VAULT");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(title);
        center.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel("Gestor de Palavras-passe Seguro");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(sub);
        center.add(Box.createVerticalStrut(44));

        // Label
        JLabel pwLabel = new JLabel("PALAVRA-PASSE MESTRA");
        pwLabel.setFont(Theme.FONT_LABEL);
        pwLabel.setForeground(Theme.ACCENT);
        pwLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(pwLabel);
        center.add(Box.createVerticalStrut(8));

        // Password field
        passwordField = new JPasswordField();
        passwordField.setFont(Theme.FONT_INPUT);
        passwordField.setForeground(Theme.TEXT_PRIMARY);
        passwordField.setCaretColor(Theme.ACCENT);
        passwordField.setBackground(Theme.BG_INPUT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, Theme.BORDER, 1),
                new EmptyBorder(12, 16, 12, 16)
        ));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        passwordField.setEchoChar('●');
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleInputFocus(passwordField);
        center.add(passwordField);
        center.add(Box.createVerticalStrut(8));

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_BODY);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(errorLabel);
        center.add(Box.createVerticalStrut(20));

        // Unlock button
        unlockBtn = buildAccentButton("  DESBLOQUEAR COFRE  ");
        unlockBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(unlockBtn);
        center.add(Box.createVerticalStrut(20));

        // Hint
        JLabel hint = new JLabel("Palavra-passe de demo: admin123");
        hint.setFont(Theme.FONT_SUBTITLE);
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(hint);

        root.add(center, BorderLayout.CENTER);

        // Actions
        unlockBtn.addActionListener(e -> attemptUnlock());
        passwordField.addActionListener(e -> attemptUnlock());

        return root;
    }

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bar.setOpaque(false);

        JButton close = buildCircleButton("✕", Theme.DANGER);
        close.addActionListener(e -> System.exit(0));
        bar.add(close);
        return bar;
    }

    private JPanel buildLockIcon() {
        return new JPanel() {
            { setPreferredSize(new Dimension(80, 90)); setOpaque(false); }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth()/2;
                // Shackle arc
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(cx - 18, 4, 36, 36, 0, 180);
                // Body
                RoundRectangle2D body = new RoundRectangle2D.Float(cx - 24, 34, 48, 40, 10, 10);
                g2.setColor(Theme.BG_CARD);
                g2.fill(body);
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(2));
                g2.draw(body);
                // Keyhole
                g2.setColor(Theme.ACCENT);
                g2.fillOval(cx - 7, 46, 14, 14);
                g2.setColor(Theme.BG_CARD);
                g2.fillRect(cx - 4, 55, 8, 10);
                g2.dispose();
            }
        };
    }

    private void attemptUnlock() {
        String pw = new String(passwordField.getPassword());
        if (pw.equals(MASTER)) {
            dispose();
            new MainWindow().setVisible(true);
        } else {
            errorLabel.setText("Palavra-passe incorreta. Tente novamente.");
            passwordField.setText("");
            // Shake animation
            Timer t = new Timer(30, null);
            int[] dx = {8, -8, 6, -6, 4, -4, 0};
            int[] count = {0};
            Point orig = getLocation();
            t.addActionListener(e2 -> {
                if (count[0] < dx.length) {
                    setLocation(orig.x + dx[count[0]], orig.y);
                    count[0]++;
                } else {
                    setLocation(orig);
                    t.stop();
                }
            });
            t.start();
        }
    }

    private void styleInputFocus(JTextField f) {
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, Theme.BORDER_FOCUS, 2),
                        new EmptyBorder(12, 16, 12, 16)
                ));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, Theme.BORDER, 1),
                        new EmptyBorder(12, 16, 12, 16)
                ));
            }
        });
    }

    static JButton buildAccentButton(String text) {
        JButton btn = new JButton(text) {
            boolean hover = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            }); }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = hover ? Theme.ACCENT : Theme.ACCENT_DIM;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Theme.BG_DARK);
                g2.setFont(Theme.FONT_LABEL);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(Theme.FONT_LABEL);
        btn.setPreferredSize(new Dimension(280, 48));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    static JButton buildCircleButton(String symbol, Color col) {
        JButton btn = new JButton(symbol) {
            boolean hover = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            }); }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hover) {
                    g2.setColor(col);
                    g2.fillOval(0,0,getWidth(),getHeight());
                    g2.setColor(Color.WHITE);
                } else {
                    g2.setColor(new Color(col.getRed(),col.getGreen(),col.getBlue(),60));
                    g2.fillOval(0,0,getWidth(),getHeight());
                    g2.setColor(col);
                }
                g2.setFont(new Font("Dialog", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(22, 22));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}