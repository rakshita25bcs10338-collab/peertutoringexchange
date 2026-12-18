package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository offers;
    private final TutorProfileRepository profiles;

    public TutoringOfferService(TutoringOfferRepository offers, TutorProfileRepository profiles) {
        this.offers = offers;
        this.profiles = profiles;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        TutoringOffer offer = new TutoringOffer();
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description());
        offer.setTopicTags(cleanTags(request.topicTags()));
        offer.setOwner(owner);
        return toResponse(offers.saveAndFlush(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return offers.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOrThrow(id);
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        offer.setTitle(request.title().trim());
        offer.setDescription(request.description());
        replaceTags(offer, request.topicTags());
        offer.setOwner(owner);
        return toResponse(offers.saveAndFlush(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOrThrow(id);

        if (request.title() != null) {
            offer.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            offer.setDescription(request.description());
        }
        if (request.topicTags() != null) {
            replaceTags(offer, request.topicTags());
        }
        if (request.ownerId() != null) {
            offer.setOwner(getOwnerOrThrow(request.ownerId()));
        }
        return toResponse(offers.saveAndFlush(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
        return offers.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!profiles.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner profile " + ownerId + " not found");
        }
        return offers.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private TutoringOffer getOrThrow(Long id) {
        return offers.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing " + id + " not found"));
    }

    private TutorProfile getOwnerOrThrow(Long ownerId) {
        return profiles.findById(ownerId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner profile " + ownerId + " not found"));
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

    private void replaceTags(TutoringOffer offer, Set<String> tags) {
        Set<String> cleaned = cleanTags(tags);
        offer.getTopicTags().clear();
        offer.getTopicTags().addAll(cleaned);
    }

    private TutoringOfferResponse toResponse(TutoringOffer o) {
        return new TutoringOfferResponse(
                o.getId(), o.getTitle(), o.getDescription(),
                new LinkedHashSet<>(o.getTopicTags()), o.getOwner().getId());
    }
}
