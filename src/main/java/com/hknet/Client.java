// File: src/main/java/com/hknet/Client.java
// Domain class representing a client in the system

package com.hknet;

/**
 * Client Class
 * Represents an external HK client who can access the knowledge base
 * 
 * OCL Constraints:
 * context Client::validate()
 * inv: clientId > 0
 * inv: companyName.length() > 0
 * inv: contactEmail.length() > 0
 */
public class Client {
    private int clientId;
    private String companyName;
    private String contactEmail;
    private String contactPerson;
    private String accountManager;
    private boolean isActive;
    
    /**
     * Constructor for Client
     * @param clientId Unique client identifier
     * @param companyName Client company name
     * @param contactEmail Contact email address
     * @param contactPerson Contact person name
     * @param accountManager HK account manager
     */
    public Client(int clientId, String companyName, String contactEmail,
                  String contactPerson, String accountManager) {
        this.clientId = clientId;
        this.companyName = companyName;
        this.contactEmail = contactEmail;
        this.contactPerson = contactPerson;
        this.accountManager = accountManager;
        this.isActive = true;
    }
    
    /**
     * Validate client information
     * OCL: invariants
     * @throws IllegalArgumentException if validation fails
     */
    public void validate() throws IllegalArgumentException {
        if (clientId <= 0) {
            throw new IllegalArgumentException("Client ID must be positive");
        }
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Company name cannot be empty");
        }
        if (contactEmail == null || contactEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact email cannot be empty");
        }
    }
    
    // Getters and Setters
    public int getClientId() {
        return clientId;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public String getContactEmail() {
        return contactEmail;
    }
    
    public String getContactPerson() {
        return contactPerson;
    }
    
    public String getAccountManager() {
        return accountManager;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    @Override
    public String toString() {
        return "Client{" +
                "id=" + clientId +
                ", company='" + companyName + '\'' +
                ", contact='" + contactPerson + '\'' +
                ", manager='" + accountManager + '\'' +
                ", active=" + isActive +
                '}';
    }
}
