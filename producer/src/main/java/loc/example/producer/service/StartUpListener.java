package loc.example.producer.service;

import loc.example.core.model.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StartUpListener {

    private final MessageProducerService messageProducerService;

    @Value("${jms.queue.manual}")
    public String queueName;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("Producer Application Started... send message to queue <{}>", queueName);
        messageProducerService.sendMessage(
                queueName,
                "The message sent at the start application.",
                Message.MessageType.WARNING);
    }

}
