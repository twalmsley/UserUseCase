package com.appusers.e;

import com.appusers.h.Sign;
import java.time.Instant;
import java.util.UUID;

public class UserAccountPassword extends Entity implements Sign, StringValued, Temporal {
    private final String value;
    private final Instant beginning;
    private final Instant ending;

    public UserAccountPassword(UUID uuid, String value, Instant beginning, Instant ending) {
        super(uuid);
        this.value = value;
        this.beginning = beginning;
        this.ending = ending;
    }

    @Override
    public Sign superType() { return this; }

    @Override
    public String value() { return value; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
