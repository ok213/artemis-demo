package loc.example.producer.service;

import loc.example.core.model.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledService {

    private final MessageProducerService messageProducerService;

    @Value("${jms.queue.auto}")
    public String queueName;

    @Scheduled(fixedDelay = 10000)
    public void sendScheduledMessage() {
        log.info("Scheduler Started... send message to queue <{}>", queueName);
        messageProducerService.sendMessage(queueName, "Automatic scheduled message", Message.MessageType.INFO);
    }

}
