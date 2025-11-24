package com.appusers.e;

import com.appusers.h.Association;
import java.time.Instant;
import java.util.UUID;

public final class HasAccountPassword extends Entity implements Association, Temporal {
    private final UserAccount account;
    private final UserAccountPassword password;
    private final Instant beginning;
    private final Instant ending;

    public HasAccountPassword(final UUID uuid, final UserAccount account, final UserAccountPassword password, final Instant beginning, final Instant ending) {
        super(uuid);
        this.account = account;
        this.password = password;
        this.beginning = beginning;
        this.ending = ending;
    }

    @Override
    public Association superType() { return this; }

    public UserAccount account() { return account; }
    public UserAccountPassword password() { return password; }

    @Override
    public Instant beginning() { return beginning; }

    @Override
    public Instant ending() { return ending; }
}
