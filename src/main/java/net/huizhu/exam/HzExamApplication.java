package net.huizhu.exam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class  HzExamApplication {

    public static void main(String[] args) {
        SpringApplication.run(HzExamApplication.class, args);
    }

}


