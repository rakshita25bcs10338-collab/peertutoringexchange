package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record TutorProfilePatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 255) String name,
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Email @Size(max = 255) String email,
        @Size(max = 2000) String bio,
        Set<@NotBlank @Size(max = 255) String> subjectTags) {
}
