// File: src/main/java/com/hknet/Employee.java
// Domain class representing an employee in the system

package com.hknet;

/**
 * Employee Class
 * Represents an HK employee who can login and search the knowledge base
 * 
 * OCL Constraints:
 * context Employee::login()
 * pre: username != null and username.length() > 0
 * pre: password != null and password.length() > 0
 * post: isLoggedIn == true
 * 
 * context Employee::search()
 * pre: isLoggedIn == true
 * pre: keyword.length() >= 3
 * post: search was performed
 */
public class Employee {
    private int employeeId;
    private String username;
    private String password;
    private String fullName;
    private String department;
    private boolean isLoggedIn;
    private boolean isActive;
    private String email;

    /**
     * Constructor for Employee
     * @param employeeId Unique employee identifier
     * @param username Username for login (must not be empty)
     * @param password Password for login (must not be empty)
     * @param fullName Employee full name
     * @param department Department name
     */
    public Employee(int employeeId, String username, String password,
                    String fullName, String department, String email) {
        this.employeeId = employeeId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.department = department;
        this.isLoggedIn = false;
        this.email = email;
        this.isActive = true;
    }
    
    /**
     * Validate employee credentials
     * OCL: pre condition for login
     * @throws IllegalArgumentException if credentials are invalid
     */
    public void validateCredentials() throws IllegalArgumentException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (!isActive) {
            throw new IllegalArgumentException("Employee account is not active");
        }
    }
    
    /**
     * Perform login
     * OCL: context Employee::login()
     * @param username Username to verify
     * @param password Password to verify
     * @return true if login successful, false otherwise
     */
    public boolean login(String username, String password) {
        try {
            validateCredentials();
        } catch (IllegalArgumentException e) {
            System.err.println("Login validation failed: " + e.getMessage());
            return false;
        }
        
        if (this.username.equals(username) && this.password.equals(password)) {
            this.isLoggedIn = true;
            System.out.println("Employee " + this.fullName + " logged in successfully");
            return true;
        }
        return false;
    }
    
    /**
     * Validate if employee can perform search
     * OCL: pre condition for search
     * @param keyword Search keyword
     * @throws IllegalArgumentException if validation fails
     */
    public void validateSearchPermission(String keyword) throws IllegalArgumentException {
        if (!isLoggedIn) {
            throw new IllegalArgumentException("Employee must be logged in to search");
        }
        if (keyword == null || keyword.trim().length() < 3) {
            throw new IllegalArgumentException("Search keyword must be at least 3 characters");
        }
        if (!isActive) {
            throw new IllegalArgumentException("Employee account is not active");
        }
    }
    
    /**
     * Perform logout
     */
    public void logout() {
        this.isLoggedIn = false;
        System.out.println("Employee " + this.fullName + " logged out");
    }
    
    // Getters and Setters
    public int getEmployeeId() {
        return employeeId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }

    public String getEmail() {
    return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    private boolean isAdmin;

// Getter and Setter
public boolean isAdmin() {
    return isAdmin;
}

public void setAdmin(boolean admin) {
    isAdmin = admin;
}

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + employeeId +
                ", username='" + username + '\'' +
                ", name='" + fullName + '\'' +
                ", department='" + department + '\'' +
                ", loggedIn=" + isLoggedIn +
                ", active=" + isActive +
                '}';
    }
}