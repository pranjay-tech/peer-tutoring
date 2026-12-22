package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record TutorProfilePatchRequest(
        @Size(min = 1, max = 120) String name,
        @Email String email,
        @Size(min = 1, max = 1000) String bio,
        Set<String> subjectTags
) {
}
