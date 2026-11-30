package com.pasalapeli.bff.dto;

import java.util.List;

/**
 * Informacion del stream Kinesis.
 *
 * @param streamName  nombre del stream
 * @param streamArn   ARN del stream
 * @param streamStatus  estado del stream (ACTIVE, etc.)
 * @param streamMode    modo del stream (PROVISIONED, ON_DEMAND)
 * @param shardCount    numero de shards
 * @param shardIds      lista de IDs de shards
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
