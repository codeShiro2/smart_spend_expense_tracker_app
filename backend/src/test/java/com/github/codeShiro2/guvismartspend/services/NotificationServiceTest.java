package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.NotificationDTO;
import com.github.codeShiro2.guvismartspend.entity.Notification;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.ResourceNotFoundException;
import com.github.codeShiro2.guvismartspend.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private NotificationService notificationService;

    private User user;
    private Notification notification;
    private LocalDateTime createdAt;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("user@example.com")
                .build();

        createdAt = LocalDateTime.of(2026, 8, 10, 10, 30);

        notification = Notification.builder()
                .id(1L)
                .user(user)
                .type("BUDGET_ALERT")
                .title("Budget Alert")
                .message("You have exceeded your budget.")
                .read(false)
                .createdAt(createdAt)
                .build();
    }

    @Test
    void sendToUser_shouldSaveNotificationAndSendMessage() {
        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(notification);

        notificationService.sendToUser(
                user,
                "BUDGET_ALERT",
                "Budget Alert",
                "You have exceeded your budget."
        );

        ArgumentCaptor<Notification> notificationCaptor =
                ArgumentCaptor.forClass(Notification.class);

        verify(notificationRepository).save(notificationCaptor.capture());

        Notification savedNotification = notificationCaptor.getValue();

        assertEquals(user, savedNotification.getUser());
        assertEquals("BUDGET_ALERT", savedNotification.getType());
        assertEquals("Budget Alert", savedNotification.getTitle());
        assertEquals(
                "You have exceeded your budget.",
                savedNotification.getMessage()
        );

        ArgumentCaptor<NotificationDTO> dtoCaptor =
                ArgumentCaptor.forClass(NotificationDTO.class);

        verify(messagingTemplate).convertAndSendToUser(
                eq("user@example.com"),
                eq("/queue/notifications"),
                dtoCaptor.capture()
        );

        NotificationDTO sentDto = dtoCaptor.getValue();

        assertEquals(1L, sentDto.id());
        assertEquals("BUDGET_ALERT", sentDto.type());
        assertEquals("Budget Alert", sentDto.title());
        assertEquals(
                "You have exceeded your budget.",
                sentDto.message()
        );
        assertEquals(createdAt, sentDto.createdAt());
    }

    @Test
    void getAll_shouldReturnMappedNotifications() {
        Notification secondNotification = Notification.builder()
                .id(2L)
                .user(user)
                .type("INFO")
                .title("Test")
                .message("Test notification")
                .read(true)
                .createdAt(createdAt.minusMinutes(10))
                .build();

        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(notification, secondNotification));

        List<NotificationDTO> result = notificationService.getAll(1L);

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).id());
        assertEquals("BUDGET_ALERT", result.get(0).type());
        assertEquals("Budget Alert", result.get(0).title());

        assertEquals(2L, result.get(1).id());
        assertEquals("INFO", result.get(1).type());
        assertEquals("Test", result.get(1).title());

        verify(notificationRepository)
                .findByUserIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void getUnread_shouldReturnMappedNotifications() {
        when(notificationRepository
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(notification));

        List<NotificationDTO> result = notificationService.getUnread(1L);

        assertNotNull(result);
        assertEquals(1, result.size());

        NotificationDTO dto = result.get(0);

        assertEquals(1L, dto.id());
        assertEquals("BUDGET_ALERT", dto.type());
        assertEquals("Budget Alert", dto.title());
        assertEquals(
                "You have exceeded your budget.",
                dto.message()
        );
        assertEquals(createdAt, dto.createdAt());

        verify(notificationRepository)
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(1L);
    }

    @Test
    void markAsRead_shouldMarkNotificationAsRead() {
        when(notificationRepository.findById(1L))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(1L, 1L);

        assertTrue(notification.isRead());

        verify(notificationRepository).findById(1L);
        verify(notificationRepository).save(notification);
    }

    @Test
    void markAsRead_shouldThrowWhenNotificationNotFound() {
        when(notificationRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> notificationService.markAsRead(1L, 1L)
        );

        verify(notificationRepository).findById(1L);
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void markAsRead_shouldThrowWhenNotificationBelongsToAnotherUser() {
        User anotherUser = User.builder()
                .id(2L)
                .email("another@example.com")
                .build();

        notification.setUser(anotherUser);

        when(notificationRepository.findById(1L))
                .thenReturn(Optional.of(notification));

        assertThrows(
                ResourceNotFoundException.class,
                () -> notificationService.markAsRead(1L, 1L)
        );

        assertFalse(notification.isRead());

        verify(notificationRepository).findById(1L);
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void markAllAsRead_shouldMarkAllUnreadNotificationsAsRead() {
        Notification secondNotification = Notification.builder()
                .id(2L)
                .user(user)
                .type("INFO")
                .title("Another Notification")
                .message("Another message")
                .read(false)
                .createdAt(createdAt.minusMinutes(5))
                .build();

        when(notificationRepository
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(notification, secondNotification));

        notificationService.markAllAsRead(1L);

        assertTrue(notification.isRead());
        assertTrue(secondNotification.isRead());

        verify(notificationRepository)
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(1L);

        verify(notificationRepository)
                .saveAll(List.of(notification, secondNotification));
    }

    @Test
    void markAllAsRead_shouldHandleNoUnreadNotifications() {
        when(notificationRepository
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        notificationService.markAllAsRead(1L);

        verify(notificationRepository)
                .findByUserIdAndReadFalseOrderByCreatedAtDesc(1L);

        verify(notificationRepository)
                .saveAll(List.of());
    }
}
