package com.quanta.ms.inv;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.r2dbc.R2dbcDataAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(
        scanBasePackages = "com.quanta",
        exclude = {
                DataSourceAutoConfiguration.class,
                R2dbcDataAutoConfiguration.class
        }
)
public class QuantaMsInvApplication {
    public static void main(String[] args) {
        SpringApplication.run(QuantaMsInvApplication.class, args);
    }
}
