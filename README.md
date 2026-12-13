# Personal Library Manager

**Author:** Joaquim Lozada  
**Course & Section:** BSIT-2 G8

## Description
This is a Java Swing desktop app for keeping track of books and magazines. You can add, edit, search, and see which books are borrowed. I made it using OOP concepts.

## Features
- Add, edit, and delete books and magazines. The form changes depending on which one you pick.
- Borrow and return books.
- Search by title or author (not case-sensitive). The Clear button brings back the full list.
- Double-click a row to see the item's details. 
- Input checking for title and year.

## Project Structure
```text
src/
└── com/library/
    ├── Main.java
    ├── model/
    │   ├── Borrowable.java
    │   ├── LibraryItem.java
    │   ├── Book.java
    │   └── Magazine.java
    ├── service/
    │   └── Library.java
    └── ui/
        └── MainFrame.java
docs/
├── screenshot.png
└── uml.png
```

## How to Run
1. Clone or download the repo and open the folder in IntelliJ IDEA.
2. Open `src/Main.java` and click Run.

## Screenshot
![screenshot](docs/screenshot.png)

## UML Class Diagram
![uml](docs/uml.png)

## Reflection
Finishing this project felt really good. I had to use the four OOP principles (encapsulation, inheritance, abstraction, and polymorphism), so I went back to our past activities and watched some YouTube tutorials because I needed a refresher. It's one thing to read about these concepts, but it's different when you have to make them work together in one program. For example, Book and Magazine are both library items, but they don't act the same way, so I had to think about what they share and what makes them different. The hardest part for me was the Library class, mostly handling the ArrayList of LibraryItem objects and the stuff that only applies to books. It took me a lot of trial and error to figure out instanceof and type casting for update and search, like keeping a book's borrowed status and searching by author. It was confusing at times because one list holds both types, and I had to check which one I was dealing with first. What helped was asking my classmates and breaking the logic into smaller steps. ext hardest was MainFrame. I had to learn Swing layouts and event listeners by googling, and some classmates who took CS  helped guide me. Arranging everything wasn't as easy as I expected, since each panel and component had to be placed properly. Still, I learned a lot from coding it manually. I noticed that putting panels inside panels is kind of like structuring HTML in our Web Development subject, which made it a bit easier to picture. Overall, it was a good experience. I learned that it's okay not to get something right on the first try, and that asking for help is better than staying stuck.  I think this will help me in our future programming projects.