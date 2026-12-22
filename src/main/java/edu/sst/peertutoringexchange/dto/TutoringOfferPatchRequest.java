package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Size;

import java.util.Set;

public record TutoringOfferPatchRequest(
        @Size(min = 1, max = 150) String title,
        @Size(min = 1, max = 1000) String description,
        Set<String> topicTags,
        Long ownerId
) {
}
