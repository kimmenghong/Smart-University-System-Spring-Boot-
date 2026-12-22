package com.sums.university.dto.notification;

import com.sums.university.entity.Notification;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificationDTO {

    private Long id;
    private Long userId;
    private String title;
    private String message;
    private String category;
    private boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
    private String targetUrl;
    private String formattedCreatedAt;
    private String timeAgo;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy • hh:mm a");

    public NotificationDTO() {}

    public NotificationDTO(Notification notification) {
        if (notification != null) {
            this.id = notification.getId();
            this.userId = notification.getUser() != null ? notification.getUser().getId() : null;
            this.title = notification.getTitle();
            this.message = notification.getMessage();
            this.category = notification.getCategory();
            this.isRead = notification.isRead();
            this.createdAt = notification.getCreatedAt();
            this.readAt = notification.getReadAt();
            this.targetUrl = notification.getTargetUrl();
            if (this.createdAt != null) {
                this.formattedCreatedAt = this.createdAt.format(FORMATTER);
                this.timeAgo = calculateTimeAgo(this.createdAt);
            }
        }
    }

    private String calculateTimeAgo(LocalDateTime dt) {
        Duration duration = Duration.between(dt, LocalDateTime.now());
        long seconds = duration.getSeconds();
        if (seconds < 60) {
            return "Just now";
        } else if (seconds < 3600) {
            long minutes = seconds / 60;
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        } else if (seconds < 86400) {
            long hours = seconds / 3600;
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        } else {
            long days = seconds / 86400;
            return days + (days == 1 ? " day ago" : " days ago");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public String getFormattedCreatedAt() {
        return formattedCreatedAt;
    }

    public void setFormattedCreatedAt(String formattedCreatedAt) {
        this.formattedCreatedAt = formattedCreatedAt;
    }

    public String getTimeAgo() {
        return timeAgo;
    }

    public void setTimeAgo(String timeAgo) {
        this.timeAgo = timeAgo;
    }
}
