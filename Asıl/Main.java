
import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        Repository<Student> studentRepo = new InMemoryRepository<>();
        Repository<Course> courseRepo = new InMemoryRepository<>();
        Repository<AttendanceRecord> attendanceRepo = new InMemoryRepository<>();

        AttendanceService service = new AttendanceService(studentRepo, courseRepo, attendanceRepo);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // ignore
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame(service);
            login.setVisible(true);
        });
    }
}
