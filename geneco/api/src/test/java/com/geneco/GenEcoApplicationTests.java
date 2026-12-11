package com.geneco;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "geneco.storage.mongo-timeout-ms=200",
    "spring.data.mongodb.uri=mongodb://localhost:27999/geneco_test"
})
class GenEcoApplicationTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void healthAndStatsShouldBeUp() throws Exception {
    mockMvc.perform(get("/api/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"))
        .andExpect(jsonPath("$.storage").isNotEmpty());

    mockMvc.perform(get("/api/stats"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.companiesTracked", greaterThanOrEqualTo(500)))
        .andExpect(jsonPath("$.opportunitiesCount", greaterThanOrEqualTo(5)));
  }

  @Test
  void authRegisterLoginAndMeFlow() throws Exception {
    String email = "testuser" + System.currentTimeMillis() + "@geneco.org";
    String registerPayload = String.format(
        "{\"name\":\"Alex Rivera\",\"email\":\"%s\",\"password\":\"SecurePass123!\"}", email);

    MvcResult regRes = mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(registerPayload))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.token").isNotEmpty())
        .andExpect(jsonPath("$.user.email").value(email))
        .andReturn();

    JsonNode regJson = objectMapper.readTree(regRes.getResponse().getContentAsString());
    String token = regJson.get("token").asText();

    mockMvc.perform(get("/api/auth/me")
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(email))
        .andExpect(jsonPath("$.name").value("Alex Rivera"));

    String loginPayload = String.format("{\"email\":\"%s\",\"password\":\"SecurePass123!\"}", email);
    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(loginPayload))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isNotEmpty());

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"demo@geneco.org\",\"password\":\"wrong\"}"))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(post("/api/auth/demo"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.user.email").value("demo@geneco.org"));
  }

  @Test
  void payEquityComparisonAndStatsWork() throws Exception {
    mockMvc.perform(get("/api/pay-equity/stats"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.industryBreakdown", hasSize(greaterThanOrEqualTo(4))));

    String compareBody = """
        {
          "jobTitle": "Software Engineer",
          "industry": "tech",
          "experience": 5,
          "salary": 85000,
          "gender": "female",
          "location": "New York, NY",
          "saveSubmission": true
        }
        """;

    mockMvc.perform(post("/api/pay-equity/compare")
            .contentType(MediaType.APPLICATION_JSON)
            .content(compareBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.industry").value("Technology"))
        .andExpect(jsonPath("$.userSalary").value(85000))
        .andExpect(jsonPath("$.maleAverage", greaterThan(0)))
        .andExpect(jsonPath("$.femaleAverage", greaterThan(0)))
        .andExpect(jsonPath("$.insight", containsString("Software Engineer")));

    mockMvc.perform(post("/api/pay-equity/compare")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"jobTitle\":\"\",\"industry\":\"tech\",\"salary\":-5,\"location\":\"NY\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void opportunitiesSearchAndApplyWork() throws Exception {
    mockMvc.perform(get("/api/opportunities")
            .param("type", "grant")
            .param("page", "0")
            .param("size", "6"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items", hasSize(greaterThanOrEqualTo(1))))
        .andExpect(jsonPath("$.items[0].type").value("Grant"));

    String applyBody = """
        {
          "applicantName": "Priya Sharma",
          "applicantEmail": "priya@example.org",
          "note": "Excited to contribute to inclusive analytics."
        }
        """;

    mockMvc.perform(post("/api/opportunities/opp-1/apply")
            .contentType(MediaType.APPLICATION_JSON)
            .content(applyBody))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.opportunityTitle").isNotEmpty())
        .andExpect(jsonPath("$.message", containsString("successfully")));

    mockMvc.perform(get("/api/opportunities/non-existent-id"))
        .andExpect(status().isNotFound());
  }

  @Test
  void policySimulationAndComparisonWork() throws Exception {
    String simBody = """
        {
          "name": "Flexible Care Pilot",
          "policyType": "flexible-work",
          "focus": "Corporate",
          "investment": 600000,
          "timeframe": 5,
          "intensity": "moderate"
        }
        """;

    MvcResult simRes = mockMvc.perform(post("/api/policy-simulator/simulate")
            .contentType(MediaType.APPLICATION_JSON)
            .content(simBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").isNotEmpty())
        .andExpect(jsonPath("$.labels", hasSize(6)))
        .andExpect(jsonPath("$.roiPercentage", greaterThan(0.0)))
        .andReturn();

    String simId = objectMapper.readTree(simRes.getResponse().getContentAsString()).get("id").asText();

    mockMvc.perform(post("/api/policy-simulator/compare")
            .param("simulation1Id", "sim-equal-pay-default")
            .param("simulation2Id", simId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.simulation1.id").value("sim-equal-pay-default"))
        .andExpect(jsonPath("$.simulation2.id").value(simId))
        .andExpect(jsonPath("$.deltas.roiDeltaPct").isNumber());
  }

  @Test
  void advocacyStoriesSupportCommentCampaignAndNewsletterWork() throws Exception {
    String storyBody = """
        {
          "title": "Closing Our Team Pay Gap",
          "category": "Salary Negotiations",
          "content": "We ran an internal pay band audit and resolved disparities across six engineering levels.",
          "isAnonymous": true
        }
        """;

    MvcResult created = mockMvc.perform(post("/api/advocacy/stories")
            .contentType(MediaType.APPLICATION_JSON)
            .content(storyBody))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.author").value("Anonymous"))
        .andExpect(jsonPath("$.isAnonymous").value(true))
        .andReturn();

    String storyId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

    mockMvc.perform(put("/api/advocacy/stories/" + storyId + "/support"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.supports").value(1));

    mockMvc.perform(post("/api/advocacy/stories/" + storyId + "/comments")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"userId\":\"Jordan\",\"text\":\"Thank you for sharing this!\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.comments", hasSize(1)));

    mockMvc.perform(get("/api/advocacy/campaigns"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

    mockMvc.perform(post("/api/advocacy/campaigns/camp-1/join"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.currentSupporters", greaterThan(3840)));

    mockMvc.perform(post("/api/advocacy/newsletter/subscribe")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"advocate@geneco.org\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.subscribed").value(true));

    mockMvc.perform(get("/api/advocacy/stories/missing-story"))
        .andExpect(status().isNotFound());
  }
}
