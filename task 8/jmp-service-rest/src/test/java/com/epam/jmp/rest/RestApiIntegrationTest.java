package com.epam.jmp.rest;

import com.epam.jmp.service.impl.SubscriptionRepository;
import com.epam.jmp.service.impl.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:rest-api;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.open-in-view=false"
})
@AutoConfigureMockMvc
class RestApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clearDatabase() {
        subscriptionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsUpdatesListsAndDeletesUsersUsingRestAndHypermedia() throws Exception {
        String created = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":999,"name":"Ada","surname":"Lovelace","birthday":"1815-12-10"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id", not(999)))
                .andExpect(jsonPath("$.name", is("Ada")))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long id = JsonTestSupport.readId(created);

        mockMvc.perform(put("/api/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"name":"Augusta","surname":"Lovelace","birthday":"1815-12-10"}
                                """.formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Augusta")));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.userResponseDtoList[0].name", is("Augusta")));

        mockMvc.perform(delete("/api/users/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void createsAndUpdatesSubscriptionsUsingJPAAndConverters() throws Exception {
        long firstUserId = createUser("Ada");
        long secondUserId = createUser("Grace");
        String created = mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":999,"userId":%d}
                                """.formatted(firstUserId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", not(999)))
                .andExpect(jsonPath("$.userId", is((int) firstUserId)))
                .andExpect(jsonPath("$.startDate").exists())
                .andExpect(jsonPath("$._links.user.href").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long subscriptionId = JsonTestSupport.readId(created);
        String startDate = JsonTestSupport.readString(created, "startDate");

        mockMvc.perform(put("/api/subscriptions/{id}", subscriptionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"userId":%d}
                                """.formatted(subscriptionId, secondUserId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is((int) secondUserId)))
                .andExpect(jsonPath("$.startDate", is(startDate)));

        mockMvc.perform(get("/api/subscriptions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.subscriptionResponseDtoList[0].userId",
                        is((int) secondUserId)));
        mockMvc.perform(delete("/api/subscriptions/{id}", subscriptionId))
                .andExpect(status().isNoContent());
    }

    @Test
    void ignoresRequestIdsOnCreateAndRejectsMismatchedUpdateIds() throws Exception {
        long id = createUser("Katherine");
        mockMvc.perform(put("/api/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"name":"Wrong","surname":"Id","birthday":"1918-05-26"}
                                """.formatted(id + 1)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Missing","surname":"Date"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exposesOpenApiAndRichardsonLevelExamples() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/users']").exists());

        long userId = createUser("Katherine");
        mockMvc.perform(post("/api/maturity/level0/getUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d}
                                """.formatted(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Katherine")));
        mockMvc.perform(post("/api/maturity/level1/users/{id}/get", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.surname", is("Test")));

        String subscription = mockMvc.perform(post("/api/maturity/level0/createSubscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":500,"userId":%d}
                                """.formatted(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is((int) userId)))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long subscriptionId = JsonTestSupport.readId(subscription);
        mockMvc.perform(post("/api/maturity/level1/subscriptions/{id}/get", subscriptionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) subscriptionId)));
    }

    @Test
    void deletingUserAlsoRemovesTheirSubscriptions() throws Exception {
        long userId = createUser("Grace");
        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":%d}
                                """.formatted(userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/subscriptions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded").doesNotExist());
    }

    private long createUser(String name) throws Exception {
        String response = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","surname":"Test","birthday":"2000-01-01"}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonTestSupport.readId(response);
    }
}
