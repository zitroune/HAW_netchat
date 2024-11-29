package werkzeug;

public interface Observer<T> {
    // Wird aufgerufen, wenn das Subject eine Zustandsänderung mitteilt
    void update(T data);
}
