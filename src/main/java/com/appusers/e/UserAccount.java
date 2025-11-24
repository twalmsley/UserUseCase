package com.appusers.e;

import com.appusers.h.SociallyConstructedObject;
import java.time.Instant;
import java.util.UUID;

public final class UserAccount extends Entity implements SociallyConstructedObject, Temporal {
    private final Instant beginning;
    private final Instant ending;

    public UserAccount(final UUID uuid, final Instant beginning, final Instant ending) {
        super(uuid);
        this.beginning = beginning;
        this.ending = ending;
    }

    @Override
    public SociallyConstructedObject superType() { return this; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
