package net.huizhu.exam;

import net.huizhu.exam.job.model.Job;
import net.huizhu.exam.job.service.RedisDelayQueueService;
import net.huizhu.exam.job.util.DateUtil;
import net.huizhu.exam.rabbit.RabbitSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class HzExamApplicationTests {

    @Test
    void contextLoads() {
    }

    @Autowired
    private RabbitSender rabbitSender;


    @Autowired
    private RedisDelayQueueService redisDelayQueueService;

    @Test
    public void testSender() throws Exception {
        for (int i = 0;i < 10;i++){
            rabbitSender.sendTopic("Hello RabbitMQ For Spring Boot!");
            Thread.sleep(1000);
        }
    }

    @Test
    public void addJob() throws InterruptedException {
        Job job = new Job();
        job.setJobId(UUID.randomUUID().toString());
        job.setTopic("NOTIFY");
        long delay = System.currentTimeMillis() + 10000;
        DateUtil.long2Str(delay);
        job.setDelay(delay);
        job.setBody("{\"amount\":0.02,\"}");
        job.setUrl("https://www.baidu.com");
        redisDelayQueueService.addJob(job);

        Job job1 = new Job();
        job1.setJobId(UUID.randomUUID().toString());
        job1.setTopic("NOTIFY");
        long delay1 = System.currentTimeMillis() + 10000;
        DateUtil.long2Str(delay1);
        job1.setDelay(delay1);
        job1.setBody("{\"amount\":0.01,\"}");
        job1.setUrl("https://www.huizhu.net");
        redisDelayQueueService.addJob(job1);

        while (true) {
            Thread.sleep(100000000);
        }
    }

}
