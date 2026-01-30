package loc.example.producer.service;

import loc.example.core.model.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageProducerService {

    private static final String DEFAULT_TEXT = "This is test message from Producer Service";

    private final JmsTemplate jmsTemplate;

    public void sendMessage(final String queueName, final String text, final Message.MessageType messageType) {
        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setTimestamp(LocalDateTime.now());
        message.setType(messageType);
        message.setMessage(text == null ? DEFAULT_TEXT : text);

        try {
            jmsTemplate.convertAndSend(queueName, message);
        } catch (JmsException e) {
            log.error("Error sending test message to the queue <{}>\n{}", queueName, message, e);
        }
        log.info("Test message has been sent to the queue <{}>\n{}", queueName, message);
    }

}
