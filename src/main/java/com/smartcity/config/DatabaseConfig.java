// DatabaseConfig.java
package com.smartcity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Configuration
public class DatabaseConfig {
    
    @Value("${spring.datasource.url}")
    private String postgresUrl;
    
    @Value("${spring.datasource.username}")
    private String postgresUsername;
    
    @Value("${spring.datasource.password}")
    private String postgresPassword;
    
    @Value("${influxdb.url}")
    private String influxUrl;
    
    @Value("${influxdb.token}")
    private String influxToken;
    
    @Value("${influxdb.org}")
    private String influxOrg;
    
    @Value("${influxdb.bucket}")
    private String influxBucket;
    
    @Bean
    public Connection postgresConnection() throws SQLException {
        return DriverManager.getConnection(postgresUrl, postgresUsername, postgresPassword);
    }
    
    @Bean
    public InfluxDBClient influxDBClient() {
        return InfluxDBClientFactory.create(influxUrl, influxToken.toCharArray(), influxOrg, influxBucket);
    }
}