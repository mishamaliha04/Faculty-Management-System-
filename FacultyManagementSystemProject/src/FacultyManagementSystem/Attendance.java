package FacultyManagementSystem;

public class Attendance {
    private int id;
    private int facultyId;
    private String date;
    private String status;

    public Attendance(int id, int facultyId, String date, String status) {
        this.id = id;
        this.facultyId = facultyId;
        this.date = date;
        this.status = status;
    }

    public Attendance(int facultyId, String date, String status) {
        this(0, facultyId, date, status);
    }

    public int getId() { return id; }
    public int getFacultyId() { return facultyId; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
}
