package werkzeug;

public interface IObserver<T> {
    // Wird aufgerufen, wenn das ISubject eine Zustandsänderung mitteilt
    void update(T data);
}
