package interfaces;

public interface UserOperations {

    boolean validateUsername(String username);

    boolean validateEmail(String email);

    boolean authenticate(String username, String password);
}