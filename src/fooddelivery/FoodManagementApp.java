
package fooddelivery;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FoodManagementApp extends JFrame {

    private JTextField txtFoodName;
    private JTextField txtCategory;
    private JTextField txtPrice;

    private JTable tableFood;
    private DefaultTableModel model;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnView;
    private JButton btnClear;

    private int selectedFoodId = -1;

    // Constructor
    public FoodManagementApp() {

        setTitle("Online Food Delivery - Food Management");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createForm();
        loadFoodData();
    }

    // Create GUI
    private void createForm() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel(
                "ONLINE FOOD DELIVERY - FOOD MANAGEMENT",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 20));

        panel.add(heading, BorderLayout.NORTH);

        // Input fields
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 15));

        inputPanel.add(new JLabel("Food Name:"));
        txtFoodName = new JTextField();
        inputPanel.add(txtFoodName);

        inputPanel.add(new JLabel("Category:"));
        txtCategory = new JTextField();
        inputPanel.add(txtCategory);

        inputPanel.add(new JLabel("Price:"));
        txtPrice = new JTextField();
        inputPanel.add(txtPrice);

        // Buttons
        btnAdd = new JButton("ADD");
        btnUpdate = new JButton("UPDATE");
        btnDelete = new JButton("DELETE");
        btnView = new JButton("VIEW");
        btnClear = new JButton("CLEAR");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnView);
        buttonPanel.add(btnClear);

        JPanel topPanel = new JPanel(new BorderLayout(10, 15));

        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table
        model = new DefaultTableModel(
                new String[]{"ID", "Food Name", "Category", "Price"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableFood = new JTable(model);
        tableFood.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tableFood);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));

        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);

        add(panel);

        // Button actions
        btnAdd.addActionListener(e -> addFood());

        btnView.addActionListener(e -> loadFoodData());

        btnUpdate.addActionListener(e -> updateFood());

        btnDelete.addActionListener(e -> deleteFood());

        btnClear.addActionListener(e -> clearFields());

        // Select table row
        tableFood.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = tableFood.getSelectedRow();

                if (row != -1) {

                    selectedFoodId = Integer.parseInt(
                            model.getValueAt(row, 0).toString()
                    );

                    txtFoodName.setText(
                            model.getValueAt(row, 1).toString()
                    );

                    txtCategory.setText(
                            model.getValueAt(row, 2) == null
                                    ? ""
                                    : model.getValueAt(row, 2).toString()
                    );

                    txtPrice.setText(
                            model.getValueAt(row, 3).toString()
                    );
                }
            }
        });
    }

    // ADD FOOD
    private void addFood() {

        String name = txtFoodName.getText().trim();
        String category = txtCategory.getText().trim();
        String priceText = txtPrice.getText().trim();

        if (name.isEmpty() || category.isEmpty()
                || priceText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Please fill all fields!"
            );
            return;
        }

        try {

            double price = Double.parseDouble(priceText);

            if (price <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Price must be greater than zero!"
                );
                return;
            }

            String sql = "INSERT INTO food "
                    + "(food_name, category, price) VALUES (?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, category);
                ps.setDouble(3, price);

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                    this, "Food added successfully!"
            );

            clearFields();
            loadFoodData();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid price!"
            );

        } catch (SQLException e) {

            showDatabaseError(e);
        }
    }

    // VIEW FOOD
    private void loadFoodData() {

        model.setRowCount(0);

        String sql = "SELECT food_id, food_name, category, price "
                + "FROM food ORDER BY food_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("food_id"),
                    rs.getString("food_name"),
                    rs.getString("category"),
                    rs.getBigDecimal("price")
                });
            }

        } catch (SQLException e) {

            showDatabaseError(e);
        }
    }

    // UPDATE FOOD
    private void updateFood() {

        if (selectedFoodId == -1) {

            JOptionPane.showMessageDialog(
                    this, "Please select a food record from the table!"
            );
            return;
        }

        String name = txtFoodName.getText().trim();
        String category = txtCategory.getText().trim();
        String priceText = txtPrice.getText().trim();

        if (name.isEmpty() || category.isEmpty()
                || priceText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Please fill all fields!"
            );
            return;
        }

        try {

            double price = Double.parseDouble(priceText);

            if (price <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Price must be greater than zero!"
                );
                return;
            }

            String sql = "UPDATE food SET food_name=?, "
                    + "category=?, price=? WHERE food_id=?";

            int rows;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, category);
                ps.setDouble(3, price);
                ps.setInt(4, selectedFoodId);

                rows = ps.executeUpdate();
            }

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this, "Food updated successfully!"
                );

                clearFields();
                loadFoodData();

            } else {

                JOptionPane.showMessageDialog(
                        this, "Food record not found!"
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid price!"
            );

        } catch (SQLException e) {

            showDatabaseError(e);
        }
    }

    // DELETE FOOD
    private void deleteFood() {

        if (selectedFoodId == -1) {

            JOptionPane.showMessageDialog(
                    this, "Please select a food record to delete!"
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this food?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM food WHERE food_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedFoodId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this, "Food deleted successfully!"
                );

                clearFields();
                loadFoodData();
            }

        } catch (SQLException e) {

            showDatabaseError(e);
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        txtFoodName.setText("");
        txtCategory.setText("");
        txtPrice.setText("");

        selectedFoodId = -1;

        tableFood.clearSelection();
    }

    // DATABASE ERROR HANDLING
    private void showDatabaseError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Database Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new FoodManagementApp().setVisible(true);

        });
    }
}
