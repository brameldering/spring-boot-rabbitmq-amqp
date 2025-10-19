package com.packt.matches.service;

import com.packt.matches.domain.MatchEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Service
public class MatchService {

  private final RabbitTemplate rabbitTemplate;
  private final ObjectMapper objectMapper;
  private String topicExchangeName;

  private static final Logger logger = LoggerFactory.getLogger(MatchService.class);

  public MatchService(RabbitTemplate rabbitTemplate,
                      @Value("${rabbitmq.exchange.name:match-events}") String topicExchangeName) {
    this.rabbitTemplate = rabbitTemplate;
    this.topicExchangeName = topicExchangeName;
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  public void createEvent(MatchEvent matchEvent) throws JsonProcessingException {

    logger.info("Sending match event: {}", matchEvent);
    String serializedMatchEvent = objectMapper.writeValueAsString(matchEvent);
    if (matchEvent.type() == 2) {
      rabbitTemplate.convertAndSend(topicExchangeName, "football.goals.sample", serializedMatchEvent);
    } else {
      rabbitTemplate.convertAndSend(topicExchangeName, "football", serializedMatchEvent);
    }
  }
}
