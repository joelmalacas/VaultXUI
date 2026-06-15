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
    private JCheckBox showPasswordCheck;
    private static final String MASTER = "admin123"; // placeholder
    private static final char ECHO_CHAR = '●';

    public LockScreen() {
        setTitle("VAULT — Gestor de Palavras-passe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screen);
        setLocationRelativeTo(null);
        setBackground(Theme.BG_DARK);

        setContentPane(buildContent());

        SwingUtilities.invokeLater(() -> passwordField.requestFocusInWindow());
    }

    private JLayeredPane buildContent() {
        JLayeredPane layered = new JLayeredPane();

        // ---- Camada de fundo: ocupa SEMPRE o ecrã todo e centra o card ----
        JPanel background = new JPanel(new GridBagLayout()) {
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
                g2.setColor(new Color(255, 255, 255, 6));
                for (int x = 0; x < getWidth(); x += 30)
                    g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 30)
                    g2.drawLine(0, y, getWidth(), y);
                // Glow circle behind lock icon (centrado no ecrã)
                RadialGradientPaint rp = new RadialGradientPaint(
                        new Point2D.Float(getWidth() / 2f, getHeight() / 2f - 220),
                        260,
                        new float[]{0f, 1f},
                        new Color[]{new Color(0, 210, 180, 35), new Color(0, 210, 180, 0)}
                );
                g2.setPaint(rp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        background.setOpaque(false);
        // GridBagLayout sem constraints especiais => centra na célula (0,0)
        // que ocupa todo o espaço disponível.
        background.add(buildCard(), new GridBagConstraints());

        // ---- Camada da frente: barra superior sobreposta, não afeta o centro ----
        JPanel titleBar = buildTitleBar();
        titleBar.setOpaque(false);

        layered.setLayout(new LayerLayout());
        layered.add(background, Integer.valueOf(0));
        layered.add(titleBar, Integer.valueOf(1));
        layered.putClientProperty("background", background);
        layered.putClientProperty("titleBar", titleBar);

        return layered;
    }

    /**
     * LayoutManager simples: a camada de fundo ocupa todo o espaço;
     * a barra de título fica fixa no topo com altura própria.
     */
    private static class LayerLayout implements LayoutManager {
        @Override public void addLayoutComponent(String name, Component comp) {}
        @Override public void removeLayoutComponent(Component comp) {}
        @Override public Dimension preferredLayoutSize(Container parent) { return parent.getSize(); }
        @Override public Dimension minimumLayoutSize(Container parent) { return parent.getSize(); }

        @Override
        public void layoutContainer(Container parent) {
            int w = parent.getWidth();
            int h = parent.getHeight();
            for (Component c : parent.getComponents()) {
                if (c == ((JLayeredPane) parent).getClientProperty("titleBar")) {
                    int barHeight = c.getPreferredSize().height;
                    c.setBounds(0, 0, w, Math.max(barHeight, 56));
                } else {
                    c.setBounds(0, 0, w, h);
                }
            }
        }
    }

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(16, 24, 0, 24));

        JLabel brand = new JLabel("VAULT");
        brand.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 15f));
        brand.setForeground(Theme.TEXT_MUTED);
        bar.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JButton close = buildCircleButton("✕", Theme.DANGER);
        close.addActionListener(e -> System.exit(0));
        right.add(close);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    /**
     * Card central com largura fixa, para que o formulário não se estique
     * por todo o ecrã e mantenha boa legibilidade em qualquer resolução.
     */
    private JPanel buildCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(56, 72, 56, 72));
        card.setPreferredSize(new Dimension(660, 760));
        card.setMaximumSize(new Dimension(660, 760));

        // Lock icon (maior)
        JPanel lockIcon = buildLockIcon();
        lockIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lockIcon);
        card.add(Box.createVerticalStrut(28));

        // Title
        JLabel title = new JLabel("VAULT");
        title.setFont(Theme.FONT_TITLE.deriveFont(Font.BOLD, 52f));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(10));

        JLabel sub = new JLabel("Gestor de Palavras-passe Seguro");
        sub.setFont(Theme.FONT_SUBTITLE.deriveFont(18f));
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(sub);
        card.add(Box.createVerticalStrut(50));

        // Label
        JLabel pwLabel = new JLabel("PALAVRA-PASSE MESTRA");
        pwLabel.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 14f));
        pwLabel.setForeground(Theme.ACCENT);
        pwLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(pwLabel);
        card.add(Box.createVerticalStrut(10));

        // Password field (maior)
        passwordField = new JPasswordField();
        passwordField.setFont(Theme.FONT_INPUT.deriveFont(22f));
        passwordField.setForeground(Theme.TEXT_PRIMARY);
        passwordField.setCaretColor(Theme.ACCENT);
        passwordField.setBackground(Theme.BG_INPUT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, Theme.BORDER, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        passwordField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 60));
        passwordField.setEchoChar(ECHO_CHAR);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleInputFocus(passwordField);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(10));

        // Toggle "Mostrar palavra-passe"
        showPasswordCheck = new JCheckBox("Mostrar palavra-passe");
        showPasswordCheck.setFont(Theme.FONT_BODY.deriveFont(14f));
        showPasswordCheck.setForeground(Theme.TEXT_SECONDARY);
        showPasswordCheck.setOpaque(false);
        showPasswordCheck.setFocusPainted(false);
        showPasswordCheck.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showPasswordCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPasswordCheck.addActionListener(e ->
                passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : ECHO_CHAR));
        card.add(showPasswordCheck);
        card.add(Box.createVerticalStrut(16));

        // Error label (com espaço reservado fixo para não "saltar" o layout)
        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_BODY.deriveFont(15f));
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setPreferredSize(new Dimension(Integer.MAX_VALUE, 24));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(24));

        // Unlock button (maior, largura total do card)
        unlockBtn = buildAccentButton("DESBLOQUEAR COFRE");
        unlockBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        unlockBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        unlockBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 60));
        card.add(unlockBtn);
        card.add(Box.createVerticalStrut(24));

        // Actions
        unlockBtn.addActionListener(e -> attemptUnlock());
        passwordField.addActionListener(e -> attemptUnlock());

        return card;
    }

    private JPanel buildLockIcon() {
        return new JPanel() {
            { setPreferredSize(new Dimension(120, 132)); setOpaque(false); }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth() / 2;
                // Shackle arc
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(cx - 27, 6, 54, 54, 0, 180);
                // Body
                RoundRectangle2D body = new RoundRectangle2D.Float(cx - 36, 51, 72, 60, 14, 14);
                g2.setColor(Theme.BG_CARD);
                g2.fill(body);
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(3));
                g2.draw(body);
                // Keyhole
                g2.setColor(Theme.ACCENT);
                g2.fillOval(cx - 10, 69, 20, 20);
                g2.setColor(Theme.BG_CARD);
                g2.fillRect(cx - 6, 82, 12, 15);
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
                        new RoundedBorder(10, Theme.BORDER_FOCUS, 2),
                        new EmptyBorder(14, 18, 14, 18)
                ));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(10, Theme.BORDER, 1),
                        new EmptyBorder(14, 18, 14, 18)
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
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Theme.BG_DARK);
                g2.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 16f));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 16f));
        btn.setPreferredSize(new Dimension(280, 60));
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
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.setColor(Color.WHITE);
                } else {
                    g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 60));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.setColor(col);
                }
                g2.setFont(new Font("Dialog", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(34, 34));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}