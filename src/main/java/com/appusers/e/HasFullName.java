package com.appusers.e;

import com.appusers.h.Association;
import java.time.Instant;
import java.util.UUID;

public class HasFullName extends Entity implements Association, Temporal {
    private final PersonFullName name;
    private final RegisteredPerson person;
    private final Instant beginning;
    private final Instant ending;

    public HasFullName(UUID uuid, PersonFullName name, RegisteredPerson person, Instant beginning, Instant ending) {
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
