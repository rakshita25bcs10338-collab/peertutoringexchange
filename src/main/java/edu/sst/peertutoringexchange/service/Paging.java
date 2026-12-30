package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

final class Paging {

    private Paging() {
    }

    static Pageable byId(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("page must be 0 or more and size must be 1 to 100");
        }
        // keeps a huge page number from overflowing the database offset
        int safePage = Math.min(page, Integer.MAX_VALUE / size);
        return PageRequest.of(safePage, size, Sort.by("id").ascending());
    }

    static String tag(String tag) {
        if (tag == null || tag.isBlank() || tag.trim().length() > 40) {
            throw new InvalidRequestException("tag must be 1 to 40 characters");
        }
        return tag.trim();
    }
}
