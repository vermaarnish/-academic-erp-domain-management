package com.academic.erp;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class DomainIntegrationTest {

    private static final String API = "/api/domains";
    private static final int UNKNOWN_ID = Integer.MAX_VALUE;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private RequestPostProcessor identity(String role) {
        String email = System.getenv("ERP_TEST_" + role + "_EMAIL");

        if (email == null || email.isBlank()) {
            email = role.toLowerCase() + "@example.com";
        }

        final String loginEmail = email;

        return oidcLogin()
                .idToken(token -> token
                        .claim("email", loginEmail)
                        .claim("email_verified", true)
                        .claim("name", "Test " + role))
                .authorities(
                        new SimpleGrantedAuthority("ROLE_" + role)
                );
    }

    private RequestPostProcessor admin() {
        return identity("ADMIN");
    }

    private RequestPostProcessor user() {
        return identity("USER");
    }

    private String uniqueProgram() {
        return "Test " + UUID.randomUUID()
                .toString().substring(0, 12);
    }

    private String payload(
            String program,
            int capacity,
            String qualification
    ) {
        return String.format(
                "{\"program\":\"%s\",\"batch\":2026,"
                        + "\"capacity\":%d,\"qualification\":\"%s\"}",
                program, capacity, qualification
        );
    }

    private String valid(String program) {
        return payload(program, 25, "B.Tech or equivalent");
    }

    private long createDomain(String program) throws Exception {

        mvc.perform(post(API)
                        .with(admin())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid(program)))
                .andExpect(status().is2xxSuccessful());

        MvcResult result = mvc.perform(get(API).with(admin()))
                .andExpect(status().isOk())
                .andReturn();

        List<Number> ids = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$[?(@.program == '" + program + "')].domainId"
        );

        assertEquals(1, ids.size());

        return ids.get(0).longValue();
    }

    // TEST 1: Unauthenticated access
    @Test
    void unauthenticatedRequestIsRejected() throws Exception {
        mvc.perform(get(API))
                .andExpect(status().isUnauthorized());
    }

    // TEST 2: Admin can view domains
    @Test
    void adminCanListDomains() throws Exception {
        mvc.perform(get(API).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // TEST 3: Normal user can view domains
    @Test
    void normalUserCanListDomains() throws Exception {
        mvc.perform(get(API).with(user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // TEST 4: Admin identity
    @Test
    void adminCanReadCurrentIdentity() throws Exception {
        mvc.perform(get("/api/auth/me").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value(
                        org.hamcrest.Matchers.anyOf(
                                org.hamcrest.Matchers.is("ADMIN"),
                                org.hamcrest.Matchers.is("ROLE_ADMIN")
                        )));
    }

    // TEST 5: Normal user identity
    @Test
    void normalUserCanReadCurrentIdentity() throws Exception {
        mvc.perform(get("/api/auth/me").with(user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value(
                        org.hamcrest.Matchers.anyOf(
                                org.hamcrest.Matchers.is("USER"),
                                org.hamcrest.Matchers.is("ROLE_USER")
                        )));
    }

    // TEST 6: Normal user cannot create a domain
    @Test
    void normalUserCannotCreateDomain() throws Exception {
        mvc.perform(post(API)
                        .with(user())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid(uniqueProgram())))
                .andExpect(status().isForbidden());
    }

    // TEST 7: Normal user cannot edit a domain
    @Test
    void normalUserCannotEditDomain() throws Exception {
        long id = createDomain(uniqueProgram());

        mvc.perform(put(API + "/" + id)
                        .with(user())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid(uniqueProgram())))
                .andExpect(status().isForbidden());
    }

    // TEST 8: Normal user cannot delete a domain
    @Test
    void normalUserCannotDeleteDomain() throws Exception {
        long id = createDomain(uniqueProgram());

        mvc.perform(delete(API + "/" + id)
                        .with(user())
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    // TEST 9: Normal user cannot view enrolled students
    @Test
    void normalUserCannotViewStudents() throws Exception {
        long id = createDomain(uniqueProgram());

        mvc.perform(get(API + "/" + id + "/students")
                        .with(user()))
                .andExpect(status().isForbidden());
    }

    // TEST 10: CSRF protection
    @Test
    void adminWriteWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post(API)
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid(uniqueProgram())))
                .andExpect(status().isForbidden());
    }

    // TEST 11: View individual domain
    @Test
    void domainDetailsAreReturnedToBothRoles() throws Exception {
        String program = uniqueProgram();
        long id = createDomain(program);

        mvc.perform(get(API + "/" + id).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.program").value(program));

        mvc.perform(get(API + "/" + id).with(user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.program").value(program));
    }

    // TEST 12: Nonexistent domain
    @Test
    void unknownDomainReturnsNotFound() throws Exception {
        mvc.perform(get(API + "/" + UNKNOWN_ID).with(admin()))
                .andExpect(status().isNotFound());
    }

    // TEST 13: Newly created domain has no students
    @Test
    void newDomainHasNoStudents() throws Exception {
        long id = createDomain(uniqueProgram());

        mvc.perform(get(API + "/" + id + "/students")
                        .with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // TEST 14: Create domain and calculate available seats
    @Test
    void createDomainPersistsAndCalculatesSeats() throws Exception {
        String program = uniqueProgram();
        long id = createDomain(program);

        mvc.perform(get(API + "/" + id).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.program").value(program))
                .andExpect(jsonPath("$.capacity").value(25))
                .andExpect(jsonPath("$.enrolledStudents").value(0))
                .andExpect(jsonPath("$.availableSeats").value(25));
    }

    // TEST 15: Duplicate domain
    @Test
    void duplicateDomainIsRejected() throws Exception {
        String program = uniqueProgram();

        createDomain(program);

        mvc.perform(post(API)
                        .with(admin())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid(program)))
                .andExpect(status().isConflict());
    }

    // TEST 16: Empty program name
    @Test
    void blankProgramIsRejected() throws Exception {
        mvc.perform(post(API)
                        .with(admin())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid(" ")))
                .andExpect(status().isBadRequest());
    }

    // TEST 17: Empty qualification
    @Test
    void blankQualificationIsRejected() throws Exception {
        mvc.perform(post(API)
                        .with(admin())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(uniqueProgram(), 25, "")))
                .andExpect(status().isBadRequest());
    }

    // TEST 18: Zero and negative capacity
    @Test
    void zeroAndNegativeCapacityAreRejected() throws Exception {
        for (int capacity : new int[]{0, -5}) {
            mvc.perform(post(API)
                            .with(admin())
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload(
                                    uniqueProgram(),
                                    capacity,
                                    "B.Tech or equivalent"
                            )))
                    .andExpect(status().isBadRequest());
        }
    }

    // TEST 19: Missing and malformed request body
    @Test
    void missingAndMalformedBodyAreRejected() throws Exception {
        mvc.perform(post(API)
                        .with(admin())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        mvc.perform(post(API)
                        .with(admin())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest());
    }

    // TEST 20: Update domain
    @Test
    void adminCanUpdateDomain() throws Exception {
        long id = createDomain(uniqueProgram());
        String changed = uniqueProgram();

        mvc.perform(put(API + "/" + id)
                        .with(admin())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(
                                changed, 40, "B.Tech or equivalent"
                        )))
                .andExpect(status().is2xxSuccessful());

        mvc.perform(get(API + "/" + id).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.program").value(changed))
                .andExpect(jsonPath("$.capacity").value(40))
                .andExpect(jsonPath("$.availableSeats").value(40));
    }

    // TEST 21: Delete an empty domain
    @Test
    void adminCanDeleteEmptyDomain() throws Exception {
        long id = createDomain(uniqueProgram());

        mvc.perform(delete(API + "/" + id)
                        .with(admin())
                        .with(csrf()))
                .andExpect(status().is2xxSuccessful());

        mvc.perform(get(API + "/" + id).with(admin()))
                .andExpect(status().isNotFound());
    }

    // TEST 22: Delete nonexistent domain
    @Test
    void deleteUnknownDomainReturnsNotFound() throws Exception {
        mvc.perform(delete(API + "/" + UNKNOWN_ID)
                        .with(admin())
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}
