package com.example;

import com.example.service.UserService;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@MicronautTest
public class UserControllerTest {

    @Inject
    UserService userService;

    @Test
    public void testUserService() {
        assertNotNull(userService);
        
        // Test getting all users
        var users = userService.getAllUsers();
        assertNotNull(users);
        assertTrue(users.size() >= 3); // Should have at least 3 sample users
    }

    @Test
    public void testCreateUser() {
        var user = new com.example.model.User("Test User", "test@example.com", "Engineering");
        var createdUser = userService.createUser(user);
        
        assertNotNull(createdUser);
        assertEquals("Test User", createdUser.getName());
        assertEquals("test@example.com", createdUser.getEmail());
        assertNotNull(createdUser.getId());
    }
}
