import java.util.HashMap;
import java.util.Scanner;

public class MobileBank2 {

    static HashMap<String, String[]> usersByUsername = new HashMap<>();
    static HashMap<String, String[]> usersByCard = new HashMap<>();

    static String[] loggedInUser = null;

    public static void main(String[] args) {
        Scanner nw = new Scanner(System.in);

        while (true) {
            String command = nw.nextLine().trim();
            if (command.isEmpty()) continue;

            String[] parts = manualSplit(command);
            if (parts.length == 0) continue;

            switch (parts[0].toLowerCase()) {
                case "register": register(parts); break;
                case "login": login(parts); break;
                case "show":
                    if (parts.length == 2 && parts[1].equalsIgnoreCase("balance"))
                        showBalance();
                    else
                        System.out.println("Error: invalid command.");
                    break;
                case "deposit": deposit(parts); break;
                case "withdraw": withdraw(parts); break;
                case "transfer": transfer(parts); break;
                case "logout": logout(); break;
                case "exit":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Error: invalid command.");
            }
        }
    }

    // ------------------ MANUAL SPLIT
    static String[] manualSplit(String input) {
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        int start = 0;
        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) == ' ') {
                if (start != i) list.add(input.substring(start, i));
                start = i + 1;
            }
        }
        if (start < input.length()) list.add(input.substring(start));
        return list.toArray(new String[0]);
    }

    // ------------------ REGISTER
    static void register(String[] p) {
        if (p.length < 6) {
            System.out.println("Error: invalid input.");
            return;
        }

        String username = p[1];
        String password = p[2];
        String phone = p[p.length - 2];
        String email = p[p.length - 1];

        // fullName
        StringBuilder fullNameBuilder = new StringBuilder();
        for (int i = 3; i < p.length - 2; i++) {
            fullNameBuilder.append(p[i]);
            if (i != p.length - 3) fullNameBuilder.append(" ");
        }
        String fullName = fullNameBuilder.toString();


        if (usersByUsername.containsKey(username)) {
            System.out.println("Error: username already exists.");
            return;
        }


        if (phone.length() != 11 || !phone.startsWith("09")) {
            System.out.println("Error: invalid phone number.");
            return;
        }
        for (int i = 0; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                System.out.println("Error: invalid phone number.");
                return;
            }
        }

        int atIndex = email.indexOf('@');
        if (atIndex < 1 || email.startsWith(".")) {
            System.out.println("Error: invalid email.");
            return;
        }
        String domain = email.substring(atIndex + 1);
        if (!domain.equals("aut.com")) {
            System.out.println("Error: invalid email.");
            return;
        }


        if (!isValidPassword(password)) {
            System.out.println("Error: invalid password.");
            return;
        }

        String card;
        do {
            card = "6037" + generateRandom12Digits();
        } while (usersByCard.containsKey(card));
        String[] newUser = {username, password, fullName, card, phone, email, "0"};


        usersByUsername.put(username, newUser);
        usersByCard.put(card, newUser);

        System.out.println("Registered successfully.");
        System.out.println("Assigned card number: " + card);
    }

    static boolean isValidPassword(String pass) {
        if (pass.length() < 8)
            return false;

        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;

        for (int i = 0; i < pass.length(); i++) {
            char c = pass.charAt(i);
            if (Character.isUpperCase(c))
                hasUpper = true;
            else if (Character.isLowerCase(c))
                hasLower = true;
            else if (Character.isDigit(c))
                hasDigit = true;
            else if ("@!&$?".indexOf(c) >= 0)
                hasSpecial = true;
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    static String generateRandom12Digits() {
        String s = "";
        for (int i = 0; i < 12; i++)
            s += (int) (Math.random() * 10);
        return s;
    }

    // ------------------ LOGIN ---
    static void login(String[] p) {
        if (p.length != 3) {
            System.out.println("Error: invalid input.");
            return;
        }

        String username = p[1];
        String password = p[2];


        String[] u = usersByUsername.get(username);

        if (u == null || !u[1].equals(password)) {
            System.out.println("Error: invalid username or password.");
            return;
        }

        loggedInUser = u;
        System.out.println("Login successful.");
    }

    // ------------------ BALANCE --
    static void showBalance() {
        if (!isLoggedIn()) return;
        System.out.println("Current balance: " + loggedInUser[6]);
    }

    // ------------------ DEPOSIT
    static void deposit(String[] p) {
        if (!isLoggedIn()) return;
        if (p.length != 2) {
            System.out.println("Error: invalid input.");
            return;
        }
        try {
            double amount = Double.parseDouble(p[1]);
            double bal = Double.parseDouble(loggedInUser[6]);
            bal += amount;
            loggedInUser[6] = String.valueOf(bal);
            System.out.println("Deposit successful. Current balance: " + bal);
        } catch (NumberFormatException e) {
            System.out.println("Error: invalid amount.");
        }
    }

    // ------------------ WITHDRAW
    static void withdraw(String[] p) {
        if (!isLoggedIn()) return;
        if (p.length != 2) {
            System.out.println("Error: invalid input.");
            return;
        }
        try {
            double amount = Double.parseDouble(p[1]);
            double bal = Double.parseDouble(loggedInUser[6]);
            if (amount > bal) {
                System.out.println("Error: insufficient balance.");
                return;
            }
            bal -= amount;
            loggedInUser[6] = String.valueOf(bal);
            System.out.println("Withdrawal successful. Current balance: " + bal);
        } catch (NumberFormatException e) {
            System.out.println("Error: invalid amount.");
        }
    }

    // ------------------ TRANSFER -
    static void transfer(String[] p) {
        if (!isLoggedIn())
            return;
        if (p.length != 3) {
            System.out.println("Error: invalid input.");
            return;
        }

        try {
            String card = p[1];
            double amount = Double.parseDouble(p[2]);

            double bal = Double.parseDouble(loggedInUser[6]);
            if (amount > bal) {
                System.out.println("Error: insufficient balance.");
                return;
            }


            String[] dest = usersByCard.get(card);

            if (dest == null) {
                System.out.println("Error: invalid card number.");
                return;
            }

            loggedInUser[6] = String.valueOf(bal - amount);
            double destBal = Double.parseDouble(dest[6]);
            destBal += amount;
            dest[6] = String.valueOf(destBal);

            System.out.println("Transferred successfully.");

        } catch (NumberFormatException e) {
            System.out.println("Error: invalid amount.");
        }
    }

    // ------------------ LOGOUT -
    static void logout() {
        if (!isLoggedIn()) return;
        loggedInUser = null;
        System.out.println("Logout successful.");
    }

    static boolean isLoggedIn() {
        if (loggedInUser == null) {
            System.out.println("Error: You should login first.");
            return false;
        }
        return true;
    }
}
