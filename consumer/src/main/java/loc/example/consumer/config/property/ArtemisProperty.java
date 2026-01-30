package loc.example.consumer.config.property;

import loc.example.core.config.property.SslProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "artemis")
public class ArtemisProperty {

    private String brokerUrl;
    private String user;
    private String password;
    private SslProperty ssl;

}
