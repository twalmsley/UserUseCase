package com.appusers.e;

import java.util.UUID;

import com.appusers.h.Sign;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public final class PersonFullName extends com.appusers.e.Entity implements Sign, StringValued {
    @Column(name = "`value`", nullable = false)
    private String value;

    protected PersonFullName() {
    }

    public PersonFullName(final UUID uuid, final String value) {
        super(uuid);
        if (value == null || value.length() < 5) {
            throw new IllegalArgumentException("Person full name must be at least 5 characters");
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
