import java.awt.*;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

class GymAppGUI {
    private final List<Member> members;          // shared list (same as console)
    private final MembersTableModel model;
    private final JFrame frame;

    GymAppGUI(List<Member> members) {
        this.members = members;
        this.model = new MembersTableModel(this.members);
        this.frame = new JFrame("Gym Member Management (GUI)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(960, 560);
        frame.setLocationRelativeTo(null);
        buildUI();
    }

    void showUI() { SwingUtilities.invokeLater(() -> frame.setVisible(true)); }

    private void buildUI() {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);

        JButton btnLoad = new JButton("Load CSV");
        JButton btnSave = new JButton("Save CSV");
        JButton btnAdd  = new JButton("Add");
        JButton btnUpdate = new JButton("Update Perf/Active");
        JButton btnDelete = new JButton("Delete");
        JButton btnSortPerfAsc = new JButton("Sort Perf ↑");
        JButton btnSortPerfDesc = new JButton("Sort Perf ↓");
        JButton btnSearchId = new JButton("Search ID (Binary)");
        JButton btnAnalytics = new JButton("Analytics → File");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnLoad); top.add(btnSave); top.add(btnAdd); top.add(btnUpdate); top.add(btnDelete);
        top.add(btnSortPerfAsc); top.add(btnSortPerfDesc); top.add(btnSearchId); top.add(btnAnalytics);

        frame.setLayout(new BorderLayout());
        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        btnLoad.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(new File("data"));
            if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                try {
                    List<Member> loaded = SimpleStore.load(fc.getSelectedFile().getAbsolutePath());
                    members.clear();
                    members.addAll(loaded);
                    model.fireTableDataChanged();
                    JOptionPane.showMessageDialog(frame, "Loaded " + members.size() + " records.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Load error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSave.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(new File("data"));
            if (fc.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                try {
                    SimpleStore.save(members, fc.getSelectedFile().getAbsolutePath());
                    JOptionPane.showMessageDialog(frame, "Saved.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Save error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnAdd.addActionListener(e -> addDialog());

        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(frame, "Select a row first."); return; }
            Member m = members.get(row);
            String perfStr = JOptionPane.showInputDialog(frame, "New performance (0-100):", m.getPerformance());
            if (perfStr == null) return;
            try {
                int perf = Integer.parseInt(perfStr.trim());
                if (perf < 0 || perf > 100) throw new IllegalArgumentException("0..100 only");
                m.setPerformance(perf);
                int confirm = JOptionPane.showConfirmDialog(frame, "Toggle active? Current: " + m.isActive(), "Active", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) m.setActive(!m.isActive());
                model.fireTableRowsUpdated(row, row);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(frame, "Select a row first."); return; }
            Member m = members.get(row);
            int ok = JOptionPane.showConfirmDialog(frame, "Delete member #" + m.getId() + "?", "Confirm", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                members.remove(row);
                model.fireTableDataChanged();
            }
        });

        btnSortPerfAsc.addActionListener(e -> {
            List<Member> sorted = Algorithms.mergeSort(members, Comparator.comparingInt(Member::getPerformance));
            members.clear(); members.addAll(sorted); model.fireTableDataChanged();
        });
        btnSortPerfDesc.addActionListener(e -> {
            List<Member> sorted = Algorithms.mergeSort(members, (a,b) -> Integer.compare(b.getPerformance(), a.getPerformance()));
            members.clear(); members.addAll(sorted); model.fireTableDataChanged();
        });

        btnSearchId.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(frame, "Enter ID to search (binary search):");
            if (idStr == null) return;
            try {
                int id = Integer.parseInt(idStr.trim());
                List<Member> byId = Algorithms.mergeSort(members, Comparator.comparingInt(Member::getId));
                int idx = Algorithms.binarySearchById(byId, id);
                if (idx >= 0) JOptionPane.showMessageDialog(frame, "Found: " + byId.get(idx));
                else JOptionPane.showMessageDialog(frame, "Not found.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid ID.");
            }
        });

        btnAnalytics.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(new File("output"));
            if (fc.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                try {
                    Analytics.saveSummary(members, 5, fc.getSelectedFile().getAbsolutePath());
                    JOptionPane.showMessageDialog(frame, "Summary saved.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    /* ---- Add dialog ---- */
    private void addDialog() {
        JTextField tfType = new JTextField("REGULAR");
        JTextField tfId = new JTextField();
        JTextField tfFn = new JTextField();
        JTextField tfLn = new JTextField();
        JTextField tfPerf = new JTextField("70");
        JTextField tfBase = new JTextField("60.0");
        JCheckBox cbActive = new JCheckBox("Active", true);

        JPanel p = new JPanel(new GridLayout(0,2));
        p.add(new JLabel("Type (REGULAR/PT):")); p.add(tfType);
        p.add(new JLabel("ID:")); p.add(tfId);
        p.add(new JLabel("First name:")); p.add(tfFn);
        p.add(new JLabel("Last name:")); p.add(tfLn);
        p.add(new JLabel("Performance (0-100):")); p.add(tfPerf);
        p.add(new JLabel("Base fee:")); p.add(tfBase);
        p.add(new JLabel("")); p.add(cbActive);

        int ok = JOptionPane.showConfirmDialog(frame, p, "Add Member", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            String type = tfType.getText().trim().toUpperCase();
            int id = Integer.parseInt(tfId.getText().trim());
            if (members.stream().anyMatch(m -> m.getId()==id)) throw new IllegalArgumentException("Duplicate ID");
            String fn = tfFn.getText().trim();
            String ln = tfLn.getText().trim();
            int perf = Integer.parseInt(tfPerf.getText().trim());
            if (perf < 0 || perf > 100) throw new IllegalArgumentException("Performance 0..100");
            double base = Double.parseDouble(tfBase.getText().trim());
            boolean active = cbActive.isSelected();

            Member m = "PT".equals(type)
                    ? new PTMember(id, fn, ln, perf, base, active)
                    : new RegularMember(id, fn, ln, perf, base, active);
            members.add(m);
            // (Optional) could append to logs/queue in console mode only
            model.fireTableDataChanged();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ---- Table model ---- */
    static class MembersTableModel extends AbstractTableModel {
        private final String[] cols = {"Type","ID","First","Last","Perf","BaseFee","Active","MonthlyFee"};
        private final List<Member> data;
        MembersTableModel(List<Member> data) { this.data = data; }
        public int getRowCount() { return data.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            Member m = data.get(r);
            return switch (c) {
                case 0 -> m.getType();
                case 1 -> m.getId();
                case 2 -> m.getFirstName();
                case 3 -> m.getLastName();
                case 4 -> m.getPerformance();
                case 5 -> m.getBaseFee();
                case 6 -> m.isActive();
                case 7 -> String.format("%.2f", m.calculateMonthlyFee());
                default -> "";
            };
        }
        public boolean isCellEditable(int r, int c) { return false; }
    }
}
