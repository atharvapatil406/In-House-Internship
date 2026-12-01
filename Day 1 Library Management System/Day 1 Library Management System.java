import java.util.*;

class Book implements Comparable<Book> {
    private int id;
    private String title;
    private String author;
    private String category;
    private double price;
    private boolean available;

    public Book(int id, String title, String author, String category, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.available = true;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    // Natural ordering: book ID
    @Override
    public int compareTo(Book other) {
        return Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Title: " + title + " | Author: " + author
                + " | Category: " + category + " | Price: Rs." + price
                + " | Status: " + (available ? "Available" : "Issued");
    }
}

class Member {
    private int id;
    private String name;
    private ArrayList<Book> issuedBooks;

    public Member(int id, String name) {
        this.id = id;
        this.name = name;
        this.issuedBooks = new ArrayList<Book>();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public ArrayList<Book> getIssuedBooks() { return issuedBooks; }

    public boolean hasBook(int bookId) {
        for (Book book : issuedBooks) {
            if (book.getId() == bookId) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Member ID: " + id + " | Name: " + name
                + " | Books issued: " + issuedBooks.size();
    }
}

class Library {
    private ArrayList<Book> books = new ArrayList<Book>();
    private HashMap<Integer, Book> bookMap = new HashMap<Integer, Book>();
    private LinkedHashMap<Integer, Member> members =
            new LinkedHashMap<Integer, Member>();
    private HashSet<Integer> bookIds = new HashSet<Integer>();
    private TreeSet<String> categories = new TreeSet<String>();
    private HashMap<Integer, Queue<Integer>> waitingLists =
            new HashMap<Integer, Queue<Integer>>();
    private LinkedList<String> activityLog = new LinkedList<String>();

    private void log(String message) {
        activityLog.addFirst(message);
        if (activityLog.size() > 10) {
            activityLog.removeLast();
        }
    }

    public void addBook(int id, String title, String author,
                        String category, double price) {
        if (bookIds.contains(id)) {
            System.out.println("A book with this ID already exists.");
            return;
        }
        if (price < 0) {
            System.out.println("Price cannot be negative.");
            return;
        }

        Book book = new Book(id, title, author, category, price);
        books.add(book);
        bookMap.put(id, book);
        bookIds.add(id);
        categories.add(category);
        log("Added book: " + title + " (ID " + id + ")");
        System.out.println("Book added successfully.");
    }

    public void removeBook(int id) {
        Book book = bookMap.get(id);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }

        Queue<Integer> queue = waitingLists.get(id);
        if (!book.isAvailable() || (queue != null && !queue.isEmpty())) {
            System.out.println("Cannot remove this book: it is issued or has a waiting list.");
            return;
        }

        Iterator<Book> iterator = books.iterator();
        while (iterator.hasNext()) {
            Book current = iterator.next();
            if (current.getId() == id) {
                iterator.remove();
                break;
            }
        }

        bookMap.remove(id);
        bookIds.remove(id);
        log("Removed book: " + book.getTitle() + " (ID " + id + ")");
        System.out.println("Book removed successfully.");
    }

    public void displayBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }
        for (Book book : books) System.out.println(book);
    }

    public void addMember(int id, String name) {
        if (members.containsKey(id)) {
            System.out.println("A member with this ID already exists.");
            return;
        }
        members.put(id, new Member(id, name));
        log("Registered member: " + name + " (ID " + id + ")");
        System.out.println("Member registered successfully.");
    }

    public void displayMembers() {
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        // LinkedHashMap preserves registration order.
        for (Member member : members.values()) {
            System.out.println(member);
        }
    }

    public void issueBook(int bookId, int memberId) {
        Book book = bookMap.get(bookId);
        Member member = members.get(memberId);

        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }
        if (member.hasBook(bookId)) {
            System.out.println("This member already has this book.");
            return;
        }

        if (book.isAvailable()) {
            book.setAvailable(false);
            member.getIssuedBooks().add(book);
            log("Issued '" + book.getTitle() + "' to " + member.getName());
            System.out.println("Book issued successfully.");
        } else {
            Queue<Integer> queue = waitingLists.get(bookId);
            if (queue == null) {
                queue = new LinkedList<Integer>();
                waitingLists.put(bookId, queue);
            }
            if (queue.contains(memberId)) {
                System.out.println("This member is already in the waiting list.");
            } else {
                queue.offer(memberId);
                log(member.getName() + " joined waiting list for " + book.getTitle());
                System.out.println("Book unavailable. Member added to waiting list.");
            }
        }
    }

    public void returnBook(int bookId, int memberId) {
        Book book = bookMap.get(bookId);
        Member member = members.get(memberId);

        if (book == null || member == null) {
            System.out.println("Invalid book ID or member ID.");
            return;
        }
        if (!member.hasBook(bookId)) {
            System.out.println("This member has not borrowed this book.");
            return;
        }

        Iterator<Book> iterator = member.getIssuedBooks().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == bookId) {
                iterator.remove();
                break;
            }
        }

        log(member.getName() + " returned " + book.getTitle());

        Queue<Integer> queue = waitingLists.get(bookId);
        if (queue != null && !queue.isEmpty()) {
            int nextMemberId = queue.poll();
            Member nextMember = members.get(nextMemberId);

            if (nextMember != null && !nextMember.hasBook(bookId)) {
                nextMember.getIssuedBooks().add(book);
                book.setAvailable(false);
                log("Automatically issued " + book.getTitle()
                        + " to " + nextMember.getName());
                System.out.println("Book returned. It has now been issued to waiting member: "
                        + nextMember.getName());
            } else {
                book.setAvailable(true);
                System.out.println("Book returned successfully.");
            }
        } else {
            book.setAvailable(true);
            System.out.println("Book returned successfully. Book is now available.");
        }
    }

    public void searchBooks(String keyword) {
        boolean found = false;
        String key = keyword.toLowerCase();

        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(key)
                    || book.getAuthor().toLowerCase().contains(key)
                    || book.getCategory().toLowerCase().contains(key)) {
                System.out.println(book);
                found = true;
            }
        }
        if (!found) System.out.println("No matching books found.");
    }

    public void sortById() {
        Collections.sort(books); // Uses Comparable
        displayBooks();
    }

    public void sortByTitle() {
        Collections.sort(books, new Comparator<Book>() {
            @Override
            public int compare(Book a, Book b) {
                return a.getTitle().compareToIgnoreCase(b.getTitle());
            }
        });
        displayBooks();
    }

    public void sortByAuthor() {
        Collections.sort(books, new Comparator<Book>() {
            @Override
            public int compare(Book a, Book b) {
                return a.getAuthor().compareToIgnoreCase(b.getAuthor());
            }
        });
        displayBooks();
    }

    public void sortByPriceDescending() {
        Collections.sort(books, new Comparator<Book>() {
            @Override
            public int compare(Book a, Book b) {
                return Double.compare(b.getPrice(), a.getPrice());
            }
        });
        displayBooks();
    }

    public void showCategories() {
        if (categories.isEmpty()) {
            System.out.println("No categories available.");
            return;
        }
        System.out.println("Categories in alphabetical order:");
        for (String category : categories) System.out.println(category);
    }

    public void showReports() {
        if (books.isEmpty()) {
            System.out.println("No books available for reports.");
            return;
        }

        HashMap<String, Integer> categoryCounts = new HashMap<String, Integer>();
        double totalValue = 0;
        Book expensive = books.get(0);

        for (Book book : books) {
            Integer count = categoryCounts.get(book.getCategory());
            if (count == null) count = 0;
            categoryCounts.put(book.getCategory(), count + 1);

            totalValue += book.getPrice();
            if (book.getPrice() > expensive.getPrice()) expensive = book;
        }

        System.out.println("\n--- LIBRARY REPORT ---");
        System.out.println("Books per category:");
        for (String category : categories) {
            Integer count = categoryCounts.get(category);
            System.out.println(category + ": " + (count == null ? 0 : count));
        }

        System.out.printf("Total value of library: Rs.%.2f%n", totalValue);
        System.out.println("Most expensive book: " + expensive.getTitle()
                + " (Rs." + expensive.getPrice() + ")");

        System.out.println("\nMembers and their issued books:");
        for (Member member : members.values()) {
            System.out.println(member.getName() + " (ID " + member.getId() + ")");
            if (member.getIssuedBooks().isEmpty()) {
                System.out.println("  No books issued.");
            } else {
                for (Book book : member.getIssuedBooks()) {
                    System.out.println("  " + book.getTitle() + " (ID " + book.getId() + ")");
                }
            }
        }
    }

    public void showWaitingList(int bookId) {
        if (!bookMap.containsKey(bookId)) {
            System.out.println("Book not found.");
            return;
        }
        Queue<Integer> queue = waitingLists.get(bookId);
        if (queue == null || queue.isEmpty()) {
            System.out.println("No waiting members for this book.");
            return;
        }

        System.out.println("Waiting list for " + bookMap.get(bookId).getTitle() + ":");
        for (Integer memberId : queue) {
            Member member = members.get(memberId);
            if (member != null) System.out.println(member.getId() + " - " + member.getName());
        }
    }

    public void showActivityLog() {
        if (activityLog.isEmpty()) {
            System.out.println("No recent activity.");
            return;
        }
        System.out.println("--- RECENT ACTIVITY (newest first) ---");
        for (String activity : activityLog) System.out.println(activity);
    }

    public void traverseBooksForwardAndBackward() {
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }

        ListIterator<Book> iterator = books.listIterator();
        System.out.println("Forward traversal:");
        while (iterator.hasNext()) System.out.println(iterator.next());

        System.out.println("Backward traversal:");
        while (iterator.hasPrevious()) System.out.println(iterator.previous());
    }
}

public class LibraryManagementSystem {
    private static Scanner sc = new Scanner(System.in);

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        Library library = new Library();
        int choice;

        do {
            System.out.println("\n========== LIBRARY MANAGEMENT SYSTEM ==========");
            System.out.println("1. Add Book");
            System.out.println("2. Remove Book");
            System.out.println("3. View All Books");
            System.out.println("4. Add Member");
            System.out.println("5. View All Members");
            System.out.println("6. Issue Book");
            System.out.println("7. Return Book");
            System.out.println("8. Search Books");
            System.out.println("9. Sort Books");
            System.out.println("10. Library Reports");
            System.out.println("11. View Categories");
            System.out.println("12. View Waiting List");
            System.out.println("13. Recent Activity");
            System.out.println("14. Traverse Books Forward/Backward");
            System.out.println("0. Exit");

            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    int bookId = readInt("Enter book ID: ");
                    System.out.print("Enter title: ");
                    String title = sc.nextLine();
                    System.out.print("Enter author: ");
                    String author = sc.nextLine();
                    System.out.print("Enter category: ");
                    String category = sc.nextLine();
                    double price = readDouble("Enter price: ");
                    library.addBook(bookId, title, author, category, price);
                    break;

                case 2:
                    library.removeBook(readInt("Enter book ID to remove: "));
                    break;

                case 3:
                    library.displayBooks();
                    break;

                case 4:
                    int memberId = readInt("Enter member ID: ");
                    System.out.print("Enter member name: ");
                    library.addMember(memberId, sc.nextLine());
                    break;

                case 5:
                    library.displayMembers();
                    break;

                case 6:
                    library.issueBook(readInt("Enter book ID: "),
                            readInt("Enter member ID: "));
                    break;

                case 7:
                    library.returnBook(readInt("Enter book ID: "),
                            readInt("Enter member ID: "));
                    break;

                case 8:
                    System.out.print("Enter title, author or category keyword: ");
                    library.searchBooks(sc.nextLine());
                    break;

                case 9:
                    System.out.println("1. Sort by ID");
                    System.out.println("2. Sort by title");
                    System.out.println("3. Sort by author");
                    System.out.println("4. Sort by price (high to low)");
                    int sortChoice = readInt("Choose sorting method: ");
                    switch (sortChoice) {
                        case 1: library.sortById(); break;
                        case 2: library.sortByTitle(); break;
                        case 3: library.sortByAuthor(); break;
                        case 4: library.sortByPriceDescending(); break;
                        default: System.out.println("Invalid sorting choice.");
                    }
                    break;

                case 10:
                    library.showReports();
                    break;

                case 11:
                    library.showCategories();
                    break;

                case 12:
                    library.showWaitingList(readInt("Enter book ID: "));
                    break;

                case 13:
                    library.showActivityLog();
                    break;

                case 14:
                    library.traverseBooksForwardAndBackward();
                    break;

                case 0:
                    System.out.println("Thank you for using the Library Management System.");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);

        sc.close();
    }
}
