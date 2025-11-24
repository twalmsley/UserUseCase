package com.appusers.e;

import com.appusers.h.Person;
import java.time.Instant;
import java.util.UUID;

public final class RegisteredPerson extends Entity implements Person, Temporal {
    private final Instant beginning;
    private final Instant ending;

    public RegisteredPerson(final UUID uuid, final Instant beginning, final Instant ending) {
        super(uuid);
        this.beginning = beginning;
        this.ending = ending;
    }

    @Override
    public Person superType() { return this; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
