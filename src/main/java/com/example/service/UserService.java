package com.example.service;

import com.example.model.User;
import io.micronaut.tracing.annotation.ContinueSpan;
import io.micronaut.tracing.annotation.NewSpan;
import io.micronaut.tracing.annotation.SpanTag;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    // In-memory storage for demo purposes
    private final Map<String, User> users = new ConcurrentHashMap<>();
    
    public UserService() {
        // Initialize with some sample data
        initializeSampleData();
    }
    
    @NewSpan("get-all-users")
    public List<User> getAllUsers() {
        logger.info("Retrieving all users from storage");
        
        try {
            List<User> userList = new ArrayList<>(users.values());
            logger.info("Successfully retrieved {} users", userList.size());
            return userList;
        } catch (Exception e) {
            logger.error("Error retrieving all users", e);
            throw e;
        }
    }
    
    @NewSpan("get-user-by-id")
    public User getUserById(@SpanTag("user.id") String id) {
        logger.info("Retrieving user with ID: {}", id);
        MDC.put("user.id", id);
        
        try {
            User user = users.get(id);
            if (user != null) {
                logger.info("Found user: {} with email: {}", user.getName(), user.getEmail());
            } else {
                logger.warn("User not found with ID: {}", id);
            }
            return user;
        } catch (Exception e) {
            logger.error("Error retrieving user with ID: {}", id, e);
            throw e;
        } finally {
            MDC.remove("user.id");
        }
    }
    
    @NewSpan("create-user")
    public User createUser(@SpanTag("user.name") User user) {
        logger.info("Creating new user: {}", user.getName());
        
        try {
            String id = UUID.randomUUID().toString();
            user.setId(id);
            users.put(id, user);
            
            logger.info("Successfully created user with ID: {} and email: {}", id, user.getEmail());
            return user;
        } catch (Exception e) {
            logger.error("Error creating user: {}", user.getName(), e);
            throw e;
        }
    }
    
    @NewSpan("update-user")
    public User updateUser(@SpanTag("user.id") String id, @SpanTag("user.name") User user) {
        logger.info("Updating user with ID: {}", id);
        MDC.put("user.id", id);
        
        try {
            if (users.containsKey(id)) {
                user.setId(id);
                users.put(id, user);
                logger.info("Successfully updated user with ID: {}", id);
                return user;
            } else {
                logger.warn("User not found for update with ID: {}", id);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error updating user with ID: {}", id, e);
            throw e;
        } finally {
            MDC.remove("user.id");
        }
    }
    
    @NewSpan("delete-user")
    public boolean deleteUser(@SpanTag("user.id") String id) {
        logger.info("Deleting user with ID: {}", id);
        MDC.put("user.id", id);
        
        try {
            User removedUser = users.remove(id);
            if (removedUser != null) {
                logger.info("Successfully deleted user: {} with ID: {}", removedUser.getName(), id);
                return true;
            } else {
                logger.warn("User not found for deletion with ID: {}", id);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error deleting user with ID: {}", id, e);
            throw e;
        } finally {
            MDC.remove("user.id");
        }
    }
    
    private void initializeSampleData() {
        logger.info("Initializing sample user data");
        
        User user1 = new User("John Doe", "john.doe@example.com", "Engineering");
        User user2 = new User("Jane Smith", "jane.smith@example.com", "Marketing");
        User user3 = new User("Bob Johnson", "bob.johnson@example.com", "Sales");
        
        users.put(UUID.randomUUID().toString(), user1);
        users.put(UUID.randomUUID().toString(), user2);
        users.put(UUID.randomUUID().toString(), user3);
        
        logger.info("Initialized {} sample users", users.size());
    }
}
