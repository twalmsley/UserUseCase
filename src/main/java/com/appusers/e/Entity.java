package com.appusers.e;

import java.util.UUID;

import com.appusers.h.HQDMObject;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Represents the universal morphism 'uuid' for all e in E.
 * Also satisfies the morphism 'super' via superType().
 */
@MappedSuperclass
public abstract class Entity implements HQDMObject {
    @Id
    private UUID uuid;

    protected Entity() {
    }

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
