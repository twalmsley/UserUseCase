package com.appusers.e;

import java.util.UUID;

import com.appusers.h.Sign;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public final class UserAccountHandle extends com.appusers.e.Entity implements Sign, StringValued {
    @Column(name = "`value`", nullable = false)
    private String value;

    protected UserAccountHandle() {
    }

    public UserAccountHandle(final UUID uuid, final String value) {
        super(uuid);
        if (value == null || value.length() < 6) {
            throw new IllegalArgumentException("Account handle must be at least 6 characters");
        }
        this.value = value;
    }

    @Override
    public Sign superType() {
        return this;
    }

    @Override
    public String value() {
        return value;
    }
}
