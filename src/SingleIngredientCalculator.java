import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class SingleIngredientCalculator extends JFrame {
    private JComboBox<String> ingredientDropdown;
    private JTextField quantityField;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private Connection conn;

    public SingleIngredientCalculator() {
        setTitle("Single Ingredient Calculator");
        setSize(650, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.decode("#0c1734"));
        setLayout(new BorderLayout());

        // DB Connection
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/dietdb", "root", "Sa@123");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
        }

        // ---------- Top Panel ----------
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.decode("#0c1734"));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JButton backBtn = new JButton("←");
        backBtn.setFont(new Font("Arial", Font.BOLD, 20));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            dispose();
            new NutrientCalculator();
        });

        JLabel title = new JLabel("Single Ingredient Nutrition", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        topPanel.add(backBtn, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        // ---------- Center Panel ----------
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.decode("#0c1734"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        ingredientDropdown = new JComboBox<>();
        populateIngredients();
        styleDropdown(ingredientDropdown);

        quantityField = new JTextField();
        styleTextField(quantityField);

        // Labels
        JLabel ingredientLabel = new JLabel("Select Ingredient:");
        styleLabel(ingredientLabel);
        JLabel quantityLabel = new JLabel("Quantity (g):");
        styleLabel(quantityLabel);

        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(ingredientLabel, gbc);
        gbc.gridx = 1;
        centerPanel.add(ingredientDropdown, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        centerPanel.add(quantityLabel, gbc);
        gbc.gridx = 1;
        centerPanel.add(quantityField, gbc);

        // ---------- Result Table ----------
        String[] columns = {"Calories (kcal)", "Protein (g)", "Carbs (g)", "Fat (g)"};
        tableModel = new DefaultTableModel(columns, 0);
        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultTable.setBackground(Color.decode("#ccd1da"));
        resultTable.setForeground(Color.decode("#0c1734"));
        resultTable.setRowHeight(28);
        resultTable.setEnabled(false);
        resultTable.setGridColor(Color.WHITE);
        resultTable.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setPreferredSize(new Dimension(400, 80));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        centerPanel.add(scrollPane, gbc);

        // ---------- Bottom Buttons ----------
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.decode("#0c1734"));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton calculateBtn = createStyledButton("Calculate");
        JButton refreshBtn = createStyledButton("Refresh");

        calculateBtn.addActionListener(e -> calculateNutrition());
        refreshBtn.addActionListener(e -> {
            populateIngredients();
            quantityField.setText("");
            tableModel.setRowCount(0);
        });

        buttonPanel.add(calculateBtn);
        buttonPanel.add(refreshBtn);

        // ---------- Frame Layout ----------
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // ---------- Methods ----------
    private void populateIngredients() {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM food_items")) {
            ingredientDropdown.removeAllItems();
            while (rs.next()) {
                ingredientDropdown.addItem(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void calculateNutrition() {
        String ingredient = (String) ingredientDropdown.getSelectedItem();
        String quantityStr = quantityField.getText().trim();

        if (ingredient == null || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an ingredient and enter quantity.");
            return;
        }

        try {
            double quantity = Double.parseDouble(quantityStr);
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT calories, protein, carbs, fat FROM food_items WHERE name = ?");
            stmt.setString(1, ingredient);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                double cal = rs.getDouble("calories") * quantity / 100.0;
                double pro = rs.getDouble("protein") * quantity / 100.0;
                double carb = rs.getDouble("carbs") * quantity / 100.0;
                double fat = rs.getDouble("fat") * quantity / 100.0;

                tableModel.setRowCount(0); // Clear previous
                tableModel.addRow(new Object[]{
                        String.format("%.2f", cal),
                        String.format("%.2f", pro),
                        String.format("%.2f", carb),
                        String.format("%.2f", fat)
                });
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for quantity.");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(Color.decode("#a7bbc3"));
        btn.setForeground(Color.decode("#0c1734"));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(110, 36));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(Color.decode("#7caeb0"));
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.decode("#a7bbc3"));
            }
        });
        return btn;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(Color.decode("#ccd1da"));
        field.setForeground(Color.decode("#0c1734"));
        field.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
    }

    private void styleDropdown(JComboBox<String> dropdown) {
        dropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dropdown.setBackground(Color.decode("#ccd1da"));
        dropdown.setForeground(Color.decode("#0c1734"));
        dropdown.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
    }

    private void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(Color.WHITE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SingleIngredientCalculator::new);
    }
}
