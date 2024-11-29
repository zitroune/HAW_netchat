package werkzeug;

public interface Subject<T> {
    // Fügt einen neuen Observer hinzu
    void addObserver(Observer<T> observer);

    // Entfernt einen bestehenden Observer
    void removeObserver(Observer<T> observer);

    // Benachrichtigt alle registrierten Observer
    void notifyObservers(T data);
}
