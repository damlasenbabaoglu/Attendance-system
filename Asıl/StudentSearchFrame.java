
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentSearchFrame extends JFrame {

    private AttendanceService service;

    private JTextField txtName;
    private DefaultTableModel model;
    private JTable table;

    public StudentSearchFrame(AttendanceService service) {
        super("Search Student Absences");
        this.service = service;

        setSize(700, 400);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(new EmptyBorder(10, 10, 10, 10));
        content.setBackground(new Color(240, 240, 240));

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(new Color(240, 240, 240));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField();
        txtName.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtName.setPreferredSize(new Dimension(200, 30));

        JButton btnSearch = new JButton("Search");
        btnSearch.setBackground(Color.GRAY);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);

        gc.gridx = 0; gc.gridy = 0;
        top.add(new JLabel("Student name (part):"), gc);
        gc.gridx = 1;
        top.add(txtName, gc);
        gc.gridx = 2;
        top.add(btnSearch, gc);

        model = new DefaultTableModel(new Object[]{
                "Student ID", "Name", "Course", "Total Absences"
        }, 0);
        table = new JTable(model);
        table.setRowHeight(22);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);

        content.add(top, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        setContentPane(content);

        btnSearch.addActionListener(e -> doSearch());
    }

    private void doSearch() {
        String q = txtName.getText().trim().toLowerCase();
        model.setRowCount(0);
        if (q.isEmpty()) {
            return;
        }

        List<Course> courses = service.getAllCourses();
        for (Course c : courses) {
            List<Student> students = service.getStudentsForCourse(c);
            for (Student s : students) {
                if (s.getName().toLowerCase().contains(q)) {
                    int count = service.getAbsenceCountForStudentInCourse(c, s);
                    model.addRow(new Object[]{
                            s.getStudentNumber(),
                            s.getName(),
                            c.getName(),
                            count
                    });
                }
            }
        }
    }
}
