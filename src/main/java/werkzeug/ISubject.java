package werkzeug;

public interface ISubject<T> {
    // Fügt einen neuen Observer hinzu
    void addObserver(IObserver<T> IObserver);

    // Entfernt einen bestehenden Observer
    void removeObserver(IObserver<T> IObserver);

    // Benachrichtigt alle registrierten Observer
    void notifyObservers(T data);
}
