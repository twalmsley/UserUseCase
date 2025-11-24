package com.appusers.e;

import com.appusers.h.Association;
import java.time.Instant;
import java.util.UUID;

public final class PersonAccount extends Entity implements Association, Temporal {
    private final RegisteredPerson owner;
    private final UserAccount owns;
    private final Instant beginning;
    private final Instant ending;

    public PersonAccount(final UUID uuid, final RegisteredPerson owner, final UserAccount owns, final Instant beginning, final Instant ending) {
        super(uuid);
        this.owner = owner;
        this.owns = owns;
        this.beginning = beginning;
        this.ending = ending;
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
