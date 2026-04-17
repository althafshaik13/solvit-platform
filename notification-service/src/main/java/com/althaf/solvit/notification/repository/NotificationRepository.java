package com.althaf.solvit.notification.repository;
import com.althaf.solvit.notification.entity.Notification;
import com.althaf.solvit.notification.enums.NotifStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findByReferenceId(String referenceId);
    List<Notification> findByStatusAndAttemptCountLessThan(NotifStatus status, int max);
}
