package material;

public class User implements IUser {
    private final String username;

    public User(String username) {
        this.username = username;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
