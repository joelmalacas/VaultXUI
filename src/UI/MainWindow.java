package UI;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import Theme.Theme;
import Security.PasswordEntry;

public class MainWindow extends JFrame {

    private final List<PasswordEntry> entries = new ArrayList<>();
    private final DefaultListModel<PasswordEntry> listModel = new DefaultListModel<>();
    private JList<PasswordEntry> entryList;
    private JTextField searchField;
    private JPanel detailPanel;
    private String currentCategory = "Todas";
    private PasswordEntry selectedEntry;
    private JLabel countLabel;

    public MainWindow() {
        setTitle("VAULT");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screen);
        setLocationRelativeTo(null);

        seedData();
        buildUI();
        filterEntries("");
    }

    private void seedData() {
        entries.add(new PasswordEntry("GitHub", "dev_user", "dev@email.com", "https://github.com", "Gh!2024secure#X", "Desenvolvimento"));
        entries.add(new PasswordEntry("Gmail", "joao.silva", "joao@gmail.com", "https://gmail.com", "gMail_p@ss99", "Email"));
        entries.add(new PasswordEntry("Netflix", "joaosilva", "joao@gmail.com", "https://netflix.com", "netfl1x2024!", "Entretenimento"));
        entries.add(new PasswordEntry("Banco CGD", "joao.silva.99", "joao@gmail.com", "https://cgd.pt", "BanC0_S3gur0#", "Financeiro"));
        entries.add(new PasswordEntry("LinkedIn", "joao-silva", "joao@gmail.com", "https://linkedin.com", "Link3d!nPro", "Trabalho"));
        entries.add(new PasswordEntry("AWS", "jsilva_admin", "aws@company.com", "https://aws.amazon.com", "Aws!Admin$2024XY", "Desenvolvimento"));
        entries.add(new PasswordEntry("Twitter", "joao_pt", "joao@gmail.com", "https://twitter.com", "tw1tt3r!", "Social"));
        entries.add(new PasswordEntry("Spotify", "joaosilva", "joao@gmail.com", "https://spotify.com", "sp0t!fy99", "Entretenimento"));
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.BG_DARK);
                g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        root.setOpaque(false);

        // Title drag bar
        root.add(buildTitleBar(), BorderLayout.NORTH);

        // Main layout: sidebar | list | detail
        JSplitPane split1 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildSidebar(), buildCenterPanel());
        split1.setDividerSize(2);
        split1.setDividerLocation(300);
        split1.setBorder(null);
        split1.setBackground(Theme.BORDER);

        detailPanel = buildDetailPlaceholder();
        JSplitPane split2 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, split1, detailPanel);
        split2.setDividerSize(2);
        split2.setDividerLocation((int) (getWidth() * 0.60));
        split2.setBorder(null);
        split2.setBackground(Theme.BORDER);

        root.add(split2, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ─── Title Bar ─────────────────────────────────────────────────────────────
    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_PANEL);
        bar.setBorder(BorderFactory.createMatteBorder(0,0,1,0, Theme.BORDER));
        bar.setPreferredSize(new Dimension(0, 64));

        // Logo
        JLabel logo = new JLabel("   ■ VAULT");
        logo.setFont(new Font("Courier New", Font.BOLD, 30));
        logo.setForeground(Theme.ACCENT);
        bar.add(logo, BorderLayout.WEST);

        // Window controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 13));
        controls.setOpaque(false);
        JButton min  = LockScreen.buildCircleButton("─", Theme.WARN);
        JButton close= LockScreen.buildCircleButton("✕", Theme.DANGER);
        min.addActionListener(e -> setState(JFrame.ICONIFIED));
        close.addActionListener(e -> System.exit(0));
        controls.add(min);
        controls.add(close);
        controls.setBorder(new EmptyBorder(0,0,0,18));
        bar.add(controls, BorderLayout.EAST);

        // Drag
        Point[] dragOrig = {null};
        bar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragOrig[0] = e.getPoint(); }
        });
        bar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (dragOrig[0] != null) {
                    setLocation(getX() + e.getX() - dragOrig[0].x,
                            getY() + e.getY() - dragOrig[0].y);
                }
            }
        });
        return bar;
    }

    // ─── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.BG_PANEL);
        side.setBorder(BorderFactory.createMatteBorder(0,0,0,1, Theme.BORDER));
        side.setPreferredSize(new Dimension(300, 0));

        side.add(Box.createVerticalStrut(24));

        // Add entry button
        JButton addBtn = buildSidebarActionBtn("+ Nova Entrada");
        addBtn.addActionListener(e -> openEntryDialog(null));
        side.add(addBtn);
        side.add(Box.createVerticalStrut(32));

        // Section label
        side.add(sideLabel("CATEGORIAS"));
        side.add(Box.createVerticalStrut(12));

        String[] cats = {"Todas", "Email", "Trabalho", "Desenvolvimento", "Financeiro", "Social", "Entretenimento"};
        String[] icons = {"◈", "✉", "💼", "</>" , "₿", "◎", "▶"};
        for (int i = 0; i < cats.length; i++) {
            String cat = cats[i];
            String icon = icons[i];
            JButton btn = buildCatButton(icon + "   " + cat, cat.equals("Todas"));
            btn.addActionListener(e -> {
                currentCategory = cat;
                filterEntries(searchField.getText());
                // update button styles
                for (Component c2 : side.getComponents())
                    if (c2 instanceof JButton) ((JButton) c2).repaint();
                btn.repaint();
            });
            side.add(btn);
        }

        side.add(Box.createVerticalGlue());

        // Lock button
        JButton lockBtn = buildSidebarActionBtn("⬤  Bloquear");
        lockBtn.addActionListener(e -> { dispose(); new LockScreen().setVisible(true); });
        side.add(lockBtn);
        side.add(Box.createVerticalStrut(30));

        return side;
    }

    private JLabel sideLabel(String text) {
        JLabel l = new JLabel("   " + text);
        l.setFont(new Font("Courier New", Font.BOLD, 30));
        l.setForeground(Theme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return l;
    }

    private JButton buildSidebarActionBtn(String text) {
        JButton btn = new JButton(text) {
            boolean hover = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e){hover=true;repaint();}
                public void mouseExited(MouseEvent e){hover=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(hover){g2.setColor(Theme.ACCENT);g2.fillRoundRect(12,3,getWidth()-24,getHeight()-6,12,12);}
                g2.setColor(hover?Theme.BG_DARK:Theme.ACCENT);
                g2.setFont(new Font("Courier New",Font.BOLD,15));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Courier New",Font.BOLD,15));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        btn.setPreferredSize(new Dimension(264, 54));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBorderPainted(false);btn.setContentAreaFilled(false);btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private final Map<String, Boolean> catHover = new HashMap<>();
    private JButton buildCatButton(String text, boolean selected) {
        String rawCat = text.substring(4).trim(); // strip icon
        JButton btn = new JButton(text) {
            boolean hover = false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hover=true;repaint();}
                public void mouseExited(MouseEvent e){hover=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = currentCategory.equals(rawCat);
                if(active){
                    g2.setColor(Theme.ACCENT_GLOW);
                    g2.fillRoundRect(8,1,getWidth()-16,getHeight()-2,8,8);
                    g2.setColor(Theme.ACCENT);
                    g2.fillRoundRect(5,getHeight()/2-13,4,26,2,2);
                } else if(hover){
                    g2.setColor(new Color(255,255,255,12));
                    g2.fillRoundRect(8,1,getWidth()-16,getHeight()-2,8,8);
                }
                g2.setColor(active?Theme.ACCENT:hover?Theme.TEXT_PRIMARY:Theme.TEXT_SECONDARY);
                g2.setFont(Theme.FONT_BODY.deriveFont(16f));
                g2.drawString(getText(), 24, (getHeight()+g2.getFontMetrics().getAscent()-g2.getFontMetrics().getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(Theme.FONT_BODY.deriveFont(16f));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setPreferredSize(new Dimension(264, 48));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorderPainted(false);btn.setContentAreaFilled(false);btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─── Center panel (search + list) ─────────────────────────────────────────
    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_DARK);

        // Search bar
        JPanel searchBar = new JPanel(new BorderLayout());
        searchBar.setBackground(Theme.BG_PANEL);
        searchBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
                new EmptyBorder(16,20,16,20)
        ));

        searchField = new JTextField();
        searchField.setFont(Theme.FONT_INPUT.deriveFont(18f));
        searchField.setForeground(Theme.TEXT_PRIMARY);
        searchField.setBackground(Theme.BG_INPUT);
        searchField.setCaretColor(Theme.ACCENT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, Theme.BORDER, 1),
                new EmptyBorder(14,18,14,18)
        ));
        searchField.putClientProperty("JTextField.placeholderText","Pesquisar...");
        // Custom placeholder
        searchField.setText("Pesquisar entradas...");
        searchField.setForeground(Theme.TEXT_MUTED);
        searchField.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){
                if(searchField.getText().equals("Pesquisar entradas...")){
                    searchField.setText("");searchField.setForeground(Theme.TEXT_PRIMARY);
                }
                searchField.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8,Theme.BORDER_FOCUS,2),new EmptyBorder(14,18,14,18)));
            }
            public void focusLost(FocusEvent e){
                if(searchField.getText().isEmpty()){
                    searchField.setText("Pesquisar entradas...");searchField.setForeground(Theme.TEXT_MUTED);
                }
                searchField.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8,Theme.BORDER,1),new EmptyBorder(14,18,14,18)));
            }
        });
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){onSearch();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){onSearch();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){onSearch();}
            void onSearch(){
                String q=searchField.getText();
                if(!q.equals("Pesquisar entradas...")) filterEntries(q);
            }
        });
        searchBar.add(searchField, BorderLayout.CENTER);

        // Count label
        countLabel = new JLabel("0 entradas");
        countLabel.setFont(Theme.FONT_LABEL.deriveFont(16f));
        countLabel.setForeground(Theme.TEXT_MUTED);
        countLabel.setBorder(new EmptyBorder(0,18,0,0));
        searchBar.add(countLabel, BorderLayout.EAST);

        panel.add(searchBar, BorderLayout.NORTH);

        // List
        entryList = new JList<>(listModel);
        entryList.setCellRenderer(new EntryCellRenderer());
        entryList.setBackground(Theme.BG_DARK);
        entryList.setSelectionBackground(new Color(0,0,0,0));
        entryList.setSelectionForeground(Theme.TEXT_PRIMARY);
        entryList.setFixedCellHeight(112);
        entryList.setBorder(new EmptyBorder(8,12,8,12));
        entryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && entryList.getSelectedValue() != null) {
                selectedEntry = entryList.getSelectedValue();
                showDetail(selectedEntry);
            }
        });

        JScrollPane scroll = new JScrollPane(entryList);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(28);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ─── Detail panel ──────────────────────────────────────────────────────────
    private JPanel buildDetailPlaceholder() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createMatteBorder(0,1,0,0,Theme.BORDER));
        JLabel l = new JLabel("Selecione uma entrada");
        l.setFont(Theme.FONT_SUBTITLE.deriveFont(30f));
        l.setForeground(Theme.TEXT_MUTED);
        p.add(l);
        return p;
    }

    private void showDetail(PasswordEntry entry) {
        detailPanel.removeAll();
        detailPanel.setLayout(new BorderLayout());
        detailPanel.setBackground(Theme.BG_PANEL);
        detailPanel.setBorder(BorderFactory.createMatteBorder(0,1,0,0,Theme.BORDER));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
                new EmptyBorder(32,36,26,36)
        ));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);

        // Avatar
        JPanel avatar = buildAvatar(entry, 80);
        titleRow.add(avatar);
        titleRow.add(Box.createHorizontalStrut(20));

        JPanel nameBox = new JPanel();
        nameBox.setLayout(new BoxLayout(nameBox, BoxLayout.Y_AXIS));
        nameBox.setOpaque(false);
        JLabel nameLabel = new JLabel(entry.getService());
        nameLabel.setFont(new Font("Courier New", Font.BOLD, 30));
        nameLabel.setForeground(Theme.TEXT_PRIMARY);
        JLabel catBadge = buildCategoryBadge(entry.getCategory());
        nameBox.add(nameLabel);
        nameBox.add(Box.createVerticalStrut(8));
        nameBox.add(catBadge);
        titleRow.add(nameBox);
        header.add(titleRow, BorderLayout.WEST);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btns.setOpaque(false);
        JButton editBtn  = buildIconButton("✎ Editar",   Theme.ACCENT);
        JButton delBtn   = buildIconButton("✕ Apagar",   Theme.DANGER);
        editBtn.addActionListener(e -> openEntryDialog(entry));
        delBtn.addActionListener(e  -> deleteEntry(entry));
        btns.add(editBtn); btns.add(delBtn);
        header.add(btns, BorderLayout.EAST);

        detailPanel.add(header, BorderLayout.NORTH);

        // Fields
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBackground(Theme.BG_PANEL);
        fields.setBorder(new EmptyBorder(32, 36, 32, 36));

        addDetailField(fields, "NOME DE UTILIZADOR", entry.getUsername(), false);
        addDetailField(fields, "EMAIL",               entry.getEmail(),    false);
        addDetailField(fields, "URL",                 entry.getUrl(),      false);
        addPasswordField(fields, entry);
        addStrengthBar(fields, entry);

        JScrollPane sc = new JScrollPane(fields);
        sc.setBorder(null);
        sc.getViewport().setBackground(Theme.BG_PANEL);
        sc.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sc.getVerticalScrollBar().setUnitIncrement(28);
        detailPanel.add(sc, BorderLayout.CENTER);

        detailPanel.revalidate();
        detailPanel.repaint();
    }

    private void addDetailField(JPanel parent, String label, String value, boolean secret) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 15f));
        lbl.setForeground(Theme.ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(10));

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Theme.BG_INPUT);
        row.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, Theme.BORDER, 1),
                new EmptyBorder(16, 20, 16, 20)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel val = new JLabel(value == null || value.isEmpty() ? "—" : value);
        val.setFont(Theme.FONT_MONO.deriveFont(18f));
        val.setForeground(value==null||value.isEmpty() ? Theme.TEXT_MUTED : Theme.TEXT_PRIMARY);
        row.add(val, BorderLayout.CENTER);

        // Copy button
        JButton copy = buildTinyButton("Copiar");
        copy.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new java.awt.datatransfer.StringSelection(value), null);
            copy.setText("✓ Copiado");
            Timer t = new Timer(1500, e2 -> copy.setText("Copiar"));
            t.setRepeats(false); t.start();
        });
        row.add(copy, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(row);
        parent.add(Box.createVerticalStrut(22));
    }

    private void addPasswordField(JPanel parent, PasswordEntry entry) {
        JLabel lbl = new JLabel("PALAVRA-PASSE");
        lbl.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 15f));
        lbl.setForeground(Theme.ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(10));

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Theme.BG_INPUT);
        row.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, Theme.BORDER, 1),
                new EmptyBorder(16, 20, 16, 16)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        String masked = "●".repeat(Math.min(entry.getPassword().length(), 16));
        JLabel val = new JLabel(masked);
        val.setFont(Theme.FONT_MONO.deriveFont(18f));
        val.setForeground(Theme.TEXT_PRIMARY);
        row.add(val, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);

        JButton show = buildTinyButton("Mostrar");
        show.addActionListener(e -> {
            if (val.getText().contains("●")) {
                val.setText(entry.getPassword());
                show.setText("Ocultar");
            } else {
                val.setText(masked);
                show.setText("Mostrar");
            }
        });

        JButton copy = buildTinyButton("Copiar");
        copy.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new java.awt.datatransfer.StringSelection(entry.getPassword()), null);
            copy.setText("✓");
            Timer t = new Timer(1500, e2 -> copy.setText("Copiar"));
            t.setRepeats(false); t.start();
        });
        btnRow.add(show); btnRow.add(copy);
        row.add(btnRow, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(row);
        parent.add(Box.createVerticalStrut(18));
    }

    private void addStrengthBar(JPanel parent, PasswordEntry entry) {
        int str = entry.getPasswordStrength();
        JPanel bar = new JPanel(new BorderLayout(12,0));
        bar.setOpaque(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel segments = new JPanel(new GridLayout(1, 5, 5, 0));
        segments.setOpaque(false);
        for (int i = 0; i < 5; i++) {
            int fi = i;
            JPanel seg = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(fi <= str ? Theme.STRENGTH_COLORS[str] : Theme.BORDER);
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),6,6);
                    g2.dispose();
                }
            };
            seg.setPreferredSize(new Dimension(0, 10));
            segments.add(seg);
        }

        JLabel stLbl = new JLabel(entry.getStrengthLabel());
        stLbl.setFont(Theme.FONT_LABEL.deriveFont(15f));
        stLbl.setForeground(Theme.STRENGTH_COLORS[str]);

        bar.add(segments, BorderLayout.CENTER);
        bar.add(stLbl, BorderLayout.EAST);
        parent.add(bar);
        parent.add(Box.createVerticalStrut(22));
    }

    // ─── Entry dialog (create/edit) ────────────────────────────────────────────
    private void openEntryDialog(PasswordEntry existing) {
        JDialog dlg = new JDialog(this, existing == null ? "Nova Entrada" : "Editar Entrada", true);
        dlg.setUndecorated(true);
        dlg.setSize(720, 780);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new RoundedBorder(20, Theme.BORDER, 1));

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
                new EmptyBorder(24,30,22,24)
        ));
        JLabel title = new JLabel(existing == null ? "Nova Entrada" : "Editar: " + existing.getService());
        title.setFont(new Font("Courier New",Font.BOLD,30));
        title.setForeground(Theme.TEXT_PRIMARY);
        hdr.add(title, BorderLayout.WEST);
        JButton xBtn = LockScreen.buildCircleButton("✕", Theme.DANGER);
        xBtn.addActionListener(e -> dlg.dispose());
        hdr.add(xBtn, BorderLayout.EAST);
        root.add(hdr, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(26,34,26,34));

        String[] labels = {"SERVIÇO", "NOME DE UTILIZADOR", "EMAIL", "URL", "PALAVRA-PASSE"};
        String[] defaults = {
                existing!=null?existing.getService():"",
                existing!=null?existing.getUsername():"",
                existing!=null?existing.getEmail():"",
                existing!=null?existing.getUrl():"",
                existing!=null?existing.getPassword():""
        };
        JTextField[] fields = new JTextField[5];

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 30f));
            lbl.setForeground(Theme.ACCENT);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(lbl);
            form.add(Box.createVerticalStrut(8));

            JTextField tf = i == 4 ? new JPasswordField(defaults[i]) : new JTextField(defaults[i]);
            tf.setFont(Theme.FONT_INPUT.deriveFont(30f));
            tf.setForeground(Theme.TEXT_PRIMARY);
            tf.setBackground(Theme.BG_INPUT);
            tf.setCaretColor(Theme.ACCENT);
            tf.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, Theme.BORDER, 1),
                    new EmptyBorder(14, 16, 14, 16)
            ));
            tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            tf.setAlignmentX(Component.LEFT_ALIGNMENT);
            if (i == 4) {
                ((JPasswordField)tf).setEchoChar('●');
            }
            fields[i] = tf;
            form.add(tf);
            form.add(Box.createVerticalStrut(16));
        }

        // Category
        JLabel catLbl = new JLabel("CATEGORIA");
        catLbl.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 15f)); catLbl.setForeground(Theme.ACCENT);
        catLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(catLbl);
        form.add(Box.createVerticalStrut(8));

        String[] catOptions = {"Email","Trabalho","Desenvolvimento","Financeiro","Social","Entretenimento","Outro"};
        JComboBox<String> catBox = new JComboBox<>(catOptions);
        catBox.setFont(Theme.FONT_INPUT.deriveFont(30f));
        catBox.setBackground(Theme.BG_INPUT);
        catBox.setForeground(Theme.TEXT_PRIMARY);
        catBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        catBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (existing != null) catBox.setSelectedItem(existing.getCategory());
        form.add(catBox);

        JScrollPane sc = new JScrollPane(form);
        sc.setBorder(null); sc.setOpaque(false); sc.getViewport().setOpaque(false);
        sc.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        root.add(sc, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 18));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER));

        JButton cancel = buildIconButton("Cancelar", Theme.TEXT_SECONDARY);
        JButton save   = buildIconButton(existing==null?"Guardar":"Atualizar", Theme.ACCENT);

        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            if (fields[0].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dlg,"O nome do serviço é obrigatório.","Erro",JOptionPane.ERROR_MESSAGE);
                return;
            }
            String pw = fields[4] instanceof JPasswordField ?
                    new String(((JPasswordField)fields[4]).getPassword()) : fields[4].getText();
            if (existing == null) {
                PasswordEntry ne = new PasswordEntry(
                        fields[0].getText(), fields[1].getText(), fields[2].getText(),
                        fields[3].getText(), pw, (String)catBox.getSelectedItem()
                );
                entries.add(ne);
            } else {
                existing.setService(fields[0].getText());
                existing.setUsername(fields[1].getText());
                existing.setEmail(fields[2].getText());
                existing.setUrl(fields[3].getText());
                existing.setPassword(pw);
                existing.setCategory((String)catBox.getSelectedItem());
            }
            filterEntries("");
            if (existing != null) showDetail(existing);
            dlg.dispose();
        });

        footer.add(cancel); footer.add(save);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // ─── Delete entry ──────────────────────────────────────────────────────────
    private void deleteEntry(PasswordEntry e) {
        int r = JOptionPane.showConfirmDialog(this,
                "Apagar a entrada \"" + e.getService() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            entries.remove(e);
            filterEntries("");
            detailPanel.removeAll();
            detailPanel.add(buildDetailPlaceholder(), BorderLayout.CENTER);
            detailPanel.revalidate(); detailPanel.repaint();
        }
    }

    // ─── Filter ────────────────────────────────────────────────────────────────
    private void filterEntries(String q) {
        listModel.clear();
        String lower = q.toLowerCase();
        List<PasswordEntry> filtered = entries.stream()
                .filter(e -> currentCategory.equals("Todas") || e.getCategory().equals(currentCategory))
                .filter(e -> lower.isEmpty() || lower.equals("pesquisar entradas...") ||
                        e.getService().toLowerCase().contains(lower) ||
                        e.getUsername().toLowerCase().contains(lower) ||
                        e.getEmail().toLowerCase().contains(lower))
                .sorted(Comparator.comparing(PasswordEntry::getService))
                .collect(Collectors.toList());

        filtered.forEach(listModel::addElement);
        countLabel.setText(filtered.size() + (filtered.size()==1?" entrada":" entradas"));
    }

    // ─── Helpers ───────────────────────────────────────────────────────────────
    static JPanel buildAvatar(PasswordEntry e, int size) {
        // Pick a color based on service name hash
        Color[] palette = {
                new Color(0,210,180), new Color(80,140,255), new Color(200,80,255),
                new Color(255,140,50), new Color(80,220,130)
        };
        Color c = palette[Math.abs(e.getService().hashCode()) % palette.length];
        return new JPanel() {
            { setPreferredSize(new Dimension(size,size)); setMinimumSize(new Dimension(size,size));
                setMaximumSize(new Dimension(size,size)); setOpaque(false); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),40));
                g2.fillRoundRect(0,0,size,size,14,14);
                g2.setColor(c);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(0,0,size-1,size-1,14,14);
                g2.setFont(new Font("Courier New",Font.BOLD,(int)(size*0.4)));
                FontMetrics fm=g2.getFontMetrics();
                String init=e.getInicial();
                g2.drawString(init,(size-fm.stringWidth(init))/2,(size+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
    }

    private JLabel buildCategoryBadge(String cat) {
        JLabel l = new JLabel("  " + cat + "  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,210,180,25));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(Theme.ACCENT_DIM);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.setColor(Theme.ACCENT);
                g2.setFont(getFont());
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),4,(getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        l.setFont(new Font("Courier New",Font.PLAIN,14));
        l.setForeground(Theme.ACCENT);
        l.setOpaque(false);
        l.setPreferredSize(new Dimension(l.getPreferredSize().width, 28));
        return l;
    }

    private JButton buildIconButton(String text, Color col) {
        JButton btn = new JButton(text) {
            boolean hov=false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(hov){g2.setColor(new Color(col.getRed(),col.getGreen(),col.getBlue(),30));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);}
                g2.setColor(col);
                g2.setFont(Theme.FONT_LABEL.deriveFont(16f));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(Theme.FONT_LABEL.deriveFont(16f));
        btn.setPreferredSize(new Dimension(Math.max(130,text.length()*13), 52));
        btn.setBorderPainted(false);btn.setContentAreaFilled(false);btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton buildTinyButton(String text) {
        JButton btn = new JButton(text) {
            boolean hov=false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = hov?Theme.ACCENT:Theme.TEXT_SECONDARY;
                g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),20));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(c);
                g2.setFont(new Font("Courier New",Font.BOLD,13));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Courier New",Font.BOLD,13));
        btn.setPreferredSize(new Dimension(92,38));
        btn.setBorderPainted(false);btn.setContentAreaFilled(false);btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}