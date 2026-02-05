package train;

public class Pairs<T, U> {
    public final T first;
    public final U second;

    public Pairs(T first, U second) {
        this.first = first;
        this.second = second;
    }

    public static <T, U> Pairs<T, U> of(T first, U second) {
        return new Pairs<>(first, second);
    }

    public String toString() {
        return "(" + first + ", " + second + ")";
    }

    public boolean equals(Object o) {
        if (!(o instanceof Pairs)) return false;
        Pairs<?, ?> other = (Pairs<?, ?>) o;
        return (first == null ? other.first == null : first.equals(other.first)) &&
               (second == null ? other.second == null : second.equals(other.second));
    }

    public T getFirst() {
        return first;
    }
    
    public U getSecond() {
        return second;
    }

    
}
