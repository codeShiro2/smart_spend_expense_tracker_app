package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.NotificationDTO;
import com.github.codeShiro2.guvismartspend.entity.Notification;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions;
import com.github.codeShiro2.guvismartspend.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public void sendToUser(
            User user,
            String type,
            String title,
            String message
    ) {
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .build();

        Notification saved = notificationRepository.save(notification);

        NotificationDTO dto = new NotificationDTO(
                saved.getId(),
                saved.getType(),
                saved.getTitle(),
                saved.getMessage(),
                saved.getCreatedAt()
        );

        messagingTemplate.convertAndSendToUser(
                user.getEmail(),
                "/queue/notifications",
                dto
        );
    }

    public List<NotificationDTO> getAll(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<NotificationDTO> getUnread(Long userId) {
        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new Exceptions.ResourceNotFoundException(
                        "Notification not found: " + notificationId
                ));

        if (!notification.getUser().getId().equals(userId)) {
            throw new Exceptions.ResourceNotFoundException(
                    "Notification not found: " + notificationId
            );
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    public void markAllAsRead(Long userId) {
        List<Notification> notifications =
                notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);

        notifications.forEach(notification -> notification.setRead(true));

        notificationRepository.saveAll(notifications);
    }

    private NotificationDTO toDto(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getCreatedAt()
        );
    }
}