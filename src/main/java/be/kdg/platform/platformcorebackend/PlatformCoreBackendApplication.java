package be.kdg.platform.platformcorebackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for the Platform Core Backend.
 * <p>
 * This application provides the core backend services for the gaming platform,
 * including player management, game registry, and store functionality.
 */
@SpringBootApplication
public class PlatformCoreBackendApplication {

    private static final String CLASS_NAME = PlatformCoreBackendApplication.class.getSimpleName();

	public static void main(String[] args) {
		SpringApplication.run(PlatformCoreBackendApplication.class, args);
	}

}
