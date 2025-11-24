package com.appusers.e;

import com.appusers.h.Association;
import java.time.Instant;
import java.util.UUID;

public final class HasFullName extends Entity implements Association, Temporal {
    private final PersonFullName name;
    private final RegisteredPerson person;
    private final Instant beginning;
    private final Instant ending;

    public HasFullName(final UUID uuid, final PersonFullName name, final RegisteredPerson person, final Instant beginning, final Instant ending) {
        super(uuid);
        this.name = name;
        this.person = person;
        this.beginning = beginning;
        this.ending = ending;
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
