package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.listener.TelegramBotUpdatesListener;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.TelegramBotRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotService {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    private final Map<LocalDateTime, List<NotificationTask>> notificationTaskMap = new HashMap<>();

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private TelegramBotRepository telegramBotRepository;

    public static final Pattern DATE_PATTERN = Pattern.compile(
            "(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)"
    );

    public boolean checkStringForDate(String s) {
        return DATE_PATTERN.matcher(s).matches();
    }

    /**
     * Кэширование 
     */
    @PostConstruct
    private void creatingСache() {
        setToMapNotificationsForThisHour();
    }

    /**
     * Запись уведомления в БД
     */
    public void setNotification(String msg, Long chatId) {

        NotificationTask notificationTask = new NotificationTask();
        Matcher matcher = DATE_PATTERN.matcher(msg);
        if (matcher.find()) {
            notificationTask.setNotificationText(matcher.group(3));
            notificationTask.setLocalDateTime(LocalDateTime.parse(matcher.group(1),
                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            notificationTask.setChatId(chatId);
            telegramBotRepository.save(notificationTask);
            notificationTaskMap.computeIfAbsent(notificationTask.getLocalDateTime()
                    , k -> new ArrayList<>()).add(notificationTask);
            sendMsg(chatId, "Уведомление успешно добавлено");
        }
    }

    /**
     * Отправка сообщения
     */
    public void sendMsg(Long id, String msg) {
        SendMessage sendMessage = new SendMessage(id, msg);
        SendResponse response = telegramBot.execute(sendMessage);
    }

    /**
     * Отправка приветственного сообщения
     */
    public void sendWelcomeMsg(Long id) {
        sendMsg(id, "Hello!!!");
    }

    /**
     * Отправка сообщения помощи
     */
    public void sendHelpMsg(Long id) {
        sendMsg(id, "Чтобы добавить напоминание, отправьте сообщение в формате:\n" +
                "\n" +
                "Дата Время Текст\n" +
                "\n" +
                "Дата в формате ДД.ММ.ГГГГ\n" +
                "\n" +
                "Время в формате ЧЧ:ММ (24-часовой формат)\n" +
                "\n" +
                "Текст - ваша задача или напоминание\n" +
                "\n" +
                "Пример:\n" +
                "01.01.2022 20:00 Сделать домашнюю работу");
    }

    /**
     * Отправка сообщения при неправильном входном сообщении
     */
    public void sendMsgWhenInputIncorrect(Long id) {
        sendMsg(id, "Incorrect input message");
        sendHelpMsg(id);
    }

    /**
     * Кэширование уведомлений за текущий час
     */
    public void setToMapNotificationsForThisHour() {
        logger.info("Метод setToMapNotificationsForThisHour");
        for (NotificationTask task : telegramBotRepository.findNotificationThisHour()) {
            LocalDateTime key = task.getLocalDateTime();
            notificationTaskMap.computeIfAbsent(key, k -> new ArrayList<>()).add(task);
        }
    }

    /**
     *  Проверка кэша на наличие уведомления в данную минуту
     */
    @Scheduled(cron = "5 0/1 * * * *")
    public void checkEveryMinute() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        if (notificationTaskMap.containsKey(now)) {
            for (NotificationTask task : notificationTaskMap.get(now)) {
                sendMsg(task.getChatId(), task.getNotificationText());
            }
        }
    }

    /**
     * Кэширования уведомлений каждый час
     */
    @Scheduled(cron = "0 0 * * * *")
    public void setToMapEveryHour() {
        notificationTaskMap.clear();
        setToMapNotificationsForThisHour();
    }

}
