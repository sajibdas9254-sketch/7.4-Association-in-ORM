package controller;

/**
 * Thrown by the controller with a message that can be shown to the user.
 */
public class ConverterException extends Exception {
    public ConverterException(String message) {
        super(message);
    }
}
