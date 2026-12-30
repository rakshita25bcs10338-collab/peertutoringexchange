package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

public class TutoringOfferPatchRequest {

    @Size(min = 2, max = 100)
    private String title;

    @Size(min = 5, max = 1000)
    private String description;

    @Size(max = 10)
    private Set<@NotBlank @Size(max = 40) String> topicTags;

    @Positive
    private Long ownerId;

    @JsonSetter(value = "title", nulls = Nulls.FAIL)
    public void setTitle(String title) {
        this.title = title.trim();
    }

    @JsonSetter(value = "description", nulls = Nulls.FAIL)
    public void setDescription(String description) {
        this.description = description.trim();
    }

    @JsonSetter(value = "topicTags", nulls = Nulls.FAIL)
    public void setTopicTags(Set<String> topicTags) {
        this.topicTags = trimAll(topicTags);
    }

    @JsonSetter(value = "ownerId", nulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public Set<String> topicTags() {
        return topicTags;
    }

    public Long ownerId() {
        return ownerId;
    }

    private static Set<String> trimAll(Set<String> tags) {
        if (tags == null) return null;
        Set<String> out = new LinkedHashSet<>();
        tags.forEach(t -> out.add(t == null ? null : t.trim()));
        return out;
    }
}
