import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class FoodItemsEditor extends JFrame {

    private JTable foodTable;
    private DefaultTableModel tableModel;

    private JFrame previousPage; // store previous page

    public FoodItemsEditor(JFrame previousPage) {
        this.previousPage = previousPage;
        // ... baaki code same

        setTitle("🍛 View & Edit Food Items - DietMate");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.decode("#f1f8fe")); // background

        // Top Panel with Back and Title
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.decode("#d9e6f2"));
        topPanel.setPreferredSize(new Dimension(800, 70));

        JLabel backLabel = new JLabel("←", SwingConstants.LEFT);
        backLabel.setFont(new Font("Arial", Font.BOLD, 30));
        backLabel.setForeground(Color.WHITE); // white arrow
        backLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0));
        backLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (previousPage != null) {
                    previousPage.setVisible(true);
                } else {
                    new MainMenu();
                }
                dispose();
            }
        });

        JLabel titleLabel = new JLabel("Food Items", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 24));
        titleLabel.setForeground(Color.decode("#091435"));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 20));

        topPanel.add(backLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Table Setup
        tableModel = new DefaultTableModel(new String[]{
                "ID", "Name", "Calories", "Protein", "Carbs", "Fat", "Sugar", "Iron"
        }, 0);
        foodTable = new JTable(tableModel);
        foodTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        foodTable.setForeground(Color.decode("#091435"));
        foodTable.setBackground(Color.decode("#f1f8fe"));
        foodTable.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(foodTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBackground(Color.decode("#d9e6f2"));

        JButton addBtn = createButton("➕ Add Item");
        JButton deleteBtn = createButton("🗑️ Delete Selected");

        addBtn.addActionListener(e -> addNewItem());
        deleteBtn.addActionListener(e -> deleteSelectedItem());

        bottomPanel.add(addBtn);
        bottomPanel.add(deleteBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        loadFoodItems();
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(Color.decode("#a3c1db"));
        button.setForeground(Color.decode("#091435"));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.decode("#4b7c99"), 2, true));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Color.decode("#7b9fbf"));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.decode("#a3c1db"));
            }
        });

        return button;
    }

    private void loadFoodItems() {
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/dietdb", "root", "Sa@123");
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM food_items")) {

            tableModel.setRowCount(0); // clear existing
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("calories"),
                        rs.getDouble("protein"),
                        rs.getDouble("carbs"),
                        rs.getDouble("fat"),
                        rs.getDouble("sugar"),
                        rs.getDouble("iron")
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error loading food items.");
        }
    }

    private void addNewItem() {
        JTextField nameField = new JTextField();
        JTextField calField = new JTextField();
        JTextField protField = new JTextField();
        JTextField carbField = new JTextField();
        JTextField fatField = new JTextField();
        JTextField sugarField = new JTextField();
        JTextField ironField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Calories:"));
        panel.add(calField);
        panel.add(new JLabel("Protein:"));
        panel.add(protField);
        panel.add(new JLabel("Carbs:"));
        panel.add(carbField);
        panel.add(new JLabel("Fat:"));
        panel.add(fatField);
        panel.add(new JLabel("Sugar:"));
        panel.add(sugarField);
        panel.add(new JLabel("Iron:"));
        panel.add(ironField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Food Item (per 100g)", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();

            // Validate Input
            if (name.isEmpty() || calField.getText().isEmpty() || protField.getText().isEmpty()
                    || carbField.getText().isEmpty() || fatField.getText().isEmpty()
                    || sugarField.getText().isEmpty() || ironField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "❗ Please fill all fields.");
                return;
            }

            try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/dietdb", "root", "Sa@123")) {

                // Check for duplicate food name
                PreparedStatement checkStmt = con.prepareStatement("SELECT COUNT(*) FROM food_items WHERE name = ?");
                checkStmt.setString(1, name);
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "⚠️ Food item already exists.");
                    return;
                }

                // Insert new item
                PreparedStatement pst = con.prepareStatement("INSERT INTO food_items (name, calories, protein, carbs, fat, sugar, iron) VALUES (?, ?, ?, ?, ?, ?, ?)");
                pst.setString(1, name);
                pst.setDouble(2, Double.parseDouble(calField.getText()));
                pst.setDouble(3, Double.parseDouble(protField.getText()));
                pst.setDouble(4, Double.parseDouble(carbField.getText()));
                pst.setDouble(5, Double.parseDouble(fatField.getText()));
                pst.setDouble(6, Double.parseDouble(sugarField.getText()));
                pst.setDouble(7, Double.parseDouble(ironField.getText()));

                pst.executeUpdate();
                loadFoodItems();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❌ Invalid number format.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "❌ Error adding food item.");
            }
        }
    }

    private void deleteSelectedItem() {
        int selectedRow = foodTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select an item to delete.");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected item?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/dietdb", "root", "Sa@123");
                 PreparedStatement pst = con.prepareStatement("DELETE FROM food_items WHERE id = ?")) {

                pst.setInt(1, id);
                pst.executeUpdate();
                loadFoodItems();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "❌ Error deleting item.");
            }
        }
    }
}
