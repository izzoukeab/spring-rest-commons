package io.javloom.commons.pagination;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Factory methods for creating {@link Pageable} instances with safe defaults.
 */
public final class PageRequestHelper {

    /**
     * Default zero-based page index.
     */
    public static final int DEFAULT_PAGE = 0;
    /**
     * Default page size when none is provided.
     */
    public static final int DEFAULT_SIZE = 20;
    /**
     * Maximum allowed page size.
     */
    public static final int MAX_SIZE = 100;
    /**
     * Default sort property.
     */
    public static final String DEFAULT_SORT = "id";

    /**
     * Prevents instantiation of utility class.
     */
    private PageRequestHelper() {
    }

    /**
     * Creates a {@link Pageable} with normalized bounds.
     *
     * @param page requested zero-based page index
     * @param size requested page size
     * @return pageable with page >= {@value #DEFAULT_PAGE} and size in [1, {@value #MAX_SIZE}]
     */
    public static Pageable of(final int page, final int size) {
        return PageRequest.of(
                Math.max(page, DEFAULT_PAGE),
                Math.clamp(size, 1, MAX_SIZE)
        );
    }

    /**
     * Creates a sorted {@link Pageable} with normalized bounds.
     *
     * @param page      requested zero-based page index
     * @param size      requested page size
     * @param sortBy    property to sort by
     * @param direction sort direction
     * @return normalized and sorted pageable
     */
    public static Pageable of(final int page, final int size,
                              final String sortBy, final Sort.Direction direction) {
        return PageRequest.of(
                Math.max(page, DEFAULT_PAGE),
                Math.clamp(size, 1, MAX_SIZE),
                Sort.by(direction, sortBy)
        );
    }

    /**
     * Creates the default pageable (page 0, size 20, sorted by id ascending).
     *
     * @return default pageable
     */
    public static Pageable defaultPageable() {
        return of(DEFAULT_PAGE, DEFAULT_SIZE, DEFAULT_SORT, Sort.Direction.ASC);
    }
}