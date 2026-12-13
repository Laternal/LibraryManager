package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.service.Library;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private Library library;

    private JTextField titleField = new JTextField();
    private JTextField authorField = new JTextField();
    private JTextField yearField = new JTextField();
    private JComboBox<String> genreBox = new JComboBox<>(
            new String[]{"Fiction", "Non-Fiction", "Sci-Fi", "Romance", "History"});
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
                return false; // users edit through the form, not the table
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
        tableModel.setRowCount(0); // clear old rows

        for (LibraryItem item : library.getAll()) {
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