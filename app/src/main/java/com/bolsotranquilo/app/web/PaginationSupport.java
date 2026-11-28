package com.bolsotranquilo.app.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationSupport {

    private static final int MAX_PAGE_SIZE = 50;

    private PaginationSupport() {
    }

    public static Pageable pageable(int page, int size, Sort sort) {
        if (page < 0) {
            throw new IllegalArgumentException("A página não pode ser negativa.");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("O tamanho da página deve estar entre 1 e " + MAX_PAGE_SIZE + ".");
        }
        return PageRequest.of(page, size, sort);
    }
}
