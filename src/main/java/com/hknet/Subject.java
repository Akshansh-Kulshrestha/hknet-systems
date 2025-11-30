// File: src/main/java/com/hknet/Subject.java
// Subject Interface - Part of Observer Design Pattern
// Defines contract for objects that notify observers of changes

package com.hknet;

/**
 * Subject Interface
 * Defines methods for attaching, detaching, and notifying observers
 * 
 * OCL Constraint:
 * context Subject
 * inv: observers->size() >= 0
 * inv: observers->isUnique(name)
 */
public interface Subject {
    /**
     * Attach an observer to this subject
     * @param observer Observer to attach
     */
    void attach(Observer observer);
    
    /**
     * Detach an observer from this subject
     * @param observer Observer to detach
     */
    void detach(Observer observer);
    
    /**
     * Notify all attached observers of a change
     */
    void notifyObservers();
    
    /**
     * Get count of attached observers
     * @return Number of observers
     */
    int getObserverCount();
}