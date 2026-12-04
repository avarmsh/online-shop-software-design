package org.example.model.exception;

/** The requested item does not exist. */
public class NotFoundException extends DomainException {

    public NotFoundException(String entity, String id) {
        super(entity + " '" + id + "' was not found");
    }
}
