package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public record TutorProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String bio,
        @NotNull @Size(max = 10) Set<@NotBlank @Size(max = 40) String> subjectTags) {

    public TutorProfileReplaceRequest {
        name = name == null ? null : name.trim();
        email = email == null ? null : email.trim();
        bio = bio == null ? null : bio.trim();
        subjectTags = trimAll(subjectTags);
    }

    private static Set<String> trimAll(Set<String> tags) {
        if (tags == null) return null;
        Set<String> out = new LinkedHashSet<>();
        tags.forEach(t -> out.add(t == null ? null : t.trim()));
        return out;
    }
}
