package com.pasalapeli.bff.dto;

import java.util.List;

/**
 * Informacion agregada de los servicios de streaming (Kinesis, SQS, SNS)
 * para el dashboard administrativo del frontend.
 *
 * @param kinesis   informacion del stream Kinesis de ventas
 * @param sqsQueues colas SQS configuradas
 * @param snsTopics topics SNS configurados
 */
public record StreamingInfoDTO(
        KinesisInfoDTO kinesis,
        List<SqsQueueInfoDTO> sqsQueues,
        List<SnsTopicInfoDTO> snsTopics
) {
}

/**
 * Informacion del stream Kinesis.
 */
public record KinesisInfoDTO(
        String streamName,
        String streamArn,
        String streamStatus,
        String streamMode,
        int shardCount,
        List<String> shardIds
) {
}

/**
 * Informacion de una cola SQS.
 */
public record SqsQueueInfoDTO(
        String queueUrl,
        String queueArn,
        String queueName,
        int approximateNumberOfMessages,
        int approximateNumberOfMessagesNotVisible,
        int approximateNumberOfMessagesDelayed
) {
}

/**
 * Informacion de un topic SNS.
 */
public record SnsTopicInfoDTO(
        String topicArn,
        String topicName
) {
}
