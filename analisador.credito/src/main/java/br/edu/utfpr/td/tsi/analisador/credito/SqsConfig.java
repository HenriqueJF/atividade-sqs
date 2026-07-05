package br.edu.utfpr.td.tsi.analisador.credito;

import java.net.URI;

import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

public class SqsConfig {

    public static final String FILA_PEDIDOS =
            "http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/pedidos-novos";

    public static final String FILA_APROVADOS =
            "http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/pedidos-aprovados";

    public static SqsClient criarCliente() {

        return SqsClient.builder()
                .endpointOverride(URI.create("http://localhost:4566"))
                .region(Region.US_EAST_1)
                .credentialsProvider(ProfileCredentialsProvider.create())
                .build();
    }

}
