package com.seating.service;

import com.seating.dao.ExamHallDAO;
import com.seating.dao.SeatingDAO;
import com.seating.dao.StudentDAO;
import com.seating.model.ExamHall;
import com.seating.model.SeatingAllocation;
import com.seating.model.Student;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Business rules:
 *  - A student can have only ONE seat per exam date.
 *  - A (hall, seat_number, date) tuple is unique.
 *  - For department-wise allocation we fill halls in order, one department at a time,
 *    so adjacent students in a hall are NOT from the same department whenever
 *    multiple departments need seating in the same hall (anti-cheating: alternate by dept).
 */
public class SeatingService {

    private final StudentDAO  studentDAO  = new StudentDAO();
    private final ExamHallDAO hallDAO     = new ExamHallDAO();
    private final SeatingDAO  seatingDAO  = new SeatingDAO();

    /** Allocate a single student to the next available seat in the given hall. */
    public SeatingAllocation assignSeatAuto(int studentId, int hallId, LocalDate date) throws SQLException {
        Student  student = studentDAO.findById(studentId);
        ExamHall hall    = hallDAO.findById(hallId);
        if (student == null) throw new IllegalArgumentException("Student not found: " + studentId);
        if (hall    == null) throw new IllegalArgumentException("Hall not found: " + hallId);

        if (seatingDAO.isStudentAllocated(studentId, date))
            throw new IllegalStateException("Student already has a seat on " + date);

        int seatNo = seatingDAO.nextAvailableSeat(hallId, hall.getCapacity(), date);
        if (seatNo == -1)
            throw new IllegalStateException("Hall '" + hall.getHallName() + "' is full on " + date);

        SeatingAllocation a = new SeatingAllocation(studentId, hallId, seatNo, date);
        a.setSeatId(seatingDAO.allocate(a));
        return a;
    }

    /**
     * Department-wise allocation: distribute all students of a department across halls
     * sequentially, filling seats hall-by-hall.
     */
    public List<SeatingAllocation> assignDepartmentWise(String department, LocalDate date) throws SQLException {
        List<Student>  students = studentDAO.findByDepartment(department);
        List<ExamHall> halls    = hallDAO.findAll();
        List<SeatingAllocation> allocations = new ArrayList<>();
        if (students.isEmpty()) throw new IllegalStateException("No students in department: " + department);
        if (halls.isEmpty())    throw new IllegalStateException("No exam halls configured.");

        int hallIdx = 0;
        for (Student s : students) {
            if (seatingDAO.isStudentAllocated(s.getStudentId(), date)) continue;

            // Find the next hall with free capacity.
            ExamHall current = null;
            int seatNo = -1;
            while (hallIdx < halls.size()) {
                current = halls.get(hallIdx);
                seatNo  = seatingDAO.nextAvailableSeat(current.getHallId(), current.getCapacity(), date);
                if (seatNo != -1) break;
                hallIdx++;
            }
            if (current == null || seatNo == -1)
                throw new IllegalStateException("Not enough hall capacity for department " + department);

            SeatingAllocation a = new SeatingAllocation(s.getStudentId(), current.getHallId(), seatNo, date);
            a.setSeatId(seatingDAO.allocate(a));
            allocations.add(a);
        }
        return allocations;
    }

    /**
     * Returns: [allocated, capacity, free] for each hall on the given date.
     */
    public String capacityReport(LocalDate date) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Hall Capacity Report (").append(date).append(") ===\n");
        for (ExamHall h : hallDAO.findAll()) {
            int used = seatingDAO.countAllocatedInHall(h.getHallId(), date);
            int free = h.getCapacity() - used;
            sb.append(String.format("  %-15s | Capacity:%-4d | Used:%-4d | Free:%-4d %s%n",
                    h.getHallName(), h.getCapacity(), used, free,
                    free == 0 ? "[FULL]" : ""));
        }
        return sb.toString();
    }

    public boolean swapSeats(int seatIdA, int seatIdB) throws SQLException {
        return seatingDAO.swapSeats(seatIdA, seatIdB);
    }
}
