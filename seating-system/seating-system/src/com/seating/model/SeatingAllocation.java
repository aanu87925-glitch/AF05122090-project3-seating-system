package com.seating.model;

import java.time.LocalDate;

public class SeatingAllocation {
    private int       seatId;
    private int       studentId;
    private String    rollNo;       // joined for display
    private String    studentName;  // joined for display
    private String    department;   // joined for display
    private int       hallId;
    private String    hallName;     // joined for display
    private int       seatNumber;
    private LocalDate examDate;

    public SeatingAllocation() { }

    public SeatingAllocation(int studentId, int hallId, int seatNumber, LocalDate examDate) {
        this.studentId  = studentId;
        this.hallId     = hallId;
        this.seatNumber = seatNumber;
        this.examDate   = examDate;
    }

    public int       getSeatId()      { return seatId; }
    public int       getStudentId()   { return studentId; }
    public String    getRollNo()      { return rollNo; }
    public String    getStudentName() { return studentName; }
    public String    getDepartment()  { return department; }
    public int       getHallId()      { return hallId; }
    public String    getHallName()    { return hallName; }
    public int       getSeatNumber()  { return seatNumber; }
    public LocalDate getExamDate()    { return examDate; }

    public void setSeatId(int seatId)             { this.seatId = seatId; }
    public void setStudentId(int studentId)       { this.studentId = studentId; }
    public void setRollNo(String rollNo)          { this.rollNo = rollNo; }
    public void setStudentName(String name)       { this.studentName = name; }
    public void setDepartment(String department)  { this.department = department; }
    public void setHallId(int hallId)             { this.hallId = hallId; }
    public void setHallName(String hallName)      { this.hallName = hallName; }
    public void setSeatNumber(int seatNumber)     { this.seatNumber = seatNumber; }
    public void setExamDate(LocalDate examDate)   { this.examDate = examDate; }

    @Override
    public String toString() {
        return String.format("Seat:%-4d | Roll:%-8s | %-20s | Dept:%-6s | Hall:%-12s | SeatNo:%-3d | Date:%s",
                seatId,
                rollNo == null ? "-" : rollNo,
                studentName == null ? "-" : studentName,
                department == null ? "-" : department,
                hallName == null ? "-" : hallName,
                seatNumber,
                examDate);
    }
}
