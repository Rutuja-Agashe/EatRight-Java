import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Vector;

public class DishCalculator extends JFrame {
    private JComboBox<String> comboIngredients;
    private JTextField txtQuantity, txtDishName;
    private DefaultTableModel tableModel;
    private JTable table, tableTotals;
    private JLabel lblMessage;
    private JPanel totalsPanel;

    // DB connection details (adjust as per your setup)
    private final String DB_URL = "jdbc:mysql://localhost:3306/dietdb";
    private final String DB_USER = "root";
    private final String DB_PASS = "Sa@123";

    public DishCalculator() {
        setTitle("Dish Calculator");
        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10,10));
        getContentPane().setBackground(Color.decode("#091435")); // #1A3636

        // ----- Top Panel for Dish Name and Back Button -----
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.decode("#4b7c99"));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Back button (minimal styling)
        JButton btnBack = new JButton("\u2190"); // Left arrow
        btnBack.setText("←");
        btnBack.setForeground(Color.WHITE);          // White arrow
        btnBack.setBackground(new Color(0, 0, 0, 0)); // Transparent background
        btnBack.setBorderPainted(false);             // No border
        btnBack.setFocusPainted(false);              // No focus outline
        btnBack.setContentAreaFilled(false);         // No filled background
        btnBack.setFont(new Font("Arial", Font.PLAIN, 24));
        btnBack.addActionListener(e -> {
            // replace with actual back logic (e.g. open NutrientCalculator)
            dispose();
            new NutrientCalculator().setVisible(true);
        });

        // Dish Name input
        JPanel dishNamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dishNamePanel.setBackground(Color.decode("#4b7c99"));
        JLabel lblDishName = new JLabel("Dish Name:");
        lblDishName.setForeground(Color.decode("#f1f8fe"));
        lblDishName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtDishName = new JTextField(25); // bigger textfield
        txtDishName.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtDishName.setBackground(Color.decode("#d9e6f2"));
        txtDishName.setForeground(Color.decode("#091435"));
        dishNamePanel.add(lblDishName);
        dishNamePanel.add(txtDishName);

        topPanel.add(btnBack, BorderLayout.WEST);
        topPanel.add(dishNamePanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // ----- Center Panel: Ingredient selection and table -----
        JPanel centerPanel = new JPanel(new BorderLayout(10,10));
        centerPanel.setBackground(Color.decode("#7b9fbf"));
        centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Input panel for ingredient and quantity + Add Item button
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        inputPanel.setBackground(Color.decode("#7b9fbf"));

        comboIngredients = new JComboBox<>();
        comboIngredients.setBackground(Color.decode("#f1f8fe"));
        comboIngredients.setForeground(Color.decode("#091435"));
        comboIngredients.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        comboIngredients.setPreferredSize(new Dimension(250, 35)); // bigger dropdown
        loadIngredientsFromDB();

        txtQuantity = new JTextField(6);
        txtQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtQuantity.setBackground(Color.decode("#f1f8fe"));
        txtQuantity.setForeground(Color.decode("#091435"));
        txtQuantity.setPreferredSize(new Dimension(70, 35)); // bigger input

        JButton btnAddItem = new JButton("Add Item");
        btnAddItem.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnAddItem.setBackground(Color.decode("#b0c4d5"));
        btnAddItem.setForeground(Color.decode("#091435"));
        btnAddItem.setFocusPainted(false);
        btnAddItem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAddItem.addActionListener(e -> addIngredientToTable());

        inputPanel.add(comboIngredients);
        inputPanel.add(new JLabel("Quantity (g):") {{
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 16));
        }});
        inputPanel.add(txtQuantity);
        inputPanel.add(btnAddItem);

        centerPanel.add(inputPanel, BorderLayout.NORTH);

        // Table for added ingredients
        tableModel = new DefaultTableModel(new String[]{
                "Ingredient", "Qty (g)", "Calories", "Protein", "Carbs", "Fat", "Sugar", "Iron"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.setBackground(Color.decode("#f1f8fe"));
        table.setForeground(Color.decode("#091435"));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(Color.decode("#d9e6f2"));
        scrollPane.setPreferredSize(new Dimension(750, 180)); // smaller height
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ----- Bottom Panel: Calculate, Refresh, Save and totals -----
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(Color.decode("#7b9fbf"));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonsPanel.setBackground(Color.decode("#7b9fbf"));

        JButton btnCalculate = new JButton("Calculate");
        btnCalculate.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnCalculate.setBackground(Color.decode("#a3c1db"));
        btnCalculate.setForeground(Color.decode("#091435"));
        btnCalculate.setFocusPainted(false);
        btnCalculate.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCalculate.addActionListener(e -> calculateTotals());

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnRefresh.setBackground(Color.decode("#a3c1db"));
        btnRefresh.setForeground(Color.decode("#091435"));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> resetAll());

        JButton btnSaveDish = new JButton("Save Dish");
        btnSaveDish.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSaveDish.setBackground(Color.decode("#a3c1db"));
        btnSaveDish.setForeground(Color.decode("#091435"));
        btnSaveDish.setFocusPainted(false);
        btnSaveDish.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSaveDish.addActionListener(e -> saveDishToDB());

        buttonsPanel.add(btnCalculate);
        buttonsPanel.add(btnRefresh);
        buttonsPanel.add(btnSaveDish);

        bottomPanel.add(buttonsPanel, BorderLayout.NORTH);

        // Totals panel - Table style, single row
        String[] totalsHeaders = {"Calories", "Protein", "Carbs", "Fat", "Sugar", "Iron"};
        DefaultTableModel totalsModel = new DefaultTableModel(totalsHeaders, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableTotals = new JTable(totalsModel);
        tableTotals.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTotals.setRowHeight(30);
        tableTotals.setBackground(Color.decode("#d9e6f2"));
        tableTotals.setForeground(Color.decode("#091435"));
        tableTotals.setPreferredScrollableViewportSize(new Dimension(750, 40));

        JScrollPane totalsScroll = new JScrollPane(tableTotals);
        totalsScroll.setBorder(BorderFactory.createTitledBorder(null, "Dish Nutrient Totals",
                0, 0, new Font("Segoe UI", Font.BOLD, 16), Color.WHITE));
        totalsScroll.setBackground(Color.decode("#7b9fbf"));
        totalsScroll.setForeground(Color.decode("#f1f8fe"));
        bottomPanel.add(totalsScroll, BorderLayout.CENTER);

        // Message label for feedback
        lblMessage = new JLabel(" ");
        lblMessage.setForeground(Color.decode("#f1f8fe"));
        lblMessage.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        bottomPanel.add(lblMessage, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadIngredientsFromDB() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT name FROM food_items ORDER BY name");
            comboIngredients.removeAllItems();
            while (rs.next()) {
                comboIngredients.addItem(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            lblMessage.setText("Error loading ingredients from DB.");
        }
    }

    private void addIngredientToTable() {
        String ingredient = (String) comboIngredients.getSelectedItem();
        if (ingredient == null || ingredient.trim().isEmpty()) {
            lblMessage.setText("Please select an ingredient.");
            return;
        }
        String qtyText = txtQuantity.getText().trim();
        if (qtyText.isEmpty()) {
            lblMessage.setText("Please enter quantity.");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            lblMessage.setText("Quantity must be a positive number.");
            return;
        }

        // Fetch nutrient info from DB
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pst = conn.prepareStatement("SELECT calories, protein, carbs, fat, sugar, iron FROM food_items WHERE name = ?")) {
            pst.setString(1, ingredient);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                double calories = rs.getDouble("calories") * qty / 100.0;
                double protein = rs.getDouble("protein") * qty / 100.0;
                double carbs = rs.getDouble("carbs") * qty / 100.0;
                double fat = rs.getDouble("fat") * qty / 100.0;
                double sugar = rs.getDouble("sugar") * qty / 100.0;
                double iron = rs.getDouble("iron") * qty / 100.0;

                Vector<Object> row = new Vector<>();
                row.add(ingredient);
                row.add(qty);
                row.add(String.format("%.2f", calories));
                row.add(String.format("%.2f", protein));
                row.add(String.format("%.2f", carbs));
                row.add(String.format("%.2f", fat));
                row.add(String.format("%.2f", sugar));
                row.add(String.format("%.2f", iron));

                tableModel.addRow(row);

                // Clear inputs for next entry
                txtQuantity.setText("");
                comboIngredients.setSelectedIndex(0);
                lblMessage.setText("Ingredient added.");

            } else {
                lblMessage.setText("Ingredient details not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            lblMessage.setText("DB error while adding ingredient.");
        }
    }

    private void calculateTotals() {
        if (tableModel.getRowCount() == 0) {
            lblMessage.setText("Add ingredients first.");
            return;
        }

        double totalCalories = 0, totalProtein = 0, totalCarbs = 0, totalFat = 0, totalSugar = 0, totalIron = 0;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            totalCalories += Double.parseDouble(tableModel.getValueAt(i, 2).toString());
            totalProtein += Double.parseDouble(tableModel.getValueAt(i, 3).toString());
            totalCarbs += Double.parseDouble(tableModel.getValueAt(i, 4).toString());
            totalFat += Double.parseDouble(tableModel.getValueAt(i, 5).toString());
            totalSugar += Double.parseDouble(tableModel.getValueAt(i, 6).toString());
            totalIron += Double.parseDouble(tableModel.getValueAt(i, 7).toString());
        }

        DefaultTableModel totalsModel = (DefaultTableModel) tableTotals.getModel();
        totalsModel.setRowCount(0);
        totalsModel.addRow(new Object[]{
                String.format("%.2f", totalCalories),
                String.format("%.2f", totalProtein),
                String.format("%.2f", totalCarbs),
                String.format("%.2f", totalFat),
                String.format("%.2f", totalSugar),
                String.format("%.2f", totalIron)
        });

        lblMessage.setText("Calculation complete.");
    }

    private void resetAll() {
        txtDishName.setText("");
        txtQuantity.setText("");
        comboIngredients.setSelectedIndex(0);
        tableModel.setRowCount(0);
        ((DefaultTableModel) tableTotals.getModel()).setRowCount(0);
        lblMessage.setText("Form reset.");
    }

    private void saveDishToDB() {
        String dishName = txtDishName.getText().trim();
        if (dishName.isEmpty()) {
            lblMessage.setText("Please enter a dish name before saving.");
            return;
        }
        if (tableModel.getRowCount() == 0) {
            lblMessage.setText("Add ingredients before saving.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            // Check if dish exists
            PreparedStatement pstCheck = conn.prepareStatement("SELECT COUNT(*) FROM dish_summary WHERE dish_name = ?");
            pstCheck.setString(1, dishName);
            ResultSet rsCheck = pstCheck.executeQuery();
            rsCheck.next();
            boolean dishExists = rsCheck.getInt(1) > 0;

            if (!dishExists) {
                PreparedStatement pstInsertDish = conn.prepareStatement(
                        "INSERT INTO dish_summary(dish_name, created_at) VALUES (?, ?)");
                pstInsertDish.setString(1, dishName);
                pstInsertDish.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                pstInsertDish.executeUpdate();
            }

            // Remove old ingredients of this dish
            PreparedStatement pstDeleteOld = conn.prepareStatement("DELETE FROM dish_history WHERE dish_name = ?");
            pstDeleteOld.setString(1, dishName);
            pstDeleteOld.executeUpdate();

            // Insert new ingredients
            PreparedStatement pstInsertHist = conn.prepareStatement(
                    "INSERT INTO dish_history(dish_name, ingredient_name, quantity, calories, protein, carbs, fat, sugar, iron) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                pstInsertHist.setString(1, dishName);
                pstInsertHist.setString(2, tableModel.getValueAt(i, 0).toString());
                pstInsertHist.setInt(3, Integer.parseInt(tableModel.getValueAt(i, 1).toString()));
                pstInsertHist.setDouble(4, Double.parseDouble(tableModel.getValueAt(i, 2).toString()));
                pstInsertHist.setDouble(5, Double.parseDouble(tableModel.getValueAt(i, 3).toString()));
                pstInsertHist.setDouble(6, Double.parseDouble(tableModel.getValueAt(i, 4).toString()));
                pstInsertHist.setDouble(7, Double.parseDouble(tableModel.getValueAt(i, 5).toString()));
                pstInsertHist.setDouble(8, Double.parseDouble(tableModel.getValueAt(i, 6).toString()));
                pstInsertHist.setDouble(9, Double.parseDouble(tableModel.getValueAt(i, 7).toString()));
                pstInsertHist.addBatch();
            }
            pstInsertHist.executeBatch();

            lblMessage.setText("Dish saved successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
            lblMessage.setText("Error saving dish to DB.");
        }
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DishCalculator().setVisible(true));
    }
}
