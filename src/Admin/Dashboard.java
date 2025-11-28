
package Admin;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Dashboard window with a LEFT sidebar menu (buttons) instead of tabs.
 * Menu items: Dashboard, Reservation, Violation, Settings.
 * The main content uses CardLayout to switch views.
 */
public class Dashboard extends JFrame {

    // Card names
    private static final String CARD_DASHBOARD   = "CARD_DASHBOARD";
    private static final String CARD_RESERVATION = "CARD_RESERVATION";
    private static final String CARD_VIOLATION   = "CARD_VIOLATION";
    private static final String CARD_SETTINGS    = "CARD_SETTINGS";

    private final JPanel cards;                  // center content with CardLayout
    private final CardLayout cardLayout;

    // Keep references to menu buttons to manage selection styles
    private final Map<String, JButton> menuButtons = new HashMap<>();

    public Dashboard() {
        super("Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Root container
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Header (optional)
        JLabel header = new JLabel("Administration", SwingConstants.LEFT);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 18f));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        root.add(header, BorderLayout.NORTH);

        // --- LEFT SIDEBAR MENU ---
        JPanel sidebar = buildSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // --- CENTER CONTENT (CardLayout) ---
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        // Add cards
        cards.add(createDashboardPanel(),   CARD_DASHBOARD);
        cards.add(createReservationPanel(), CARD_RESERVATION);
        cards.add(createViolationPanel(),   CARD_VIOLATION);
        cards.add(createSettingsPanel(),    CARD_SETTINGS);

        root.add(cards, BorderLayout.CENTER);

        setContentPane(root);
        setSize(1000, 600); // wider for sidebar + content
        // pack(); // if you prefer preferred sizes; ensure components have setPreferredSize
    }

    /**
     * Build the left sidebar menu with vertically stacked buttons.
     */
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        sidebar.setBackground(new Color(245, 245, 245));
        sidebar.setPreferredSize(new Dimension(200, 0)); // <- controls sidebar width

        // Title / logo area (optional)
        JLabel menuTitle = new JLabel("Menu");
        menuTitle.setFont(menuTitle.getFont().deriveFont(Font.BOLD, 16f));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        sidebar.add(menuTitle);

        // Create menu buttons
        sidebar.add(makeMenuButton("Dashboard",   CARD_DASHBOARD));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(makeMenuButton("Reservation", CARD_RESERVATION));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(makeMenuButton("Violation",   CARD_VIOLATION));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(makeMenuButton("Settings",    CARD_SETTINGS));

        // Stretch at the bottom to keep items at top
        sidebar.add(Box.createVerticalGlue());

        // Select default
        selectMenu(CARD_DASHBOARD);

        return sidebar;
    }

    /**
     * Create a styled menu button and wire its action to switch cards.
     */
    private JButton makeMenuButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Visual style
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(btn.getFont().deriveFont(Font.PLAIN, 14f));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12)); // inner padding
        btn.setBackground(new Color(235, 235, 235));
        btn.setOpaque(true);

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            Color original = btn.getBackground();
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(220, 220, 240));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                // If selected, keep selected color; else revert
                if (!isSelected(cardName)) {
                    btn.setBackground(original);
                }
            }
        });

        // Click -> switch card
        btn.addActionListener(e -> {
            cardLayout.show(cards, cardName);
            selectMenu(cardName);
        });

        // Keep a reference to manage selection state
        menuButtons.put(cardName, btn);
        return btn;
    }

    private boolean isSelected(String cardName) {
        JButton b = menuButtons.get(cardName);
        if (b == null) return false;
        Color selectedColor = new Color(200, 210, 255);
        return selectedColor.equals(b.getBackground());
    }

    /**
     * Update menu selection visuals so only one item appears selected.
     */
    private void selectMenu(String cardName) {
        Color selected = new Color(200, 210, 255);
        Color normal   = new Color(235, 235, 235);

        for (Map.Entry<String, JButton> e : menuButtons.entrySet()) {
            JButton btn = e.getValue();
            if (e.getKey().equals(cardName)) {
                btn.setBackground(selected);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(90, 120, 220)), // left accent
                        BorderFactory.createEmptyBorder(10, 8, 10, 12)
                ));
                btn.setFont(btn.getFont().deriveFont(Font.BOLD, 14f));
            } else {
                btn.setBackground(normal);
                btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
                btn.setFont(btn.getFont().deriveFont(Font.PLAIN, 14f));
            }
        }
    }

    // --- Card content creators ---

    /**
     * Dashboard content: 5x5 grid of boxes.
     */
    private JComponent createDashboardPanel() {
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Dashboard", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        content.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(5, 5, 8, 8));
        for (int i = 1; i <= 25; i++) {
            grid.add(createBox("Box " + i));
        }
        content.add(grid, BorderLayout.CENTER);

        return content;
    }

    /**
     * Reservation content (placeholder).
     */
    private JComponent createReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Reservation", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        JLabel msg = new JLabel("Reservation module goes here.");
        msg.setFont(msg.getFont().deriveFont(Font.PLAIN, 14f));
        body.add(msg);
        panel.add(body, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Violation content (placeholder).
     */
    private JComponent createViolationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Violation", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        JLabel msg = new JLabel("Violation tracking module goes here.");
        msg.setFont(msg.getFont().deriveFont(Font.PLAIN, 14f));
        body.add(msg);
        panel.add(body, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Settings content (example form).
     */
    private JComponent createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Settings", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(makeSettingsRow("Theme:", new JComboBox<>(new String[]{"Light", "Dark"})));
        body.add(Box.createVerticalStrut(8));
        body.add(makeSettingsRow("Language:", new JComboBox<>(new String[]{"English", "Filipino"})));
        body.add(Box.createVerticalStrut(8));
        body.add(makeSettingsRow("Notifications:", new JCheckBox("Enable")));
        panel.add(body, BorderLayout.CENTER);

        return panel;
    }

    private JComponent makeSettingsRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(8, 8));
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(120, 24));
        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    /**
     * A decorative "box" used in the Dashboard grid.
     * Replace with JButton if needed.
     */
    private JComponent createBox(String text) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        box.setBackground(new Color(245, 245, 245));

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 14f));
        box.add(label, BorderLayout.CENTER);

        // Hover effect
        box.addMouseListener(new java.awt.event.MouseAdapter() {
            Color original = box.getBackground();
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                box.setBackground(new Color(230, 230, 255));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                box.setBackground(original);
            }
        });

        return box;
    }
}
