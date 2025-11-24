package com.appusers.e;

import com.appusers.h.Sign;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.Instant;
import java.util.UUID;

@Entity
public final class UserAccountPassword extends com.appusers.e.Entity implements Sign, StringValued, Temporal {
    @Column(name = "`value`", nullable = false)
    private String value;
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected UserAccountPassword() {
    }

    public UserAccountPassword(final UUID uuid, final String value, final Instant beginning, final Instant ending) {
        super(uuid);
        this.value = value;
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Sign superType() { return this; }

    @Override
    public String value() { return value; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
