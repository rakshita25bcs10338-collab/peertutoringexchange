package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = normalizeEmail(request.email());
        assertEmailFree(email, null);

        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio());
        profile.setSubjectTags(cleanTags(request.subjectTags()));
        return toResponse(save(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse findAll(int page, int size) {
        return toPage(repository.findAll(Paging.byId(page, size)), page, size);
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getOrThrow(id);
        String email = normalizeEmail(request.email());
        assertEmailFree(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio());
        replaceTags(profile, request.subjectTags());
        return toResponse(save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getOrThrow(id);

        if (request.name() != null) {
            profile.setName(request.name().trim());
        }
        if (request.email() != null) {
            String email = normalizeEmail(request.email());
            assertEmailFree(email, id);
            profile.setEmail(email);
        }
        if (request.bio() != null) {
            profile.setBio(request.bio());
        }
        if (request.subjectTags() != null) {
            replaceTags(profile, request.subjectTags());
        }
        return toResponse(save(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        return toPage(repository.findDistinctByTag(Paging.tag(tag), Paging.byId(page, size)), page, size);
    }

    private TutorProfile getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new TutorProfileNotFoundException("Profile " + id + " not found"));
    }

    private void assertEmailFree(String email, Long selfId) {
        repository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new DuplicateTutorProfileEmailException("Email already in use");
                });
    }

    private TutorProfile save(TutorProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateTutorProfileEmailException("Email already in use");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Set<String> cleanTags(Set<String> tags) {
        Set<String> cleaned = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                cleaned.add(tag.trim());
            }
        }
        return cleaned;
    }

    private void replaceTags(TutorProfile profile, Set<String> tags) {
        Set<String> cleaned = cleanTags(tags);
        profile.getSubjectTags().clear();
        profile.getSubjectTags().addAll(cleaned);
    }

    private TutorProfilePageResponse toPage(Page<TutorProfile> result, int page, int size) {
        return TutorProfilePageResponse.of(result.getContent().stream().map(this::toResponse).toList(),
                page, size, result.getTotalElements());
    }

    private TutorProfileResponse toResponse(TutorProfile p) {
        return new TutorProfileResponse(
                p.getId(), p.getName(), p.getEmail(), p.getBio(),
                new LinkedHashSet<>(p.getSubjectTags()));
    }
}
