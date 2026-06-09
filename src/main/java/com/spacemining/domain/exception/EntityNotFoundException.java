package com.spacemining.domain.exception;
public class EntityNotFoundException extends DomainException {
    public EntityNotFoundException(String entity, String id) {
        super("%s not found with id: %s".formatted(entity, id));
    }
}
