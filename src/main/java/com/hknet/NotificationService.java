// File: src/main/java/com/hknet/NotificationService.java
// Observer implementation for handling notifications

package com.hknet;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * NotificationService Class
 * Implements Observer interface to handle document update notifications
 * Maintains a log of all notifications received
 * 
 * OCL Constraints:
 * context NotificationService::update()
 * pre: subject != null
 * post: notification recorded
 * post: notificationLog->includes(new Notification)
 */
public class NotificationService implements Observer {
    private String serviceName;
    private List<String> notificationLog;
    private int notificationCount;
    
    /**
     * Constructor for NotificationService
     * @param serviceName Name of the notification service
     */
    public NotificationService(String serviceName) {
        this.serviceName = serviceName;
        this.notificationLog = new ArrayList<>();
        this.notificationCount = 0;
    }
    
    /**
     * Update method called when Knowledge Base changes
     * Implements Observer pattern
     * @param subject The KnowledgeBase that notified this observer
     */
    @Override
    public void update(Subject subject) {
        if (subject instanceof KnowledgeBase) {
            KnowledgeBase kb = (KnowledgeBase) subject;
            recordNotification("KnowledgeBase updated. Total documents: " + 
                             kb.getTotalDocuments());
        }
    }
    
    /**
     * Record a notification
     * @param message Notification message
     */
    private void recordNotification(String message) {
        notificationCount++;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String timestampedMessage = "[" + LocalDateTime.now().format(formatter) + 
                                   "] " + message;
        notificationLog.add(timestampedMessage);
        System.out.println(serviceName + ": " + timestampedMessage);
    }
    
    /**
     * Get observer name
     * @return Service name
     */
    @Override
    public String getObserverName() {
        return serviceName;
    }
    
    /**
     * Get all notifications
     * @return List of all notifications
     */
    public List<String> getNotifications() {
        return new ArrayList<>(notificationLog);
    }
    
    /**
     * Get notification count
     * @return Number of notifications received
     */
    public int getNotificationCount() {
        return notificationCount;
    }
    
    /**
     * Clear notification log
     */
    public void clearNotifications() {
        notificationLog.clear();
        notificationCount = 0;
    }
    
    /**
     * Print all notifications
     */
    public void printNotifications() {
        System.out.println("\n=== Notifications for " + serviceName + " ===");
        for (String notification : notificationLog) {
            System.out.println(notification);
        }
        System.out.println("Total notifications: " + notificationCount + "\n");
    }
    
    @Override
    public String toString() {
        return "NotificationService{" +
                "name='" + serviceName + '\'' +
                ", notificationCount=" + notificationCount +
                '}';
    }
}