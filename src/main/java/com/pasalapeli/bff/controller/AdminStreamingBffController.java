package com.pasalapeli.bff.controller;

import com.pasalapeli.bff.dto.KinesisInfoDTO;
import com.pasalapeli.bff.dto.SnsTopicInfoDTO;
import com.pasalapeli.bff.dto.SqsQueueInfoDTO;
import com.pasalapeli.bff.dto.StreamingInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.kinesis.KinesisClient;
import software.amazon.awssdk.services.kinesis.model.DescribeStreamRequest;
import software.amazon.awssdk.services.kinesis.model.Shard;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.ListTopicsRequest;
import software.amazon.awssdk.services.sns.model.Topic;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueAttributesRequest;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;
import software.amazon.awssdk.services.sqs.model.ListQueuesRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BFF de informacion de streaming (Kinesis, SQS, SNS) para el dashboard
 * administrativo del frontend. Queda protegido por la regla
 * /api/admin/** -> ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/admin/streaming")
@RequiredArgsConstructor
@Slf4j
public class AdminStreamingBffController {

    private final KinesisClient kinesisClient;
    private final SqsClient sqsClient;
    private final SnsClient snsClient;

    @Value("${KINESIS_STREAM_VENTAS:pasalapeli-metrics-stream}")
    private String streamVentas;

    @Value("${KINESIS_STREAM_SECURITY_LOGS:pasalapeli-metrics-stream}")
    private String streamSecurityLogs;

    /**
     * Devuelve informacion consolidada de Kinesis, SQS y SNS para el
     * dashboard de monitoreo de streaming.
     */
    @GetMapping
    public ResponseEntity<StreamingInfoDTO> obtenerInfoStreaming() {
        log.info("BFF: Solicitud de informacion de streaming (Kinesis/SQS/SNS)");

        KinesisInfoDTO kinesis = obtenerInfoKinesis(streamVentas);
        List<SqsQueueInfoDTO> sqsQueues = obtenerColasSQS();
        List<SnsTopicInfoDTO> snsTopics = obtenerTopicsSNS();

        return ResponseEntity.ok(new StreamingInfoDTO(kinesis, sqsQueues, snsTopics));
    }

    /**
     * Devuelve informacion detallada de un stream Kinesis.
     */
    @GetMapping("/kinesis/{streamName}")
    public ResponseEntity<KinesisInfoDTO> obtenerInfoKinesisStream(
            @PathVariable String streamName) {
        return ResponseEntity.ok(obtenerInfoKinesis(streamName));
    }

    @GetMapping("/kinesis")
    public ResponseEntity<KinesisInfoDTO> obtenerInfoKinesisDefault() {
        return ResponseEntity.ok(obtenerInfoKinesis(streamVentas));
    }

    @GetMapping("/sqs/queues")
    public ResponseEntity<List<SqsQueueInfoDTO>> listarColasSQS() {
        return ResponseEntity.ok(obtenerColasSQS());
    }

    @GetMapping("/sns/topics")
    public ResponseEntity<List<SnsTopicInfoDTO>> listarTopicsSNS() {
        return ResponseEntity.ok(obtenerTopicsSNS());
    }

    // ------------------------------ Metodos privados ------------------------------

    private KinesisInfoDTO obtenerInfoKinesis(String streamName) {
        try {
            var desc = kinesisClient.describeStream(
                    DescribeStreamRequest.builder().streamName(streamName).build());

            var streamDesc = desc.streamDescription();
            List<String> shardIds = streamDesc.shards().stream()
                    .map(Shard::shardId)
                    .collect(Collectors.toList());

            return new KinesisInfoDTO(
                    streamDesc.streamName(),
                    streamDesc.streamARN(),
                    streamDesc.streamStatus().toString(),
                    streamDesc.streamModeDetails().streamMode().toString(),
                    streamDesc.shards().size(),
                    shardIds
            );
        } catch (Exception ex) {
            log.warn("No se pudo obtener info de Kinesis stream {}: {}", streamName, ex.getMessage());
            return new KinesisInfoDTO(streamName, null, "ERROR", "UNKNOWN", 0, List.of());
        }
    }

    private List<SqsQueueInfoDTO> obtenerColasSQS() {
        try {
            var urls = sqsClient.listQueues(ListQueuesRequest.builder().maxResults(50).build())
                    .queueUrls();

            List<SqsQueueInfoDTO> resultado = new ArrayList<>();
            for (String url : urls) {
                var attrs = sqsClient.getQueueAttributes(
                        GetQueueAttributesRequest.builder()
                                .queueUrl(url)
                                .attributeNames(
                                        QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES,
                                        QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE,
                                        QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_DELAYED,
                                        QueueAttributeName.QUEUE_ARN
                                )
                                .build()
                ).attributes();

                String queueName = url.substring(url.lastIndexOf('/') + 1);

                resultado.add(new SqsQueueInfoDTO(
                        url,
                        attrs.get(QueueAttributeName.QUEUE_ARN),
                        queueName,
                        parseInt(attrs.get(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES)),
                        parseInt(attrs.get(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE)),
                        parseInt(attrs.get(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_DELAYED))
                ));
            }
            return resultado;
        } catch (Exception ex) {
            log.warn("No se pudo obtener colas SQS: {}", ex.getMessage());
            return List.of();
        }
    }

    private List<SnsTopicInfoDTO> obtenerTopicsSNS() {
        try {
            var topics = snsClient.listTopics(ListTopicsRequest.builder().maxResults(50).build())
                    .topics();

            return topics.stream()
                    .map(Topic::topicArn)
                    .map(arn -> new SnsTopicInfoDTO(
                            arn,
                            arn.substring(arn.lastIndexOf(':') + 1)
                    ))
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            log.warn("No se pudo obtener topics SNS: {}", ex.getMessage());
            return List.of();
        }
    }

    private int parseInt(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (Exception ex) {
            return 0;
        }
    }
}
