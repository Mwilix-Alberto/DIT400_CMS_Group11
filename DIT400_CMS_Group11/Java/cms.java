import java.io.*;
import java.util.*;

public class CourseManagement {

    // === Member B Section: Course Data & CRUD Operations ===
    static final int MAX = 1000;
    static String[] courseIds = new String[MAX];
    static String[] titles = new String[MAX];
    static int[] creditHours = new int[MAX];
    static int courseCount = 0;

    static void loadCourses() {
        try (BufferedReader br = new BufferedReader(new FileReader("courses.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length == 3) {
                    courseIds[courseCount] = parts[0];
                    titles[courseCount] = parts[1];
                    creditHours[courseCount] = Integer.parseInt(parts[2]);
                    courseCount++;
                }
            }
        } catch (IOException e) {
            System.out.println("Courses file not found. Starting fresh.");
        }
    }

    static void saveCourses() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("courses.txt"))) {
            for (int i = 0; i < courseCount; i++) {
                pw.println(courseIds[i] + "," + titles[i] + "," + creditHours[i]);
            }
        } catch (IOException e) {
            System.out.println("Error saving courses.");
        }
    }

    static void addCourse(Scanner sc) {
        if (courseCount >= MAX) { 
            System.out.println("Limit reached"); 
            return; 
        }
        System.out.print("Course ID: ");
        String id = sc.next();
        for (int i = 0; i < courseCount; i++) {
            if (courseIds[i].equals(id)) { 
                System.out.println("Duplicate ID!"); 
                return; 
            }
        }
        sc.nextLine(); // consume newline
        System.out.print("Title: ");
        String title = sc.nextLine();
        System.out.print("Credit Hours (1-6): ");
        int hrs = sc.nextInt();
        if (hrs < 1 || hrs > 6) {
            System.out.println("Invalid hours");
            return;
        }
        courseIds[courseCount] = id;
        titles[courseCount] = title;
        creditHours[courseCount] = hrs;
        courseCount++;
        saveCourses();
        System.out.println("Course added.");
    }

    static void deleteCourse(Scanner sc) {
        System.out.print("Course ID to delete: ");
        String id = sc.next();
        for (int i = 0; i < courseCount; i++) {
            if (courseIds[i].equals(id)) {
                for (int j = i; j < courseCount - 1; j++) {
                    courseIds[j] = courseIds[j + 1];
                    titles[j] = titles[j + 1];
                    creditHours[j] = creditHours[j + 1];
                }
                courseCount--;
                saveCourses();
                System.out.println("Deleted.");
                return;
            }
        }
        System.out.println("Not found.");
    }

    static void listCourses() {
        System.out.println("\n--- All Courses ---");
        for (int i = 0; i < courseCount; i++) {
            System.out.println(courseIds[i] + " | " + titles[i] + " | " + creditHours[i]);
        }
    }

    // === Member C Section: Course Search & Update ===
    static void searchCourse(Scanner sc) {
        sc.nextLine(); // consume newline
        System.out.print("Search by ID or title substring: ");
        String key = sc.nextLine();
        boolean found = false;
        for (int i = 0; i < courseCount; i++) {
            if (courseIds[i].equals(key) || titles[i].contains(key)) {
                System.out.println(courseIds[i] + " | " + titles[i] + " | " + creditHours[i]);
                found = true;
            }
        }
        if (!found) System.out.println("No match.");
    }

    static void updateCourse(Scanner sc) {
        System.out.print("Course ID to update: ");
        String id = sc.next();
        for (int i = 0; i < courseCount; i++) {
            if (courseIds[i].equals(id)) {
                sc.nextLine(); // consume newline
                System.out.print("New Title: ");
                titles[i] = sc.nextLine();
                System.out.print("New Credit Hours: ");
                int h = sc.nextInt();
                if (h >= 1 && h <= 6) {
                    creditHours[i] = h;
                    saveCourses();
                    System.out.println("Updated.");
                } else {
                    System.out.println("Invalid hours.");
                }
                return;
            }
        }
        System.out.println("Course not found.");
    }

    // === Member A Section: Authentication & File I/O ===
    static boolean login(Scanner sc) {
        System.out.print("Enter Your Student ID Number: ");
        String id = sc.next();
        System.out.print("Enter Your PIN: ");
        String pin = sc.next();
        try (BufferedReader br = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    if (parts[0].equals(id) && parts[1].equals(pin)) return true;
                }
            }
        } catch (IOException e) {
            System.out.println("Users file not found.");
        }
        return false;
    }

    static void registerUser(Scanner sc) {
        sc.nextLine(); // consume newline
        System.out.print("Enter Your Full Name: ");
        String fullName = sc.nextLine();
        System.out.print("Enter your Date of Birth (YYYYMMDD): ");
        String dob = sc.next();
        System.out.print("Create Student ID: ");
        String id = sc.next();
        System.out.print("Create PIN: ");
        String pin = sc.next();
        try (PrintWriter pw = new PrintWriter(new FileWriter("users.txt", true))) {
            pw.println(id + "," + pin);
        } catch (IOException e) {
            System.out.println("Error saving user.");
        }
        System.out.println("Registered. Use your ID/PIN to log in.");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        loadCourses();
        System.out.println("Choose an option:\n1. Log in\n2. Register");
        int option = sc.nextInt();
        boolean ok = false;
        if (option == 1) {
            ok = login(sc);
            if (!ok) {
                System.out.println("Login failed.");
                sc.close();
                return;
            }
        } else if (option == 2) {
            registerUser(sc);
            sc.close();
            return;
        } else {
            System.out.println("Enter a valid option");
            sc.close();
            return;
        }

        // Logged in: show menu
        int ch;
        do {
            System.out.println("\n1. Add 2. Delete 3. Search 4. Update 5. List 6. Exit");
            System.out.print("Choice: ");
            ch = sc.nextInt();
            switch (ch) {
                case 1: addCourse(sc); break;
                case 2: deleteCourse(sc); break;
                case 3: searchCourse(sc); break;
                case 4: updateCourse(sc); break;
                case 5: listCourses(); break;
                case 6: System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid.");
            }
        } while (ch != 6);
        sc.close();
    }
}
