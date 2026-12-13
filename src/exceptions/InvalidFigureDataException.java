package exceptions;

public class InvalidFigureDataException extends Exception {
    public InvalidFigureDataException(String message) {
        super(message);
    }

    public InvalidFigureDataException(String message, Throwable cause) {
        super(message, cause);
    }
}