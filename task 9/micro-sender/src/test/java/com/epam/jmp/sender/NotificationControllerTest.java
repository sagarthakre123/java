package com.epam.jmp.sender;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@Import(NotificationControllerTestConfiguration.class)
class NotificationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationPublisher publisher;

    @Test
    void acceptsAndPublishesValidNotifications() throws Exception {
        mockMvc.perform(post("/notification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":"Ada Lovelace","message":"Hello"}
                                """))
                .andExpect(status().isAccepted());

        verify(publisher).publish(new NotificationRequest("Ada Lovelace", "Hello"));
    }

    @Test
    void rejectsBlankNotificationFields() throws Exception {
        mockMvc.perform(post("/notification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":" ","message":"Hello"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
