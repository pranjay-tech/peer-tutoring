package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.ApiException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TutorProfileService {

    private final TutorProfileRepository profileRepository;

    public TutorProfileService(TutorProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (profileRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw ApiException.conflict("Contact email is already in use");
        }

        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(normalizedEmail);
        profile.setBio(request.bio().trim());
        profile.setSubjectTags(normalizeTags(request.subjectTags()));

        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        TutorProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("TutorProfile not found: " + id));
        return toResponse(profile);
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("TutorProfile not found: " + id));
        String normalizedEmail = request.email().trim().toLowerCase();
        profileRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw ApiException.conflict("Contact email is already in use");
                });

        profile.setName(request.name().trim());
        profile.setEmail(normalizedEmail);
        profile.setBio(request.bio().trim());
        profile.setSubjectTags(normalizeTags(request.subjectTags()));

        return toResponse(profileRepository.save(profile));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("TutorProfile not found: " + id));

        if (request.name() != null) {
            profile.setName(request.name().trim());
        }
        if (request.email() != null) {
            String normalizedEmail = request.email().trim().toLowerCase();
            profileRepository.findByEmailIgnoreCase(normalizedEmail)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw ApiException.conflict("Contact email is already in use");
                    });
            profile.setEmail(normalizedEmail);
        }
        if (request.bio() != null) {
            profile.setBio(request.bio().trim());
        }
        if (request.subjectTags() != null) {
            Set<String> normalized = normalizeTags(request.subjectTags());
            if (normalized.isEmpty()) {
                throw ApiException.badRequest("subjectTags cannot be empty when provided");
            }
            profile.setSubjectTags(normalized);
        }

        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return profileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private Set<String> normalizeTags(Set<String> tags) {
        return tags.stream()
                .filter(t -> t != null && !t.isBlank())
                .map(String::trim)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                profile.getSubjectTags()
        );
    }
}
