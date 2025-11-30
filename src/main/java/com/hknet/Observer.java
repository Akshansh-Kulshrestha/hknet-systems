// File: src/main/java/com/hknet/Observer.java
// Observer Interface - Part of Observer Design Pattern
// Defines contract for objects that want to be notified of changes

package com.hknet;

/**
 * Observer Interface
 * Implements the Observer design pattern to handle real-time notifications
 * when knowledge base content changes.
 * 
 * OCL Constraint:
 * context Observer::update()
 * pre: subject != null
 * post: notification has been processed
 */
public interface Observer {
    /**
     * Update method called when Subject (KnowledgeBase) changes
     * @param subject The subject that notified this observer
     */
    void update(Subject subject);
    
    /**
     * Get observer name for logging purposes
     * @return Observer identifier
     */
    String getObserverName();
}