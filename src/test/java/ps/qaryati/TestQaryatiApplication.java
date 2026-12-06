package ps.qaryati;

import org.springframework.boot.SpringApplication;

public class TestQaryatiApplication {

	public static void main(String[] args) {
		SpringApplication.from(QaryatiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
