
import java.io.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class StudentManagementProject {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Student> students = new ArrayList<>();
    static final String FILE_NAME = "student.txt";

    // ================= STUDENT CLASS =================
    static class Student {
        int id;
        String name;
        String department;
        int year;
        int age;

        Student(int id, String name, String department, int year, int age) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.year = year;
            this.age = age;
        }

        void display() {
            System.out.println(id + " | " + name + " | " + department + " | " + year + " | " + age);
        }

        String toFileString() {
            return id + "," + name + "," + department + "," + year + "," + age;
        }

        int getId() {
            return id;
        }
    }

    // ================= MAIN METHOD =================
    public static void main(String[] args) {

        loadFromDB();

        System.out.println("=== STUDENT MANAGEMENT SYSTEM ===");

        int choice;
        do {
            printMenu();
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    addStudent();
                    saveToFile();
                    break;

                case 2:
                    viewAll();
                    break;

                case 3:
                    searchById();
                    break;

                case 4:
                    updateStudent();
                    saveToFile();
                    break;

                case 5:
                    deleteStudent();
                    saveToFile();
                    break;

                case 6:
                    saveToFile();
                    System.out.println("Goodbye! Data saved successfully.");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 6);

        sc.close();
    }

    // ================= MENU =================
    static void printMenu() {
        System.out.println("\n===== MENU =====");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Exit");
        System.out.print("Enter choice: ");
    }

    // ================= ADD STUDENT =================
    static void addStudent() {
        System.out.print("Enter ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        // Check duplicate ID
        for (Student s : students) {
            if (s.id == id) {
                System.out.println("Student with this ID already exists!");
                return;
            }
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Department: ");
        String dept = sc.nextLine();

        System.out.print("Enter Year: ");
        int year = sc.nextInt();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();

        String query = "INSERT INTO student (id, name, department, year, age) VALUES (" + id + ", '" + name + "', '" + dept + "', " + year + ", " + age + ")";  
        DBUtils.executeQuery(query);

        students.add(new Student(id, name, dept, year, age));
        System.out.println("Student added successfully!");
    }

    // ================= VIEW ALL =================
    static void viewAll() {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println("ID | NAME | DEPARTMENT | YEAR | AGE");
        System.out.println("----------------------------------");
        for (Student s : students) {
            s.display();
        }
    }

    // ================= SEARCH =================
    static void searchById() {
        System.out.print("Enter Student ID to search: ");
        int id = sc.nextInt();

        for (Student s : students) {
            if (s.getId() == id) {
                System.out.println("Student Found:");
                s.display();
                return;
            }
        }
        System.out.println("Student not found.");
    }

    // ================= UPDATE =================
    static void updateStudent() {
        System.out.print("Enter Student ID to update: ");
        int id = sc.nextInt();
        sc.nextLine();

        for (Student s : students) {
            if (s.getId() == id) {

                System.out.print("Enter new Name: ");
                s.name = sc.nextLine();

                System.out.print("Enter new Department: ");
                s.department = sc.nextLine();

                System.out.print("Enter new Year: ");
                s.year = sc.nextInt();

                System.out.print("Enter new Age: ");
                s.age = sc.nextInt();

                System.out.println("Student updated successfully!");
                return;
            }
        }
        System.out.println("Student not found.");
    }

    // ================= DELETE =================
    static void deleteStudent() {
        System.out.print("Enter Student ID to delete: ");
        int id = sc.nextInt();

        boolean removed = students.removeIf(s -> s.id == id);

        if (removed) {
            System.out.println("Student deleted successfully!");
        } else {
            System.out.println("Student not found.");
        }
    }

    // ================= SAVE TO FILE =================
    static void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Student s : students) {
                bw.write(s.toFileString());
                bw.newLine();
            }
            System.out.println("[Data saved]");
        } catch (IOException ex) {
            System.out.println("Error saving data: " + ex.getMessage());
        }
    }

    // ================= LOAD FROM FILE =================
    static void loadFromDB() {
        students.clear();
        try{
            ResultSet rs = DBUtils.executeQueryGetResult("SELECT * FROM student");
            while(rs.next()){
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String dept = rs.getString("department");
                int year = rs.getInt("year");
                int age = rs.getInt("age");

                students.add(new Student(id, name, dept, year, age));
            }
            System.out.println("[Data loaded from DB]");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
}


