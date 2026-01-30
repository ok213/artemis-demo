package loc.example.consumer.service;

import jakarta.jms.JMSException;
import loc.example.core.model.Message;
import loc.example.core.util.MapperUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueueConsumer {

    private final MessageProcessService messageProcessService;

    @Value("${jms.queue.auto}")
    public String queueNameAuto;

    @Value("${jms.queue.manual}")
    public String queueNameManual;

    @JmsListener(destination = "${jms.queue.auto}")
    public void receiveMessageFromQueueAuto(jakarta.jms.Message jmsMessage) throws JMSException {
        log.info("The jmsMessage <{}> has been received from the queue <{}>", jmsMessage.getJMSMessageID(), queueNameAuto);
        messageProcessService.process(jmsMessage);
    }

    @JmsListener(destination = "${jms.queue.auto}", selector = "type = 'ERROR'")
    public void receiveErrorMessagesFromQueueAuto(jakarta.jms.Message jmsMessage) throws JMSException {
        log.error("Error jmsMessage <{}> received from queue <{}>", jmsMessage.getJMSMessageID(), queueNameAuto);
    }

    @JmsListener(destination = "${jms.queue.manual}")
    public void receiveMessageFromQueueManual(@Payload Message message) {
        log.info("The message <{}> has been received from the queue <{}>", message.getId(), queueNameManual);
        messageProcessService.process(message);
    }

    @JmsListener(destination = "${jms.queue.manual}", selector = "type = 'ERROR'")
    public void receiveErrorMessagesFromQueueManual(@Payload Message message) {
        log.error("Error message <{}> received from queue <{}>", message.getId(), queueNameManual);
    }

}
