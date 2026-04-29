package com.seating.model;

public class Student {
    private int    studentId;
    private String rollNo;
    private String name;
    private String department;
    private int    semester;
    private String email;

    public Student() { }

    public Student(String rollNo, String name, String department, int semester, String email) {
        this.rollNo     = rollNo;
        this.name       = name;
        this.department = department;
        this.semester   = semester;
        this.email      = email;
    }

    public int    getStudentId()  { return studentId; }
    public String getRollNo()     { return rollNo; }
    public String getName()       { return name; }
    public String getDepartment() { return department; }
    public int    getSemester()   { return semester; }
    public String getEmail()      { return email; }

    public void setStudentId(int studentId)      { this.studentId = studentId; }
    public void setRollNo(String rollNo)         { this.rollNo = rollNo; }
    public void setName(String name)             { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setSemester(int semester)        { this.semester = semester; }
    public void setEmail(String email)           { this.email = email; }

    @Override
    public String toString() {
        return String.format("ID:%-4d | Roll:%-8s | %-20s | Dept:%-6s | Sem:%-2d | %s",
                studentId, rollNo, name, department, semester,
                email == null ? "-" : email);
    }
}
