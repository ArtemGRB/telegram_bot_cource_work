package pro.sky.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pro.sky.telegrambot.model.NotificationTask;

import java.util.List;
import java.util.Optional;


public interface TelegramBotRepository extends JpaRepository<NotificationTask, Long> {

    Optional<NotificationTask> findById(long id);

    /**
     * Запрос всех уведомлений за текущий час
     */
    @Query(value = "SELECT * FROM notification_task WHERE local_date_time >= date_trunc('hour', NOW()) AND local_date_time < date_trunc('hour', NOW()) + INTERVAL '1 hour'",
            nativeQuery = true)
    List<NotificationTask> findNotificationThisHour();
}
