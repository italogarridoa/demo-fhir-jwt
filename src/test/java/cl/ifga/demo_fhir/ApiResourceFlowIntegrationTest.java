package cl.ifga.demo_fhir;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiResourceFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void createsAndReadsClinicalResourcesThroughApiAndFhir() throws Exception {
        String authorization = "Bearer " + loginAndGetToken();
        String suffix = UUID.randomUUID().toString();
        String patientIdentifier = "TEST-PATIENT-" + suffix;
        String practitionerIdentifier = "TEST-PRACTITIONER-" + suffix;

        MvcResult patientCreated = mockMvc.perform(post("/api/patients")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "identifier", patientIdentifier,
                                "givenName", "Ana",
                                "familyName", "Perez",
                                "birthDate", "1990-05-20",
                                "gender", "female"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.identifier").value(patientIdentifier))
                .andReturn();
        long patientId = responseId(patientCreated);

        mockMvc.perform(get("/api/patients/{id}", patientId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(patientId))
                .andExpect(jsonPath("$.givenName").value("Ana"))
                .andExpect(jsonPath("$.familyName").value("Perez"));
        assertFhirResource("/fhir/Patient/{id}", patientId, "Patient", authorization);

        MvcResult practitionerCreated = mockMvc.perform(post("/api/practitioners")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "identifier", practitionerIdentifier,
                                "name", "Dra. Maria Soto",
                                "specialty", "Medicina general"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.identifier").value(practitionerIdentifier))
                .andReturn();
        long practitionerId = responseId(practitionerCreated);

        mockMvc.perform(get("/api/practitioners/{id}", practitionerId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(practitionerId))
                .andExpect(jsonPath("$.name").value("Dra. Maria Soto"));
        assertFhirResource("/fhir/Practitioner/{id}", practitionerId, "Practitioner", authorization);

        OffsetDateTime appointmentStart = OffsetDateTime.now().plusDays(1).withNano(0);
        OffsetDateTime appointmentEnd = appointmentStart.plusMinutes(30);
        MvcResult appointmentCreated = mockMvc.perform(post("/api/appointments")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "patientId", patientId,
                                "practitionerId", practitionerId,
                                "startAt", appointmentStart.toString(),
                                "endAt", appointmentEnd.toString()
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").value(patientId))
                .andExpect(jsonPath("$.practitionerId").value(practitionerId))
                .andReturn();
        long appointmentId = responseId(appointmentCreated);

        mockMvc.perform(get("/api/appointments/{id}", appointmentId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(appointmentId))
                .andExpect(jsonPath("$.patientId").value(patientId))
                .andExpect(jsonPath("$.practitionerId").value(practitionerId));
        mockMvc.perform(get("/fhir/Appointment/{id}", appointmentId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("application/fhir+json")))
                .andExpect(jsonPath("$.resourceType").value("Appointment"))
                .andExpect(jsonPath("$.id").value(Long.toString(appointmentId)))
                .andExpect(jsonPath("$.status").value("booked"))
                .andExpect(jsonPath("$.participant[0].actor.reference").value("Patient/" + patientId))
                .andExpect(jsonPath("$.participant[1].actor.reference").value("Practitioner/" + practitionerId));

        OffsetDateTime encounterStart = appointmentEnd;
        OffsetDateTime encounterEnd = encounterStart.plusMinutes(30);
        MvcResult encounterCreated = mockMvc.perform(post("/api/encounters")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "appointmentId", appointmentId,
                                "startAt", encounterStart.toString(),
                                "endAt", encounterEnd.toString(),
                                "status", "finished"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.appointmentId").value(appointmentId))
                .andExpect(jsonPath("$.status").value("finished"))
                .andReturn();
        long encounterId = responseId(encounterCreated);

        mockMvc.perform(get("/api/encounters/{id}", encounterId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(encounterId))
                .andExpect(jsonPath("$.appointmentId").value(appointmentId))
                .andExpect(jsonPath("$.status").value("finished"));
        mockMvc.perform(get("/fhir/Encounter/{id}", encounterId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("application/fhir+json")))
                .andExpect(jsonPath("$.resourceType").value("Encounter"))
                .andExpect(jsonPath("$.id").value(Long.toString(encounterId)))
                .andExpect(jsonPath("$.appointment[0].reference").value("Appointment/" + appointmentId))
                .andExpect(jsonPath("$.subject.reference").value("Patient/" + patientId));
    }

    private String loginAndGetToken() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "admin", "password", "admin123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();

        return objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .path("accessToken")
                .asText();
    }

    private void assertFhirResource(String path, long id, String resourceType, String authorization) throws Exception {
        mockMvc.perform(get(path, id)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("application/fhir+json")))
                .andExpect(jsonPath("$.resourceType").value(resourceType))
                .andExpect(jsonPath("$.id").value(Long.toString(id)));
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private long responseId(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("id")
                .asLong();
    }
}