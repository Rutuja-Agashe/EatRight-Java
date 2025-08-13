import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class NutrientCalculator extends JFrame {

    public NutrientCalculator() {
        setTitle("Nutrient Calculator 🍽️");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.decode("#0c1734"));  // dark navy blue
        setLayout(new BorderLayout());

        // ---------- Top Panel ----------
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(12, 23, 52));  // dark navy blue
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 10, 15));
        topPanel.setPreferredSize(new Dimension(600, 80));

        // Back Button (only one instance)
        JButton backBtn = new JButton("←");
        backBtn.setFont(new Font("Arial", Font.BOLD, 22));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            dispose(); // dispose first to prevent double render
            new MainMenu();
        });

        // Title Label Centered
        JLabel titleLabel = new JLabel("Choose Calculator Type", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        // Wrapping title in a separate panel to center perfectly
        JPanel titleWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titleWrapper.setBackground(new Color(12, 23, 52));
        titleWrapper.add(titleLabel);

        topPanel.add(backBtn, BorderLayout.WEST);
        topPanel.add(titleWrapper, BorderLayout.CENTER);

        // ---------- Center Panel ----------
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Color.decode("#0c1734"));  // match background
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        centerPanel.setLayout(new GridLayout(2, 1, 30, 30));

        // Styled Buttons
        JButton singleBtn = createStyledButton("Single Ingredient", "src/icons/single.png");
        JButton dishBtn = createStyledButton("Dish Based", "src/icons/dish.png");

        singleBtn.addActionListener(e -> {
            new SingleIngredientCalculator().setVisible(true);
            dispose();
        });

        dishBtn.addActionListener(e -> {
            new DishCalculator().setVisible(true);
            dispose();
        });

        centerPanel.add(singleBtn);
        centerPanel.add(dishBtn);

        // ---------- Add Panels ----------
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // ---------- Button Styling ----------
    private JButton createStyledButton(String text, String iconPath) {
        ImageIcon icon = new ImageIcon(iconPath);
        Image scaledIcon = icon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        icon = new ImageIcon(scaledIcon);

        JButton btn = new JButton(text, icon);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setIconTextGap(20);
        btn.setBackground(Color.decode("#a7bbc3"));  // light blue
        btn.setForeground(Color.decode("#0c1734"));  // dark text
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Rounded border with white outline
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1, true),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(Color.decode("#7caeb0")); // hover
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.decode("#a7bbc3"));
            }
        });

        return btn;
    }
}
