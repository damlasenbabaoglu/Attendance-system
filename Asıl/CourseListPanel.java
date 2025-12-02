
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class CourseListPanel extends JPanel {

    private AttendanceService service;
    private MainFrame mainFrame;

    private DefaultListModel<Course> listModel;
    private JList<Course> courseList;
    private JTextField txtCourseName;

    private static final Color LIGHT_GRAY = new Color(240, 240, 240);

    public CourseListPanel(AttendanceService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(10, 10));
        setBackground(LIGHT_GRAY);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lbl = new JLabel("Courses");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        add(lbl, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        courseList = new JList<>(listModel);
        courseList.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JScrollPane scroll = new JScrollPane(courseList);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(LIGHT_GRAY);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        txtCourseName = new JTextField();
        txtCourseName.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtCourseName.setPreferredSize(new Dimension(260, 40));

        JButton btnAdd = new JButton("Add Course");
        JButton btnOpen = new JButton("Open Course Page");

        btnAdd.setBackground(Color.GRAY);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);

        btnOpen.setBackground(Color.GRAY);
        btnOpen.setForeground(Color.WHITE);
        btnOpen.setFocusPainted(false);

        gc.gridx = 0; gc.gridy = 0;
        form.add(new JLabel("Course name:"), gc);
        gc.gridx = 1;
        form.add(txtCourseName, gc);

        gc.gridx = 0; gc.gridy = 1; gc.gridwidth = 2;
        form.add(btnAdd, gc);

        gc.gridy = 2;
        form.add(btnOpen, gc);

        add(scroll, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        btnAdd.addActionListener(e -> {
            String name = txtCourseName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter course name.");
                return;
            }
            service.addCourse(name);
            txtCourseName.setText("");
            refreshCourses();
        });

        btnOpen.addActionListener(e -> {
            Course selected = courseList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a course.");
                return;
            }
            mainFrame.showCourseDetail(selected);
        });

        refreshCourses();
    }

    public void refreshCourses() {
        listModel.clear();
        List<Course> courses = service.getAllCourses();
        for (Course c : courses) {
            listModel.addElement(c);
        }
    }
}
