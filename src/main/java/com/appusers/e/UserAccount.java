package com.appusers.e;

import com.appusers.h.SociallyConstructedObject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.Instant;
import java.util.UUID;

@Entity
public final class UserAccount extends com.appusers.e.Entity implements SociallyConstructedObject, Temporal {
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected UserAccount() {
    }

    public UserAccount(final UUID uuid, final Instant beginning, final Instant ending) {
        super(uuid);
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public SociallyConstructedObject superType() { return this; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
