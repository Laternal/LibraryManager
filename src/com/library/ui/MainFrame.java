package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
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

    private JComboBox<String> typeBox = new JComboBox<>(new String[]{"Book", "Magazine"});
    private JTextField issueField = new JTextField();
    private JTextField titleField = new JTextField();
    private JTextField authorField = new JTextField();
    private JTextField yearField = new JTextField();
    private JComboBox<String> genreBox = new JComboBox<>(
            new String[]{"Fiction", "Non-Fiction", "Sci-Fi", "Romance", "History", "Fantasy", "Educational"});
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
        updateFields();
    }

    private boolean isMagazineSelected() {
        return typeBox.getSelectedItem().equals("Magazine");
    }

    private void updateFields() {
        authorField.setEnabled(!isMagazineSelected());
        genreBox.setEnabled(!isMagazineSelected());
        issueField.setEnabled(isMagazineSelected());
    }

    private void addListeners() {
        typeBox.addActionListener(e -> updateFields());
        addButton.addActionListener(e -> addBook());
        editButton.addActionListener(e -> editBook());
        deleteButton.addActionListener(e -> deleteItem());
        borrowButton.addActionListener(e -> borrowBook());
        returnButton.addActionListener(e -> returnBook());

        searchButton.addActionListener(e -> refreshTable(library.search(searchField.getText())));
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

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

    private LibraryItem readForm(int id) {
        int year = Integer.parseInt(yearField.getText().trim());
        if (isMagazineSelected()) {
            int issue = Integer.parseInt(issueField.getText().trim());
            return new Magazine(id, titleField.getText(), year, issue);
        }
        String genre = (String) genreBox.getSelectedItem();
        return new Book(id, titleField.getText(), authorField.getText(), year, genre);
    }

    private void addBook() {
        try {
            library.add(readForm(library.getNextId()));
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showMessage("Year and issue number must be whole numbers.");
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage());
        }
    }

    private void editBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Please select an item to edit.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        boolean rowIsMagazine = library.findById(id) instanceof Magazine;
        if (rowIsMagazine != isMagazineSelected()) {
            showMessage("You cannot change the type of an item.");
            return;
        }

        try {
            library.update(readForm(id));
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showMessage("Year and issue number must be whole numbers.");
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

    private Book getSelectedBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Please select a book first.");
            return null;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        LibraryItem item = library.findById(id);
        if (!(item instanceof Book)) {
            showMessage("Magazines cannot be borrowed or returned.");
            return null;
        }
        return (Book) item;
    }

    private void borrowBook() {
        Book book = getSelectedBook();
        if (book == null) {
            return;
        }
        if (book.isBorrowed()) {
            showMessage("This book is already borrowed.");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Borrower's name:");
        if (name == null) {
            return;
        }

        try {
            book.borrow(name);
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage());
        }
    }

    private void returnBook() {
        Book book = getSelectedBook();
        if (book == null) {
            return;
        }
        if (!book.isBorrowed()) {
            showMessage("This book is not borrowed.");
            return;
        }
        book.returnItem();
        refreshTable();
    }

    private void fillForm() {
        int id = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        LibraryItem item = library.findById(id);

        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));
        authorField.setText("");
        issueField.setText("");
        typeBox.setSelectedItem("Book");

        if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            typeBox.setSelectedItem("Magazine");
            issueField.setText(String.valueOf(magazine.getIssueNumber()));
        } else if (item instanceof Book) {
            Book book = (Book) item;
            authorField.setText(book.getAuthor());
            genreBox.setSelectedItem(book.getGenre());
        }
    }

    private void clearForm() {
        typeBox.setSelectedIndex(0);
        issueField.setText("");
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreBox.setSelectedIndex(0);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private JPanel createTopPanel() {
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreBox);
        formPanel.add(new JLabel("Issue number:"));
        formPanel.add(issueField);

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
            } else if (item instanceof Magazine) {
                Magazine magazine = (Magazine) item;
                genre = "Issue #" + magazine.getIssueNumber();
                status = "Reference";
            }

            tableModel.addRow(new Object[]{
                    item.getId(), item.getTitle(), author, item.getYear(), genre, status});
        }
    }
}