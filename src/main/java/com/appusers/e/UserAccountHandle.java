package com.appusers.e;

import com.appusers.h.Sign;
import java.util.UUID;

public final class UserAccountHandle extends Entity implements Sign, StringValued {
    private final String value;

    public UserAccountHandle(final UUID uuid, final String value) {
        super(uuid);
        this.value = value;
    }

    @Override
    public Sign superType() { return this; }

    @Override
    public String value() { return value; }
}
