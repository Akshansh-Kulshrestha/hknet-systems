// File: src/test/java/com/hknet/EmployeeTest.java
// Unit tests for Employee class

package com.hknet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Employee Test Class
 * Tests Employee login, validation, and OCL constraints
 */
class EmployeeTest {
    
    private Employee employee;
    
    @BeforeEach
    void setUp() {
        employee = new Employee(1, "testuser", "testpass123",
                               "Test User", "TestDept", "testuser@hknet.com");
        
    }
    
    /**
     * Test 1: Valid login succeeds
     * OCL: post - isLoggedIn == true
     */
    @Test
    void testValidLoginSucceeds() {
        assertTrue(employee.login("testuser", "testpass123"),
                  "Valid credentials should allow login");
        assertTrue(employee.isLoggedIn(),
                  "After successful login, isLoggedIn should be true");
    }
    
    /**
     * Test 2: Invalid password fails
     * OCL: post - isLoggedIn == false
     */
    @Test
    void testInvalidPasswordLoginFails() {
        assertFalse(employee.login("testuser", "wrongpass"),
                   "Invalid password should fail login");
        assertFalse(employee.isLoggedIn(),
                   "After failed login, isLoggedIn should remain false");
    }
    
    /**
     * Test 3: Empty username validation fails
     * OCL: pre - username.length() > 0
     */
    @Test
    void testEmptyUsernameValidationFails() {
        Employee invalidEmployee = new Employee(2, "", "password",
                                               "User", "Dept", "user@hknet.com");
        assertThrows(IllegalArgumentException.class,
                    invalidEmployee::validateCredentials,
                    "Empty username should throw exception");
    }
    
    /**
     * Test 4: Inactive employee cannot login
     * OCL: pre - isActive == true
     */
    @Test
    void testInactiveEmployeeCannotLogin() {
        employee.setActive(false);
        assertFalse(employee.login("testuser", "testpass123"),
                   "Inactive employee should not be able to login");
    }
    
    /**
     * Test 5: Search permission requires login
     * OCL: pre - isLoggedIn == true
     */
    @Test
    void testSearchPermissionRequiresLogin() {
        assertThrows(IllegalArgumentException.class,
                    () -> employee.validateSearchPermission("search"),
                    "Non-logged-in employee should not get search permission");
    }
    
    /**
     * Test 6: Search keyword must be >= 3 characters
     * OCL: pre - keyword.length() >= 3
     */
    @Test
    void testSearchKeywordMinimumLength() {
        employee.login("testuser", "testpass123");
        
        // Test with 2 characters - should fail
        assertThrows(IllegalArgumentException.class,
                    () -> employee.validateSearchPermission("ab"),
                    "Keyword < 3 chars should fail");
        
        // Test with 3 characters - should pass
        assertDoesNotThrow(() -> employee.validateSearchPermission("abc"),
                          "Keyword >= 3 chars should pass");
    }
    
    /**
     * Test 7: Logout functionality
     */
    @Test
    void testLogout() {
        employee.login("testuser", "testpass123");
        assertTrue(employee.isLoggedIn());
        
        employee.logout();
        assertFalse(employee.isLoggedIn(),
                   "After logout, isLoggedIn should be false");
    }
}
