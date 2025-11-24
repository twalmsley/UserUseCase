package com.appusers.e;

import com.appusers.h.Activity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.Instant;
import java.util.UUID;

@Entity
public final class UserAccountSession extends com.appusers.e.Entity implements Activity, Temporal {
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected UserAccountSession() {
    }

    public UserAccountSession(final UUID uuid, final Instant beginning, final Instant ending) {
        super(uuid);
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Activity superType() { return this; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
