package com.seating.service;

import com.seating.dao.ExamHallDAO;
import com.seating.dao.SeatingDAO;
import com.seating.model.ExamHall;
import com.seating.model.SeatingAllocation;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReportService {

    private final SeatingDAO  seatingDAO = new SeatingDAO();
    private final ExamHallDAO hallDAO    = new ExamHallDAO();

    public String hallSeatingChart(int hallId, LocalDate date) throws SQLException {
        ExamHall h = hallDAO.findById(hallId);
        if (h == null) return "Hall not found.";
        List<SeatingAllocation> list = seatingDAO.findByHall(hallId, date);

        StringBuilder sb = new StringBuilder();
        String line = "+----------------------------------------------------------------------+\n";
        sb.append(line);
        sb.append(String.format("|  SEATING CHART - %-15s   Date: %-10s                |%n",
                h.getHallName(), date));
        sb.append(String.format("|  Location: %-30s   Capacity: %-4d              |%n",
                h.getLocation() == null ? "-" : h.getLocation(), h.getCapacity()));
        sb.append(line);
        if (list.isEmpty()) {
            sb.append("|  (no seats allocated yet)                                            |\n");
        } else {
            sb.append(String.format("|  %-5s | %-10s | %-25s | %-10s     |%n",
                    "Seat", "Roll No", "Name", "Department"));
            sb.append(line);
            for (SeatingAllocation a : list) {
                sb.append(String.format("|  %-5d | %-10s | %-25s | %-10s     |%n",
                        a.getSeatNumber(), a.getRollNo(), a.getStudentName(), a.getDepartment()));
            }
        }
        sb.append(line);
        sb.append(String.format("  Total seated: %d / %d%n", list.size(), h.getCapacity()));
        return sb.toString();
    }

    public String fullReportForDate(LocalDate date) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== FULL SEATING REPORT (").append(date).append(") ==========\n");
        List<ExamHall> halls = hallDAO.findAll();
        if (halls.isEmpty()) {
            sb.append("No halls configured.\n");
            return sb.toString();
        }
        int total = 0;
        for (ExamHall h : halls) {
            sb.append(hallSeatingChart(h.getHallId(), date));
            total += seatingDAO.findByHall(h.getHallId(), date).size();
        }
        sb.append(String.format("%nTOTAL STUDENTS SEATED ON %s : %d%n", date, total));
        return sb.toString();
    }
}
