package io.javloom.commons.pagination;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Serializable wrapper around Spring's {@link Page}.
 *
 * @param <T> element type
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PageResponse<T> {

    /**
     * Page content.
     */
    private final List<T> content;

    /**
     * Current page number (0-based).
     */
    private final int page;

    /**
     * Number of elements per page.
     */
    private final int size;

    /**
     * Total number of elements across all pages.
     */
    private final long totalElements;

    /**
     * Total number of pages.
     */
    private final int totalPages;

    /**
     * Whether this is the first page.
     */
    private final boolean first;

    /**
     * Whether this is the last page.
     */
    private final boolean last;

    private PageResponse(final Page<T> springPage) {
        this.content = springPage.getContent();
        this.page = springPage.getNumber();
        this.size = springPage.getSize();
        this.totalElements = springPage.getTotalElements();
        this.totalPages = springPage.getTotalPages();
        this.first = springPage.isFirst();
        this.last = springPage.isLast();
    }

    /**
     * Wraps a Spring {@link Page} into a serializable {@link PageResponse}.
     *
     * @param page Spring page
     * @param <T>  element type
     * @return wrapped page response
     */
    public static <T> PageResponse<T> of(final Page<T> page) {
        return new PageResponse<>(page);
    }
}