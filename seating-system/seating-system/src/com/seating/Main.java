package com.seating;

import com.seating.dao.ExamHallDAO;
import com.seating.dao.SeatingDAO;
import com.seating.dao.StudentDAO;
import com.seating.model.ExamHall;
import com.seating.model.SeatingAllocation;
import com.seating.model.Student;
import com.seating.service.ReportService;
import com.seating.service.SeatingService;
import com.seating.util.InputUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console driver for the Exam Hall Seating Arrangement System.
 *
 * Compile (from the seating-system folder):
 *   javac -cp "lib/*" -d out $(find src -name "*.java")
 *
 * Run:
 *   java -cp "out:lib/*" com.seating.Main      (Linux / macOS)
 *   java -cp "out;lib/*" com.seating.Main      (Windows)
 */
public class Main {

    private static final StudentDAO     studentDAO  = new StudentDAO();
    private static final ExamHallDAO    hallDAO     = new ExamHallDAO();
    private static final SeatingDAO     seatingDAO  = new SeatingDAO();
    private static final SeatingService seatingSrv  = new SeatingService();
    private static final ReportService  reportSrv   = new ReportService();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            int choice = InputUtil.readInt(sc, "Choose an option: ");
            try {
                switch (choice) {
                    case 1  -> addStudent(sc);
                    case 2  -> addHall(sc);
                    case 3  -> assignSeatAuto(sc);
                    case 4  -> viewSeating(sc);
                    case 5  -> searchStudentSeat(sc);
                    case 6  -> swapSeats(sc);
                    case 7  -> departmentWiseAllocation(sc);
                    case 8  -> checkCapacity(sc);
                    case 9  -> generateReport(sc);
                    case 10 -> deleteOrUpdateAllocation(sc);
                    case 11 -> listStudents();
                    case 12 -> listHalls();
                    case 0  -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        System.out.println("Goodbye!");
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n==================================================");
        System.out.println("   EXAM HALL SEATING ARRANGEMENT SYSTEM");
        System.out.println("==================================================");
        System.out.println(" 1.  Add Student");
        System.out.println(" 2.  Add Exam Hall");
        System.out.println(" 3.  Assign Seat (Automatic)");
        System.out.println(" 4.  View Seating Arrangement (per hall)");
        System.out.println(" 5.  Search Student Seat");
        System.out.println(" 6.  Swap Seats");
        System.out.println(" 7.  Department-wise Allocation");
        System.out.println(" 8.  Check Hall Capacity");
        System.out.println(" 9.  Generate Full Seating Report");
        System.out.println(" 10. Delete / Update Allocation");
        System.out.println(" 11. List All Students");
        System.out.println(" 12. List All Halls");
        System.out.println(" 0.  Exit");
        System.out.println("--------------------------------------------------");
    }

    // -- 1. Add student ------------------------------------------------------
    private static void addStudent(Scanner sc) throws SQLException {
        Student s = new Student();
        s.setRollNo(InputUtil.readString(sc, "Roll No: "));
        s.setName(InputUtil.readString(sc, "Name: "));
        s.setDepartment(InputUtil.readString(sc, "Department (e.g. CSE/ECE): ").toUpperCase());
        s.setSemester(InputUtil.readInt(sc, "Semester: "));
        s.setEmail(InputUtil.readString(sc, "Email: "));
        int id = studentDAO.addStudent(s);
        System.out.println("Student added with ID: " + id);
    }

    // -- 2. Add hall ---------------------------------------------------------
    private static void addHall(Scanner sc) throws SQLException {
        ExamHall h = new ExamHall();
        h.setHallName(InputUtil.readString(sc, "Hall Name: "));
        h.setLocation(InputUtil.readString(sc, "Location: "));
        h.setCapacity(InputUtil.readInt(sc, "Capacity: "));
        int id = hallDAO.addHall(h);
        System.out.println("Hall added with ID: " + id);
    }

    // -- 3. Assign seat automatically ---------------------------------------
    private static void assignSeatAuto(Scanner sc) throws SQLException {
        listHalls();
        int sid       = InputUtil.readInt(sc, "Student ID: ");
        int hid       = InputUtil.readInt(sc, "Hall ID: ");
        LocalDate dt  = InputUtil.readDate(sc, "Exam Date");
        if (dt == null) dt = LocalDate.now();
        SeatingAllocation a = seatingSrv.assignSeatAuto(sid, hid, dt);
        System.out.println("Allocated -> " + a);
    }

    // -- 4. View seating (per hall) ------------------------------------------
    private static void viewSeating(Scanner sc) throws SQLException {
        int hid      = InputUtil.readInt(sc, "Hall ID: ");
        LocalDate dt = InputUtil.readDate(sc, "Exam Date");
        if (dt == null) dt = LocalDate.now();
        System.out.println(reportSrv.hallSeatingChart(hid, dt));
    }

    // -- 5. Search student seat ----------------------------------------------
    private static void searchStudentSeat(Scanner sc) throws SQLException {
        String roll  = InputUtil.readString(sc, "Roll No: ");
        Student s = studentDAO.findByRollNo(roll);
        if (s == null) { System.out.println("Student not found."); return; }
        LocalDate dt = InputUtil.readDate(sc, "Exam Date");
        if (dt == null) dt = LocalDate.now();
        SeatingAllocation a = seatingDAO.findByStudentAndDate(s.getStudentId(), dt);
        if (a == null) System.out.println("No allocation found for this student on " + dt);
        else           System.out.println(a);
    }

    // -- 6. Swap seats -------------------------------------------------------
    private static void swapSeats(Scanner sc) throws SQLException {
        int a = InputUtil.readInt(sc, "Seat ID A: ");
        int b = InputUtil.readInt(sc, "Seat ID B: ");
        boolean ok = seatingSrv.swapSeats(a, b);
        System.out.println(ok ? "Seats swapped successfully." : "Swap failed (different exam dates or invalid IDs).");
    }

    // -- 7. Department-wise allocation --------------------------------------
    private static void departmentWiseAllocation(Scanner sc) throws SQLException {
        System.out.println("Departments in the system:");
        for (String d : studentDAO.listDepartments()) System.out.println("  - " + d);
        String dept   = InputUtil.readString(sc, "Department: ").toUpperCase();
        LocalDate dt  = InputUtil.readDate(sc, "Exam Date");
        if (dt == null) dt = LocalDate.now();
        List<SeatingAllocation> list = seatingSrv.assignDepartmentWise(dept, dt);
        System.out.println("Allocated " + list.size() + " students from " + dept + ":");
        list.forEach(System.out::println);
    }

    // -- 8. Capacity check ---------------------------------------------------
    private static void checkCapacity(Scanner sc) throws SQLException {
        LocalDate dt = InputUtil.readDate(sc, "Exam Date");
        if (dt == null) dt = LocalDate.now();
        System.out.println(seatingSrv.capacityReport(dt));
    }

    // -- 9. Full report ------------------------------------------------------
    private static void generateReport(Scanner sc) throws SQLException {
        LocalDate dt = InputUtil.readDate(sc, "Exam Date");
        if (dt == null) dt = LocalDate.now();
        System.out.println(reportSrv.fullReportForDate(dt));
    }

    // -- 10. Delete / update allocation -------------------------------------
    private static void deleteOrUpdateAllocation(Scanner sc) throws SQLException {
        System.out.println("1. Delete allocation   2. Move student to another seat");
        int opt = InputUtil.readInt(sc, "Choose: ");
        if (opt == 1) {
            int seatId = InputUtil.readInt(sc, "Seat ID to delete: ");
            System.out.println(seatingDAO.deleteAllocation(seatId)
                    ? "Allocation deleted."
                    : "Allocation not found.");
        } else if (opt == 2) {
            int seatId       = InputUtil.readInt(sc, "Seat ID to update: ");
            int newHallId    = InputUtil.readInt(sc, "New Hall ID: ");
            int newSeatNo    = InputUtil.readInt(sc, "New Seat Number: ");
            ExamHall h = hallDAO.findById(newHallId);
            if (h == null)                       { System.out.println("Hall not found."); return; }
            if (newSeatNo < 1 || newSeatNo > h.getCapacity())
                                                 { System.out.println("Seat number out of range."); return; }
            System.out.println(seatingDAO.updateAllocation(seatId, newHallId, newSeatNo)
                    ? "Allocation updated."
                    : "Update failed (seat may be occupied).");
        }
    }

    // -- 11. List all students ----------------------------------------------
    private static void listStudents() throws SQLException {
        List<Student> list = studentDAO.findAll();
        if (list.isEmpty()) System.out.println("No students.");
        else { list.forEach(System.out::println); System.out.println("Total: " + list.size()); }
    }

    // -- 12. List all halls --------------------------------------------------
    private static void listHalls() throws SQLException {
        List<ExamHall> list = hallDAO.findAll();
        if (list.isEmpty()) System.out.println("No halls.");
        else                list.forEach(System.out::println);
    }
}
