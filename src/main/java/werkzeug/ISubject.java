package werkzeug;

public interface ISubject<T> {
    // Fügt einen neuen IObserver hinzu
    void addObserver(IObserver<T> IObserver);

    // Entfernt einen bestehenden IObserver
    void removeObserver(IObserver<T> IObserver);

    // Benachrichtigt alle registrierten IObserver
    void notifyObservers(T data);
}
