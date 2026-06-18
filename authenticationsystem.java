import java.util.*;
import java.security.MessageDigest;

// User Class
class User {
    String username;
    String passwordHash;
    String role;

    //Constructor
    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}

// Main Authentication System
public class authenticationsystem {

    // Database Simulation (acts like a database table)
    static HashMap<String, User> users = new HashMap<>();

    // Session Variable (stores currently logged in user)
    static User loggedInUser = null;

    // Password Hashing Function
    public static String hashPassword(String password) {

        try {
            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");   //SHA-256 is a secure cryptographic algorthm

            byte[] hash =
                    md.digest(password.getBytes());     //converts password into encrypted bytes

            StringBuilder sb =
                    new StringBuilder();

            for(byte b : hash) {
                sb.append(
                        String.format("%02x", b)
                );      //converts byte into hexadecimal
            }

            return sb.toString();       //returns hashed password

        } catch(Exception e) {
            return null;
        }
    }

    // Registration Function
    public static void register(Scanner sc) {

        System.out.print("Enter Username: ");
        String username = sc.nextLine();


        //checks if username already exists
        if(users.containsKey(username)) {
            System.out.println(
                    "User Already Exists!"
            );
            return;
        }

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        System.out.print("Enter Role(USER/ADMIN): ");
        String role = sc.nextLine();

        String hashedPassword =
                hashPassword(password);     // encrypts password before storing

        User user =
                new User(username,
                        hashedPassword,
                        role);

        users.put(username, user);

        System.out.println(
                "Registration Successful!"
        );
    }

    // Login Function
    public static void login(Scanner sc) {

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        User user = users.get(username);        // searches user

        if(user == null) {
            System.out.println(
                    "User Not Found!"
            );
            return;
        }

        String hashedPassword =
                hashPassword(password);

        if(user.passwordHash.equals(
                hashedPassword)) {

            loggedInUser = user;

            System.out.println(
                    "Login Successful!"
            );

        } else {

            System.out.println(
                    "Invalid Password!"
            );
        }
    }

    // Dashboard Access
    public static void dashboard() {

        if(loggedInUser == null) {

            System.out.println(
                    "Please Login First!"
            );
            return;
        }

        System.out.println(
                "Welcome " +
                        loggedInUser.username
        );
    }

    // Admin Panel
    public static void adminPanel() {

        if(loggedInUser == null) {

            System.out.println(
                    "Login Required!"
            );
            return;
        }

        if(loggedInUser.role.equalsIgnoreCase(
                "ADMIN")) {

            System.out.println(
                    "Welcome Admin!"
            );

        } else {

            System.out.println(
                    "Access Denied!"
            );
        }
    }

    // Logout
    public static void logout() {

        loggedInUser = null;

        System.out.println(
                "Logged Out Successfully!"
        );
    }

    // Main Method
    public static void main(String[] args) {

        Scanner sc =
                new Scanner(System.in);

        while(true) {

            System.out.println("\n===== MENU =====");
            System.out.println("1.Register");
            System.out.println("2.Login");
            System.out.println("3.Dashboard");
            System.out.println("4.Admin Panel");
            System.out.println("5.Logout");
            System.out.println("6.Exit");

            System.out.print("Choose Option: ");

            int choice =
                    Integer.parseInt(
                            sc.nextLine()
                    );

            switch(choice) {

                case 1:
                    register(sc);
                    break;

                case 2:
                    login(sc);
                    break;

                case 3:
                    dashboard();
                    break;

                case 4:
                    adminPanel();
                    break;

                case 5:
                    logout();
                    break;

                case 6:
                    System.exit(0);

                default:
                    System.out.println(
                            "Invalid Choice!"
                    );
            }
        }
    }
}