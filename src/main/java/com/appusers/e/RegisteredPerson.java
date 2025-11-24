package com.appusers.e;

import com.appusers.h.Person;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.time.Instant;
import java.util.UUID;

@Entity
public final class RegisteredPerson extends com.appusers.e.Entity implements Person, Temporal {
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected RegisteredPerson() {
    }

    public RegisteredPerson(final UUID uuid, final Instant beginning, final Instant ending) {
        super(uuid);
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Person superType() { return this; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
