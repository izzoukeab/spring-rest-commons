package io.javloom.commons.pagination;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class PageRequestHelperTest {

    @Test
    // Verifies default pageable values: first page, default size, and ascending id sort.
    void should_return_default_pageable() {
        Pageable pageable = PageRequestHelper.defaultPageable();
        assertThat(pageable.getPageNumber()).isEqualTo(0);
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(Objects.requireNonNull(pageable.getSort().getOrderFor("id")).getDirection())
                .isEqualTo(Sort.Direction.ASC);
    }

    @Test
    // Verifies requested size is capped at the configured maximum.
    void should_cap_size_at_max() {
        Pageable pageable = PageRequestHelper.of(0, 999);
        assertThat(pageable.getPageSize()).isEqualTo(PageRequestHelper.MAX_SIZE);
    }

    @Test
    // Verifies size lower bound is enforced to 1.
    void should_set_minimum_size_to_one() {
        Pageable pageable = PageRequestHelper.of(0, 0);
        assertThat(pageable.getPageSize()).isEqualTo(1);
    }

    @Test
    // Verifies negative page numbers are normalized to page 0.
    void should_set_minimum_page_to_zero_when_negative() {
        Pageable pageable = PageRequestHelper.of(-5, 10);
        assertThat(pageable.getPageNumber()).isEqualTo(0);
    }

    @Test
    // Verifies descending sort direction is applied to the requested field.
    void should_apply_sort_direction_desc() {
        Pageable pageable = PageRequestHelper.of(0, 10, "name", Sort.Direction.DESC);
        assertThat(Objects.requireNonNull(pageable.getSort().getOrderFor("name")).getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    // Verifies ascending sort direction is applied to the requested field.
    void should_apply_sort_direction_asc() {
        Pageable pageable = PageRequestHelper.of(0, 10, "name", Sort.Direction.ASC);
        assertThat(Objects.requireNonNull(pageable.getSort().getOrderFor("name")).getDirection())
                .isEqualTo(Sort.Direction.ASC);
    }

    @Test
    // Verifies the requested sort field is present in the pageable sort order.
    void should_apply_sort_field() {
        Pageable pageable = PageRequestHelper.of(0, 10, "createdAt", Sort.Direction.ASC);
        assertThat(pageable.getSort().getOrderFor("createdAt")).isNotNull();
    }
}