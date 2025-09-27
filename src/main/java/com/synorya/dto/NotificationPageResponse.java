package com.synorya.dto;

import com.synorya.model.Notification;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

public class NotificationPageResponse {
    private List<NotificationResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public NotificationPageResponse(Page<Notification> notificationPage) {
        this.content = notificationPage.getContent().stream()
                .map(NotificationResponse::new)
                .collect(Collectors.toList());
        this.page = notificationPage.getNumber();
        this.size = notificationPage.getSize();
        this.totalElements = notificationPage.getTotalElements();
        this.totalPages = notificationPage.getTotalPages();
        this.first = notificationPage.isFirst();
        this.last = notificationPage.isLast();
    }

    // Getters and setters
    public List<NotificationResponse> getContent() { return content; }
    public void setContent(List<NotificationResponse> content) { this.content = content; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    public boolean isFirst() { return first; }
    public void setFirst(boolean first) { this.first = first; }
    public boolean isLast() { return last; }
    public void setLast(boolean last) { this.last = last; }
}
