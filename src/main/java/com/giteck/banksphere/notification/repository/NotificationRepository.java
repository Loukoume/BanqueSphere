package com.giteck.banksphere.notification.repository;

import com.giteck.banksphere.notification.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
