package com.epam.microservices.resource.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

/** Creates the {@link RestClient} used for all Song Service calls. */
@Configuration
@EnableConfigurationProperties(SongServiceProperties.class)
class SongServiceConfig {

    /**
     * Spring Cloud LoadBalancer equips this builder with a {@code LoadBalancerInterceptor} via
     * its {@code BeanPostProcessor}. The interceptor resolves the logical service name in the URI
     * (e.g. {@code http://song-service}) to a real instance address obtained from Eureka.
     */
    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    RestClient songServiceRestClient(@LoadBalanced RestClient.Builder loadBalancedRestClientBuilder,
                                      SongServiceProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) props.connectTimeout().toMillis());
        factory.setReadTimeout((int) props.readTimeout().toMillis());

        /*
         * VALUES_ONLY encodes only URI template variable values, not the template itself. This
         * keeps commas in a CSV query parameter literal (`?id=1,2`) from being percent-encoded.
         */
        DefaultUriBuilderFactory uriBuilderFactory = new DefaultUriBuilderFactory(props.baseUrl());
        uriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.VALUES_ONLY);

        return loadBalancedRestClientBuilder
                .uriBuilderFactory(uriBuilderFactory)
                .requestFactory(factory)
                .build();
    }
}
