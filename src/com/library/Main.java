package com.library;

import com.library.model.Book;
import com.library.model.Magazine;
import com.library.service.Library;
import com.library.ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        SwingUtilities.invokeLater(() -> new MainFrame(library).setVisible(true));
    }
}