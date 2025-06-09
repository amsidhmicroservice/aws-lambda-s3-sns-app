package com.amsidh.mvc;

import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ConsumeSNSMessageLambdaFunction {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public void consumeSNSMessage(SNSEvent snsEvent) {
        snsEvent.getRecords().forEach(snsRecord -> {
            try {
                final String message = snsRecord.getSNS().getMessage();
                System.out.println("Consumed message is : " + OBJECT_MAPPER.writeValueAsString(message));
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
