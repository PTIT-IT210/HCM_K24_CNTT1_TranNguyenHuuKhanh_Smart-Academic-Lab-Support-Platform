package com.re.smartacademic.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

// Bỏ @Getter – thêm getter tường minh để chắc chắn Thymeleaf truy cập được
// Lombok @Getter đôi khi không generate đúng khi class có constructor thủ công
public class PageResponse<T> {

    private final List<T> content;
    private final int currentPage;
    private final int totalPages;
    private final long totalElements;
    private final int pageSize;
    private final boolean first;
    private final boolean last;

    public PageResponse(Page<T> page) {
        this.content       = page.getContent();
        this.currentPage   = page.getNumber();
        this.totalPages    = page.getTotalPages();
        this.totalElements = page.getTotalElements();
        this.pageSize      = page.getSize();
        this.first         = page.isFirst();
        this.last          = page.isLast();
    }

    public List<T> getContent()      { return content; }
    public int getCurrentPage()      { return currentPage; }
    public int getTotalPages()       { return totalPages; }
    public long getTotalElements()   { return totalElements; }
    public int getPageSize()         { return pageSize; }
    public boolean isFirst()         { return first; }
    public boolean isLast()          { return last; }
}