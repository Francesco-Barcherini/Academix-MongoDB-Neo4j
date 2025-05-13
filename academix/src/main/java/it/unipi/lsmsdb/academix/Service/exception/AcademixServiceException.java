package it.unipi.lsmsdb.academix.Service.exception;

public class AcademixServiceException extends Exception {
    public AcademixServiceException(String message) {
        super(message);
    }

    public AcademixServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
