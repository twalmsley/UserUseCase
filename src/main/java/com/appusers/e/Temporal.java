package com.appusers.e;

import java.time.Instant;

public interface Temporal {
    Instant FAR_FUTURE = Instant.parse("9999-12-31T23:59:59.999999Z");

    Instant beginning();

    Instant ending();
}
