package com.dweax.common.event;

/** Kafka topic names shared between producing and consuming services. */
public final class Topics {

    /** Emitted by auth-service, consumed by user-service to upsert the user. */
    public static final String USER_SIGNUP = "user-signup";

    /** Emitted by user-service, consumed by search-service to index the activity. */
    public static final String USER_ACTIVITY = "user-activity";

    private Topics() {
    }
}
