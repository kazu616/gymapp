package vn.gymapp.backend;

 import java.time.ZoneId;
import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;

@SpringBootApplication
public class Backend {
    public static void main(String[] args) {
        var application = new SpringApplication(Backend.class);
        application.addListeners((ApplicationListener<ApplicationEnvironmentPreparedEvent>) event -> {
            // Match the persistence timezone before JDBC/Hibernate reads local date-time values.
            // This also applies to IntelliJ configurations created from the main method.
            var zone = ZoneId.of(event.getEnvironment().getProperty("GYM_JPA_JDBC_TIME_ZONE", "UTC"));
            TimeZone.setDefault(TimeZone.getTimeZone(zone));
        });
        application.run(args);
    }
}
