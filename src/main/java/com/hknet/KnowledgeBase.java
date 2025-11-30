// File: src/main/java/com/hknet/KnowledgeBase.java
// Core class implementing Subject interface for Observer pattern

package com.hknet;

import java.util.ArrayList;
import java.util.List;

/**
 * KnowledgeBase Class
 * Implements Subject interface to manage documents and notify observers
 * Represents the central repository of project documents in hk.net
 * 
 * OCL Constraints:
 * context KnowledgeBase
 * inv: documents->size() >= 0
 * inv: observers->size() >= 0
 * inv: documents->isUnique(id)
 * 
 * context KnowledgeBase::addDocument()
 * pre: document != null
 * pre: document.validate() succeeds
 * post: documents->includes(document)
 * post: observers are notified
 */
public class KnowledgeBase implements Subject {
    private List<Document> documents;
    private List<Observer> observers;
    private int totalDocuments;
    
    /**
     * Constructor for KnowledgeBase
     */
    public KnowledgeBase() {
        this.documents = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.totalDocuments = 0;
    }
    
    /**
     * Add a document to the knowledge base
     * OCL: pre and post conditions
     * @param document Document to add
     * @throws IllegalArgumentException if document is invalid
     */
    public void addDocument(Document document) throws IllegalArgumentException {
        if (document == null) {
            throw new IllegalArgumentException("Document cannot be null");
        }
        
        // Validate document (OCL constraint)
        document.validate();
        
        // Check if document already exists
        if (documents.stream().anyMatch(d -> d.getDocumentId() == document.getDocumentId())) {
            throw new IllegalArgumentException("Document with ID " + document.getDocumentId() + " already exists");
        }
        
        documents.add(document);
        totalDocuments++;
        System.out.println("Document added: " + document.getTitle());
        
        // Notify all observers (OCL post-condition)
        notifyObservers();
    }
    
    /**
     * Get all documents in knowledge base
     * @return List of all documents
     */
    public List<Document> getAllDocuments() {
        return new ArrayList<>(documents);
    }
    
    /**
     * Get documents by project name
     * @param projectName Project name to search
     * @return List of documents for the project
     */
    public List<Document> getDocumentsByProject(String projectName) {
        List<Document> result = new ArrayList<>();
        for (Document doc : documents) {
            if (doc.getProjectName() != null && 
                doc.getProjectName().equalsIgnoreCase(projectName)) {
                result.add(doc);
            }
        }
        return result;
    }
    
    /**
     * Get total number of documents
     * @return Number of documents
     */
    public int getTotalDocuments() {
        return totalDocuments;
    }
    
    /**
     * Remove document by ID
     * @param documentId Document ID to remove
     * @return true if removed, false if not found
     */
    public boolean removeDocument(int documentId) {
        boolean removed = documents.removeIf(d -> d.getDocumentId() == documentId);
        if (removed) {
            totalDocuments--;
            notifyObservers();
        }
        return removed;
    }
    
    /**
     * Observer Pattern Implementation
     */
    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("Observer attached: " + observer.getObserverName());
        }
    }
    
    @Override
    public void detach(Observer observer) {
        if (observers.remove(observer)) {
            System.out.println("Observer detached: " + observer.getObserverName());
        }
    }
    
    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(this);
        }
    }
    
    @Override
    public int getObserverCount() {
        return observers.size();
    }
    
    @Override
    public String toString() {
        return "KnowledgeBase{" +
                "totalDocuments=" + totalDocuments +
                ", attachedObservers=" + observers.size() +
                '}';
    }
}