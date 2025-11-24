package com.appusers.e;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JpaMappingTest {

    private EntityManagerFactory emf;
    private EntityManager em;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("test-pu");
        em = emf.createEntityManager();
        em.getTransaction().begin();
    }

    @AfterEach
    void tearDown() {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        em.close();
        emf.close();
    }

    @Test
    void testRegisteredPersonPersistence() {
        UUID uuid = UUID.randomUUID();
        Instant now = Instant.now();
        RegisteredPerson person = new RegisteredPerson(uuid, now, now.plusSeconds(3600));
        
        em.persist(person);
        em.flush();
        em.clear();
        
        RegisteredPerson loaded = em.find(RegisteredPerson.class, uuid);
        assertNotNull(loaded);
        assertEquals(uuid, loaded.uuid());
        assertEquals(now, loaded.beginning());
    }

    @Test
    void testUserAccountPersistence() {
        UUID uuid = UUID.randomUUID();
        Instant now = Instant.now();
        UserAccount account = new UserAccount(uuid, now, now.plusSeconds(3600));
        
        em.persist(account);
        em.flush();
        em.clear();
        
        UserAccount loaded = em.find(UserAccount.class, uuid);
        assertNotNull(loaded);
        assertEquals(uuid, loaded.uuid());
    }

    @Test
    void testPersonAccountRelationship() {
        Instant now = Instant.now();
        RegisteredPerson person = new RegisteredPerson(UUID.randomUUID(), now, null);
        UserAccount account = new UserAccount(UUID.randomUUID(), now, null);
        
        em.persist(person);
        em.persist(account);
        
        UUID relationUuid = UUID.randomUUID();
        PersonAccount relation = new PersonAccount(relationUuid, person, account, now, null);
        
        em.persist(relation);
        em.flush();
        em.clear();
        
        PersonAccount loaded = em.find(PersonAccount.class, relationUuid);
        assertNotNull(loaded);
        assertNotNull(loaded.owner());
        assertNotNull(loaded.owns());
        assertEquals(person.uuid(), loaded.owner().uuid());
        assertEquals(account.uuid(), loaded.owns().uuid());
    }

    @Test
    void testHasFullNameRelationship() {
        Instant now = Instant.now();
        RegisteredPerson person = new RegisteredPerson(UUID.randomUUID(), now, null);
        PersonFullName fullName = new PersonFullName(UUID.randomUUID(), "John Doe");
        
        em.persist(person);
        em.persist(fullName);
        
        UUID relationUuid = UUID.randomUUID();
        HasFullName hasName = new HasFullName(relationUuid, fullName, person, now, null);
        
        em.persist(hasName);
        em.flush();
        em.clear();
        
        HasFullName loaded = em.find(HasFullName.class, relationUuid);
        assertNotNull(loaded);
        assertEquals("John Doe", loaded.name().value());
        assertEquals(person.uuid(), loaded.person().uuid());
    }

    @Test
    void testUserAccountHandleRelationship() {
        Instant now = Instant.now();
        UserAccount account = new UserAccount(UUID.randomUUID(), now, null);
        UserAccountHandle handle = new UserAccountHandle(UUID.randomUUID(), "jdoe");
        
        em.persist(account);
        em.persist(handle);
        
        UUID relationUuid = UUID.randomUUID();
        HasAccountHandle hasHandle = new HasAccountHandle(relationUuid, handle, account, now, null);
        
        em.persist(hasHandle);
        em.flush();
        em.clear();
        
        HasAccountHandle loaded = em.find(HasAccountHandle.class, relationUuid);
        assertNotNull(loaded);
        assertEquals("jdoe", loaded.handle().value());
        assertEquals(account.uuid(), loaded.account().uuid());
    }
}
