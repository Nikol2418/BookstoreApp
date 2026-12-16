


import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SampleCoursework extends JFrame {

    private static final String URL =
        "jdbc:sqlserver://localhost\\SQLEXPRESS;"
        + "databaseName=BookStoreDB;"
        + "encrypt=true;"
        + "trustServerCertificate=true";

    private static final String USER = "javauser";
    private static final String PASSWORD = "BookStore2026!";

    private JTable table;
    private DefaultTableModel model;
    private JTextField titleField, authorField, priceField, qtyField, searchField;

    public SampleCoursework() {
        setTitle("BookStore - Система за управление на книжарница");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("BOOKSTORE", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));
        add(heading, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"ID", "Заглавие", "Автор", "Цена", "Количество"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        JPanel fields = new JPanel(new GridLayout(2, 4, 8, 8));

        titleField = new JTextField();
        authorField = new JTextField();
        priceField = new JTextField();
        qtyField = new JTextField();

        fields.add(new JLabel("Заглавие:"));
        fields.add(new JLabel("Автор:"));
        fields.add(new JLabel("Цена:"));
        fields.add(new JLabel("Количество:"));

        fields.add(titleField);
        fields.add(authorField);
        fields.add(priceField);
        fields.add(qtyField);

        JPanel buttons = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Добави книга");
        JButton updateButton = new JButton("Редактирай");
        JButton deleteButton = new JButton("Изтрий");
        JButton refreshButton = new JButton("Обнови");
        JButton searchButton = new JButton("Търси");

        searchField = new JTextField(12);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(searchField);
        buttons.add(searchButton);

        bottom.add(fields, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
        refreshButton.addActionListener(e -> loadBooks());
        searchButton.addActionListener(e -> searchBooks());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                titleField.setText(model.getValueAt(row, 1).toString());
                authorField.setText(model.getValueAt(row, 2).toString());
                priceField.setText(model.getValueAt(row, 3).toString());
                qtyField.setText(model.getValueAt(row, 4).toString());
            }
        });

        loadBooks();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void loadBooks() {
        model.setRowCount(0);

        String sql = "SELECT id, title, author, price, qty FROM books";

        try (Connection con = connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getDouble("price"),
                    rs.getInt("qty")
                });
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void addBook() {
        String sql = "INSERT INTO books (title, author, price, qty) VALUES (?, ?, ?, ?)";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titleField.getText().trim());
            ps.setString(2, authorField.getText().trim());
            ps.setDouble(3, Double.parseDouble(priceField.getText().trim()));
            ps.setInt(4, Integer.parseInt(qtyField.getText().trim()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Книгата е добавена успешно!");
            clearFields();
            loadBooks();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateBook() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Избери книга от таблицата!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        String sql = "UPDATE books SET title=?, author=?, price=?, qty=? WHERE id=?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titleField.getText().trim());
            ps.setString(2, authorField.getText().trim());
            ps.setDouble(3, Double.parseDouble(priceField.getText().trim()));
            ps.setInt(4, Integer.parseInt(qtyField.getText().trim()));
            ps.setInt(5, id);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Книгата е редактирана!");
            clearFields();
            loadBooks();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Избери книга за изтриване!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this, "Сигурна ли си, че искаш да изтриеш книгата?",
            "Потвърждение", JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int id = (int) model.getValueAt(row, 0);

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM books WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Книгата е изтрита!");
            clearFields();
            loadBooks();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void searchBooks() {
        model.setRowCount(0);

        String sql = "SELECT id, title, author, price, qty FROM books "
                   + "WHERE title LIKE ? OR author LIKE ?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + searchField.getText().trim() + "%";
            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price"),
                        rs.getInt("qty")
                    });
                }
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void clearFields() {
        titleField.setText("");
        authorField.setText("");
        priceField.setText("");
        qtyField.setText("");
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Грешка",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SampleCoursework app = new SampleCoursework();
            app.setVisible(true);
        });
    }
}
