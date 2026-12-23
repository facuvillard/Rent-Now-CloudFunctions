package com.rentnow.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

@ConfigurationProperties("app")
public record AppProperties(String zone, List<String> corsOrigins, String clientUrl,
                            String adminUrl, String mailFrom, String mediaDir, String publicUrl) {}
