import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PartyCaloriesTracker().setVisible(true));
    }
}

class PartyCaloriesTracker extends JFrame {
    private int totalCalories = 0;
    private final JLabel totalCaloriesLabel;
    private final JLabel equivalentLabel;
    private final DefaultListModel<String> historyModel;
    private final JProgressBar guiltProgressBar;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    private final List<Product> products = new ArrayList<>();

    public PartyCaloriesTracker() {
        setTitle("Party Calories Tracker");
        setSize(600, 700);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        initializeProducts();

        JPanel statsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        statsPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        statsPanel.setBackground(new Color(230, 240, 255));

        totalCaloriesLabel = new JLabel("CAŁKOWITE KALORIE: 0 kcal", SwingConstants.CENTER);
        totalCaloriesLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        equivalentLabel = new JLabel("To jak: 0 min biegania", SwingConstants.CENTER);
        equivalentLabel.setFont(new Font("Arial", Font.ITALIC, 16));

        statsPanel.add(totalCaloriesLabel);
        statsPanel.add(equivalentLabel);

        add(statsPanel, BorderLayout.NORTH);

        JPanel productsPanel = new JPanel(new GridLayout(4, 3, 10, 10));
        productsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        for (Product product : products) {
            JButton btn = createProductButton(product);
            productsPanel.add(btn);
        }

        add(productsPanel, BorderLayout.CENTER);

        historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(200, 0));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Historia"));
        
        add(scrollPane, BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        guiltProgressBar = new JProgressBar(0, 3000);
        guiltProgressBar.setStringPainted(true);
        guiltProgressBar.setPreferredSize(new Dimension(0, 30));
        updateGuiltLevel();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton resetButton = new JButton("Nowa impreza");
        resetButton.addActionListener(e -> resetParty());
        
        JButton reportButton = new JButton("Raport");
        reportButton.addActionListener(e -> showReport());

        buttonPanel.add(resetButton);
        buttonPanel.add(reportButton);

        bottomPanel.add(guiltProgressBar, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void initializeProducts() {
        products.add(new Product("Piwo", 150, "🍺"));
        products.add(new Product("Wino", 125, "🍷"));
        products.add(new Product("Wódka", 100, "🥃"));
        products.add(new Product("Pizza", 285, "🍕"));
        products.add(new Product("Chipsy", 300, "🥣"));
        products.add(new Product("Orzeszki", 170, "🥜"));
        products.add(new Product("Energy Drink", 110, "⚡"));
        products.add(new Product("Burger", 550, "🍔"));
        products.add(new Product("Hot-dog", 315, "🌭"));
        products.add(new Product("Nachos", 350, "🧀"));
        products.add(new Product("Kebab", 650, "🌯"));
        products.add(new Product("Ciastko", 80, "🍪"));
    }

    private JButton createProductButton(Product product) {
        String text = String.format("<html><center><font size='5'>%s</font><br>%s<br><font size='2' color='gray'>%d kcal</font></center></html>", 
                product.emoji, product.name, product.calories);
        
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(120, 100));
        btn.addActionListener((ActionEvent e) -> addCalories(product));
        return btn;
    }

    private void addCalories(Product product) {
        totalCalories += product.calories;
        
        String time = LocalTime.now().format(timeFormatter);
        historyModel.addElement(String.format("• %s (%d) - %s", product.name, product.calories, time));
        
        updateUIState();
    }

    private void updateUIState() {
        totalCaloriesLabel.setText("CAŁKOWITE KALORIE: " + totalCalories + " kcal");

        int runMinutes = (int) (totalCalories / 8.5);
        int swimMinutes = (int) (totalCalories / 8.6);
        
        String equivalentText;
        if (runMinutes > 90) {
            double hours = runMinutes / 60.0;
            equivalentText = String.format("To jak: %.1f godziny biegania", hours);
        } else {
            equivalentText = String.format("To jak: %d min biegania", runMinutes);
        }
        equivalentLabel.setText(equivalentText);

        updateGuiltLevel();
    }

    private void updateGuiltLevel() {
        guiltProgressBar.setValue(totalCalories);
        
        String status;
        Color color;

        if (totalCalories <= 500) {
            status = "Święty";
            color = new Color(50, 205, 50);
        } else if (totalCalories <= 1000) {
            status = "W normie";
            color = Color.YELLOW;
        } else if (totalCalories <= 1500) {
            status = "Lekka przesada";
            color = Color.ORANGE;
        } else if (totalCalories <= 2500) {
            status = "Jutro dieta";
            color = Color.RED;
        } else {
            status = "Chyba masz problem!";
            color = new Color(128, 0, 128);
        }

        guiltProgressBar.setString(status + " (" + totalCalories + " kcal)");
        guiltProgressBar.setForeground(color);
    }

    private void resetParty() {
        totalCalories = 0;
        historyModel.clear();
        updateUIState();
        JOptionPane.showMessageDialog(this, "Licznik zresetowany! Baw się dobrze (od nowa)!");
    }

    private void showReport() {
        int itemsConsumed = historyModel.size();
        String message = String.format("Podsumowanie imprezy:\n\nSuma kalorii: %d kcal\nIlość spożytych produktów: %d\n\nCzy na pewno warto było? ;)", 
                totalCalories, itemsConsumed);
        JOptionPane.showMessageDialog(this, message, "Raport", JOptionPane.INFORMATION_MESSAGE);
    }

    static class Product {
        String name;
        int calories;
        String emoji;

        public Product(String name, int calories, String emoji) {
            this.name = name;
            this.calories = calories;
            this.emoji = emoji;
        }
    }
}