package br.edu.utfpr.td.tsi.sistema.logico;

import com.google.gson.Gson;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

public class SistemaLogistica {

    private static final Logger logger = LoggerFactory.getLogger(SistemaLogistica.class);

    public static void main(String[] args) {
        Gson gson = new Gson();
        SqsClient cliente = SqsConfig.criarCliente();

        while (true) {
            try {
                ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                                .queueUrl(SqsConfig.FILA_APROVADOS)
                                .waitTimeSeconds(20)
                                .maxNumberOfMessages(1)
                                .build();

                List<Message> mensagens = cliente.receiveMessage(request).messages();
                if (mensagens.isEmpty()) {
                    logger.debug("Nenhum pedido aprovado encontrado.");
                    continue;
                }

                Message msg = mensagens.get(0);
                Pedido pedido = gson.fromJson(msg.body(), Pedido.class);

                logger.info("========== SISTEMA DE LOGÍSTICA ==========");
                logger.info("Separando pedido #{}", pedido.getCodigo());
                logger.info("Produto: {}", pedido.getProduto());
                logger.info("Quantidade: {}", pedido.getQuantidade());
                logger.info("Valor: R$ {}", pedido.getValor());
                logger.info("Status: {}", pedido.getStatus());

                logger.info("Produto separado para envio.");

                logger.debug("JSON recebido: {}", msg.body());

                cliente.deleteMessage(DeleteMessageRequest.builder()
                                .queueUrl(SqsConfig.FILA_APROVADOS)
                                .receiptHandle(msg.receiptHandle())
                                .build());

                logger.info("Mensagem removida da fila pedidos-aprovados.");
            } catch (Exception e) {
                logger.error("Erro ao processar pedido na logística.", e);
            }
        }
    }
}