package br.com.grainmanager.auth.domain;

public interface AuthPrincipal {
    String getSubject();
    Role getRole();
}
