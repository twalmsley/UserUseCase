package com.appusers.e;

import java.util.UUID;

import com.appusers.h.HQDMObject;

/**
 * Represents the universal morphism 'uuid' for all e in E.
 * Also satisfies the morphism 'super' via superType().
 */
public abstract class Entity implements HQDMObject {
    private final UUID uuid;

    public Entity(final UUID uuid) {
        this.uuid = uuid;
    }

    // Morphism: uuid(e) -> UUID
    public UUID uuid() {
        return this.uuid;
    }

    // Morphism: super(e) -> H
    // Returns the specific H interface this class implements.
    public abstract HQDMObject superType();
}
