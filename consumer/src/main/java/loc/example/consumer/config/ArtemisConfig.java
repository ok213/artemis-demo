package loc.example.consumer.config;

import jakarta.jms.ConnectionFactory;
import loc.example.consumer.config.property.ArtemisProperty;
import loc.example.core.config.property.SslProperty;
import loc.example.core.util.MapperUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.apache.activemq.artemis.jms.client.ActiveMQJMSConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.connection.CachingConnectionFactory;
import org.springframework.jms.support.converter.JacksonJsonMessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

import java.io.File;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ArtemisConfig {

    private final ArtemisProperty artemisProperty;

    @Value("${jms.concurrency:1-3}")
    private String concurrency;

    @Bean
    public ConnectionFactory connectionFactory() {
        String brokerUrl = buildBrokerUrl();
        ActiveMQConnectionFactory connectionFactory =
                new ActiveMQJMSConnectionFactory(brokerUrl, artemisProperty.getUser(), artemisProperty.getPassword());
        connectionFactory.setConsumerWindowSize(1024 * 1024);
        connectionFactory.setConsumerMaxRate(100);
        connectionFactory.setProducerMaxRate(100);
        connectionFactory.setConfirmationWindowSize(1024 * 1024);
        connectionFactory.setBlockOnDurableSend(true);
        connectionFactory.setBlockOnNonDurableSend(false);

        connectionFactory.setRetryInterval(1000);
        connectionFactory.setRetryIntervalMultiplier(1.5);
        connectionFactory.setMaxRetryInterval(60000);
        connectionFactory.setReconnectAttempts(3);     // -1 infinitely
        connectionFactory.setUseGlobalPools(true);

        log.info("ConnectionFactory was initialized with brokerUrl {}", brokerUrl);
        return cachingConnectionFactory(connectionFactory);
    }

    public CachingConnectionFactory cachingConnectionFactory(ConnectionFactory targetConnectionFactory) {
        CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory(targetConnectionFactory);
        cachingConnectionFactory.setSessionCacheSize(10);
        cachingConnectionFactory.setCacheProducers(true);
        cachingConnectionFactory.setCacheConsumers(true);
        cachingConnectionFactory.setReconnectOnException(true);

        return cachingConnectionFactory;
    }

    @Bean
    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {

        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setConcurrency(concurrency);
        factory.setSessionTransacted(true);

        factory.setErrorHandler(t -> {
            log.error("Error to JMS listener: {}", t.getCause().getMessage());
        });

        return factory;
    }

    @Bean
    public MessageConverter jacksonJmsMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();

        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");

//        Map<String, Class<?>> typeIdMappings = new HashMap<>();
//        typeIdMappings.put("message", Message.class);
//        converter.setTypeIdMappings(typeIdMappings);

        return converter;
    }

    private String buildBrokerUrl() {
        SslProperty sslProperty = artemisProperty.getSsl();
        StringBuilder urlBuilder = new StringBuilder(artemisProperty.getBrokerUrl());
        if (sslProperty.isEnabled()) {
            urlBuilder.append("?sslEnabled=true")
                    .append("&keyStorePath=").append(sslProperty.getKeyStorePath())
                    .append("&keyStorePassword=").append(sslProperty.getKeyStorePassword())
//                    .append("&keyStoreType=").append(sslProperty.getKeyStoreType())
                    .append("&trustStorePath=").append(sslProperty.getTrustStorePath())
                    .append("&trustStorePassword=").append(sslProperty.getTrustStorePassword())
//                    .append("&trustStoreType=").append(sslProperty.getTrustStoreType())
            ;
            log.info("SslContext was initialized with sslProperty object\n{}.", MapperUtils.toJson(sslProperty));

            System.setProperty("javax.net.ssl.keyStore", new File(sslProperty.getKeyStorePath()).getAbsolutePath());
            System.setProperty("javax.net.ssl.keyStorePassword", sslProperty.getKeyStorePassword());
            System.setProperty("javax.net.ssl.trustStore", new File(sslProperty.getTrustStorePath()).getAbsolutePath());
            System.setProperty("javax.net.ssl.trustStorePassword", sslProperty.getTrustStorePassword());

//            System.setProperty("javax.net.debug", "ALL");
        }

        return urlBuilder.toString();
    }

}
