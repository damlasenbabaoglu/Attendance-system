
import java.util.*;

public class InMemoryRepository<T extends Identifiable> implements Repository<T> {

    private Map<Integer, T> map = new HashMap<>();

    @Override
    public void add(T item) {
        map.put(item.getId(), item);
    }

    @Override
    public void remove(int id) {
        map.remove(id);
    }

    @Override
    public Optional<T> findById(int id) {
        return Optional.ofNullable(map.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(map.values());
    }
}
