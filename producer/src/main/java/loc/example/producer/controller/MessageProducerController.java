package loc.example.producer.controller;

import loc.example.core.dto.MessageDto;
import loc.example.core.util.MapperUtils;
import loc.example.producer.service.MessageProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/producer")
public class MessageProducerController {

    private final MessageProducerService messageProducerService;

    @PostMapping("/send")
    public ResponseEntity<String> sendMessage(@RequestBody MessageDto messageDto) {
        log.info("The message is accepted for sending:\n{}", MapperUtils.toJson(messageDto));
        messageProducerService.sendMessage(messageDto.queueName(), messageDto.text(), messageDto.messageType());

        return ResponseEntity.ok("The message has been sent!");
    }

}
