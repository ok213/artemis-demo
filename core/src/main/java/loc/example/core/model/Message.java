package loc.example.core.model;

import loc.example.core.util.MapperUtils;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
public class Message implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    private String message;
    private LocalDateTime timestamp;
    private MessageType type;

    public enum MessageType {
        INFO, WARNING, ERROR
    }

    @Override
    public String toString() {
        return MapperUtils.toJson(this);
    }

}
