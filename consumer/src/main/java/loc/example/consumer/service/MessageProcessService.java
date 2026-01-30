package loc.example.consumer.service;

import jakarta.jms.JMSException;
import loc.example.core.model.Message;
import loc.example.core.util.Delay;
import loc.example.core.util.MapperUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageProcessService {

    private static final String LOG_TEXT = "The message has been processed!\n{}";

    public void process(final Message message) {
        print(message);
    }

    public void process(final jakarta.jms.Message jmsMessage) {
        try {
            String jmsMessageID = jmsMessage.getJMSMessageID();
            String body = jmsMessage.getBody(String.class);
            Message message = MapperUtils.readValue(body, Message.class);
            log.info("JMS Message processing running! jmsMessageID <{}>, messageID <{}>", jmsMessageID, message.getId());
            print(message);
        } catch (JMSException e) {
            throw new RuntimeException(e);
        }
    }

    private void print(final Message message) {
        Delay.bySeconds(1_000);

        switch (message.getType()) {
            case INFO -> log.info(LOG_TEXT, message);
            case WARNING -> log.warn(LOG_TEXT, message);
            case ERROR -> log.error(LOG_TEXT, message);
            default -> log.debug("Unknown message type!\n{}", message);
        }
    }

}
