package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.JsonNode;
import edu.sst.peertutoringexchange.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Lab02IntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void lab02SampleWalkthrough_crudSearchPatchAndErrors() {
        // 1. Create Asha Rao profile
        ResponseEntity<TutorProfileResponse> createProfile = restTemplate.postForEntity(
                "/api/profiles",
                new TutorProfileCreateRequest("Asha Rao", "asha@example.test", "Teaches Java to beginners", Set.of("java")),
                TutorProfileResponse.class
        );
        assertThat(createProfile.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long profileId = createProfile.getBody().id();

        // 2. Duplicate email -> 409 Conflict
        ResponseEntity<JsonNode> dupEmail = restTemplate.postForEntity(
                "/api/profiles",
                new TutorProfileCreateRequest("Other", "asha@example.test", "Bio", Set.of("python")),
                JsonNode.class
        );
        assertThat(dupEmail.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        // 3. Create Java collections practice offer
        ResponseEntity<TutoringOfferResponse> createOffer = restTemplate.postForEntity(
                "/api/listings",
                new TutoringOfferCreateRequest("Java collections practice", "Beginner exercises on lists and maps", Set.of("collections"), profileId),
                TutoringOfferResponse.class
        );
        assertThat(createOffer.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long offerId = createOffer.getBody().id();

        // 4. Mixed-case tag search & empty search
        ResponseEntity<TutorProfileResponse[]> profileSearch = restTemplate.getForEntity("/api/profiles/search?tag=JAVA", TutorProfileResponse[].class);
        assertThat(profileSearch.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(profileSearch.getBody()).extracting(TutorProfileResponse::id).contains(profileId);

        ResponseEntity<TutoringOfferResponse[]> offerSearch = restTemplate.getForEntity("/api/listings/search?tag=CoLlEcTiOnS", TutoringOfferResponse[].class);
        assertThat(offerSearch.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(offerSearch.getBody()).extracting(TutoringOfferResponse::id).contains(offerId);

        ResponseEntity<TutoringOfferResponse[]> emptySearch = restTemplate.getForEntity("/api/listings/search?tag=nonexistent", TutoringOfferResponse[].class);
        assertThat(emptySearch.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(emptySearch.getBody()).isEmpty();

        // 5. Retrieve listings by existing owner & unknown owner (404)
        ResponseEntity<TutoringOfferResponse[]> byOwner = restTemplate.getForEntity("/api/listings/by-owner/" + profileId, TutoringOfferResponse[].class);
        assertThat(byOwner.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(byOwner.getBody()).extracting(TutoringOfferResponse::id).containsExactly(offerId);

        ResponseEntity<JsonNode> unknownOwner = restTemplate.getForEntity("/api/listings/by-owner/999999", JsonNode.class);
        assertThat(unknownOwner.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        // 6. PATCH updates only supplied fields and preserves the rest
        ResponseEntity<TutoringOfferResponse> patched = restTemplate.exchange(
                "/api/listings/" + offerId,
                HttpMethod.PATCH,
                new HttpEntity<>(new TutoringOfferPatchRequest("Java collections & streams", null, null, null)),
                TutoringOfferResponse.class
        );
        assertThat(patched.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(patched.getBody().title()).isEqualTo("Java collections & streams");
        assertThat(patched.getBody().description()).isEqualTo("Beginner exercises on lists and maps");

        // 7. PUT replaces full editable state
        ResponseEntity<TutoringOfferResponse> replaced = restTemplate.exchange(
                "/api/listings/" + offerId,
                HttpMethod.PUT,
                new HttpEntity<>(new TutoringOfferReplaceRequest("Java Mastery", "Intermediate OOP and collections", Set.of("java", "oop"), profileId)),
                TutoringOfferResponse.class
        );
        assertThat(replaced.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(replaced.getBody().title()).isEqualTo("Java Mastery");

        // 8. Invalid input -> 400 Bad Request, Missing record -> 404 Not Found
        ResponseEntity<JsonNode> invalid = restTemplate.postForEntity(
                "/api/profiles",
                new TutorProfileCreateRequest("", "not-an-email", "", Set.of()),
                JsonNode.class
        );
        assertThat(invalid.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<JsonNode> missing = restTemplate.getForEntity("/api/profiles/999999", JsonNode.class);
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
