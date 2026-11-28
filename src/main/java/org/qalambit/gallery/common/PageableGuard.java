package org.qalambit.gallery.common;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

public final class PageableGuard {

    private static final Set<String> ALLOWED = Set.of("createdAt", "title");

    private PageableGuard() {}

    public static void check(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED.contains(order.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cannot sort by '" + order.getProperty() + "'. Allowed: " + ALLOWED);
            }
        }
    }
}
