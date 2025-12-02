
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private AttendanceService service;

    private CardLayout cardLayout;
    private JPanel cardPanel;

    private CourseListPanel courseListPanel;
    private CourseDetailPanel courseDetailPanel;

    private static final Color DARK_NAVY = new Color(10, 25, 50);
    private static final Color LIGHT_GRAY = new Color(240, 240, 240);

    public MainFrame(AttendanceService service) {
        super("Course & Attendance Manager");
        this.service = service;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_NAVY);
        header.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Course & Student Attendance");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        header.add(title, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton searchButton = new JButton("Search Student");
        searchButton.setBackground(Color.GRAY);
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton backButton = new JButton("Courses");
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        buttonPanel.add(searchButton);
        buttonPanel.add(backButton);

        header.add(buttonPanel, BorderLayout.EAST);

        backButton.addActionListener(e -> showCourseList());

        searchButton.addActionListener(e -> {
            StudentSearchFrame frame = new StudentSearchFrame(service);
            frame.setVisible(true);
        });

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        courseListPanel = new CourseListPanel(service, this);
        courseDetailPanel = new CourseDetailPanel(service, this);

        cardPanel.add(courseListPanel, "COURSE_LIST");
        cardPanel.add(courseDetailPanel, "COURSE_DETAIL");

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(cardPanel, BorderLayout.CENTER);
        getContentPane().setBackground(LIGHT_GRAY);

        showCourseList();
    }

    public void showCourseList() {
        courseListPanel.refreshCourses();
        cardLayout.show(cardPanel, "COURSE_LIST");
    }

    public void showCourseDetail(Course course) {
        courseDetailPanel.setCourse(course);
        cardLayout.show(cardPanel, "COURSE_DETAIL");
    }
}
