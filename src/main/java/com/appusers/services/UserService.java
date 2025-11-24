package com.appusers.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import com.appusers.e.HasAccountHandle;
import com.appusers.e.HasAccountPassword;
import com.appusers.e.HasAccountRole;
import com.appusers.e.HasAccountSession;
import com.appusers.e.HasFullName;
import com.appusers.e.PersonAccount;
import com.appusers.e.PersonFullName;
import com.appusers.e.RegisteredPerson;
import com.appusers.e.UserAccount;
import com.appusers.e.UserAccountHandle;
import com.appusers.e.UserAccountPassword;
import com.appusers.e.UserAccountRole;
import com.appusers.e.UserAccountSession;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

public class UserService {
    private final EntityManager em;

    public UserService(EntityManager em) {
        this.em = em;
    }

    // Use Case 1: Create Initial Admin User
    public UserAccount createInitialAdminUser(String fullName, LocalDate dob, String handle, String password) {
        validateAge(dob);
        validateHandleUnique(handle);
        validatePasswordSecure(password);

        Instant now = Instant.now();
        Instant dobInstant = dob.atStartOfDay(ZoneId.systemDefault()).toInstant();

        em.getTransaction().begin();
        try {
            // 1. Register Person
            RegisteredPerson person = new RegisteredPerson(UUID.randomUUID(), dobInstant, null);
            em.persist(person);

            PersonFullName pfn = new PersonFullName(UUID.randomUUID(), fullName);
            em.persist(pfn);

            HasFullName hfn = new HasFullName(UUID.randomUUID(), pfn, person, now, null);
            em.persist(hfn);

            // 2. Create User Account
            UserAccount account = new UserAccount(UUID.randomUUID(), now, null);
            em.persist(account);

            UserAccountHandle uah = new UserAccountHandle(UUID.randomUUID(), handle);
            em.persist(uah);

            HasAccountHandle hah = new HasAccountHandle(UUID.randomUUID(), uah, account, now, null);
            em.persist(hah);

            UserAccountPassword uap = new UserAccountPassword(UUID.randomUUID(), password, now, null);
            em.persist(uap);

            HasAccountPassword hap = new HasAccountPassword(UUID.randomUUID(), account, uap, now, null);
            em.persist(hap);

            PersonAccount pa = new PersonAccount(UUID.randomUUID(), person, account, now, null);
            em.persist(pa);

            // Assign Admin Role
            UserAccountRole role = new UserAccountRole(UUID.randomUUID(), "ADMIN", now, null);
            em.persist(role);

            HasAccountRole har = new HasAccountRole(UUID.randomUUID(), account, role, now, null);
            em.persist(har);

            em.getTransaction().commit();
            return account;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    // Use Case 2: Register New User
    public UserAccount registerNewUser(UserAccount adminAccount, String fullName, LocalDate dob, String handle, String password) {
        verifyIsAdmin(adminAccount);
        validateFullNameUnique(fullName);
        validateAge(dob);
        validateHandleUnique(handle);
        validatePasswordSecure(password);

        Instant now = Instant.now();
        Instant dobInstant = dob.atStartOfDay(ZoneId.systemDefault()).toInstant();

        em.getTransaction().begin();
        try {
            RegisteredPerson person = new RegisteredPerson(UUID.randomUUID(), dobInstant, null);
            em.persist(person);

            PersonFullName pfn = new PersonFullName(UUID.randomUUID(), fullName);
            em.persist(pfn);

            HasFullName hfn = new HasFullName(UUID.randomUUID(), pfn, person, now, null);
            em.persist(hfn);

            UserAccount account = new UserAccount(UUID.randomUUID(), now, null);
            em.persist(account);

            UserAccountHandle uah = new UserAccountHandle(UUID.randomUUID(), handle);
            em.persist(uah);

            HasAccountHandle hah = new HasAccountHandle(UUID.randomUUID(), uah, account, now, null);
            em.persist(hah);

            UserAccountPassword uap = new UserAccountPassword(UUID.randomUUID(), password, now, null);
            em.persist(uap);

            HasAccountPassword hap = new HasAccountPassword(UUID.randomUUID(), account, uap, now, null);
            em.persist(hap);

            PersonAccount pa = new PersonAccount(UUID.randomUUID(), person, account, now, null);
            em.persist(pa);

            // Assign User Role (default)
            UserAccountRole role = new UserAccountRole(UUID.randomUUID(), "USER", now, null);
            em.persist(role);

            HasAccountRole har = new HasAccountRole(UUID.randomUUID(), account, role, now, null);
            em.persist(har);

            em.getTransaction().commit();
            return account;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    // Use Case 3: Change PersonFullName
    public void changePersonFullName(UserAccount adminAccount, RegisteredPerson person, String newName) {
        verifyIsAdmin(adminAccount);
        validateFullNameUnique(newName);

        Instant now = Instant.now();

        em.getTransaction().begin();
        try {
            // Deprecate old name
            TypedQuery<HasFullName> query = em.createQuery(
                "SELECT h FROM HasFullName h WHERE h.person = :person AND h.ending IS NULL", HasFullName.class);
            query.setParameter("person", person);
            List<HasFullName> oldNames = query.getResultList();

            for (HasFullName h : oldNames) {
                em.createQuery("UPDATE HasFullName h SET h.ending = :now WHERE h.uuid = :uuid")
                    .setParameter("now", now)
                    .setParameter("uuid", h.uuid())
                    .executeUpdate();
            }

            PersonFullName pfn = new PersonFullName(UUID.randomUUID(), newName);
            em.persist(pfn);

            HasFullName hfn = new HasFullName(UUID.randomUUID(), pfn, person, now, null);
            em.persist(hfn);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public List<RegisteredPerson> findPersons(String searchTerm) {
        return em.createQuery(
            "SELECT h.person FROM HasFullName h WHERE h.name.value LIKE :term AND h.ending IS NULL", RegisteredPerson.class)
            .setParameter("term", "%" + searchTerm + "%")
            .getResultList();
    }

    // Use Case 4: Change Account Handle
    public void changeAccountHandle(UserAccount adminAccount, UserAccount targetAccount, String newHandle) {
        verifyIsAdmin(adminAccount);
        validateHandleUnique(newHandle);

        Instant now = Instant.now();

        em.getTransaction().begin();
        try {
            // Deprecate old
            TypedQuery<HasAccountHandle> query = em.createQuery(
                "SELECT h FROM HasAccountHandle h WHERE h.account = :account AND h.ending IS NULL", HasAccountHandle.class);
            query.setParameter("account", targetAccount);
            List<HasAccountHandle> oldHandles = query.getResultList();

            for (HasAccountHandle h : oldHandles) {
                em.createQuery("UPDATE HasAccountHandle h SET h.ending = :now WHERE h.uuid = :uuid")
                    .setParameter("now", now)
                    .setParameter("uuid", h.uuid())
                    .executeUpdate();
            }

            UserAccountHandle uah = new UserAccountHandle(UUID.randomUUID(), newHandle);
            em.persist(uah);

            HasAccountHandle hah = new HasAccountHandle(UUID.randomUUID(), uah, targetAccount, now, null);
            em.persist(hah);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public List<UserAccount> findUserAccounts(String searchTerm) {
        return em.createQuery(
            "SELECT h.account FROM HasAccountHandle h WHERE h.handle.value LIKE :term AND h.ending IS NULL", UserAccount.class)
            .setParameter("term", "%" + searchTerm + "%")
            .getResultList();
    }

    // Use Case 5: Change Account Password
    public void changeAccountPassword(UserAccount userAccount, String newPassword) {
        validatePasswordSecure(newPassword);

        Instant now = Instant.now();

        em.getTransaction().begin();
        try {
            // Deprecate old
            TypedQuery<HasAccountPassword> query = em.createQuery(
                "SELECT h FROM HasAccountPassword h WHERE h.account = :account AND h.ending IS NULL", HasAccountPassword.class);
            query.setParameter("account", userAccount);
            List<HasAccountPassword> oldPwds = query.getResultList();

            for (HasAccountPassword h : oldPwds) {
                em.createQuery("UPDATE HasAccountPassword h SET h.ending = :now WHERE h.uuid = :uuid")
                    .setParameter("now", now)
                    .setParameter("uuid", h.uuid())
                    .executeUpdate();
            }

            // Log user out (close sessions)
            TypedQuery<HasAccountSession> sessionQuery = em.createQuery(
                "SELECT h FROM HasAccountSession h WHERE h.account = :account AND h.ending IS NULL", HasAccountSession.class);
            sessionQuery.setParameter("account", userAccount);
            List<HasAccountSession> activeSessions = sessionQuery.getResultList();

            for (HasAccountSession h : activeSessions) {
                // End the association
                em.createQuery("UPDATE HasAccountSession h SET h.ending = :now WHERE h.uuid = :uuid")
                    .setParameter("now", now)
                    .setParameter("uuid", h.uuid())
                    .executeUpdate();

                // End the session activity itself
                em.createQuery("UPDATE UserAccountSession s SET s.ending = :now WHERE s.uuid = :uuid")
                    .setParameter("now", now)
                    .setParameter("uuid", h.session().uuid())
                    .executeUpdate();
            }

            UserAccountPassword uap = new UserAccountPassword(UUID.randomUUID(), newPassword, now, null);
            em.persist(uap);

            HasAccountPassword hap = new HasAccountPassword(UUID.randomUUID(), userAccount, uap, now, null);
            em.persist(hap);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    // Use Case 6: Login
    public UserAccountSession login(String handle, String password) {
        TypedQuery<UserAccount> query = em.createQuery(
            "SELECT h.account FROM HasAccountHandle h " +
                "WHERE h.handle.value = :handle AND h.ending IS NULL",
            UserAccount.class);
        query.setParameter("handle", handle);

        UserAccount account;
        try {
            account = query.getSingleResult();
        } catch (NoResultException e) {
            throw new IllegalArgumentException("Invalid handle or password");
        }

        TypedQuery<String> pwdQuery = em.createQuery(
            "SELECT h.password.value FROM HasAccountPassword h " +
                "WHERE h.account = :account AND h.ending IS NULL",
            String.class);
        pwdQuery.setParameter("account", account);

        try {
            String currentPassword = pwdQuery.getSingleResult();
            if (!currentPassword.equals(password)) {
                throw new IllegalArgumentException("Invalid handle or password");
            }
        } catch (NoResultException e) {
            throw new IllegalArgumentException("Invalid handle or password");
        }

        // Login successful, create session
        Instant now = Instant.now();
        em.getTransaction().begin();
        UserAccountSession session = new UserAccountSession(UUID.randomUUID(), now, null);
        em.persist(session);

        HasAccountSession hasSession = new HasAccountSession(UUID.randomUUID(), account, session, now, null);
        em.persist(hasSession);

        em.getTransaction().commit();
        return session;
    }

    // Helpers
    private void validateAge(LocalDate dob) {
        if (ChronoUnit.YEARS.between(dob, LocalDate.now()) < 18) {
            throw new IllegalArgumentException("User must be at least 18 years old");
        }
    }

    private void validateHandleUnique(String handle) {
        Long count = em.createQuery(
            "SELECT COUNT(h) FROM UserAccountHandle h WHERE h.value = :handle", Long.class)
            .setParameter("handle", handle)
            .getSingleResult();
        if (count > 0) {
            throw new IllegalArgumentException("Handle already taken");
        }
    }

    private void validateFullNameUnique(String fullName) {
        Long count = em.createQuery(
            "SELECT COUNT(h) FROM PersonFullName h WHERE h.value = :name", Long.class)
            .setParameter("name", fullName)
            .getSingleResult();
        if (count > 0) {
            throw new IllegalArgumentException("Full Name already exists");
        }
    }

    private void validatePasswordSecure(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }

    private void verifyIsAdmin(UserAccount account) {
        // Check for admin role
        Long count = em.createQuery(
            "SELECT COUNT(h) FROM HasAccountRole h " +
                "WHERE h.account = :account AND h.role.value = 'ADMIN' AND h.ending IS NULL",
            Long.class)
            .setParameter("account", account)
            .getSingleResult();

        if (count == 0) {
            throw new SecurityException("User is not an admin");
        }
    }
}
