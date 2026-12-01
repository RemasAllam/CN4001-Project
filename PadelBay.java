import java.util.Scanner;
public class PadelBay {
    
    static Scanner sc = new Scanner(System.in); //

    static final int COURTS = 4;
    static final int OPEN_HOUR = 16;
    static final int CLOSE_HOUR = 24;
    static final int PRICE_PER_HOUR = 400;
    static final int LOW_STOCK = 3;
    
    static String[] DAYS = {"Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    static int[] DAYS_IN_MONTHS = {31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
    
    static User[] users = {
        new User("Magdy", "Rzqhu@Edb1", "Owner", "Magdy Hassan", "01000000001"),
        new User("Staff", "Vwdii@Edb2", "Staff", "Front Desk", "01000000002"),
        new User("Sara", "Vdud@Sdvv3", "Customer", "Sara Ali", "01012345678"),
        new User("Omar", "Rpdu@Sdvv4", "Customer", "Omar Adel", "01112345678")
    };

    static Booking[] bookings = new Booking[100];
    static int bookingCount = 0;

    static String[] tournaments = new String[20];
    static int tournamentCount = 0;

    static String[] offers = {"Book 3 hours in one week and get a free tube of balls", "10% off all rackets for tournament players"};
    static String[] products = {"Padel Racket", "Padel Balls (tube of 3)", "Grip Tape", "Wristband"};
    static int[] prices = {2500, 150, 60, 40};
    static int[] stock = {2, 20, 15, 8};

    public static void main(String[] args) {
        System.out.println("===== Welcome to Padel Bay =====");
        int choice;
        do{
            System.out.println("\n 1. Log in");
            System.out.println("2. Exit");
            choice = readInt("Choice: ", 1, 2);

            if (choice == 1) {
                User user = login();
                if (user != null) {
                    switch (user.getRole()) {
                        case "Customer": customerMenu(user); break;
                        case "Staff": staffMenu(); break;
                        case "Owner": ownerMenu(); break;
                    }
                }
            }
        }
        while (choice != 2);
        System.out.print("Goodbye!");
    }

// LOGIN
    static User login() {
        System.out.print("Username: ");
        String name = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine();
    
        if (name.isEmpty() || password.isEmpty()) {
            System.out.println("Username and Password cannot be empty.");
            return null;
        }

        User user = findUser(name);

        if (user != null && user.isLocked()) {
            System.out.println("This account is locked. Please contact Padel Bay.");
            return null;
        }
        
        if (user != null && user.checkPassword(password)) {
            user.resetFailure();
            System.out.println("Login Successful. Welcome, " + user.getFullName() + "!");
            return user;
        }

        if (user != null)
            user. recordFailure();
        System.out.println("Invalid User or Password.");
        if (user != null && user.isLocked()) 
            System.out.println("Too many failed attempts. The account is now locked.");
            return null;
    }

    static User findUser(String name) {
        for (int i = 0; i < users.length; i++)
            if (users[i].getUsername().equals(name))
                return users[i];
        return null;
    }

// MENUS
    static void customerMenu(User user) {
        int choice;
        do {
            System.out.println("\n --- Customer Menu ---");
            System.out.println("1. Book Court");
            System.out.println("2. View Tournaments");
            System.out.println("3. Offers and Store");
            System.out.println("4. Log out");
            choice = readInt("Choice: ", 1, 4);
            switch (choice) {
                case 1: bookCourt(user); break;
                case 2: showTournaments(); break;
                case 3: showStore(); break;
                case 4: System.out.println("Logged out"); break;
            }
        }
        while (choice != 4);
    }

    static void staffMenu() {
        int choice;
        do {
            System.out.println("\n --- Staff Menu ---");
            System.out.println("1. View Bookings");
            System.out.println("2. Block a Slot (Event or Maintenance)");
            System.out.println("3. Post Tournament");
            System.out.println("4. View Tournaments");
            System.out.println("5. Log out");
            choice = readInt("Choice: ", 1, 5);
            switch (choice) {
                case 1: showBookings(false); break;
                case 2: bookCourt(null); break;
                case 3: postTournament(); break;
                case 4: showTournaments(); break;
                case 5: System.out.println("Logged out"); break;
            }
        }
        while (choice != 5);
    }

static void ownerMenu() {
        int choice;
        do {
            System.out.println("\n --- Owner Dashboard ---");
            System.out.println("1. View all Bookings");
            System.out.println("2. Hours, Revenue, Costs, and Net Profit");
            System.out.println("3. Equipment Inventory");
            System.out.println("4. Update Stock");
            System.out.println("5. Post Tournament");
            System.out.println("6. Log out");
            choice = readInt("Choice: ", 1, 6);
            switch (choice) {
                case 1: showBookings(true); break;
                case 2: showReport(); break;
                case 3: showInventory(); break;
                case 4: updateStock(); break;
                case 5: postTournament(); break;
                case 6: System.out.println("Logged out"); break;
            }
        }
        while (choice != 6);
    }    

// BOOKINGS
    static void bookCourt(User customer) {
        if (bookingCount == bookings.length) {
            System.out.println("Sorry, no more bookings can be added.");
            return;
        }

        for (int i = 0; i < DAYS.length; i++)
            System.out.println((i +1) + ". " + DAYS [i]);
        int day = readInt("Choose a day (1-7): ", 1, 7);

        showAvailibility(day);
        int court = readInt("Court (1-" + COURTS + "): ", 1, COURTS);
        int hour = readInt("Start hour (" + OPEN_HOUR + "-" + (CLOSE_HOUR - 1) + "): ", OPEN_HOUR, CLOSE_HOUR -1);

        if (isTaken(day, court, hour)) {
            System.out.println("Sorry, that slot is already booked.");
            return;
        }
        bookings[bookingCount] = new Booking (customer, day, court, hour);
        bookingCount++;
        System.out.println("Done: Court " + court + ", " + DAYS[day - 1] + " at " + hour + ":00.");
    }

    static boolean isTaken(int day, int court, int hour) {
        for (int i = 0; i < bookingCount; i++) 
            if (bookings[i].sameSlot(day,court,hour))
                return true;
        return false;
    }

     static void showAvailibility(int day) {
        boolean[][] taken = new boolean[COURTS][CLOSE_HOUR - OPEN_HOUR];
        for (int i = 0; i < bookingCount; i++)
            if (bookings[i].getDay() == day)
                taken[bookings[i].getCourt() - 1][bookings[i].getHour() - OPEN_HOUR] = true;
        
        System.out.println("\n" + DAYS [day - 1] + " (X = Booked, - = Free");
        System.out.print("Hour: ");
        for (int h = OPEN_HOUR; h < CLOSE_HOUR; h++)
            System.out.print(" " + h);
        System.out.println();
        for (int c = 0; c < taken.length; c++) {
            System.out.print("Court " + (c + 1) + ":");
            for (int h = 0; h < taken[c].length; h++) {
                if (taken[c][h]) System.out.print(" X");
                else System.out.print(" -");
            }
            System.out.println(); 
        }
    }

    static void showBookings(boolean full) {
        if (bookingCount == 0) {
            System.out.println("No Booking yet.");
            return;
        }
        for (int i = 0; i < bookingCount; i++) {
            Booking b = bookings[i];
            String who;
            if (b.getCustomer() == null)
                who = "BLOCKED";
            else if (full)
                who = b.getCustomer().getFullName() + ", phone " + b.getCustomer().getPhone();
            else
                who = b.getCustomer().getFullName() + ", phone " + mask(b.getCustomer().getPhone(), 4);
            System.out.println((i + 1) + ". " + DAYS[b.getDay() - 1] + " " + b.getHour() + ":00, Court " + b.getCourt() + "  - " + who); 
        }
    }

    static String mask (String s, int visible) {
        if (visible < 0 || visible > s.length())
            visible = 0;
        String result = "";
        int hidden = s.length() - visible;
        for (int i = 0; i < hidden; i++)
            result = result + "*";
        return result + s.substring(hidden);
    }


    static void showReport() {
        int hours = countBookedHours(0);
        int revenue = hours * PRICE_PER_HOUR;
        int costs = readInt("Enter this week's costs in EGP (0-1000000): ", 0, 1000000);
        int profit = revenue - costs;

        System.out.println("Total Booked Hours: " + hours);
        System.out.println("Revenue: " + revenue + " EGP");
        System.out.println("Costs: " + costs + " EGP");
        System.out.println("Net Profit: " + profit + " EGP");
        if (profit < 0)
            System.out.println("Warining: This week is running at a loss.");
    }

    static int countBookedHours(int i) {
        if (i == bookingCount)
            return 0;
        if (bookings[i].getCustomer() == null)
            return countBookedHours(i + 1);
        return 1 + countBookedHours(i + 1);
    }

    static void showStore() {
        System.out.println("\n Current Offers: ");
        for (int i = 0; i < offers.length; i++)
            System.out.println("* " + offers[i]);
        System.out.println("\n Store: ");
        for (int i = 0; i < products.length; i++) {
            String status;
            if (stock[i] > 0) status = "in stock";
            else status = "out of stock";
            System.out.println((i + 1) + ". " + products[i] + " - " + prices[i] + " EGP (" + status + ")");
        }
    }

    static void showInventory() {
        System.out.println("\nEquipment inventory:");
        for (int i = 0; i < products.length; i++) {
            System.out.print((i + 1) + ". " + products[i] + ": " + stock[i] + "left");
            if (stock[i] <= LOW_STOCK)
                System.out.print("  <-- NEEDS RENEWAL");
            System.out.println();
        }

    }

    static void updateStock() {
        showInventory();
        int item = readInt("Item number (1-" + products.length+ "): ", 1, products.length);
        int qty = readInt("New quantity (0-500): ", 0, 500);
        stock[item - 1] = qty;
        System.out.println(products[item - 1] + " now has " + qty + " in stock. ");
    }
    static void postTournament() {
        if (tournamentCount == tournaments.length) {
            System.out.println("Sorry, no more tournments can be added. ");
            return;
        }
        String name = readText("Tournament name: ");
        int month = readInt("Month (1-12): ", 1 , 12);
        int maxDay = DAYS_IN_MONTHS[month - 1];
        int day = readInt("Day (1-" + maxDay + "): ", 1, maxDay);
        tournaments[tournamentCount] = name + " - " + day + "/" + month;
        tournamentCount++;
        System.out.println("Tournament Posted. Customers can now see it.");
    }

    static void showTournaments() {
        if (tournamentCount == 0) {
            System.out.println("No upcoming tournaments yet.");
            return;
        }
        System.out.println("\nUpcoming tournaments and events:");
        for (int i = 0; i < tournamentCount; i++)
            System.out.println((i + 1) + ". " + tournaments[i]);
    }

    static int readInt(String prompt, int min, int max) {
        int value = 0;
        boolean valid = false;
        while (!valid) {
            System.out.print(prompt);
            if (sc.hasNextInt()) {
                value = sc.nextInt();
                if (value >= min && value <= max)
                    valid = true;
                else
                    System.out.println("Please enter a number from " + min + " to " + max);
            }
            else {
                System.out.println("Please enter a whole number.");
            }
            sc.nextLine();
        }
        return value;
    }

    static String readText(String prompt) {
        String text = "";
        while (text.isEmpty()) {
            System.out.print(prompt);
            text = sc.nextLine().trim();
            if (text.isEmpty())
                System.out.println("This field cannot be empty.");
        }
        return text;
    }
}