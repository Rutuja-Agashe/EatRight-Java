import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("DietMate - Smart Diet Planner");
        setSize(500, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.decode("#091435"));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(500, 100));
        topPanel.setBackground(Color.decode("#091435"));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Welcome to DietMate", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.decode("#f1f8fe"));

        topPanel.add(title, BorderLayout.CENTER);

        // Buttons panel
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.decode("#091435"));
        btnPanel.setLayout(new GridLayout(4, 1, 20, 20));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JButton nutrientCalcBtn = createRoundedButton("Nutrient Calculator", "src/icons/nutrient.png");
        JButton viewFoodBtn = createRoundedButton("View/Edit Food Items", "src/icons/food.png");
        JButton historyBtn = createRoundedButton("View Dish History", "src/icons/history.png");
        JButton exitBtn = createRoundedButton("Exit", "src/icons/exit.png");

        btnPanel.add(nutrientCalcBtn);
        btnPanel.add(viewFoodBtn);
        btnPanel.add(historyBtn);
        btnPanel.add(exitBtn);

        add(topPanel, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.CENTER);

        // Button actions
        nutrientCalcBtn.addActionListener(e -> {
            new NutrientCalculator();
            setVisible(false);
            dispose();
        });

        viewFoodBtn.addActionListener(e -> {
            new FoodItemsEditor(this);
            setVisible(false);
            dispose();
        });

        historyBtn.addActionListener(e -> {
            this.setVisible(false);
            new DishHistoryViewer();
        });

        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private JButton createRoundedButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(Color.decode("#091435"));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(15);
        button.setIcon(resizeIcon(new ImageIcon(iconPath), 28, 28));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }

            public void mouseExited(MouseEvent e) {
                button.repaint();
            }
        });

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            protected void paintButtonPressed(Graphics g, AbstractButton b) {
                // No press effect
            }

            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg = b.getModel().isRollover() ? Color.decode("#7b9fbf") : Color.decode("#a3c1db");
                Color border = Color.decode("#4b7c99");

                g2.setColor(bg);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 50, 50); // ⬅️ Soft round edges

                g2.setColor(border);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 50, 50);

                super.paint(g2, c);
                g2.dispose();
            }
        });

        return button;
    }

    private Icon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image resized = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(resized);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainMenu::new);
    }
}
