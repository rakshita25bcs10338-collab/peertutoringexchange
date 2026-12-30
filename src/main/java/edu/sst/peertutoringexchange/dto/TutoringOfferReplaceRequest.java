package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public record TutoringOfferReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String title,
        @NotBlank @Size(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) Set<@NotBlank @Size(max = 40) String> topicTags,
        @NotNull @Positive Long ownerId) {

    public TutoringOfferReplaceRequest {
        title = title == null ? null : title.trim();
        description = description == null ? null : description.trim();
        topicTags = trimAll(topicTags);
    }

    private static Set<String> trimAll(Set<String> tags) {
        if (tags == null) return null;
        Set<String> out = new LinkedHashSet<>();
        tags.forEach(t -> out.add(t == null ? null : t.trim()));
        return out;
    }
}
