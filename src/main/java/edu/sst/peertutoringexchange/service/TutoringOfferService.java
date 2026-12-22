package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.ApiException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TutoringOfferService {

    private final TutoringOfferRepository offerRepository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(
            TutoringOfferRepository offerRepository,
            TutorProfileRepository profileRepository
    ) {
        this.offerRepository = offerRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = profileRepository.findById(request.ownerId())
                .orElseThrow(() -> ApiException.notFound("Owner TutorProfile not found: " + request.ownerId()));

        TutoringOffer offer = new TutoringOffer();
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTopicTags(normalizeTags(request.topicTags()));
        offer.setOwner(owner);

        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return offerRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        TutoringOffer offer = offerRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("TutoringOffer not found: " + id));
        return toResponse(offer);
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = offerRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("TutoringOffer not found: " + id));

        TutorProfile newOwner = profileRepository.findById(request.ownerId())
                .orElseThrow(() -> ApiException.notFound("Owner TutorProfile not found: " + request.ownerId()));

        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTopicTags(normalizeTags(request.topicTags()));
        offer.setOwner(newOwner);

        return toResponse(offerRepository.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = offerRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("TutoringOffer not found: " + id));

        if (request.title() != null) {
            offer.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            offer.setDescription(request.description().trim());
        }
        if (request.topicTags() != null) {
            Set<String> normalized = normalizeTags(request.topicTags());
            if (normalized.isEmpty()) {
                throw ApiException.badRequest("topicTags cannot be empty when provided");
            }
            offer.setTopicTags(normalized);
        }
        if (request.ownerId() != null) {
            TutorProfile newOwner = profileRepository.findById(request.ownerId())
                    .orElseThrow(() -> ApiException.notFound("Owner TutorProfile not found: " + request.ownerId()));
            offer.setOwner(newOwner);
        }

        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return offerRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw ApiException.notFound("Owner TutorProfile not found: " + ownerId);
        }
        return offerRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private Set<String> normalizeTags(Set<String> tags) {
        return tags.stream()
                .filter(t -> t != null && !t.isBlank())
                .map(String::trim)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                offer.getTopicTags(),
                offer.getOwner().getId(),
                offer.getOwner().getName()
        );
    }
}
