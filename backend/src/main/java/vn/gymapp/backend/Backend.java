package vn.gymapp.backend;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;

import java.time.ZoneId;

@SpringBootApplication
public class Backend {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Backend.class);
        application.addListeners((ApplicationListener<ApplicationEnvironmentPreparedEvent>) event -> {
            ZoneId zone = ZoneId.of(event.getEnvironment().getProperty("GYM_JPA_JDBC_TIME_ZONE", "UTC"));
            TimeZone.setDefault(TimeZone.getTimeZone(zone));
        });
        application.run(args);
    }
}
