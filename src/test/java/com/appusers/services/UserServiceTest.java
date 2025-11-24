package com.appusers.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import com.appusers.e.RegisteredPerson;
import com.appusers.e.Temporal;
import com.appusers.e.UserAccount;
import com.appusers.e.UserAccountSession;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private EntityManagerFactory emf;
    private EntityManager em;
    private UserService userService;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("test-pu");
        em = emf.createEntityManager();
        userService = new UserService(em);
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
    void testCreateInitialAdminUser() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        assertNotNull(admin);

        // Verify role
        Long roleCount = em.createQuery(
            "SELECT COUNT(h) FROM HasAccountRole h WHERE h.account = :account AND h.role.value = 'ADMIN'", Long.class)
            .setParameter("account", admin)
            .getSingleResult();
        assertEquals(1, roleCount);

        // Verify handle
        Long handleCount = em.createQuery(
            "SELECT COUNT(h) FROM HasAccountHandle h WHERE h.account = :account AND h.handle.value = 'admin_handle'", Long.class)
            .setParameter("account", admin)
            .getSingleResult();
        assertEquals(1, handleCount);
    }

    @Test
    void testRegisterNewUser() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        UserAccount newUser = userService.registerNewUser(
            admin, "New User", LocalDate.of(2000, 1, 1), "newuser", "newpass123");

        assertNotNull(newUser);

        // Verify role is USER
        Long roleCount = em.createQuery(
            "SELECT COUNT(h) FROM HasAccountRole h WHERE h.account = :account AND h.role.value = 'USER'", Long.class)
            .setParameter("account", newUser)
            .getSingleResult();
        assertEquals(1, roleCount);
    }

    @Test
    void testRegisterNewUserNotAdmin() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        UserAccount user1 = userService.registerNewUser(
            admin, "User One", LocalDate.of(2000, 1, 1), "user_one", "pass1234");

        assertThrows(SecurityException.class, () -> {
            userService.registerNewUser(
                user1, "User Two", LocalDate.of(2001, 1, 1), "user_two", "pass1234");
        });
    }

    @Test
    void testChangePersonFullName() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        UserAccount user1 = userService.registerNewUser(
            admin, "User One", LocalDate.of(2000, 1, 1), "user_one", "pass1234");

        // Find the person associated with user1
        RegisteredPerson person = em.createQuery(
            "SELECT p.owner FROM PersonAccount p WHERE p.owns = :account", RegisteredPerson.class)
            .setParameter("account", user1)
            .getSingleResult();

        userService.changePersonFullName(admin, person, "User One Updated");

        // Verify old name ended
        Long oldNameCount = em.createQuery(
            "SELECT COUNT(h) FROM HasFullName h WHERE h.person = :person AND h.name.value = 'User One' AND h.ending < :farFuture", Long.class)
            .setParameter("person", person)
            .setParameter("farFuture", Temporal.FAR_FUTURE)
            .getSingleResult();
        assertEquals(1, oldNameCount);

        // Verify new name active
        Long newNameCount = em.createQuery(
            "SELECT COUNT(h) FROM HasFullName h WHERE h.person = :person AND h.name.value = 'User One Updated' AND h.ending >= :farFuture", Long.class)
            .setParameter("person", person)
            .setParameter("farFuture", Temporal.FAR_FUTURE)
            .getSingleResult();
        assertEquals(1, newNameCount);
    }

    @Test
    void testChangeAccountHandle() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        UserAccount user1 = userService.registerNewUser(
            admin, "User One", LocalDate.of(2000, 1, 1), "user_one", "pass1234");

        userService.changeAccountHandle(admin, user1, "user1_new");

        // Verify old handle ended
        Long oldHandleCount = em.createQuery(
            "SELECT COUNT(h) FROM HasAccountHandle h WHERE h.account = :account AND h.handle.value = 'user_one' AND h.ending < :farFuture", Long.class)
            .setParameter("account", user1)
            .setParameter("farFuture", Temporal.FAR_FUTURE)
            .getSingleResult();
        assertEquals(1, oldHandleCount);

        // Verify new handle active
        Long newHandleCount = em.createQuery(
            "SELECT COUNT(h) FROM HasAccountHandle h WHERE h.account = :account AND h.handle.value = 'user1_new' AND h.ending >= :farFuture", Long.class)
            .setParameter("account", user1)
            .setParameter("farFuture", Temporal.FAR_FUTURE)
            .getSingleResult();
        assertEquals(1, newHandleCount);
    }

    @Test
    void testChangeAccountPasswordAndLogout() {
        UserAccount user = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        // Login
        UserAccountSession session = userService.login("admin_handle", "securepass");
        assertNotNull(session);
        assertEquals(Temporal.FAR_FUTURE, session.ending());

        // Change password
        userService.changeAccountPassword(user, "newsecurepass");

        // Verify session ended
        em.refresh(session); // Refresh from DB to get updates
        assertTrue(session.ending().isBefore(Temporal.FAR_FUTURE));

        // Verify login with old password fails
        assertThrows(IllegalArgumentException.class, () -> {
            userService.login("admin_handle", "securepass");
        });

        // Verify login with new password works
        UserAccountSession newSession = userService.login("admin_handle", "newsecurepass");
        assertNotNull(newSession);
    }

    @Test
    void testLogin() {
        userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        UserAccountSession session = userService.login("admin_handle", "securepass");
        assertNotNull(session);

        assertThrows(IllegalArgumentException.class, () -> {
            userService.login("admin_handle", "wrongpass");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            userService.login("wronguser", "securepass");
        });
    }

    @Test
    void testCreateAdminUserShortHandle() {
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createInitialAdminUser(
                "Admin User", LocalDate.of(1990, 1, 1), "short", "securepass");
        });
    }

    @Test
    void testCreateAdminUserShortName() {
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createInitialAdminUser(
                "Name", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");
        });
    }

    @Test
    void testRegisterUserShortHandle() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        assertThrows(IllegalArgumentException.class, () -> {
            userService.registerNewUser(
                admin, "New User", LocalDate.of(2000, 1, 1), "short", "newpass123");
        });
    }

    @Test
    void testRegisterUserShortName() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        assertThrows(IllegalArgumentException.class, () -> {
            userService.registerNewUser(
                admin, "Name", LocalDate.of(2000, 1, 1), "newuser_handle", "newpass123");
        });
    }

    @Test
    void testChangeAccountHandleShort() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        UserAccount user1 = userService.registerNewUser(
            admin, "User One", LocalDate.of(2000, 1, 1), "user_one", "pass1234");

        assertThrows(IllegalArgumentException.class, () -> {
            userService.changeAccountHandle(admin, user1, "short");
        });
    }

    @Test
    void testChangePersonFullNameShort() {
        UserAccount admin = userService.createInitialAdminUser(
            "Admin User", LocalDate.of(1990, 1, 1), "admin_handle", "securepass");

        UserAccount user1 = userService.registerNewUser(
            admin, "User One", LocalDate.of(2000, 1, 1), "user_one", "pass1234");

        // Find the person associated with user1
        RegisteredPerson person = em.createQuery(
            "SELECT p.owner FROM PersonAccount p WHERE p.owns = :account", RegisteredPerson.class)
            .setParameter("account", user1)
            .getSingleResult();

        assertThrows(IllegalArgumentException.class, () -> {
            userService.changePersonFullName(admin, person, "Name");
        });
    }
}
