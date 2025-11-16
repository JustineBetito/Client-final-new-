package FinalProject;

import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Client {

    private String fullName;
    private String address;
    private String contactInfo;
    private String email;
    private int clientID;

    public Client(String fullName, String address, String contactInfo, String email) {
        this.fullName = fullName;
        this.address = address;
        this.contactInfo = contactInfo;
        this.email = email;
        this.clientID = generateClientID(contactInfo);
    }

    public String getFirstName() {
        return this.fullName.split(" ")[0];
    }

    public String getFullName() {
        return this.fullName;
    }

    public String getEmail() {
        return this.email;
    }

    public int getClientID() {
        return this.clientID;
    }

    public static boolean continfoValidation(String clientCInfo) {
        Pattern patternCI = Pattern.compile("^0\\d{10}$");
        Matcher matcherCI = patternCI.matcher(clientCInfo);
        return matcherCI.matches();
    }

    public static boolean emailValidation(String clientEAdd) {
        Pattern patternEmail = Pattern.compile("^[\\w.-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        Matcher matcherEmail = patternEmail.matcher(clientEAdd);
        return matcherEmail.matches();
    }

    public static int generateClientID(String phone) {
        int sum = 0;
        int[] digits = new int[phone.length()];

        for (int j = 0; j < phone.length(); j++) {
            digits[j] = Character.getNumericValue(phone.charAt(j));
        }

        // sa mag dodocument, bubble sort po ito
        // converting the inputted phone number into ascending order of digits
        for (int j = 0; j < digits.length - 1; j++) {
            for (int k = 0; k < digits.length - 1 - j; k++) {
                if (digits[k] > digits[k + 1]) {
                    int temp = digits[k];
                    digits[k] = digits[k + 1];
                    digits[k + 1] = temp;
                }
            }
        }

        for (int j = 0; j < digits.length; j++) {
            sum += digits[j] * (j + 1);
        }

        return sum;
    }

    public static LinkedList<Client> loadClientsFromFile() {
        LinkedList<Client> clientList = new LinkedList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("client.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String fullName = parts[0];
                    int clientID = Integer.parseInt(parts[1]);
                    String email = parts[2];
                    Client c = new Client(fullName, "", "", email);
                    c.clientID = clientID;
                    clientList.add(c);
                }
            }
        } catch (IOException e) {
            System.out.println("No clients found or failed to read client.txt");
        }
        return clientList;
    }

    public static Client Client(String[] args) {
        Scanner sc = new Scanner(System.in);
        String fullName, address, contactInfo, email;
        boolean isValid;

        MainCode.clearscreen();
        MainCode.loadingscreen();
        MainCode.clearscreen();

        while (true) {
            MainCode.clearscreen();
            System.out.println("╔══════════════════════════════════════════════════╗");
            System.out.println("║                 CLIENT ACTION MENU               ║");
            System.out.println("╠══════════════════════════════════════════════════╣");
            System.out.println("║  1. Already have an account - Log in             ║");
            System.out.println("║  2. Register a new account                       ║");
            System.out.println("║  3. Go back                                      ║");
            System.out.println("╚══════════════════════════════════════════════════╝\n");
            System.out.print("Enter your choice: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    MainCode.clearscreen();
                    LinkedList<Client> clientList = loadClientsFromFile();
                    Client loggedIn = null;

                    while (loggedIn == null) {
                        loggedIn = loginClient(clientList);
                        if (loggedIn == null) {
                            System.out.println("Press Enter to try again or type 'back' to return to menu...");
                            String input = sc.nextLine();
                            if (input.equalsIgnoreCase("back")) {
                                break;
                            }
                        }
                    }

                    if (loggedIn != null) {

                        return loggedIn;
                    }
                    break;

                case "2":
                    MainCode.clearscreen();
                    System.out.print("Client Full Name (ex.: Paul Harris B. Bathan): \n");
                    fullName = sc.nextLine();

                    System.out.print("Client Address (ex.: Mataas na Lupa, Lipa City, Batangas): \n");
                    address = sc.nextLine();

                    while (true) {
                        System.out.print("Client Contact Information (ex.: 09123456789): \n");
                        contactInfo = sc.nextLine();
                        isValid = continfoValidation(contactInfo);
                        if (!isValid) {
                            System.out.println("Invalid Contact Information. Please try again. \n");
                        } else {
                            break;
                        }
                    }

                    while (true) {
                        System.out.print("Client Email Address (ex.: john.doe@example.com): \n");
                        email = sc.nextLine();
                        isValid = emailValidation(email);
                        if (!isValid) {
                            System.out.println("Invalid Email Address. Please try again. \n");
                        } else {
                            break;
                        }
                    }

                    Client newClient = new Client(fullName, address, contactInfo, email);
                    int clientID = newClient.getClientID();
                    String firstname = newClient.getFirstName();

                    MainCode.clearscreen();
                    MainCode.verifyingscreen();
                    MainCode.clearscreen();

                    System.out.println("\nSuccessful Registration!!! Congratulations " + firstname + "!");
                    System.out.println("Here is your Client ID: " + clientID);
                    System.out.println("Please do not share it with anyone");

                    try (BufferedWriter writer = new BufferedWriter(new FileWriter("client.txt", true))) {
                        writer.write(fullName + "," + clientID + "," + email);
                        writer.newLine();
                        System.out.println("Client information saved successfully.\n");
                    } catch (IOException e) {
                        System.out.println("Failed to save the client information.");
                        e.printStackTrace();
                    }

                    System.out.println("Press Enter to return to the menu...");
                    sc.nextLine();
                    break;

                case "3":
                    MainCode.main(args);
                    break;

                default:
                    System.out.println("Invalid choice. Please select 1, 2, or 3.");
                    System.out.println("Press Enter to continue...");
                    sc.nextLine();
            }
        }
    }

    public static Client loginClient(LinkedList<Client> clientList) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Please enter your login credentials:");

        System.out.print("Client Email Address: ");
        String emailInput = sc.nextLine();

        System.out.print("Client ID: ");
        int idInput = 0;

        while (true) {
            try {
                idInput = Integer.parseInt(sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric Client ID:");
            }
        }

        for (Client c : clientList) {
            if (c.getClientID() == idInput && c.getEmail().equalsIgnoreCase(emailInput)) {
                MainCode.clearscreen();
                MainCode.verifyingscreen();
                MainCode.clearscreen();
                System.out.println("Login successful! Welcome, " + c.getFirstName() + "!");
                return c;
            }
        }

        System.out.println("Client not found or credentials do not match. Please register first.");
        return null;
    }
}
