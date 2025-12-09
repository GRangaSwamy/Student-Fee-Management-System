package app;

import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SchoolPaymentSystem system = new SchoolPaymentSystem();

        while (true) {
            System.out.println("\n--- School Payment Management System ---");
            System.out.println("1. Add Student");
            System.out.println("2. Make Payment");
            System.out.println("3. Check Balance");
            System.out.println("4. Generate Payment Report");
            System.out.println("5. List All Students");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String line = scanner.nextLine();
            int choice = -1;
            try {
                choice = Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter Student ID: ");
                    String studentId = scanner.nextLine().trim();
                    System.out.print("Enter Student Name: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Enter Email: ");
                    String email = scanner.nextLine().trim();
                    System.out.print("Enter Class: ");
                    String className = scanner.nextLine().trim();
                    System.out.print("Enter Section: ");
                    String section = scanner.nextLine().trim();
                    System.out.print("Enter Initial Balance: ");
                    double balance = 0;
                    try {
                        balance = Double.parseDouble(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid balance. Setting to 0.");
                    }
                    Student student = new Student(studentId, name, balance, email, className, section);
                    system.addStudent(student);
                    break;
                case 2:
                    System.out.print("Enter Student ID: ");
                    String payStudentId = scanner.nextLine().trim();
                    System.out.print("Enter Payment Amount: ");
                    double amount = 0;
                    try {
                        amount = Double.parseDouble(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount.");
                        break;
                    }
                    String paymentId = UUID.randomUUID().toString();
                    Payment payment = new Payment(paymentId, payStudentId, new Date(), amount);
                    system.makePayment(payment);
                    break;
                case 3:
                    System.out.print("Enter Student ID: ");
                    String balStudentId = scanner.nextLine().trim();
                    double currentBalance = system.getBalance(balStudentId);
                    if (currentBalance >= 0)
                        System.out.println("Current Balance: " + currentBalance);
                    break;
                case 4:
                    system.generateReport();
                    break;
                case 5:
                    List<Student> students = system.listAllStudents();
                    if (students.isEmpty()) {
                        System.out.println("No students found.");
                    } else {
                        System.out.println("\nStudents:");
                        for (Student s : students) {
                            System.out.println(s);
                        }
                    }
                    break;
                case 6:
                    System.out.println("Exiting...");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }
}