package br.com.grainmanager.commons.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String resource, Object id) {
        super(resource + " com ID '" + id + "' não encontrado.");
    }
}
