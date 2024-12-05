package werkzeug;

public interface IObserver<T> {
    // Wird aufgerufen, wenn das Subject eine Zustandsänderung mitteilt
    void update(T data);
}
