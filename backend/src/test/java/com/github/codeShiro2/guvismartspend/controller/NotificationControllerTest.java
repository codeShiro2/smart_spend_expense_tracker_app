package com.github.codeShiro2.guvismartspend.controller;

import com.github.codeShiro2.guvismartspend.dto.NotificationDTO;
import com.github.codeShiro2.guvismartspend.services.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;


    // =========================
    // GET ALL NOTIFICATIONS
    // =========================

    @Test
    void getAll_shouldReturnNotifications() throws Exception {

        NotificationDTO notification1 = new NotificationDTO(
                1L,
                "EXPENSE",
                "Expense Added",
                "Your expense was added successfully",
                LocalDateTime.of(2026, 8, 10, 10, 30)
        );

        NotificationDTO notification2 = new NotificationDTO(
                2L,
                "BUDGET",
                "Budget Alert",
                "You have exceeded your monthly budget",
                LocalDateTime.of(2026, 8, 10, 11, 0)
        );

        when(notificationService.getAll(1L))
                .thenReturn(List.of(notification1, notification2));

        mockMvc.perform(get("/api/notifications")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))

                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"))
                .andExpect(jsonPath("$[0].title").value("Expense Added"))
                .andExpect(jsonPath("$[0].message")
                        .value("Your expense was added successfully"))

                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].type").value("BUDGET"))
                .andExpect(jsonPath("$[1].title").value("Budget Alert"));

        verify(notificationService).getAll(1L);
    }


    @Test
    void getAll_shouldReturnEmptyList_whenNoNotificationsExist()
            throws Exception {

        when(notificationService.getAll(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notifications")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(notificationService).getAll(1L);
    }


    @Test
    void getAll_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .getAll(anyLong());
    }


    @Test
    void getAll_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/notifications")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .getAll(anyLong());
    }


    // =========================
    // GET UNREAD
    // =========================

    @Test
    void getUnread_shouldReturnUnreadNotifications() throws Exception {

        NotificationDTO notification = new NotificationDTO(
                3L,
                "BUDGET",
                "Budget Warning",
                "You are close to your monthly budget",
                LocalDateTime.of(2026, 8, 10, 12, 0)
        );

        when(notificationService.getUnread(1L))
                .thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications/unread")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].type").value("BUDGET"))
                .andExpect(jsonPath("$[0].title").value("Budget Warning"))
                .andExpect(jsonPath("$[0].message")
                        .value("You are close to your monthly budget"));

        verify(notificationService).getUnread(1L);
    }


    @Test
    void getUnread_shouldReturnEmptyList_whenNoUnreadNotificationsExist()
            throws Exception {

        when(notificationService.getUnread(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notifications/unread")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(notificationService).getUnread(1L);
    }


    @Test
    void getUnread_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/notifications/unread"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .getUnread(anyLong());
    }


    @Test
    void getUnread_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/notifications/unread")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .getUnread(anyLong());
    }


    // =========================
    // MARK AS READ
    // =========================

    @Test
    void markAsRead_shouldReturnNoContent() throws Exception {

        doNothing().when(notificationService)
                .markAsRead(1L, 1L);

        mockMvc.perform(patch("/api/notifications/1/read")
                        .param("userId", "1"))
                .andExpect(status().isNoContent());

        verify(notificationService)
                .markAsRead(1L, 1L);
    }


    @Test
    void markAsRead_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(patch("/api/notifications/1/read"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .markAsRead(anyLong(), anyLong());
    }


    @Test
    void markAsRead_shouldRejectInvalidId() throws Exception {

        mockMvc.perform(patch("/api/notifications/abc/read")
                        .param("userId", "1"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .markAsRead(anyLong(), anyLong());
    }


    @Test
    void markAsRead_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(patch("/api/notifications/1/read")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .markAsRead(anyLong(), anyLong());
    }


    // =========================
    // MARK ALL AS READ
    // =========================

    @Test
    void markAllAsRead_shouldReturnNoContent() throws Exception {

        doNothing().when(notificationService)
                .markAllAsRead(1L);

        mockMvc.perform(patch("/api/notifications/read-all")
                        .param("userId", "1"))
                .andExpect(status().isNoContent());

        verify(notificationService)
                .markAllAsRead(1L);
    }


    @Test
    void markAllAsRead_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(patch("/api/notifications/read-all"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .markAllAsRead(anyLong());
    }


    @Test
    void markAllAsRead_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(patch("/api/notifications/read-all")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .markAllAsRead(anyLong());
    }
}