
package Admin;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class ParkingDashboard extends JFrame {

    private final SlotStore store = new SlotStore();
    private List<Slot> slots = new ArrayList<>();

    // UI references
    private final Map<String, JButton> slotButtons = new HashMap<>();
    private final Map<String, JLabel> statValues = new HashMap<>();
    private JComboBox<String> slotSelect;
    private JTextField vehicleField;
    private JLabel selectedInfo;

    public ParkingDashboard() {
        super("Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setSize(1100, 720);

        // Gradient background container
        UiUtils.GradientPanel bg = new UiUtils.GradientPanel();
        bg.setLayout(new BorderLayout(16, 16));
        bg.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setContentPane(bg);

        // Header
        JLabel header = new JLabel("Parking Management System");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 22f));
        header.setForeground(Color.WHITE);
        bg.add(header, BorderLayout.NORTH);

        // Center area: cards layout
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        bg.add(center, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.BOTH;

        // --- Top stats row (inside a white card) ---
        UiUtils.CardPanel statsCard = new UiUtils.CardPanel(UiUtils.CARD_BG);
        statsCard.setLayout(new GridBagLayout());
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.weighty = 0.0;
        center.add(statsCard, gbc);

        GridBagConstraints sg = new GridBagConstraints();
        sg.insets = new Insets(8, 8, 8, 8);
        sg.fill = GridBagConstraints.BOTH;
        sg.weightx = 1.0; sg.weighty = 1.0;

        // Stat tiles
        JPanel totalTile = UiUtils.statTile("Total Slots", "0", UiUtils.GREEN);
        JPanel availTile = UiUtils.statTile("Available", "0", UiUtils.GREEN.darker());
        JPanel occTile   = UiUtils.statTile("Occupied", "0", UiUtils.RED);
        JPanel resTile   = UiUtils.statTile("Reserved", "0", UiUtils.ORANGE);

        statsCard.add(totalTile, tileConstraints(sg, 0));
        statsCard.add(availTile, tileConstraints(sg, 1));
        statsCard.add(occTile,   tileConstraints(sg, 2));
        statsCard.add(resTile,   tileConstraints(sg, 3));

        // capture stat value labels (the second component in each tile's BorderLayout center)
        statValues.put("total", (JLabel)((BorderLayout) totalTile.getLayout()).getLayoutComponent(BorderLayout.CENTER));
        statValues.put("available", (JLabel)((BorderLayout) availTile.getLayout()).getLayoutComponent(BorderLayout.CENTER));
        statValues.put("occupied", (JLabel)((BorderLayout) occTile.getLayout()).getLayoutComponent(BorderLayout.CENTER));
        statValues.put("reserved", (JLabel)((BorderLayout) resTile.getLayout()).getLayoutComponent(BorderLayout.CENTER));

        // --- Bottom row: left slots card + right vehicle mgmt card ---
        UiUtils.CardPanel slotsCard = new UiUtils.CardPanel(UiUtils.CARD_BG);
        slotsCard.setLayout(new BorderLayout(8, 8));
        JLabel slotsTitle = new JLabel("Parking Slots");
        slotsTitle.setFont(slotsTitle.getFont().deriveFont(Font.BOLD, 16f));
        slotsCard.add(slotsTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(4, 5, 12, 12));
        grid.setOpaque(false);
        slotsCard.add(grid, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.65; gbc.weighty = 1.0;
        center.add(slotsCard, gbc);

        UiUtils.CardPanel manageCard = new UiUtils.CardPanel(UiUtils.CARD_BG);
        manageCard.setLayout(new GridBagLayout());
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.35; gbc.weighty = 1.0;
        center.add(manageCard, gbc);

        // --- Vehicle Management form ---
        GridBagConstraints mg = new GridBagConstraints();
        mg.insets = new Insets(8, 8, 8, 8);
        mg.fill = GridBagConstraints.HORIZONTAL;
        mg.gridx = 0; mg.weightx = 1.0;

        JLabel manageTitle = new JLabel("Vehicle Management");
        manageTitle.setFont(manageTitle.getFont().deriveFont(Font.BOLD, 16f));
        mg.gridy = 0;
        manageCard.add(manageTitle, mg);

        mg.gridy = 1; manageCard.add(new JLabel("Select Slot"), mg);
        slotSelect = new JComboBox<>();
        slotSelect.setEditable(false);
        mg.gridy = 2; manageCard.add(slotSelect, mg);

        mg.gridy = 3; manageCard.add(new JLabel("Vehicle plate Number"), mg);
        vehicleField = new JTextField();
        vehicleField.setToolTipText("e.g., ABC-1234");
        mg.gridy = 4; manageCard.add(vehicleField, mg);

        selectedInfo = new JLabel("—");
        mg.gridy = 5; manageCard.add(selectedInfo, mg);

        JButton parkBtn = new JButton("Park Vehicle");
        JButton reserveBtn = new JButton("Reserve Slot");
        JButton removeBtn = new JButton("Remove Vehicle");

        parkBtn.setBackground(new Color(80, 120, 250)); parkBtn.setForeground(Color.BLACK);
        reserveBtn.setBackground(new Color(80, 80, 180)); reserveBtn.setForeground(Color.BLACK);
        removeBtn.setBackground(new Color(240, 120, 80)); removeBtn.setForeground(Color.BLACK);

        mg.gridy = 6; manageCard.add(parkBtn, mg);
        mg.gridy = 7; manageCard.add(reserveBtn, mg);
        mg.gridy = 8; manageCard.add(removeBtn, mg);
        mg.gridy = 9; mg.weighty = 1.0; manageCard.add(new JPanel(), mg); // spacer

        // --- Load data, build tiles, wire actions ---
        slots = store.loadOrInit();
        rebuildGrid(grid);
        rebuildSlotSelect();
        refreshStats();

        // Click on a tile selects it in the form
        slotSelect.addActionListener(e -> {
            String id = (String) slotSelect.getSelectedItem();
            if (id != null) {
                Slot s = findSlot(id);
                selectedInfo.setText(statusLine(s));
                vehicleField.setText(s.vehicleNumber == null ? "" : s.vehicleNumber);
            }
        });

        // Actions
        parkBtn.addActionListener(e -> {
            String id = (String) slotSelect.getSelectedItem();
            if (id == null) { toast("Choose a slot first."); return; }
            String veh = vehicleField.getText().trim();
            if (veh.isEmpty()) { toast("Enter a vehicle number."); return; }
            Slot s = findSlot(id);
            if (s.status == SlotStatus.OCCUPIED) { toast("Slot already occupied."); return; }
            s.status = SlotStatus.OCCUPIED;
            s.vehicleNumber = veh;
            s.reservedBy = null;
            onDataChanged();
        });

        reserveBtn.addActionListener(e -> {
            String id = (String) slotSelect.getSelectedItem();
            if (id == null) { toast("Choose a slot first."); return; }
            Slot s = findSlot(id);
            if (s.status != SlotStatus.AVAILABLE) { toast("Only available slots can be reserved."); return; }
            s.status = SlotStatus.RESERVED;
            s.reservedBy = vehicleField.getText().trim().isEmpty() ? null : vehicleField.getText().trim();
            s.vehicleNumber = null;
            onDataChanged();
        });

        removeBtn.addActionListener(e -> {
            String id = (String) slotSelect.getSelectedItem();
            if (id == null) { toast("Choose a slot first."); return; }
            Slot s = findSlot(id);
            if (s.status == SlotStatus.AVAILABLE) { toast("Slot is already available."); return; }
            s.status = SlotStatus.AVAILABLE;
            s.vehicleNumber = null;
            s.reservedBy = null;
            onDataChanged();
        });
    }

    private GridBagConstraints tileConstraints(GridBagConstraints base, int x) {
        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridx = x;
        c.gridy = 0;
        return c;
    }

    private void rebuildGrid(JPanel grid) {
        grid.removeAll();
        slotButtons.clear();
        for (Slot s : slots) {
            JButton tile = UiUtils.slotTile(s);
            tile.addActionListener(e -> {
                slotSelect.setSelectedItem(s.id);
            });
            grid.add(tile);
            slotButtons.put(s.id, tile);
        }
        grid.revalidate();
        grid.repaint();
    }

    private void rebuildSlotSelect() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        slots.stream().map(sl -> sl.id).forEach(model::addElement);
        slotSelect.setModel(model);
        if (model.getSize() > 0) slotSelect.setSelectedIndex(0);
    }

    private void refreshStats() {
        UiUtils.updateStats(slots, statValues);
    }

    private Slot findSlot(String id) {
        return slots.stream().filter(s -> s.id.equals(id)).findFirst().orElse(null);
    }

    private void onDataChanged() {
        store.save(slots);
        // Update tiles visuals and labels
        for (Slot s : slots) {
            JButton b = slotButtons.get(s.id);
            if (b != null) {
                b.setBackground(UiUtils.colorForStatus(s.status));
                ((JLabel)((BorderLayout)b.getLayout()).getLayoutComponent(BorderLayout.CENTER))
                        .setText(UiUtils.labelForStatus(s));
            }
        }
        refreshStats();
        String id = (String) slotSelect.getSelectedItem();
        if (id != null) selectedInfo.setText(statusLine(findSlot(id)));
    }

    private String statusLine(Slot s) {
        if (s == null) return "—";
        return switch (s.status) {
            case AVAILABLE -> s.id + " — Available";
            case RESERVED  -> s.id + " — Reserved" + (s.reservedBy == null ? "" : " by " + s.reservedBy);
            case OCCUPIED  -> s.id + " — Occupied" + (s.vehicleNumber == null ? "" : " (" + s.vehicleNumber + ")");
        };
    }

    private void toast(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }
}
