package com.synorya.dto;

import com.synorya.model.Issue;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

public class IssuePageResponse {
    private List<IssueResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public IssuePageResponse(Page<Issue> issuePage) {
        this.content = issuePage.getContent().stream()
                .map(IssueResponse::new)
                .collect(Collectors.toList());
        this.page = issuePage.getNumber();
        this.size = issuePage.getSize();
        this.totalElements = issuePage.getTotalElements();
        this.totalPages = issuePage.getTotalPages();
        this.first = issuePage.isFirst();
        this.last = issuePage.isLast();
    }

    // Getters and setters
    public List<IssueResponse> getContent() { return content; }
    public void setContent(List<IssueResponse> content) { this.content = content; }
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
