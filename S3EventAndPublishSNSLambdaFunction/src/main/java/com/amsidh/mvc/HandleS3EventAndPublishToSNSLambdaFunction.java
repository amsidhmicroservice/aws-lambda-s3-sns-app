package com.amsidh.mvc;

import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Arrays;

public class HandleS3EventAndPublishToSNSLambdaFunction {

    private final static ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final static AmazonS3 S3_CLIENT = AmazonS3ClientBuilder.defaultClient();
    private final static AmazonSNS amazonSNS = AmazonSNSClientBuilder.defaultClient();
    public static final String EMPLOYEE_SNS_TOPIC = System.getenv("EMPLOYEE_SNS_TOPIC");

    public void handleS3Event(S3Event s3Event) {
        s3Event.getRecords().forEach(record -> {
            String bucketName = record.getS3().getBucket().getName();
            String key = record.getS3().getObject().getKey();
            System.out.println("Bucket Name: " + bucketName + " Key: " + key);
            final S3Object s3Object = S3_CLIENT.getObject(bucketName, key);
            try (final S3ObjectInputStream s3ObjectInputStream = s3Object.getObjectContent()) {
                final Employee[] employees = OBJECT_MAPPER.readValue(s3ObjectInputStream, Employee[].class);
                publishMessageToSnsTopic(employees);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        });
    }

    private static void publishMessageToSnsTopic(Employee[] employees) {
        Arrays.stream(employees).forEach(employee -> {
            try {
                System.out.println("Read Employee from S3: " + OBJECT_MAPPER.writeValueAsString(employee));
                amazonSNS.publish(EMPLOYEE_SNS_TOPIC, OBJECT_MAPPER.writeValueAsString(employee));
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

        });
    }
}
