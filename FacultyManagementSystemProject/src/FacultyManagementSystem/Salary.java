package FacultyManagementSystem;

public class Salary {
    private int id;
    private int facultyId;
    private String month;
    private double amount;

    public Salary(int id, int facultyId, String month, double amount) {
        this.id = id;
        this.facultyId = facultyId;
        this.month = month;
        this.amount = amount;
    }

    public Salary(int facultyId, String month, double amount) {
        this(0, facultyId, month, amount);
    }

    public int getId() { return id; }
    public int getFacultyId() { return facultyId; }
    public String getMonth() { return month; }
    public double getAmount() { return amount; }
}
