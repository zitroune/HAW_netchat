package werkzeug;

public interface ISubject<T> {
    void addObserver(IObserver<T> observer);
    void removeObserver(IObserver<T> observer);
    void notifyObservers(T data);
}
