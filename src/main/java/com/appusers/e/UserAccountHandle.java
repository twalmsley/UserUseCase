package com.appusers.e;

import com.appusers.h.Sign;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.util.UUID;

@Entity
public final class UserAccountHandle extends com.appusers.e.Entity implements Sign, StringValued {
    @Column(name = "`value`", nullable = false)
    private String value;

    protected UserAccountHandle() {
    }

    public UserAccountHandle(final UUID uuid, final String value) {
        super(uuid);
        this.value = value;
    }

    @Override
    public Sign superType() { return this; }

    @Override
    public String value() { return value; }
}
