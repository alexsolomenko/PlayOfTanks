package interfaces;

public class Functions {
    public interface F1<T> {
        T get();
    }

    public interface F2<T, V> {
        T get(V v);
    }
}
