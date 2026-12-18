package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record TutoringOfferPatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 255) String title,
        @Size(max = 2000) String description,
        Set<@NotBlank @Size(max = 255) String> topicTags,
        Long ownerId) {
}
