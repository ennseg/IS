package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.concurrent.atomic.AtomicBoolean;

@ApplicationScoped
public class ImportFailureSettings {

    private final AtomicBoolean failNextImport = new AtomicBoolean(false);

    public void enable() {
        failNextImport.set(true);
    }

    public void disable() {
        failNextImport.set(false);
    }

    public boolean isEnabled() {
        return failNextImport.get();
    }

    public boolean consumeFailure() {
        return failNextImport.getAndSet(false);
    }
}