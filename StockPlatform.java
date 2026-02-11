import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

class Stock {
    String fullName;
    double price;

    public Stock(String fullName, double price) {
        this.fullName = fullName;
        this.price = price;
    }
}

public class StockPlatform extends JFrame {
    private Map<String, Stock> market = new HashMap<>();
    private Map<String, Integer> portfolio = new HashMap<>();
    private ArrayList<String> history = new ArrayList<>();
    private double balance = 10000.00; 
    
    private JTextArea marketDisplay;
    private JTextArea historyDisplay;
    private JLabel balanceLabel;

    public StockPlatform() {
        setupMarket();
        setupGUI();
    }

    private void setupMarket() {
        market.put("AAPL",  new Stock("Apple Inc.", 185.00));
        market.put("MSFT",  new Stock("Microsoft Corp.", 405.00));
        market.put("GOOGL", new Stock("Google (Alphabet)", 145.00));
        market.put("TSLA",  new Stock("Tesla Motors", 190.00));
        market.put("AMZN",  new Stock("Amazon.com", 175.00));
    }

    private void setupGUI() {
        setTitle("Stock Trading Platform - Task 2");
        setSize(600, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(10, 10, 10));

        // --- HEADER ---
        JLabel header = new JLabel("ARFA'S STOCK EXCHANGE", SwingConstants.CENTER);
        header.setFont(new Font("Monospaced", Font.BOLD, 26));
        header.setForeground(new Color(0, 255, 127));
        header.setBorder(new EmptyBorder(15, 0, 15, 0));
        add(header, BorderLayout.NORTH);

        // --- CENTER AREA (Market & History) ---
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        centerPanel.setBackground(new Color(10, 10, 10));

        marketDisplay = new JTextArea();
        marketDisplay.setEditable(false);
        marketDisplay.setBackground(new Color(25, 25, 25));
        marketDisplay.setForeground(new Color(0, 191, 255));
        marketDisplay.setFont(new Font("Monospaced", Font.BOLD, 14));
        JScrollPane mScroll = new JScrollPane(marketDisplay);
        mScroll.setBorder(BorderFactory.createTitledBorder(null, "LIVE MARKET DATA", TitledBorder.LEFT, TitledBorder.TOP, null, Color.WHITE));

        historyDisplay = new JTextArea();
        historyDisplay.setEditable(false);
        historyDisplay.setBackground(new Color(20, 20, 20));
        historyDisplay.setForeground(Color.YELLOW);
        historyDisplay.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane hScroll = new JScrollPane(historyDisplay);
        hScroll.setBorder(BorderFactory.createTitledBorder(null, "TRANSACTION LOG", TitledBorder.LEFT, TitledBorder.TOP, null, Color.WHITE));

        centerPanel.add(mScroll);
        centerPanel.add(hScroll);
        add(centerPanel, BorderLayout.CENTER);

        // --- BOTTOM ACTION PANEL (The Buttons) ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(15, 15, 15));

        balanceLabel = new JLabel("CASH AVAILABLE: $" + String.format("%.2f", balance));
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        balanceLabel.setBorder(new EmptyBorder(15, 0, 15, 0));
        bottomPanel.add(balanceLabel, BorderLayout.NORTH);

        // The Two Main Buttons
        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 20, 0));
        buttonRow.setBackground(new Color(15, 15, 15));
        buttonRow.setBorder(new EmptyBorder(0, 40, 40, 40));

        JButton buyBtn = new JButton("BUY STOCK");
        buyBtn.setBackground(new Color(0, 153, 76)); // Bright Green
        buyBtn.setForeground(Color.WHITE);
        buyBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        buyBtn.setFocusPainted(false);

        JButton sellBtn = new JButton("SELL STOCK");
        sellBtn.setBackground(new Color(204, 0, 0)); // Bright Red
        sellBtn.setForeground(Color.WHITE);
        sellBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        sellBtn.setFocusPainted(false);

        buttonRow.add(buyBtn);
        buttonRow.add(sellBtn);
        bottomPanel.add(buttonRow, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Logic
        buyBtn.addActionListener(e -> startTrade(true));
        sellBtn.addActionListener(e -> startTrade(false));

        updateUI();
        setLocationRelativeTo(null);
    }

    private void updateUI() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-8s | %-20s | %-10s | %s\n", "TICKER", "COMPANY", "PRICE", "OWNED"));
        sb.append("------------------------------------------------------------\n");
        for (String ticker : market.keySet()) {
            Stock s = market.get(ticker);
            int owned = portfolio.getOrDefault(ticker, 0);
            sb.append(String.format("%-8s | %-20s | $%-9.2f | %d\n", ticker, s.fullName, s.price, owned));
        }
        marketDisplay.setText(sb.toString());

        StringBuilder hb = new StringBuilder("--- ACTIVITY LOG ---\n");
        for (String log : history) hb.append("> ").append(log).append("\n");
        historyDisplay.setText(hb.toString());

        balanceLabel.setText("CASH AVAILABLE: $" + String.format("%.2f", balance));
    }

    private void startTrade(boolean isBuy) {
        String ticker = JOptionPane.showInputDialog(this, "Enter Ticker (AAPL, MSFT, TSLA, etc):").toUpperCase();
        if (ticker == null || !market.containsKey(ticker)) return;

        Stock s = market.get(ticker);
        String qtyStr = JOptionPane.showInputDialog(this, "Enter Quantity to " + (isBuy ? "BUY:" : "SELL:"));
        
        try {
            int qty = Integer.parseInt(qtyStr);
            double cost = s.price * qty;

            if (isBuy) {
                if (balance >= cost) {
                    balance -= cost;
                    portfolio.put(ticker, portfolio.getOrDefault(ticker, 0) + qty);
                    history.add("Bought " + qty + " shares of " + ticker);
                } else JOptionPane.showMessageDialog(this, "Insufficient Funds!");
            } else {
                int owned = portfolio.getOrDefault(ticker, 0);
                if (owned >= qty) {
                    balance += cost;
                    portfolio.put(ticker, owned - qty);
                    history.add("Sold " + qty + " shares of " + ticker);
                } else JOptionPane.showMessageDialog(this, "You don't own enough shares!");
            }
            updateUI();
        } catch (Exception e) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StockPlatform().setVisible(true));
    }
}