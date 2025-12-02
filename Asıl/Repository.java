
import java.util.List;
import java.util.Optional;

public interface Repository<T extends Identifiable> {
    void add(T item);
    void remove(int id);
    Optional<T> findById(int id);
    List<T> findAll();
}
