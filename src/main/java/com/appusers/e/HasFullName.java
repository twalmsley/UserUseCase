package com.appusers.e;

import com.appusers.h.Association;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.util.UUID;

@Entity
public final class HasFullName extends com.appusers.e.Entity implements Association, Temporal {
    @ManyToOne(optional = false)
    private PersonFullName name;
    @ManyToOne(optional = false)
    private RegisteredPerson person;
    @Column(nullable = false)
    private Instant beginning;
    @Column(nullable = false)
    private Instant ending;

    protected HasFullName() {
    }

    public HasFullName(final UUID uuid, final PersonFullName name, final RegisteredPerson person, final Instant beginning, final Instant ending) {
        super(uuid);
        this.name = name;
        this.person = person;
        this.beginning = beginning;
        this.ending = (ending == null) ? Temporal.FAR_FUTURE : ending;
    }

    @Override
    public Association superType() { return this; }

    public PersonFullName name() { return name; }
    public RegisteredPerson person() { return person; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
