package com.example.controller;

import com.example.model.User;
import com.example.service.UserService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import io.micronaut.tracing.annotation.ContinueSpan;
import io.micronaut.tracing.annotation.NewSpan;
import io.micronaut.tracing.annotation.SpanTag;
import io.micronaut.validation.Validated;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.List;
import java.util.UUID;

@Controller("/api/users")
@Validated
@Tag(name = "User Management", description = "Operations related to user management")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    @Inject
    private UserService userService;
    
    @Get
    @Operation(summary = "Get all users", description = "Retrieve a list of all users")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved users")
    @NewSpan("get-all-users")
    public HttpResponse<List<User>> getAllUsers() {
        logger.info("Received request to get all users");
        
        try {
            List<User> users = userService.getAllUsers();
            logger.info("Successfully retrieved {} users", users.size());
            return HttpResponse.ok(users);
        } catch (Exception e) {
            logger.error("Error retrieving users", e);
            throw e;
        }
    }
    
    @Get("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve a specific user by their ID")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found")
    @NewSpan("get-user-by-id")
    public HttpResponse<User> getUserById(
            @Parameter(description = "User ID") 
            @PathVariable String id) {
        
        logger.info("Received request to get user with ID: {}", id);
        MDC.put("user.id", id);
        
        try {
            User user = userService.getUserById(id);
            if (user != null) {
                logger.info("Successfully retrieved user: {}", user.getName());
                return HttpResponse.ok(user);
            } else {
                logger.warn("User not found with ID: {}", id);
                return HttpResponse.notFound();
            }
        } catch (Exception e) {
            logger.error("Error retrieving user with ID: {}", id, e);
            throw e;
        } finally {
            MDC.remove("user.id");
        }
    }
    
    @Post
    @Operation(summary = "Create a new user", description = "Create a new user in the system")
    @ApiResponse(responseCode = "201", description = "User created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid user data")
    @NewSpan("create-user")
    public HttpResponse<User> createUser(@Valid @Body User user) {
        logger.info("Received request to create user: {}", user.getName());
        
        try {
            User createdUser = userService.createUser(user);
            logger.info("Successfully created user with ID: {}", createdUser.getId());
            return HttpResponse.created(createdUser);
        } catch (Exception e) {
            logger.error("Error creating user: {}", user.getName(), e);
            throw e;
        }
    }
    
    @Put("/{id}")
    @Operation(summary = "Update user", description = "Update an existing user")
    @ApiResponse(responseCode = "200", description = "User updated successfully")
    @ApiResponse(responseCode = "404", description = "User not found")
    @NewSpan("update-user")
    public HttpResponse<User> updateUser(
            @Parameter(description = "User ID") 
            @PathVariable String id,
            @Valid @Body User user) {
        
        logger.info("Received request to update user with ID: {}", id);
        
        try {
            User updatedUser = userService.updateUser(id, user);
            if (updatedUser != null) {
                logger.info("Successfully updated user with ID: {}", id);
                return HttpResponse.ok(updatedUser);
            } else {
                logger.warn("User not found for update with ID: {}", id);
                return HttpResponse.notFound();
            }
        } catch (Exception e) {
            logger.error("Error updating user with ID: {}", id, e);
            throw e;
        }
    }
    
    @Delete("/{id}")
    @Operation(summary = "Delete user", description = "Delete a user from the system")
    @ApiResponse(responseCode = "204", description = "User deleted successfully")
    @ApiResponse(responseCode = "404", description = "User not found")
    @NewSpan("delete-user")
    public HttpResponse<Void> deleteUser(
            @Parameter(description = "User ID") 
            @PathVariable String id) {
        
        logger.info("Received request to delete user with ID: {}", id);
        
        try {
            boolean deleted = userService.deleteUser(id);
            if (deleted) {
                logger.info("Successfully deleted user with ID: {}", id);
                return HttpResponse.noContent();
            } else {
                logger.warn("User not found for deletion with ID: {}", id);
                return HttpResponse.notFound();
            }
        } catch (Exception e) {
            logger.error("Error deleting user with ID: {}", id, e);
            throw e;
        }
    }
    
    @Get("/health")
    @Operation(summary = "Health check", description = "Check the health of the user service")
    @ApiResponse(responseCode = "200", description = "Service is healthy")
    @NewSpan("health-check")
    public HttpResponse<String> healthCheck() {
        logger.debug("Health check requested");
        return HttpResponse.ok("User service is healthy");
    }
}
