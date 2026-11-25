package software.ulpgc.katas.architecture;

public class PersonStoreException extends RuntimeException {
    public PersonStoreException(String message) {
        super(message);
    }

    public PersonStoreException(String message, Throwable cause) {
        super(message, cause);
    }
}