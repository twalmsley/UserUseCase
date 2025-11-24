package com.appusers.e;

import java.time.Instant;
import java.util.UUID;

import com.appusers.h.Association;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public final class HasAccountPassword extends com.appusers.e.Entity implements Association, Temporal {
    @ManyToOne(optional = false)
    private UserAccount account;
    @ManyToOne(optional = false)
    private UserAccountPassword password;
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected HasAccountPassword() {
    }

    public HasAccountPassword(final UUID uuid, final UserAccount account, final UserAccountPassword password, final Instant beginning, final Instant ending) {
        super(uuid);
        this.account = account;
        this.password = password;
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Association superType() {
        return this;
    }

    public UserAccount account() {
        return account;
    }

    public UserAccountPassword password() {
        return password;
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
