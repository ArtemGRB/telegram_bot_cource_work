package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.service.TelegramBotService;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private TelegramBotService telegramBotService;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    /**
    // Обработка входящих сообщений
    */
    @Override
    public int process(List<Update> updates) {

        updates.forEach(update -> {


            if (update.message() != null) {
                String msg = update.message().text();
                Long id = update.message().chat().id();
                if (msg.equals("/start")) {
                    logger.info("Send welcome message");
                    telegramBotService.sendWelcomeMsg(id);
                } else if (msg.equals("Help")) {
                    logger.info("Send help message");
                    telegramBotService.sendHelpMsg(id);
                } else if (telegramBotService.checkStringForDate(msg)) {
                    logger.info("Add notification:" + msg);
                    telegramBotService.setNotification(msg, id);
                } else {
                    logger.info("Invalid input format");
                    telegramBotService.sendMsgWhenInputIncorrect(id);
                }
            }

            logger.info("Processing update: {}", update);
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

}
