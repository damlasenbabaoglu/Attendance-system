
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

// generic method + lambda kullanim ornegi
public class SearchUtils {

    public static <T> List<T> filter(List<T> source, Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        for (T item : source) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }
}
