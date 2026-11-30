package com.pasalapeli.bff.dto;

/**
 * Informacion de una cola SQS.
 *
 * @param queueUrl                         URL de la cola
 * @param queueArn                         ARN de la cola
 * @param queueName                        nombre de la cola
 * @param approximateNumberOfMessages      mensajes aproximados en la cola
 * @param approximateNumberOfMessagesNotVisible  mensajes no visibles (en vuelo)
 * @param approximateNumberOfMessagesDelayed  mensajes diferidos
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
