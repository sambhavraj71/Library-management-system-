import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.io.*;

class Book {
    private String bookId;
    private String title;
    private String author;
    private String isbn;
    private int quantity;
    private int availableQuantity;
    private List<Review> reviews;
    
    public Book(String bookId, String title, String author, String isbn, int quantity) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.quantity = quantity;
        this.availableQuantity = quantity;
        this.reviews = new ArrayList<>();
    }
    
    // Getters and Setters
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public int getQuantity() { return quantity; }
    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
    public List<Review> getReviews() { return reviews; }
    
    public void addReview(Review review) {
        reviews.add(review);
    }
    
    public double getAverageRating() {
        if (reviews.isEmpty()) return 0;
        double sum = 0;
        for (Review review : reviews) {
            sum += review.getRating();
        }
        return sum / reviews.size();
    }
    
    @Override
    public String toString() {
        return String.format("ID: %s | Title: %s | Author: %s | Available: %d/%d | Rating: %.1f★",
                bookId, title, author, availableQuantity, quantity, getAverageRating());
    }
}

class Member {
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private List<BorrowRecord> borrowHistory;
    
    public Member(String memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowHistory = new ArrayList<>();
    }
    
    // Getters and Setters
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<BorrowRecord> getBorrowHistory() { return borrowHistory; }
    
    public void addBorrowRecord(BorrowRecord record) {
        borrowHistory.add(record);
    }
    
    public boolean hasBorrowedBook(String bookId) {
        for (BorrowRecord record : borrowHistory) {
            if (record.getBookId().equals(bookId) && record.getReturnDate() == null) {
                return true;
            }
        }
        return false;
    }
    
    public int getCurrentlyBorrowedCount() {
        int count = 0;
        for (BorrowRecord record : borrowHistory) {
            if (record.getReturnDate() == null) {
                count++;
            }
        }
        return count;
    }
    
    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Email: %s | Phone: %s", memberId, name, email, phone);
    }
}

class BorrowRecord {
    private String recordId;
    private String memberId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;
    
    public BorrowRecord(String recordId, String memberId, String bookId, LocalDate borrowDate, LocalDate dueDate) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.fine = 0;
    }
    
    // Getters and Setters
    public String getRecordId() { return recordId; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }
    
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
        calculateFine();
    }
    
    private void calculateFine() {
        if (returnDate != null && returnDate.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            fine = daysLate * 5; // $5 per day late
        }
    }
    
    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }
    
    @Override
    public String toString() {
        return String.format("Book ID: %s | Borrowed: %s | Due: %s | Returned: %s | Fine: $%.2f",
                bookId, borrowDate, dueDate, returnDate != null ? returnDate : "Not returned", fine);
    }
}

class Review {
    private String memberId;
    private int rating;
    private String comment;
    private LocalDate date;
    
    public Review(String memberId, int rating, String comment) {
        this.memberId = memberId;
        this.rating = Math.max(1, Math.min(5, rating)); // Ensure rating between 1-5
        this.comment = comment;
        this.date = LocalDate.now();
    }
    
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    
    @Override
    public String toString() {
        return String.format("Rating: %d★ | Comment: %s | Date: %s", rating, comment, date);
    }
}

class Library {
    private Map<String, Book> books;
    private Map<String, Member> members;
    private List<BorrowRecord> borrowRecords;
    private int recordCounter;
    
    public Library() {
        books = new HashMap<>();
        members = new HashMap<>();
        borrowRecords = new ArrayList<>();
        recordCounter = 1;
    }
    
    // Book Management
    public void addBook(String bookId, String title, String author, String isbn, int quantity) {
        if (books.containsKey(bookId)) {
            Book existingBook = books.get(bookId);
            existingBook.setAvailableQuantity(existingBook.getAvailableQuantity() + quantity);
            System.out.println("Added " + quantity + " more copies of: " + title);
        } else {
            Book book = new Book(bookId, title, author, isbn, quantity);
            books.put(bookId, book);
            System.out.println("Book added successfully: " + title);
        }
    }
    
    public void removeBook(String bookId) {
        if (books.containsKey(bookId)) {
            books.remove(bookId);
            System.out.println("Book removed successfully");
        } else {
            System.out.println("Book not found!");
        }
    }
    
    public void searchBooks(String keyword) {
        boolean found = false;
        System.out.println("\n=== Search Results ===");
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                book.getAuthor().toLowerCase().contains(keyword.toLowerCase()) ||
                book.getBookId().toLowerCase().contains(keyword.toLowerCase())) {
                System.out.println(book);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No books found matching: " + keyword);
        }
    }
    
    public void displayAllBooks() {
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }
        System.out.println("\n=== All Books ===");
        for (Book book : books.values()) {
            System.out.println(book);
        }
    }
    
    // Member Management
    public void addMember(String memberId, String name, String email, String phone) {
        if (members.containsKey(memberId)) {
            System.out.println("Member ID already exists!");
            return;
        }
        Member member = new Member(memberId, name, email, phone);
        members.put(memberId, member);
        System.out.println("Member added successfully: " + name);
    }
    
    public void removeMember(String memberId) {
        if (members.containsKey(memberId)) {
            Member member = members.get(memberId);
            if (member.getCurrentlyBorrowedCount() > 0) {
                System.out.println("Cannot remove member with borrowed books!");
                return;
            }
            members.remove(memberId);
            System.out.println("Member removed successfully");
        } else {
            System.out.println("Member not found!");
        }
    }
    
    public void displayAllMembers() {
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        System.out.println("\n=== All Members ===");
        for (Member member : members.values()) {
            System.out.println(member);
            System.out.println("  Currently borrowed: " + member.getCurrentlyBorrowedCount() + " books");
        }
    }
    
    // Borrowing & Returning
    public void borrowBook(String memberId, String bookId) {
        // Check if member exists
        if (!members.containsKey(memberId)) {
            System.out.println("Member not found!");
            return;
        }
        
        // Check if book exists
        if (!books.containsKey(bookId)) {
            System.out.println("Book not found!");
            return;
        }
        
        Member member = members.get(memberId);
        Book book = books.get(bookId);
        
        // Check if member has already borrowed this book
        if (member.hasBorrowedBook(bookId)) {
            System.out.println("Member has already borrowed this book!");
            return;
        }
        
        // Check if member has reached maximum borrow limit
        if (member.getCurrentlyBorrowedCount() >= 5) {
            System.out.println("Member has reached maximum borrow limit (5 books)!");
            return;
        }
        
        // Check if book is available
        if (book.getAvailableQuantity() <= 0) {
            System.out.println("Book is not available!");
            return;
        }
        
        // Process borrowing
        String recordId = "BR" + recordCounter++;
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(14); // 2 weeks borrowing period
        
        BorrowRecord record = new BorrowRecord(recordId, memberId, bookId, borrowDate, dueDate);
        borrowRecords.add(record);
        member.addBorrowRecord(record);
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        
        System.out.println("Book borrowed successfully!");
        System.out.println("Due date: " + dueDate);
    }
    
    public void returnBook(String memberId, String bookId) {
        // Find the active borrow record
        BorrowRecord activeRecord = null;
        Member member = members.get(memberId);
        
        if (member == null) {
            System.out.println("Member not found!");
            return;
        }
        
        for (BorrowRecord record : member.getBorrowHistory()) {
            if (record.getBookId().equals(bookId) && record.getReturnDate() == null) {
                activeRecord = record;
                break;
            }
        }
        
        if (activeRecord == null) {
            System.out.println("No active borrow record found for this book!");
            return;
        }
        
        // Process return
        activeRecord.setReturnDate(LocalDate.now());
        Book book = books.get(bookId);
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        
        System.out.println("Book returned successfully!");
        if (activeRecord.getFine() > 0) {
            System.out.println("Late return! Fine amount: $" + activeRecord.getFine());
        }
    }
    
    public void displayOverdueBooks() {
        System.out.println("\n=== Overdue Books ===");
        boolean hasOverdue = false;
        
        for (BorrowRecord record : borrowRecords) {
            if (record.isOverdue()) {
                Book book = books.get(record.getBookId());
                Member member = members.get(record.getMemberId());
                System.out.printf("Book: %s | Member: %s | Due Date: %s | Days Overdue: %d\n",
                        book.getTitle(), member.getName(), record.getDueDate(),
                        ChronoUnit.DAYS.between(record.getDueDate(), LocalDate.now()));
                hasOverdue = true;
            }
        }
        
        if (!hasOverdue) {
            System.out.println("No overdue books!");
        }
    }
    
    // Reviews & Ratings
    public void addReview(String memberId, String bookId, int rating, String comment) {
        if (!members.containsKey(memberId)) {
            System.out.println("Member not found!");
            return;
        }
        
        if (!books.containsKey(bookId)) {
            System.out.println("Book not found!");
            return;
        }
        
        Member member = members.get(memberId);
        Book book = books.get(bookId);
        
        // Check if member has borrowed this book
        boolean hasBorrowed = false;
        for (BorrowRecord record : member.getBorrowHistory()) {
            if (record.getBookId().equals(bookId)) {
                hasBorrowed = true;
                break;
            }
        }
        
        if (!hasBorrowed) {
            System.out.println("You can only review books you have borrowed!");
            return;
        }
        
        Review review = new Review(memberId, rating, comment);
        book.addReview(review);
        System.out.println("Review added successfully!");
    }
    
    public void displayBookReviews(String bookId) {
        if (!books.containsKey(bookId)) {
            System.out.println("Book not found!");
            return;
        }
        
        Book book = books.get(bookId);
        System.out.println("\n=== Reviews for: " + book.getTitle() + " ===");
        System.out.println("Average Rating: " + String.format("%.1f", book.getAverageRating()) + "★");
        
        if (book.getReviews().isEmpty()) {
            System.out.println("No reviews yet.");
        } else {
            for (Review review : book.getReviews()) {
                System.out.println(review);
            }
        }
    }
    
    // Statistics
    public void displayStatistics() {
        System.out.println("\n=== Library Statistics ===");
        System.out.println("Total Books: " + books.size());
        System.out.println("Total Members: " + members.size());
        
        int totalBorrowed = 0;
        int totalOverdue = 0;
        double totalFines = 0;
        
        for (BorrowRecord record : borrowRecords) {
            if (record.getReturnDate() == null) {
                totalBorrowed++;
                if (record.isOverdue()) {
                    totalOverdue++;
                }
            }
            totalFines += record.getFine();
        }
        
        System.out.println("Currently Borrowed Books: " + totalBorrowed);
        System.out.println("Overdue Books: " + totalOverdue);
        System.out.println("Total Fines Collected: $" + totalFines);
        
        // Most popular book
        Map<String, Integer> borrowCount = new HashMap<>();
        for (BorrowRecord record : borrowRecords) {
            borrowCount.put(record.getBookId(), borrowCount.getOrDefault(record.getBookId(), 0) + 1);
        }
        
        if (!borrowCount.isEmpty()) {
            String mostPopular = Collections.max(borrowCount.entrySet(), Map.Entry.comparingByValue()).getKey();
            Book popularBook = books.get(mostPopular);
            System.out.println("Most Popular Book: " + popularBook.getTitle() + 
                             " (" + borrowCount.get(mostPopular) + " borrows)");
        }
    }
    
    // Data persistence
    public void saveDataToFile(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(books);
            oos.writeObject(members);
            oos.writeObject(borrowRecords);
            oos.writeInt(recordCounter);
            System.out.println("Data saved successfully to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("unchecked")
    public void loadDataFromFile(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            books = (Map<String, Book>) ois.readObject();
            members = (Map<String, Member>) ois.readObject();
            borrowRecords = (List<BorrowRecord>) ois.readObject();
            recordCounter = ois.readInt();
            System.out.println("Data loaded successfully from " + filename);
        } catch (FileNotFoundException e) {
            System.out.println("No existing data file found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}

public class LibraryManagementSystem {
    private static Library library = new Library();
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        library.loadDataFromFile("library_data.ser");
        
        while (true) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1: addBookMenu(); break;
                case 2: searchBooksMenu(); break;
                case 3: displayAllBooksMenu(); break;
                case 4: addMemberMenu(); break;
                case 5: displayAllMembersMenu(); break;
                case 6: borrowBookMenu(); break;
                case 7: returnBookMenu(); break;
                case 8: addReviewMenu(); break;
                case 9: displayBookReviewsMenu(); break;
                case 10: library.displayOverdueBooks(); break;
                case 11: library.displayStatistics(); break;
                case 12: 
                    library.saveDataToFile("library_data.ser");
                    System.out.println("Thank you for using Library Management System!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n========================================");
        System.out.println("     LIBRARY MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Add Book");
        System.out.println("2. Search Books");
        System.out.println("3. Display All Books");
        System.out.println("4. Add Member");
        System.out.println("5. Display All Members");
        System.out.println("6. Borrow Book");
        System.out.println("7. Return Book");
        System.out.println("8. Add Review");
        System.out.println("9. View Book Reviews");
        System.out.println("10. View Overdue Books");
        System.out.println("11. View Statistics");
        System.out.println("12. Exit & Save");
        System.out.println("========================================");
    }
    
    private static void addBookMenu() {
        System.out.println("\n--- Add New Book ---");
        System.out.print("Enter Book ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Author: ");
        String author = scanner.nextLine();
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine();
        int quantity = getIntInput("Enter Quantity: ");
        
        library.addBook(id, title, author, isbn, quantity);
    }
    
    private static void searchBooksMenu() {
        System.out.print("\nEnter search keyword (title/author/ID): ");
        String keyword = scanner.nextLine();
        library.searchBooks(keyword);
    }
    
    private static void displayAllBooksMenu() {
        library.displayAllBooks();
    }
    
    private static void addMemberMenu() {
        System.out.println("\n--- Add New Member ---");
        System.out.print("Enter Member ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();
        
        library.addMember(id, name, email, phone);
    }
    
    private static void displayAllMembersMenu() {
        library.displayAllMembers();
    }
    
    private static void borrowBookMenu() {
        System.out.println("\n--- Borrow Book ---");
        System.out.print("Enter Member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter Book ID: ");
        String bookId = scanner.nextLine();
        
        library.borrowBook(memberId, bookId);
    }
    
    private static void returnBookMenu() {
        System.out.println("\n--- Return Book ---");
        System.out.print("Enter Member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter Book ID: ");
        String bookId = scanner.nextLine();
        
        library.returnBook(memberId, bookId);
    }
    
    private static void addReviewMenu() {
        System.out.println("\n--- Add Book Review ---");
        System.out.print("Enter Member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter Book ID: ");
        String bookId = scanner.nextLine();
        int rating = getIntInput("Enter Rating (1-5): ");
        System.out.print("Enter Comment: ");
        String comment = scanner.nextLine();
        
        library.addReview(memberId, bookId, rating, comment);
    }
    
    private static void displayBookReviewsMenu() {
        System.out.print("\nEnter Book ID: ");
        String bookId = scanner.nextLine();
        library.displayBookReviews(bookId);
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int input = Integer.parseInt(scanner.nextLine());
                return input;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
    }
}
