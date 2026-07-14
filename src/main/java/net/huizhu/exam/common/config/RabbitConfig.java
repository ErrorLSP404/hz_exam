package net.huizhu.exam.common.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String TOPIC_QUEUE_NAME = "examQueue"; //队列名称
    public static final String TOPIC_EXCHANGE_NAME = "examExchange"; //交换器名称
    public static final String TOPIC_ROUTING_KEY = "exam"; //路由键



    @Bean("examQueue")
    public Queue examQueue() {
        return new Queue(TOPIC_QUEUE_NAME,true, false, false, null);
    }

    @Bean("topicExchange")
    TopicExchange exchange() {
        return new TopicExchange(TOPIC_EXCHANGE_NAME,true, false);
    }

    @Bean
    public Binding fanoutABinding(@Qualifier("examQueue")Queue queue, TopicExchange topicExchange){
        return BindingBuilder.bind(queue).to(topicExchange).with(TOPIC_ROUTING_KEY);
    }



    /**
     *  此处设置，将对象以json的方式发送出去，存储在队列中
     *  若不配置默认是对象序列化以后发送出去，在rabbitmq web端看到队列中存储的是一串序列化后的乱码
     * @return
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

}
