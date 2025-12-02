import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AttendanceRecord implements Identifiable {

    private int id;
    private Student student;
    private Course course;

    // Tüm devamsızlık tarihleri
    private List<LocalDate> dates = new ArrayList<>();

    // Bu derste toplam devamsızlık sayısı
    private int count;

    public AttendanceRecord(int id, Student student, Course course, LocalDate date, int count) {
        this.id = id;
        this.student = student;
        this.course = course;
        if (date != null) {
            this.dates.add(date);
        }
        this.count = count;
    }

    @Override
    public int getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    /**
     * Eski koda uyumluluk için: SON devamsızlık tarihini döner.
     */
    public LocalDate getDate() {
        if (dates.isEmpty()) {
            return null;
        }
        return dates.get(dates.size() - 1);
    }

    /**
     * Eski koda uyumluluk için: son devamsızlık tarihini değiştirir.
     */
    public void setDate(LocalDate d) {
        if (d == null) return;
        if (dates.isEmpty()) {
            dates.add(d);
        } else {
            dates.set(dates.size() - 1, d);
        }
    }

    public int getCount() {
        return count;
    }

    public void setCount(int c) {
        this.count = c;
    }

    // Yeni metodlar

    /**
     * Bu kayıttaki TÜM devamsızlık tarihlerini döner (tarih listesi).
     */
    public List<LocalDate> getDates() {
        return Collections.unmodifiableList(dates);
    }

    /**
     * Yeni bir devamsızlık tarihi ekler.
     */
    public void addDate(LocalDate d) {
        if (d != null) {
            dates.add(d);
        }
    }
}
