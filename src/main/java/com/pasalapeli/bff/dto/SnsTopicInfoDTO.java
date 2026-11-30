package com.pasalapeli.bff.dto;

/**
 * Informacion de un topic SNS.
 *
 * @param topicArn   ARN del topic
 * @param topicName  nombre del topic
 */
public record SnsTopicInfoDTO(
        String topicArn,
        String topicName
) {
}
