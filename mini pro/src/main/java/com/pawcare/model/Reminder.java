package com.pawcare.model;

import java.time.LocalDateTime;

public class Reminder implements Comparable<Reminder> {
    public enum Priority { URGENT, HIGH, MEDIUM, LOW }
    private long id;
    private long petId;
    private String title;
    private String category;
    private Priority priority;
    private LocalDateTime scheduledAt;
    private String description;
    private boolean completed;

    public Reminder() {}
    public Reminder(long id, long petId, String title, String category, Priority priority,
                    LocalDateTime scheduledAt, String description, boolean completed) {
        this.id = id; this.petId = petId; this.title = title; this.category = category;
        this.priority = priority; this.scheduledAt = scheduledAt;
        this.description = description; this.completed = completed;
    }

    public long getId() { return id; }
    public long getPetId() { return petId; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public Priority getPriority() { return priority; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public void setPriority(Priority priority) { this.priority = priority; }

    @Override
    public int compareTo(Reminder other) {
        int priorityCompare = Integer.compare(this.priority.ordinal(), other.priority.ordinal());
        if (priorityCompare != 0) return priorityCompare;
        return this.scheduledAt.compareTo(other.scheduledAt);
    }
}
