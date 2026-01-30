package loc.example.core.config.property;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SslProperty {

    private boolean enabled = false;

    private boolean verifyHost = false;
//    private String securityProtocol = "TLSv1.2";

    private String keyStorePath = "";
    private String keyStorePassword = "";
    private String keyStoreType = "PKCS12";

    private String trustStorePath = "";
    private String trustStorePassword = "";
    private String trustStoreType = "PKCS12";

}
