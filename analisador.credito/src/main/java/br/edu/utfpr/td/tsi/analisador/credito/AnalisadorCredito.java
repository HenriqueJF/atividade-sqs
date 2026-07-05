package br.edu.utfpr.td.tsi.analisador.credito;

import com.google.gson.Gson;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

public class AnalisadorCredito {

    private static final Logger logger = LoggerFactory.getLogger(AnalisadorCredito.class);

    public static void main(String[] args) {
        Gson gson = new Gson();
        SqsClient cliente = SqsConfig.criarCliente();

        while (true) {
            try {
                ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                               	.queueUrl(SqsConfig.FILA_PEDIDOS)
                               	.waitTimeSeconds(20)
                               	.maxNumberOfMessages(1)
                                .build();

                List<Message> mensagens = cliente.receiveMessage(request).messages();

                if (mensagens.isEmpty()) {
                    logger.debug("Nenhum pedido encontrado.");
                    continue;
                }

                logger.info("Novo pedido recebido.");
                Message msg = mensagens.get(0);
                Pedido pedido = gson.fromJson(msg.body(), Pedido.class);

                logger.info("Pedido #{} recebido.", pedido.getCodigo());
                logger.info("Produto: {}", pedido.getProduto());

                logger.debug("JSON recebido: {}", msg.body());
                pedido.setStatus("APROVADO");

                SendMessageResponse response = cliente.sendMessage(SendMessageRequest.builder()
                                .queueUrl(SqsConfig.FILA_APROVADOS)
                                .messageBody(gson.toJson(pedido))
                                .build());

                logger.info("Pagamento aprovado.");
                logger.info("Pedido enviado para fila de pedidos aprovados.");

                logger.debug("Nova MessageId: {}", response.messageId());

                cliente.deleteMessage(DeleteMessageRequest.builder()
                                .queueUrl(SqsConfig.FILA_PEDIDOS)
                                .receiptHandle(msg.receiptHandle())
                                .build());

                logger.info("Mensagem removida da fila pedidos-novos.");

            } catch (Exception e) {
                logger.error("Erro ao processar pedido.", e);
            }
        }
    }
}
