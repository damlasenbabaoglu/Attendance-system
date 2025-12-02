
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

public class CourseDetailPanel extends JPanel {

    private AttendanceService service;
    private MainFrame mainFrame;

    private Course course;

    private DefaultListModel<Student> studentListModel;
    private JList<Student> studentList;

    private DefaultTableModel absenceModel;
    private JTable absenceTable;

    private JTextField txtStudentNumber;
    private JTextField txtStudentName;
    private JTextField txtDate;

    private static final Color LIGHT_GRAY = new Color(240, 240, 240);

    public CourseDetailPanel(AttendanceService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(10, 10));
        setBackground(LIGHT_GRAY);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lblTitle = new JLabel("Course Detail");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        add(lblTitle, BorderLayout.NORTH);

        // Sol taraf: ogrenciler
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBackground(LIGHT_GRAY);

        JLabel lblStudents = new JLabel("Students in this course:");
        lblStudents.setFont(new Font("Segoe UI", Font.BOLD, 16));

        studentListModel = new DefaultListModel<>();
        studentList = new JList<>(studentListModel);
        studentList.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        JScrollPane studentScroll = new JScrollPane(studentList);

        JPanel studentForm = new JPanel(new GridBagLayout());
        studentForm.setBackground(LIGHT_GRAY);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        txtStudentNumber = new JTextField();
        txtStudentName = new JTextField();

        txtStudentNumber.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtStudentName.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        Dimension fieldSize = new Dimension(220, 35);
        txtStudentNumber.setPreferredSize(fieldSize);
        txtStudentName.setPreferredSize(fieldSize);

        JButton btnAddStudent = new JButton("Add Student");
        JButton btnRemoveStudent = new JButton("Remove Student");
        JButton btnImportStudents = new JButton("Import Students from File...");

        btnAddStudent.setBackground(Color.GRAY);
        btnAddStudent.setForeground(Color.WHITE);
        btnAddStudent.setFocusPainted(false);

        btnRemoveStudent.setBackground(Color.RED);
        btnRemoveStudent.setForeground(Color.WHITE);
        btnRemoveStudent.setFocusPainted(false);

        btnImportStudents.setBackground(Color.GRAY);
        btnImportStudents.setForeground(Color.WHITE);
        btnImportStudents.setFocusPainted(false);

        int row = 0;
        gc.gridx = 0; gc.gridy = row;
        studentForm.add(new JLabel("Student ID:"), gc);
        gc.gridx = 1;
        studentForm.add(txtStudentNumber, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        studentForm.add(new JLabel("Name:"), gc);
        gc.gridx = 1;
        studentForm.add(txtStudentName, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        studentForm.add(btnAddStudent, gc);
        gc.gridx = 1;
        studentForm.add(btnRemoveStudent, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        gc.gridwidth = 2;
        studentForm.add(btnImportStudents, gc);
        gc.gridwidth = 1;

        leftPanel.add(lblStudents, BorderLayout.NORTH);
        leftPanel.add(studentScroll, BorderLayout.CENTER);
        leftPanel.add(studentForm, BorderLayout.SOUTH);

        // Sag taraf: devamsizliklar (ogrenci bazli toplam)
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(LIGHT_GRAY);

        JLabel lblAbsences = new JLabel("Absences summary (per student):");
        lblAbsences.setFont(new Font("Segoe UI", Font.BOLD, 16));

        absenceModel = new DefaultTableModel(new Object[]{
                "Record ID", "Student ID", "Name", "Last Date", "Total Absences"
        }, 0);
        absenceTable = new JTable(absenceModel);
        absenceTable.setRowHeight(24);
        absenceTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        absenceTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Çift tıklayınca seçili öğrencinin tüm devamsızlık tarihlerini göster
        absenceTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    onShowAbsenceDates();
                }
            }
        });


        // Satir renklendirme: toplam devamsizlik > 3 ise kirmizi yazi
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    Object val = tbl.getValueAt(row, 4); // total absences column
                    int absCount = 0;
                    if (val != null) {
                        try {
                            absCount = Integer.parseInt(val.toString());
                        } catch (NumberFormatException ex) {
                            absCount = 0;
                        }
                    }
                    if (absCount > 3) {
                        c.setForeground(Color.RED);
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                    if (row % 2 == 0) {
                        c.setBackground(new Color(230, 230, 230));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        };
        for (int i = 0; i < absenceTable.getColumnCount(); i++) {
            absenceTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane absenceScroll = new JScrollPane(absenceTable);

        JPanel absenceForm = new JPanel(new GridBagLayout());
        absenceForm.setBackground(LIGHT_GRAY);
        GridBagConstraints gc2 = new GridBagConstraints();
        gc2.insets = new Insets(5, 5, 5, 5);
        gc2.fill = GridBagConstraints.HORIZONTAL;

        txtDate = new JTextField();
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtDate.setPreferredSize(new Dimension(220, 35));
        txtDate.setText(LocalDate.now().toString());

        JButton btnAddAbsence = new JButton("Add Absence");
        JButton btnUpdateDate = new JButton("Update Date");
        JButton btnDeleteAbsence = new JButton("Delete Absence");
        JButton btnShowDates = new JButton("Show Dates");

        btnAddAbsence.setBackground(Color.GRAY);
        btnAddAbsence.setForeground(Color.WHITE);
        btnAddAbsence.setFocusPainted(false);

        btnUpdateDate.setBackground(Color.GRAY);
        btnUpdateDate.setForeground(Color.WHITE);
        btnUpdateDate.setFocusPainted(false);

        btnDeleteAbsence.setBackground(Color.RED);
        btnDeleteAbsence.setForeground(Color.WHITE);
        btnDeleteAbsence.setFocusPainted(false);

        btnShowDates.setBackground(Color.GRAY);
        btnShowDates.setForeground(Color.WHITE);
        btnShowDates.setFocusPainted(false);

        int r = 0;
        gc2.gridx = 0; gc2.gridy = r;
        absenceForm.add(new JLabel("Date (YYYY-MM-DD):"), gc2);
        gc2.gridx = 1;
        absenceForm.add(txtDate, gc2);

        r++;
        gc2.gridx = 0; gc2.gridy = r;
        absenceForm.add(btnAddAbsence, gc2);
        gc2.gridx = 1;
        absenceForm.add(btnUpdateDate, gc2);

        r++;
        gc2.gridx = 0; gc2.gridy = r; gc2.gridwidth = 2;
        absenceForm.add(btnShowDates, gc2);

        r++;
        gc2.gridx = 0; gc2.gridy = r; gc2.gridwidth = 2;
        absenceForm.add(btnDeleteAbsence, gc2);

        rightPanel.add(lblAbsences, BorderLayout.NORTH);
        rightPanel.add(absenceScroll, BorderLayout.CENTER);
        rightPanel.add(absenceForm, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setResizeWeight(0.35);

        add(split, BorderLayout.CENTER);

        // Listeners
        btnAddStudent.addActionListener(e -> onAddStudent());
        btnRemoveStudent.addActionListener(e -> onRemoveStudent());
        btnImportStudents.addActionListener(e -> onImportStudents());

        btnAddAbsence.addActionListener(e -> onAddAbsence());
        btnUpdateDate.addActionListener(e -> onUpdateDate());
        btnDeleteAbsence.addActionListener(e -> onDeleteAbsence());
        btnShowDates.addActionListener(e -> onShowAbsenceDates());
    }

    public void setCourse(Course course) {
        this.course = course;
        // basligi guncelle
        ((JLabel) ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.NORTH))
                .setText("Course Detail: " + course.getName());
        refreshStudents();
        refreshAbsences();
    }

    private void refreshStudents() {
        studentListModel.clear();
        if (course == null) return;
        List<Student> students = service.getStudentsForCourse(course);
        for (Student s : students) {
            studentListModel.addElement(s);
        }
    }

    private void refreshAbsences() {
        absenceModel.setRowCount(0);
        if (course == null) return;
        List<AttendanceRecord> records = service.getAbsencesForCourse(course);
        for (AttendanceRecord r : records) {
            Student s = r.getStudent();
            int total = r.getCount();
            absenceModel.addRow(new Object[]{
                    r.getId(),
                    s.getStudentNumber(),
                    s.getName(),
                    r.getDate(),
                    total
            });
        }
    }

    private void onAddStudent() {
        if (course == null) return;
        String number = txtStudentNumber.getText().trim();
        String name = txtStudentName.getText().trim();
        if (number.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter student ID and name.");
            return;
        }
        service.addStudentToCourse(course, number, name);
        txtStudentNumber.setText("");
        txtStudentName.setText("");
        refreshStudents();
    }

    private void onRemoveStudent() {
        if (course == null) return;
        Student s = studentList.getSelectedValue();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Select a student to remove.");
            return;
        }
        service.removeStudentFromCourse(course, s);
        refreshStudents();
        refreshAbsences();
    }


    private void onImportStudents() {
        if (course == null) return;

        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        int added = 0;

        try {
            java.util.List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line == null) continue;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;

                // Başlık satırını atla
                String lower = trimmed.toLowerCase();
                if (lower.startsWith("student") || lower.startsWith("ogrenci") || lower.startsWith("id")) {
                    continue;
                }

                String[] parts = trimmed.split("[,;\t]");
                if (parts.length < 2) {
                    continue;
                }

                String number = parts[0].trim();
                String name = parts[1].trim();
                if (number.isEmpty() || name.isEmpty()) {
                    continue;
                }

                service.addStudentToCourse(course, number, name);
                added++;
            }

            refreshStudents();
            JOptionPane.showMessageDialog(this,
                    added + " students imported from file.\n" +
                    "Format: <studentNumber>,<name>  (one per line)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error while reading file: " + ex.getMessage());
        }
    }

    private void onShowAbsenceDates() {
        int sel = absenceTable.getSelectedRow();
        if (sel < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in absences table.");
            return;
        }

        int recordId;
        try {
            recordId = Integer.parseInt(absenceModel.getValueAt(sel, 0).toString());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid record id.");
            return;
        }

        AttendanceRecord rec = service.getAttendanceRecordById(recordId);
        if (rec == null) {
            JOptionPane.showMessageDialog(this, "Record not found.");
            return;
        }

        List<LocalDate> dates = rec.getDates();
        if (dates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No absence dates recorded for this student.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Absence dates for ")
          .append(rec.getStudent().getName())
          .append(" (").append(rec.getStudent().getStudentNumber()).append(")")
          .append(" in course ").append(rec.getCourse().getName())
          .append(":\n\n");

        for (LocalDate d : dates) {
            sb.append("- ").append(d.toString()).append("\n");
        }

        JOptionPane.showMessageDialog(this, sb.toString());
    }

    private void onAddAbsence() {
        if (course == null) return;
        Student s = studentList.getSelectedValue();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Select a student from the left list.");
            return;
        }
        try {
            LocalDate d = LocalDate.parse(txtDate.getText().trim());
            AttendanceRecord rec = service.addOrIncrementAbsence(course, s, d);
            refreshAbsences();

            int total = rec.getCount();
            String msg = "Student: " + s.getName() +
                    "\nID: " + s.getStudentNumber() +
                    "\nCourse: " + course.getName() +
                    "\nLast absence date: " + d +
                    "\nTotal absences: " + total +
                    "\nMax allowed: " + service.getMaxAbsence();
            JOptionPane.showMessageDialog(this, msg);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format.");
        }
    }

    private void onUpdateDate() {
        int sel = absenceTable.getSelectedRow();
        if (sel < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in absences table.");
            return;
        }
        try {
            int recordId = Integer.parseInt(absenceModel.getValueAt(sel, 0).toString());
            LocalDate newDate = LocalDate.parse(txtDate.getText().trim());
            service.updateAbsenceDate(recordId, newDate);
            refreshAbsences();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date.");
        }
    }

    private void onDeleteAbsence() {
        int sel = absenceTable.getSelectedRow();
        if (sel < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in absences table.");
            return;
        }
        int recordId = Integer.parseInt(absenceModel.getValueAt(sel, 0).toString());
        service.deleteAbsence(recordId);
        refreshAbsences();
    }
}
