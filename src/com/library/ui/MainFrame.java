package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.service.Library;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private Library library;

    private JTextField titleField = new JTextField();
    private JTextField authorField = new JTextField();
    private JTextField yearField = new JTextField();
    private JComboBox<String> genreBox = new JComboBox<>(
            new String[]{"Fiction", "Non-Fiction", "Sci-Fi", "Romance", "History", "Fantasy", "Thriller", "Horror"});
    private JTextField searchField = new JTextField(20);

    private JButton searchButton = new JButton("Search");
    private JButton clearButton = new JButton("Clear");
    private JButton addButton = new JButton("Add");
    private JButton editButton = new JButton("Edit");
    private JButton deleteButton = new JButton("Delete");
    private JButton borrowButton = new JButton("Borrow");
    private JButton returnButton = new JButton("Return");

    private DefaultTableModel tableModel;
    private JTable table;

    public MainFrame(Library library) {
        this.library = library;

        setTitle("Personal Library Manager");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTable(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        refreshTable();
        addListeners();
    }

    private void addListeners() {
        addButton.addActionListener(e -> addBook());
        editButton.addActionListener(e -> editBook());
        deleteButton.addActionListener(e -> deleteItem());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                fillForm();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    int id = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
                    LibraryItem item = library.findById(id);
                    JOptionPane.showMessageDialog(MainFrame.this, item.getDetails());
                }
            }
        });
    }

    private Book readForm(int id) {
        int year = Integer.parseInt(yearField.getText().trim());
        String genre = (String) genreBox.getSelectedItem();
        return new Book(id, titleField.getText(), authorField.getText(), year, genre);
    }

    private void addBook() {
        try {
            library.add(readForm(library.getNextId()));
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showMessage("Year must be a whole number.");
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage());
        }
    }

    private void editBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Please select a book to edit.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        if (!(library.findById(id) instanceof Book)) {
            showMessage("Only books can be edited with this form.");
            return;
        }

        try {
            library.update(readForm(id));
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showMessage("Year must be a whole number.");
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage());
        }
    }

    private void deleteItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Please select an item to delete.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Delete this item?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(row, 0);
            library.remove(id);
            refreshTable();
            clearForm();
        }
    }

    private void fillForm() {
        int id = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        LibraryItem item = library.findById(id);

        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));
        authorField.setText("");

        if (item instanceof Book) {
            Book book = (Book) item;
            authorField.setText(book.getAuthor());
            genreBox.setSelectedItem(book.getGenre());
        }
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreBox.setSelectedIndex(0);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private JPanel createTopPanel() {
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreBox);

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search title or author:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        return topPanel;
    }

    private JScrollPane createTable() {
        String[] columns = {"ID", "Title", "Author", "Year", "Genre", "Status"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return new JScrollPane(table);
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        return buttonPanel;
    }

    public void refreshTable() {
        refreshTable(library.getAll());
    }

    public void refreshTable(ArrayList<LibraryItem> items) {
        tableModel.setRowCount(0);

        for (LibraryItem item : items) {
            String author = "-";
            String genre = "-";
            String status = "-";

            if (item instanceof Book) {
                Book book = (Book) item;
                author = book.getAuthor();
                genre = book.getGenre();
                status = "Available";
                if (book.isBorrowed()) {
                    status = "Borrowed";
                }
            }

            tableModel.addRow(new Object[]{
                    item.getId(), item.getTitle(), author, item.getYear(), genre, status});
        }
    }
}