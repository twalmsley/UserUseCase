package com.appusers.e;

import com.appusers.h.Activity;
import java.time.Instant;
import java.util.UUID;

public class UserAccountSession extends Entity implements Activity, Temporal {
    private final Instant beginning;
    private final Instant ending;

    public UserAccountSession(UUID uuid, Instant beginning, Instant ending) {
        super(uuid);
        this.beginning = beginning;
        this.ending = ending;
    }

    @Override
    public Activity superType() { return this; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
