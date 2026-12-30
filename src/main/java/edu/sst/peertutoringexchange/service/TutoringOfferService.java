package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.exception.TutoringOfferNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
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
    public TutoringOfferPageResponse findAll(int page, int size) {
        return toPage(offers.findAll(Paging.byId(page, size)), page, size);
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
    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        return toPage(offers.findDistinctByTag(Paging.tag(tag), Paging.byId(page, size)), page, size);
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwnerOrThrow(ownerId);
        return toPage(offers.findByOwner_Id(ownerId, Paging.byId(page, size)), page, size);
    }

    private TutoringOffer getOrThrow(Long id) {
        return offers.findById(id).orElseThrow(() ->
                new TutoringOfferNotFoundException("Listing " + id + " not found"));
    }

    private TutorProfile getOwnerOrThrow(Long ownerId) {
        return profiles.findById(ownerId).orElseThrow(() ->
                new TutorProfileNotFoundException("Owner profile " + ownerId + " not found"));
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

    private TutoringOfferPageResponse toPage(Page<TutoringOffer> result, int page, int size) {
        return TutoringOfferPageResponse.of(result.getContent().stream().map(this::toResponse).toList(),
                page, size, result.getTotalElements());
    }

    private TutoringOfferResponse toResponse(TutoringOffer o) {
        return new TutoringOfferResponse(
                o.getId(), o.getTitle(), o.getDescription(),
                new LinkedHashSet<>(o.getTopicTags()), o.getOwner().getId());
    }
}
