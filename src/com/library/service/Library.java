package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import java.util.ArrayList;

public class Library {
    private ArrayList<LibraryItem> items = new ArrayList<>();

    public void add(LibraryItem item) {
        if (item == null) {
            return;
        }
        if (findById(item.getId()) != null) {
            throw new IllegalArgumentException("An item with ID " + item.getId() + " already exists.");
        }
        items.add(item);
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public boolean remove(int id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean update(LibraryItem updatedItem) {
        if (updatedItem == null) {
            return false;
        }
        for (int i = 0; i < items.size(); i++) {
            LibraryItem oldItem = items.get(i);
            if (oldItem.getId() == updatedItem.getId()) {
                if (oldItem instanceof Book && updatedItem instanceof Book) {
                    Book oldBook = (Book) oldItem;
                    Book newBook = (Book) updatedItem;
                    if (oldBook.isBorrowed()) {
                        newBook.borrow(oldBook.getBorrowerName());
                    }
                }
                items.set(i, updatedItem);
                return true;
            }
        }
        return false;
    }

    public ArrayList<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public ArrayList<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        ArrayList<LibraryItem> results = new ArrayList<>();
        String word = keyword.trim().toLowerCase();

        for (LibraryItem item : items) {
            boolean found = item.getTitle().toLowerCase().contains(word);
            if (item instanceof Book) {
                Book book = (Book) item;
                if (book.getAuthor().toLowerCase().contains(word)) {
                    found = true;
                }
            }
            if (found) {
                results.add(item);
            }
        }
        return results;
    }

    public int getNextId() {
        int highest = 0;
        for (LibraryItem item : items) {
            if (item.getId() > highest) {
                highest = item.getId();
            }
        }
        return highest + 1;
    }
}