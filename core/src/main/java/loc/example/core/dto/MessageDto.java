package loc.example.core.dto;

import loc.example.core.model.Message;

public record MessageDto(String queueName, String text, Message.MessageType messageType) {
}
