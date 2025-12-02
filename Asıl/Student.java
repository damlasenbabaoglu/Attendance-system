
public class Student extends Person {

    private String studentNumber; // ogretmenin girdigi ogrenci no

    public Student(int id, String name, String studentNumber) {
        super(id, name);
        this.studentNumber = studentNumber;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    @Override
    public String toString() {
        return studentNumber + " - " + name;
    }
}
