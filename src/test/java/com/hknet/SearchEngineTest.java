// File: src/test/java/com/hknet/SearchEngineTest.java
// Unit tests for SearchEngine class

package com.hknet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SearchEngine Test Class
 * Tests search functionality and OCL constraints
 */
class SearchEngineTest {
    
    private SearchEngine searchEngine;
    private KnowledgeBase knowledgeBase;
    private Employee employee;
    
    @BeforeEach
    void setUp() {
        knowledgeBase = new KnowledgeBase();
        searchEngine = new SearchEngine(knowledgeBase);
        employee = new Employee(1, "testuser", "password",
                               "Test User", "TestDept", "user@hknet.com");
        
        // Add test documents
        knowledgeBase.addDocument(new Document(1, "Marketing Campaign",
                                              "Campaign details and strategy",
                                              "Project A", "Author1", Document.AccessLevel.INTERNAL));
        knowledgeBase.addDocument(new Document(2, "Budget Analysis",
                                              "Financial analysis and projections",
                                              "Project B", "Author2", Document.AccessLevel.INTERNAL));
        knowledgeBase.addDocument(new Document(3, "Client Meeting",
                                              "Notes from marketing discussion",
                                              "Project A", "Author3", Document.AccessLevel.INTERNAL));
        
        // Employee must login to search
        employee.setEmail("testuser@hknet.com");

        employee.login("testuser", "password");
    }
    
    /**
     * Test 1: Search with valid keyword succeeds
     * OCL: pre - keyword.length() >= 3
     */
    @Test
    void testSearchWithValidKeywordSucceeds() {
        List<Document> results = searchEngine.searchByKeyword("marketing", employee);
        
        assertEquals(2, results.size(),
                    "Should find 2 documents with 'marketing'");
    }
    
    /**
     * Test 2: Search with keyword < 3 chars fails
     * OCL: pre - keyword.length() >= 3
     */
    @Test
    void testSearchWithShortKeywordFails() {
        assertThrows(IllegalArgumentException.class,
                    () -> searchEngine.searchByKeyword("ab", employee),
                    "Keyword < 3 characters should fail");
    }
    
    /**
     * Test 3: Non-logged-in employee cannot search
     * OCL: pre - employee.isLoggedIn() == true
     */
    @Test
    void testNonLoggedInEmployeeCannotSearch() {
        Employee loggedOutEmployee = new Employee(2, "user2", "pass",
                                                 "User2", "Dept", "user@hknet.com");
        
        assertThrows(IllegalArgumentException.class,
                    () -> searchEngine.searchByKeyword("project", loggedOutEmployee),
                    "Non-logged-in employee should not be able to search");
    }
    
    /**
     * Test 4: Null employee throws exception
     * OCL: pre - employee != null
     */
    @Test
    void testNullEmployeeThrowsException() {
        assertThrows(IllegalArgumentException.class,
                    () -> searchEngine.searchByKeyword("project", null),
                    "Null employee should throw exception");
    }
    
    /**
     * Test 5: Search returns empty results when no match
     * OCL: post - searchResults can be empty
     */
    @Test
    void testSearchWithNoMatchesReturnsEmpty() {
        List<Document> results = searchEngine.searchByKeyword("xyz123", employee);
        
        assertEquals(0, results.size(),
                    "Should return empty list when no matches found");
    }
    
    /**
     * Test 6: Search by project name
     */
    @Test
    void testSearchByProjectName() {
        List<Document> results = searchEngine.searchByProject("Project A", employee);
        
        assertEquals(2, results.size(),
                    "Should find 2 documents for Project A");
    }
    
    /**
     * Test 7: Get last search results
     */
    @Test
    void testGetLastSearchResults() {
        searchEngine.searchByKeyword("campaign", employee);
        List<Document> results = searchEngine.getLastSearchResults();
        
        assertTrue(results.size() > 0,
                  "Last search results should not be empty");
    }
    
    /**
     * Test 8: Clear search results
     */
    @Test
    void testClearSearchResults() {
        searchEngine.searchByKeyword("campaign", employee);
        assertEquals(1, searchEngine.getLastSearchResultCount());
        
        searchEngine.clearSearchResults();
        assertEquals(0, searchEngine.getLastSearchResultCount(),
                    "Search results should be cleared");
    }
}