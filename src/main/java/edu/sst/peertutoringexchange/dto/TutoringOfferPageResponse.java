package edu.sst.peertutoringexchange.dto;

import java.util.List;

public record TutoringOfferPageResponse(
        List<TutoringOfferResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {

    public static TutoringOfferPageResponse of(List<TutoringOfferResponse> content, int page, int size, long total) {
        int totalPages = (int) ((total + size - 1) / size);
        return new TutoringOfferPageResponse(content, page, size, total, totalPages,
                page == 0 || total == 0, page >= totalPages - 1);
    }
}
