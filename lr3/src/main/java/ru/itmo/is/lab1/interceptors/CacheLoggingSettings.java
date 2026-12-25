package ru.itmo.is.lab1.interceptors;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CacheLoggingSettings {

    private volatile boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}