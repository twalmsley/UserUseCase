package com.appusers.e;

import com.appusers.h.Association;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.util.UUID;

@Entity
public final class PersonAccount extends com.appusers.e.Entity implements Association, Temporal {
    @ManyToOne(optional = false)
    private RegisteredPerson owner;
    @ManyToOne(optional = false)
    private UserAccount owns;
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected PersonAccount() {
    }

    public PersonAccount(final UUID uuid, final RegisteredPerson owner, final UserAccount owns, final Instant beginning, final Instant ending) {
        super(uuid);
        this.owner = owner;
        this.owns = owns;
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Association superType() { return this; }

    public RegisteredPerson owner() { return owner; }
    public UserAccount owns() { return owns; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
