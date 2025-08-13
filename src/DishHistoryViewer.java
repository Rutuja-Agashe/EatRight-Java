import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.util.Vector;

public class DishHistoryViewer extends JFrame {
    private JPanel mainPanel;

    public DishHistoryViewer() {
        setTitle("Dish History");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.decode("#f1f8fe"));

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.decode("#d9e6f2"));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton backButton = new JButton("←");
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        backButton.setFocusPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setBorderPainted(false);
        backButton.setForeground(Color.decode("#091435"));

        backButton.addActionListener(e -> {
            dispose();
            new MainMenu().setVisible(true);
        });

        topBar.add(backButton, BorderLayout.WEST);

        JLabel heading = new JLabel("Dish History", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(Color.decode("#091435"));
        topBar.add(heading, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);

        fetchAndDisplayDishes();

        // Floating action buttons
        JPanel floatingPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        floatingPanel.setOpaque(false);

        JButton addItemBtn = new JButton("+ Food Item");
        JButton addDishBtn = new JButton("+ Add Dish");

        styleFloatingButton(addItemBtn);
        styleFloatingButton(addDishBtn);

        addItemBtn.addActionListener(e -> {
            dispose();
            new FoodItemsEditor(this);
            setVisible(false);
        });

        addDishBtn.addActionListener(e -> {
            dispose();
            new DishCalculator().setVisible(true);
        });

        floatingPanel.add(addItemBtn);
        floatingPanel.add(addDishBtn);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.add(floatingPanel);
        southPanel.setBackground(Color.decode("#f1f8fe"));

        add(southPanel, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void fetchAndDisplayDishes() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/dietdb", "root", "Sa@123")) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM dish_summary ORDER BY created_at DESC");

            while (rs.next()) {
                String dishName = rs.getString("dish_name");
                JPanel dishPanel = createDishPanel(dishName);
                mainPanel.add(Box.createVerticalStrut(15));
                mainPanel.add(dishPanel);
            }

            mainPanel.revalidate();
            mainPanel.repaint();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private JPanel createDishPanel(String dishName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.decode("#d9e6f2"));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#b0c4d5")),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel dishLabel = new JLabel("Dish Name: " + dishName);
        dishLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        dishLabel.setForeground(Color.decode("#091435"));

        JButton deleteBtn = new JButton("Delete Dish");
        deleteBtn.setFocusPainted(false);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(Color.decode("#4b7c99"));
        deleteBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        deleteBtn.addActionListener(e -> deleteDish(dishName, panel));

        header.add(dishLabel, BorderLayout.WEST);
        header.add(deleteBtn, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        JTable table;
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/dietdb", "root", "Sa@123")) {
            PreparedStatement ps = conn.prepareStatement("SELECT ingredient_name, quantity, calories, protein, carbs, fat, sugar, iron FROM dish_history WHERE dish_name = ?");
            ps.setString(1, dishName);
            ResultSet rs = ps.executeQuery();

            Vector<Vector<Object>> data = new Vector<>();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getObject(i));
                }
                data.add(row);
            }

            Vector<String> columnNames = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                columnNames.add(metaData.getColumnName(i));
            }

            table = new JTable(data, columnNames) {
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            table.setFillsViewportHeight(true);
            table.setRowHeight(25);
            table.setShowGrid(true);
            table.setGridColor(Color.decode("#b0c4d5"));
            table.setFont(new Font("Arial", Font.PLAIN, 14));
            table.setForeground(Color.decode("#091435"));
            table.setBackground(Color.decode("#f1f8fe"));
            table.getTableHeader().setBackground(Color.decode("#a3c1db"));
            table.getTableHeader().setForeground(Color.decode("#091435"));
            table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));

            int rowCount = data.size();
            int visibleRows = Math.min(rowCount, 8);
            int tableHeight = (visibleRows * table.getRowHeight()) + table.getTableHeader().getPreferredSize().height;
            table.setPreferredScrollableViewportSize(new Dimension(table.getPreferredScrollableViewportSize().width, tableHeight));

        } catch (SQLException e) {
            e.printStackTrace();
            table = new JTable();
        }

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void deleteDish(String dishName, JPanel dishPanel) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this dish?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/dietdb", "root", "Sa@123")) {
                PreparedStatement ps1 = conn.prepareStatement("DELETE FROM dish_summary WHERE dish_name = ?");
                ps1.setString(1, dishName);
                ps1.executeUpdate();

                PreparedStatement ps2 = conn.prepareStatement("DELETE FROM dish_history WHERE dish_name = ?");
                ps2.setString(1, dishName);
                ps2.executeUpdate();

                mainPanel.remove(dishPanel);
                mainPanel.revalidate();
                mainPanel.repaint();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void styleFloatingButton(JButton button) {
        button.setBackground(Color.decode("#4b7c99"));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#091435")),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.decode("#7b9fbf"));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.decode("#4b7c99"));
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DishHistoryViewer::new);
    }
}

