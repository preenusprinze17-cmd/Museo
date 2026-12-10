/*cd "C:\Users\Preenu\Downloads\apache-tomcat-9.0.122\apache-tomcat-9.0.122\bin"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"

.\startup.bat

Start-Process "http://localhost:8080/museo/"

cd "C:\Users\Preenu\Downloads\apache-tomcat-9.0.122\apache-tomcat-9.0.122\bin"
.\shutdown.bat

how to compile:-
Remove-Item .\out\* -Recurse -Force

$files = Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp ".\lib\*;.\out" -d .\out $files

Test-Path "C:\Users\Preenu\Downloads\apache-tomcat-9.0.122\apache-tomcat-9.0.122\webapps\museo"

Copy-Item .\out\* "C:\Users\Preenu\Downloads\apache-tomcat-9.0.122\apache-tomcat-9.0.122\webapps\museo\WEB-INF\classes" -Recurse -Force

Copy-Item .\web\* "C:\Users\Preenu\Downloads\apache-tomcat-9.0.122\apache-tomcat-9.0.122\webapps\museo" -Recurse -Force

$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
cd "C:\Users\Preenu\Downloads\apache-tomcat-9.0.122\apache-tomcat-9.0.122\bin"
.\startup.bat
*/


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

import dao.UserDAO;
import exception.InvalidInputException;
import model.Admin;
import model.Booking;
import model.Exhibition;
import model.Museum;
import model.Ticket;
import model.User;

public class Main {

    static Scanner sc = new Scanner(System.in);

    // CHANGED: users are now saved in and read from MySQL through this object
    static UserDAO userDAO = new UserDAO();

    // Store objects in memory for Phase 1
    // (the users list now only holds users registered during this run,
    //  it is used by the "Book Ticket" option in the main menu)
    static ArrayList<User> users = new ArrayList<>();
    static ArrayList<Museum> museums = new ArrayList<>();
    static ArrayList<Exhibition> exhibitions = new ArrayList<>();
    static ArrayList<Ticket> tickets = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();

    // Default admin
    static Admin admin = new Admin(
            1,
            "admin",
            "admin123",
            "admin@museum.com"
    );

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n=================================");
            System.out.println("            M U S E O");
            System.out.println("     Museum Ticket Booking");
            System.out.println("=================================");
            System.out.println("1. Register User");
            System.out.println("2. User Login");
            System.out.println("3. View Museums");
            System.out.println("4. View Exhibitions");
            System.out.println("5. Book Ticket");
            System.out.println("6. Admin Login");
            System.out.println("7. Exit");
            System.out.println("---------------------------------");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        registerUser();
                        break;

                    case 2:
                        userLogin();
                        break;

                    case 3:
                        viewMuseums();
                        break;

                    case 4:
                        viewExhibitions();
                        break;

                    case 5:
                        bookTicket();
                        break;

                    case 6:
                        adminLogin();
                        break;

                    case 7:
                        System.out.println("\nThank you for using Museo!");
                        break;

                    default:
                        System.out.println("\nInvalid choice. Please try again.");
                }

            } catch (NumberFormatException e) {
                System.out.println("\nPlease enter a valid number.");
                choice = 0;
            }

        } while (choice != 7);

        sc.close();
    }

    // =========================================================
    // USER REGISTRATION  (CHANGED: now saves to MySQL)
    // =========================================================

    static void registerUser() {

        System.out.println("\n========== USER REGISTRATION ==========");

        try {
            System.out.print("Enter name: ");
            String name = sc.nextLine();

            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            System.out.print("Enter phone: ");
            String phone = sc.nextLine();

            // Constructor validates ALL fields together
            User user = new User(name, email, password, phone);

            // Only reached when all inputs are valid.
            // addUser() returns false if the email is already registered.
            if (userDAO.addUser(user)) {

                users.add(user);   // keep it in memory for this run too

                System.out.println("\nUser registered successfully and saved to the database!");
                user.displayUserInfo();

            } else {

                System.out.println("\nThis email is already registered. "
                        + "Please log in or use another email.");
            }

        } catch (InvalidInputException e) {

            // Display all validation errors together
            System.out.println("\n" + e.getMessage());

        } catch (SQLException e) {

            // MySQL is not running, wrong password in UserDAO, etc.
            System.out.println("\nDatabase error: " + e.getMessage());
        }
    }

    // =========================================================
    // USER LOGIN  (CHANGED: now checks MySQL)
    // =========================================================

    static void userLogin() {

        System.out.println("\n========== USER LOGIN ==========");

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try {
            // login() returns the User if the details are correct, otherwise null
            User user = userDAO.login(email, password);

            if (user != null) {

                System.out.println("\nLogin successful!");
                System.out.println("Welcome, " + user.getName() + "!");

                userMenu(user);

            } else {

                System.out.println("\nInvalid email or password.");
            }

        } catch (SQLException e) {

            System.out.println("\nDatabase error: " + e.getMessage());

        } catch (InvalidInputException e) {

            System.out.println("\n" + e.getMessage());
        }
    }

    // =========================================================
    // USER MENU
    // =========================================================

    static void userMenu(User user) {

        int choice;

        do {
            System.out.println("\n========== USER MENU ==========");
            System.out.println("Welcome, " + user.getName());
            System.out.println("1. View Museums");
            System.out.println("2. View Exhibitions");
            System.out.println("3. Book Ticket");
            System.out.println("4. View My Details");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        viewMuseums();
                        break;

                    case 2:
                        viewExhibitions();
                        break;

                    case 3:
                        bookTicketForUser(user);
                        break;

                    case 4:
                        user.displayUserInfo();
                        break;

                    case 5:
                        System.out.println("Logged out successfully.");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                choice = 0;
            }

        } while (choice != 5);
    }

    // =========================================================
    // VIEW MUSEUMS
    // =========================================================

    static void viewMuseums() {

        System.out.println("\n========== MUSEUMS ==========");

        if (museums.isEmpty()) {
            System.out.println("No museums available.");
            return;
        }

        for (Museum museum : museums) {
            museum.displayMuseumInfo();
            System.out.println("---------------------------------");
        }
    }

    // =========================================================
    // VIEW EXHIBITIONS
    // =========================================================

    static void viewExhibitions() {

        System.out.println("\n========== EXHIBITIONS ==========");

        if (exhibitions.isEmpty()) {
            System.out.println("No exhibitions available.");
            return;
        }

        for (Exhibition exhibition : exhibitions) {
            exhibition.displayExhibitionInfo();
            System.out.println("---------------------------------");
        }
    }

    // =========================================================
    // BOOK TICKET
    // =========================================================

    static void bookTicket() {

        if (users.isEmpty()) {
            System.out.println("\nPlease register a user first.");
            return;
        }

        System.out.println("\n========== SELECT USER ==========");

        for (User user : users) {
            System.out.println(
                    user.getUserId() + ". " + user.getName()
            );
        }

        System.out.print("Enter User ID: ");

        try {
            int userId = Integer.parseInt(sc.nextLine());

            User selectedUser = null;

            for (User user : users) {
                if (user.getUserId() == userId) {
                    selectedUser = user;
                    break;
                }
            }

            if (selectedUser == null) {
                System.out.println("User not found.");
                return;
            }

            bookTicketForUser(selectedUser);

        } catch (NumberFormatException e) {
            System.out.println("Invalid User ID.");
        }
    }

    // =========================================================
    // BOOK TICKET FOR LOGGED-IN USER
    // =========================================================

    static void bookTicketForUser(User user) {

        if (museums.isEmpty()) {
            System.out.println("\nNo museums available.");
            System.out.println("Ask the admin to add a museum first.");
            return;
        }

        if (tickets.isEmpty()) {
            System.out.println("\nNo ticket types available.");
            System.out.println("Ask the admin to create ticket types first.");
            return;
        }

        System.out.println("\n========== SELECT MUSEUM ==========");

        for (Museum museum : museums) {
            System.out.println(
                    museum.getMuseumId() + ". " + museum.getName()
            );
        }

        System.out.print("Enter Museum ID: ");

        try {

            int museumId = Integer.parseInt(sc.nextLine());

            Museum selectedMuseum = null;

            for (Museum museum : museums) {
                if (museum.getMuseumId() == museumId) {
                    selectedMuseum = museum;
                    break;
                }
            }

            if (selectedMuseum == null) {
                System.out.println("Museum not found.");
                return;
            }

            // -----------------------------------------

            Exhibition selectedExhibition = null;

            if (!exhibitions.isEmpty()) {

                System.out.println("\n========== SELECT EXHIBITION ==========");

                System.out.println("0. General Museum Entry");

                for (Exhibition exhibition : exhibitions) {

                    if (exhibition.getMuseum().getMuseumId() == museumId) {

                        System.out.println(
                                exhibition.getExhibitionId()
                                + ". "
                                + exhibition.getName()
                        );
                    }
                }

                System.out.print("Enter Exhibition ID (0 for general entry): ");

                int exhibitionId = Integer.parseInt(sc.nextLine());

                if (exhibitionId != 0) {

                    for (Exhibition exhibition : exhibitions) {

                        if (exhibition.getExhibitionId() == exhibitionId
                                && exhibition.getMuseum().getMuseumId() == museumId) {

                            selectedExhibition = exhibition;
                            break;
                        }
                    }

                    if (selectedExhibition == null) {
                        System.out.println("Invalid exhibition.");
                        return;
                    }
                }
            }

            // -----------------------------------------

            System.out.println("\n========== TICKET TYPES ==========");

            for (Ticket ticket : tickets) {

                System.out.println(
                        ticket.getTicketId()
                        + ". "
                        + ticket.getCategory()
                        + " - Rs. "
                        + ticket.getPrice()
                );
            }

            System.out.print("Enter Ticket ID: ");

            int ticketId = Integer.parseInt(sc.nextLine());

            Ticket selectedTicket = null;

            for (Ticket ticket : tickets) {

                if (ticket.getTicketId() == ticketId) {
                    selectedTicket = ticket;
                    break;
                }
            }

            if (selectedTicket == null) {
                System.out.println("Ticket type not found.");
                return;
            }

            // -----------------------------------------

            System.out.print("Enter number of tickets: ");
            int quantity = Integer.parseInt(sc.nextLine());

            System.out.print("Enter visit date (yyyy-MM-dd): ");
            String visitDate = sc.nextLine();

            System.out.print("Enter time slot (HH:mm-HH:mm): ");
            String timeSlot = sc.nextLine();

            // -----------------------------------------

            Booking booking = new Booking(
                    user,
                    selectedMuseum,
                    selectedExhibition,
                    selectedTicket,
                    quantity,
                    visitDate,
                    timeSlot
            );

            booking.confirmBooking();

            bookings.add(booking);

            System.out.println("\nBooking successful!");
            System.out.println();

            booking.displayBookingConfirmation();

        } catch (NumberFormatException e) {

            System.out.println("\nPlease enter valid numbers.");

        } catch (IllegalArgumentException e) {

            System.out.println("\nBooking Error: " + e.getMessage());
        }
    }

    // =========================================================
    // ADMIN LOGIN
    // =========================================================

    static void adminLogin() {

        System.out.println("\n========== ADMIN LOGIN ==========");

        try {

            System.out.print("Enter Admin ID: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("Enter Username: ");
            String username = sc.nextLine();

            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            if (id == admin.getAdminId()
                    && username.equals(admin.getUsername())
                    && password.equals(admin.getPassword())) {

                System.out.println("\nAdmin login successful!");
                adminMenu();

            } else {

                System.out.println("\nInvalid admin credentials.");
            }

        } catch (NumberFormatException e) {

            System.out.println("Admin ID must be a number.");
        }
    }

    // =========================================================
    // ADMIN MENU
    // =========================================================

    static void adminMenu() {

        int choice;

        do {

            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Add Museum");
            System.out.println("2. Add Exhibition");
            System.out.println("3. Create Ticket Type");
            System.out.println("4. View Museums");
            System.out.println("5. View Exhibitions");
            System.out.println("6. View Ticket Types");
            System.out.println("7. View Bookings");
            System.out.println("8. Logout");
            System.out.print("Enter your choice: ");

            try {

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        addMuseum();
                        break;

                    case 2:
                        addExhibition();
                        break;

                    case 3:
                        createTicket();
                        break;

                    case 4:
                        viewMuseums();
                        break;

                    case 5:
                        viewExhibitions();
                        break;

                    case 6:
                        viewTickets();
                        break;

                    case 7:
                        viewBookings();
                        break;

                    case 8:
                        System.out.println("Admin logged out.");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number.");
                choice = 0;
            }

        } while (choice != 8);
    }

    // =========================================================
    // ADD MUSEUM
    // =========================================================

    static void addMuseum() {

        System.out.println("\n========== ADD MUSEUM ==========");

        try {

            System.out.print("Enter museum name: ");
            String name = sc.nextLine();

            System.out.print("Enter location: ");
            String location = sc.nextLine();

            System.out.print("Enter description: ");
            String description = sc.nextLine();

            System.out.print("Enter opening time (HH:mm): ");
            String openingTime = sc.nextLine();

            System.out.print("Enter closing time (HH:mm): ");
            String closingTime = sc.nextLine();

            Museum museum = new Museum(
                    name,
                    location,
                    description,
                    openingTime,
                    closingTime
            );

            museums.add(museum);

            System.out.println("\nMuseum added successfully!");
            museum.displayMuseumInfo();

        } catch (IllegalArgumentException e) {

            System.out.println("\nValidation Error: " + e.getMessage());
        }
    }

    // =========================================================
    // ADD EXHIBITION
    // =========================================================

    static void addExhibition() {

        System.out.println("\n========== ADD EXHIBITION ==========");

        if (museums.isEmpty()) {
            System.out.println("Please add a museum first.");
            return;
        }

        try {

            System.out.print("Enter exhibition name: ");
            String name = sc.nextLine();

            System.out.print("Enter description: ");
            String description = sc.nextLine();

            System.out.println("\nAvailable Museums:");

            for (Museum museum : museums) {

                System.out.println(
                        museum.getMuseumId()
                        + ". "
                        + museum.getName()
                );
            }

            System.out.print("Enter Museum ID: ");
            int museumId = Integer.parseInt(sc.nextLine());

            Museum selectedMuseum = null;

            for (Museum museum : museums) {

                if (museum.getMuseumId() == museumId) {
                    selectedMuseum = museum;
                    break;
                }
            }

            if (selectedMuseum == null) {
                System.out.println("Museum not found.");
                return;
            }

            System.out.print("Enter start date (yyyy-MM-dd): ");
            String startDate = sc.nextLine();

            System.out.print("Enter end date (yyyy-MM-dd): ");
            String endDate = sc.nextLine();

            Exhibition exhibition = new Exhibition(
                    name,
                    description,
                    selectedMuseum,
                    startDate,
                    endDate
            );

            exhibitions.add(exhibition);

            System.out.println("\nExhibition added successfully!");
            exhibition.displayExhibitionInfo();

        } catch (NumberFormatException e) {

            System.out.println("Museum ID must be a number.");

        } catch (IllegalArgumentException e) {

            System.out.println("\nValidation Error: " + e.getMessage());
        }
    }

    // =========================================================
    // CREATE TICKET
    // =========================================================

    static void createTicket() {

        System.out.println("\n========== CREATE TICKET TYPE ==========");

        try {

            System.out.println("1. ADULT");
            System.out.println("2. CHILD");
            System.out.println("3. SENIOR");
            System.out.println("4. STUDENT");

            System.out.print("Choose category: ");

            int choice = Integer.parseInt(sc.nextLine());

            Ticket.Category category;

            switch (choice) {

                case 1:
                    category = Ticket.Category.ADULT;
                    break;

                case 2:
                    category = Ticket.Category.CHILD;
                    break;

                case 3:
                    category = Ticket.Category.SENIOR;
                    break;

                case 4:
                    category = Ticket.Category.STUDENT;
                    break;

                default:
                    System.out.println("Invalid category.");
                    return;
            }

            System.out.print("Enter ticket price: ");
            double price = Double.parseDouble(sc.nextLine());

            Ticket ticket = new Ticket(category, price);

            tickets.add(ticket);

            System.out.println("\nTicket type created successfully!");
            ticket.displayTicketInfo();

        } catch (NumberFormatException e) {

            System.out.println("Please enter valid numbers.");

        } catch (IllegalArgumentException e) {

            System.out.println("\nValidation Error: " + e.getMessage());
        }
    }

    // =========================================================
    // VIEW TICKETS
    // =========================================================

    static void viewTickets() {

        System.out.println("\n========== TICKET TYPES ==========");

        if (tickets.isEmpty()) {
            System.out.println("No ticket types available.");
            return;
        }

        for (Ticket ticket : tickets) {

            ticket.displayTicketInfo();
            System.out.println("---------------------------------");
        }
    }

    // =========================================================
    // VIEW BOOKINGS
    // =========================================================

    static void viewBookings() {

        System.out.println("\n========== BOOKINGS ==========");

        if (bookings.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        for (Booking booking : bookings) {

            booking.displayBookingConfirmation();
            System.out.println("---------------------------------");
        }
    }
}