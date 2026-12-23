package com.rentnow.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

@ConfigurationProperties("app")
public record AppProperties(String zone, List<String> corsOrigins, String googleClientId, String clientUrl,
                            String adminUrl, String mailFrom, String contactTo, String mediaDir, String publicUrl) {}
