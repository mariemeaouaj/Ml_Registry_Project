package com.example.mlregistry.service;

import com.example.mlregistry.dto.Views.ListResponse;
import com.example.mlregistry.exception.ApiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.function.Function;

/** Pagination : ?page=1&limit=10, du plus récent au plus ancien. */
final class Paging {
    private Paging() {}

    static Pageable of(int page, int limit, String dateField) {
        if (page < 1 || limit < 1 || limit > 100) {
            throw ApiException.badParams("page >= 1 et 1 <= limit <= 100");
        }
        return PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, dateField));
    }

    static <E, V> ListResponse<V> toResponse(Page<E> p, Function<E, V> mapper) {
        return new ListResponse<>(p.getContent().stream().map(mapper).toList(),
                p.getTotalElements(), p.getNumber() + 1, p.getSize());
    }
}
