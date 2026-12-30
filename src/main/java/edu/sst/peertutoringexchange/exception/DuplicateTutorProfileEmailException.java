package edu.sst.peertutoringexchange.exception;

public class DuplicateTutorProfileEmailException extends RuntimeException {

    public DuplicateTutorProfileEmailException(String message) {
        super(message);
    }
}
