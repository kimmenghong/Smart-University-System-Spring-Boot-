package com.sums.university.dto.dashboard;

public class AnnouncementDTO {
    private String title;
    private String description;
    private String author;
    private String role;
    private String date;
    private String category;
    private boolean urgent;

    public AnnouncementDTO() {}

    public AnnouncementDTO(String title, String description, String author, String role,
                           String date, String category, boolean urgent) {
        this.title = title;
        this.description = description;
        this.author = author;
        this.role = role;
        this.date = date;
        this.category = category;
        this.urgent = urgent;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getPostedDate() { return date; }
    public String getContent() { return description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isUrgent() { return urgent; }
    public void setUrgent(boolean urgent) { this.urgent = urgent; }
}
