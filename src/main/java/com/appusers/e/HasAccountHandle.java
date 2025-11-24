package com.appusers.e;

import java.time.Instant;
import java.util.UUID;

import com.appusers.h.Association;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public final class HasAccountHandle extends com.appusers.e.Entity implements Association, Temporal {
    @ManyToOne(optional = false)
    private UserAccountHandle handle;
    @ManyToOne(optional = false)
    private UserAccount account;
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected HasAccountHandle() {
    }

    public HasAccountHandle(final UUID uuid, final UserAccountHandle handle, final UserAccount account, final Instant beginning, final Instant ending) {
        super(uuid);
        this.handle = handle;
        this.account = account;
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Association superType() {
        return this;
    }

    public UserAccountHandle handle() {
        return handle;
    }

    public UserAccount account() {
        return account;
    }

    @Override
    public Instant beginning() {
        return beginning;
    }

    @Override
    public Instant ending() {
        return ending;
    }
}
