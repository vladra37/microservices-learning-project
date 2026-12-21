package com.epam.microservices.resource.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

/** Creates the {@link RestClient} used for all Song Service calls. */
@Configuration
@EnableConfigurationProperties(SongServiceProperties.class)
class SongServiceConfig {

    @Bean
    RestClient songServiceRestClient(SongServiceProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) props.connectTimeout().toMillis());
        factory.setReadTimeout((int) props.readTimeout().toMillis());

        /*
         * VALUES_ONLY encodes only URI template variable values, not the template itself. This
         * keeps commas in a CSV query parameter literal (`?id=1,2`) from being percent-encoded.
         */
        DefaultUriBuilderFactory uriBuilderFactory =
                new DefaultUriBuilderFactory(props.baseUrl());
        uriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.VALUES_ONLY);

        return RestClient.builder()
                .uriBuilderFactory(uriBuilderFactory)
                .requestFactory(factory)
                .build();
    }
}
