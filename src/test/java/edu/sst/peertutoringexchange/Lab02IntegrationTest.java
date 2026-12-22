package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.peertutoringexchange.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class Lab02IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void lab02SampleWalkthrough_crudSearchPatchAndErrors() throws Exception {
        // 1. Create Asha Rao profile
        MvcResult profileRes = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TutorProfileCreateRequest("Asha Rao", "asha@example.test", "Teaches Java to beginners", Set.of("java")))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andReturn();

        Long profileId = objectMapper.readTree(profileRes.getResponse().getContentAsString()).get("id").asLong();

        // 2. Duplicate email -> 409 Conflict
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TutorProfileCreateRequest("Other", "asha@example.test", "Bio", Set.of("python")))))
                .andExpect(status().isConflict());

        // 3. Create Java collections practice offer
        MvcResult offerRes = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TutoringOfferCreateRequest("Java collections practice", "Beginner exercises on lists and maps", Set.of("collections"), profileId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        Long offerId = objectMapper.readTree(offerRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Mixed-case tag search & empty search
        mockMvc.perform(get("/api/profiles/search").param("tag", "JAVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(profileId.intValue())));

        mockMvc.perform(get("/api/listings/search").param("tag", "CoLlEcTiOnS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(offerId.intValue())));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 5. Retrieve listings by existing owner & unknown owner (404)
        mockMvc.perform(get("/api/listings/by-owner/" + profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(offerId.intValue())));

        mockMvc.perform(get("/api/listings/by-owner/999999"))
                .andExpect(status().isNotFound());

        // 6. PATCH updates only supplied fields and preserves the rest
        mockMvc.perform(patch("/api/listings/" + offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TutoringOfferPatchRequest("Java collections & streams", null, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java collections & streams"))
                .andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"));

        // 7. PUT replaces full editable state
        mockMvc.perform(put("/api/listings/" + offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TutoringOfferReplaceRequest("Java Mastery", "Intermediate OOP and collections", Set.of("java", "oop"), profileId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Mastery"));

        // 8. Invalid input -> 400 Bad Request, Missing record -> 404 Not Found
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TutorProfileCreateRequest("", "not-an-email", "", Set.of()))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/999999"))
                .andExpect(status().isNotFound());
    }
}
