package com.appusers.e;

import com.appusers.h.Association;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.util.UUID;

@Entity
public final class HasAccountSession extends com.appusers.e.Entity implements Association, Temporal {
    @ManyToOne(optional = false)
    private UserAccount account;
    @ManyToOne(optional = false)
    private UserAccountSession session;
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected HasAccountSession() {
    }

    public HasAccountSession(final UUID uuid, final UserAccount account, final UserAccountSession session, final Instant beginning, final Instant ending) {
        super(uuid);
        this.account = account;
        this.session = session;
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Association superType() { return this; }

    public UserAccount account() { return account; }
    public UserAccountSession session() { return session; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}

