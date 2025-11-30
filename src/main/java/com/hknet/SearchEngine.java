// File: src/main/java/com/hknet/SearchEngine.java
// Component responsible for searching documents in the knowledge base

package com.hknet;

import java.util.ArrayList;
import java.util.List;

/**
 * SearchEngine Class
 * Provides search functionality for the knowledge base
 * Searches documents by keyword and project name
 * 
 * OCL Constraints:
 * context SearchEngine::search()
 * pre: knowledgeBase != null
 * pre: keyword != null and keyword.length() >= 3
 * pre: employee.isLoggedIn() == true
 * post: searchResults->notEmpty() or searchResults->isEmpty()
 */
public class SearchEngine {
    private KnowledgeBase knowledgeBase;
    private List<Document> lastSearchResults;
    
    /**
     * Constructor for SearchEngine
     * @param knowledgeBase The knowledge base to search
     */
    public SearchEngine(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
        this.lastSearchResults = new ArrayList<>();
    }
    
    /**
     * Search documents by keyword
     * OCL: pre-conditions must be satisfied before calling
     * @param keyword Search keyword (minimum 3 characters)
     * @param employee Employee performing search (must be logged in)
     * @return List of matching documents
     * @throws IllegalArgumentException if preconditions not met
     */
    public List<Document> searchByKeyword(String keyword, Employee employee) 
            throws IllegalArgumentException {
        
        // OCL pre-condition 1: knowledgeBase validation
        if (knowledgeBase == null) {
            throw new IllegalArgumentException("Knowledge base is not initialized");
        }
        
        // OCL pre-condition 2: keyword validation
        if (keyword == null || keyword.trim().length() < 3) {
            throw new IllegalArgumentException("Search keyword must be at least 3 characters");
        }
        
        // OCL pre-condition 3: employee validation
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        employee.validateSearchPermission(keyword);
        
        lastSearchResults.clear();
        String lowerKeyword = keyword.toLowerCase();
        
        // Search in document titles and content
        for (Document doc : knowledgeBase.getAllDocuments()) {
            if (doc.getTitle().toLowerCase().contains(lowerKeyword) ||
                doc.getContent().toLowerCase().contains(lowerKeyword) ||
                doc.getProjectName().toLowerCase().contains(lowerKeyword)) {
                lastSearchResults.add(doc);
            }
        }
        
        System.out.println("Search for '" + keyword + "' returned " + 
                          lastSearchResults.size() + " results");
        
        return new ArrayList<>(lastSearchResults);
    }
    
    /**
     * Search documents by project name
     * @param projectName Project name to search
     * @param employee Employee performing search
     * @return List of documents for the project
     * @throws IllegalArgumentException if employee not logged in
     */
    public List<Document> searchByProject(String projectName, Employee employee)
            throws IllegalArgumentException {
        
        if (!employee.isLoggedIn()) {
            throw new IllegalArgumentException("Employee must be logged in to search");
        }
        
        lastSearchResults = knowledgeBase.getDocumentsByProject(projectName);
        return new ArrayList<>(lastSearchResults);
    }
    
    /**
     * Get last search results
     * @return List of documents from last search
     */
    public List<Document> getLastSearchResults() {
        return new ArrayList<>(lastSearchResults);
    }
    
    /**
     * Get count of last search results
     * @return Number of documents in last search
     */
    public int getLastSearchResultCount() {
        return lastSearchResults.size();
    }
    
    /**
     * Clear search results
     */
    public void clearSearchResults() {
        lastSearchResults.clear();
    }
    
    @Override
    public String toString() {
        return "SearchEngine{" +
                "documentsInBase=" + knowledgeBase.getTotalDocuments() +
                ", lastSearchResults=" + lastSearchResults.size() +
                '}';
    }
}