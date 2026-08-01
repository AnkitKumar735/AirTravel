package com.airtravel.booking_service.notification;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Notification save(Notification notification) {
        return repository.save(notification);
    }

    public List<Notification> findForUser(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> findRecentForUser(Long userId, int limit) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream().limit(limit).toList();
    }
}
