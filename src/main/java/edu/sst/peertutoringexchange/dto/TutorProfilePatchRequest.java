package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public class TutorProfilePatchRequest {

    @Size(min = 2, max = 100)
    private String name;

    @Email @Size(min = 1, max = 254)
    private String email;

    @Size(min = 5, max = 1000)
    private String bio;

    @Size(max = 10)
    private Set<@NotBlank @Size(max = 40) String> subjectTags;

    @JsonSetter(value = "name", nulls = Nulls.FAIL)
    public void setName(String name) {
        this.name = name.trim();
    }

    @JsonSetter(value = "email", nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = email.trim();
    }

    @JsonSetter(value = "bio", nulls = Nulls.FAIL)
    public void setBio(String bio) {
        this.bio = bio.trim();
    }

    @JsonSetter(value = "subjectTags", nulls = Nulls.FAIL)
    public void setSubjectTags(Set<String> subjectTags) {
        this.subjectTags = trimAll(subjectTags);
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public String bio() {
        return bio;
    }

    public Set<String> subjectTags() {
        return subjectTags;
    }

    private static Set<String> trimAll(Set<String> tags) {
        if (tags == null) return null;
        Set<String> out = new LinkedHashSet<>();
        tags.forEach(t -> out.add(t == null ? null : t.trim()));
        return out;
    }
}
