package com.epam.microservices.resource.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

/** Creates the {@link RestClient} used for all Song Service calls. */
@Configuration
@EnableConfigurationProperties(SongServiceProperties.class)
class SongServiceConfig {

    /**
     * Primary non-load-balanced builder used by infrastructure components that need a plain HTTP
     * client, most importantly {@code RestClientEurekaHttpClientFactory}. Without this bean,
     * Spring Cloud would inject the only available {@code RestClient.Builder} — the one marked
     * {@code @LoadBalanced} — into the Eureka transport, causing heartbeats to go through the
     * service-discovery load balancer and fail with "No instances available for eureka-server".
     */
    @Bean
    @Primary
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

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
         *
         * .build().mutate() derives a new RestClient from the already-built load-balanced client so
         * that the shared loadBalancedRestClientBuilder bean is not permanently modified.
         * (Eureka transport uses the @Primary plain restClientBuilder, not this load-balanced one.)
         */
        DefaultUriBuilderFactory uriBuilderFactory = new DefaultUriBuilderFactory(props.baseUrl());
        uriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.VALUES_ONLY);

        return loadBalancedRestClientBuilder
                .build()
                .mutate()
                .uriBuilderFactory(uriBuilderFactory)
                .requestFactory(factory)
                .build();
    }
}
