package jammy.waitingqueue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class WaitingQueueK6SpringTestApplication {

	public static void main(String[] args) {
		SpringApplication.run(WaitingQueueK6SpringTestApplication.class, args);
	}

}
