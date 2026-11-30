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
