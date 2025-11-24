package com.appusers.e;

import java.time.Instant;
import java.util.UUID;

import com.appusers.h.Association;

public final class HasAccountHandle extends Entity implements Association, Temporal {
    private final UserAccountHandle handle;
    private final UserAccount account;
    private final Instant beginning;
    private final Instant ending;

    public HasAccountHandle(final UUID uuid, final UserAccountHandle handle, final UserAccount account, final Instant beginning, final Instant ending) {
        super(uuid);
        this.handle = handle;
        this.account = account;
        this.beginning = beginning;
        this.ending = ending;
    }

    @Override
    public Association superType() {
        return this;
    }

    public UserAccountHandle handle() {
        return handle;
    }

    public UserAccount account() {
        return account;
    }

    @Override
    public Instant beginning() {
        return beginning;
    }

    @Override
    public Instant ending() {
        return ending;
    }
}
