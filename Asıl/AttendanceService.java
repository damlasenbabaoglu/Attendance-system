
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AttendanceService {

    private Repository<Student> studentRepo;
    private Repository<Course> courseRepo;
    private Repository<AttendanceRecord> attendanceRepo;

    private AtomicInteger studentIdGen = new AtomicInteger(1);
    private AtomicInteger courseIdGen = new AtomicInteger(1);
    private AtomicInteger recordIdGen = new AtomicInteger(1);

    // her dersin kendi ogrenci listesi olsun
    private Map<Integer, Set<Integer>> courseStudents = new HashMap<>();

    private static final int MAX_ABSENCE = 3;

    public AttendanceService(Repository<Student> studentRepo,
                             Repository<Course> courseRepo,
                             Repository<AttendanceRecord> attendanceRepo) {
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
        this.attendanceRepo = attendanceRepo;
    }

    // Ders islemleri
    public Course addCourse(String name) {
        int id = courseIdGen.getAndIncrement();
        Course c = new Course(id, name);
        courseRepo.add(c);
        courseStudents.put(id, new HashSet<>());
        return c;
    }

    public List<Course> getAllCourses() {
        return courseRepo.findAll();
    }

    // Ogrenci islemleri (her ders icinde)
    public Student addStudentToCourse(Course course, String studentNumber, String name) {
        // onceden var mi diye studentNumber'a gore bak
        List<Student> allStudents = studentRepo.findAll();
        List<Student> filtered = SearchUtils.filter(allStudents, s -> s.getStudentNumber().equals(studentNumber));
        Student s;
        if (!filtered.isEmpty()) {
            s = filtered.get(0);
        } else {
            int id = studentIdGen.getAndIncrement();
            s = new Student(id, name, studentNumber);
            studentRepo.add(s);
        }
        courseStudents.computeIfAbsent(course.getId(), k -> new HashSet<>()).add(s.getId());
        return s;
    }

    public void removeStudentFromCourse(Course course, Student s) {
        Set<Integer> set = courseStudents.get(course.getId());
        if (set != null) {
            set.remove(s.getId());
        }
        // bu ogrencinin bu dersteki devamsizlik kaydini da sil
        List<AttendanceRecord> all = attendanceRepo.findAll();
        for (AttendanceRecord r : new ArrayList<>(all)) {
            if (r.getCourse().getId() == course.getId() && r.getStudent().getId() == s.getId()) {
                attendanceRepo.remove(r.getId());
            }
        }
    }

    public List<Student> getStudentsForCourse(Course course) {
        Set<Integer> ids = courseStudents.get(course.getId());
        List<Student> all = studentRepo.findAll();
        List<Student> result = new ArrayList<>();
        if (ids == null) return result;
        for (Student s : all) {
            if (ids.contains(s.getId())) {
                result.add(s);
            }
        }
        return result;
    }

    // Devamsizlik islemleri
    // Her ogrenci+ders icin TEK kayit var; count her defasinda artar, date son devamsizlik gunu
    public AttendanceRecord addOrIncrementAbsence(Course course, Student student, LocalDate date) {
        AttendanceRecord existing = findRecordFor(course, student);
        if (existing != null) {
            existing.setCount(existing.getCount() + 1);
            existing.addDate(date);
            return existing;
        }
        int id = recordIdGen.getAndIncrement();
        AttendanceRecord r = new AttendanceRecord(id, student, course, date, 1);
        attendanceRepo.add(r);
        return r;
    }


    public AttendanceRecord getAttendanceRecordById(int id) {
        Optional<AttendanceRecord> opt = attendanceRepo.findById(id);
        return opt.orElse(null);
    }

    private AttendanceRecord findRecordFor(Course course, Student student) {
        List<AttendanceRecord> all = attendanceRepo.findAll();
        for (AttendanceRecord r : all) {
            if (r.getCourse().getId() == course.getId() &&
                r.getStudent().getId() == student.getId()) {
                return r;
            }
        }
        return null;
    }

    public void updateAbsenceDate(int recordId, LocalDate newDate) {
        Optional<AttendanceRecord> opt = attendanceRepo.findById(recordId);
        if (opt.isPresent()) {
            AttendanceRecord r = opt.get();
            r.setDate(newDate);
        }
    }

    public void deleteAbsence(int recordId) {
        attendanceRepo.remove(recordId);
    }

    public List<AttendanceRecord> getAbsencesForCourse(Course course) {
        List<AttendanceRecord> all = attendanceRepo.findAll();
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord r : all) {
            if (r.getCourse().getId() == course.getId()) {
                result.add(r);
            }
        }
        // tarih sirasi
        result.sort(Comparator.comparing(AttendanceRecord::getDate));
        return result;
    }

    public int getAbsenceCountForStudentInCourse(Course course, Student s) {
        AttendanceRecord r = findRecordFor(course, s);
        if (r == null) return 0;
        return r.getCount();
    }

    public int getMaxAbsence() {
        return MAX_ABSENCE;
    }
}
