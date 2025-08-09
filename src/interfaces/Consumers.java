package interfaces;

public class Consumers {
    public interface C0 {
        void accept();
    }

    public interface C1<T> {
        void accept(T t);
    }

    public interface C2<T, U> {
        void accept(T t, U u);
    }

    public interface C3<T, U, V> {
        void accept(T t, U u, V v);
    }

    public interface C4<T, U, V, W> {
        void accept(T t, U u, V v, W w);
    }
}
