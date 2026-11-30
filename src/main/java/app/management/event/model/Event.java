package app.management.event.model;

import app.management.event.util.DateTimeUtil;

import java.time.LocalDateTime;

public class Event {
    private long id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private int capacity;
    private EventStatus status;
    private long createdBy;

    public Event(long id, String title, String description,
                 LocalDateTime startTime, LocalDateTime endTime,
                 String location, int capacity,
                 EventStatus status, long createdBy) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.capacity = capacity;
        this.status = status;
        this.createdBy = createdBy;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public EventStatus getStatus() {
        return status;
    }

    public long getCreatedBy() {
        return createdBy;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public boolean isUpcoming() {
        return status == EventStatus.UPCOMING && startTime.isAfter(LocalDateTime.now());
    }

    @Override
    public String toString() {

        return """
            ========================================
            Event ID: %d
            Title: %s
            Description: %s
            Start: %s
            End: %s
            Location: %s
            Capacity: %d
            Status: %s
            ========================================
            """.formatted(
                id,
                title,
                description,
                DateTimeUtil.formatDateTime(startTime),
                DateTimeUtil.formatDateTime(endTime),
                location,
                capacity,
                status
        );
    }
}
