package br.edu.utfpr.td.tsi.portal.venda;

import com.google.gson.Gson;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

public class PortalVendas {

    private static final Logger logger = LoggerFactory.getLogger(PortalVendas.class);

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("=== NOVO PEDIDO ===");

        System.out.print("Código: ");
        int codigo = sc.nextInt();
        sc.nextLine();

        System.out.print("Produto: ");
        String produto = sc.nextLine();

        System.out.print("Quantidade: ");
        int quantidade = sc.nextInt();

        System.out.print("Valor: ");
        double valor = sc.nextDouble();

        Pedido pedido = new Pedido(
                codigo,
                produto,
                quantidade,
                valor,
                "CRIADO"
        );

        Gson gson = new Gson();

        String json = gson.toJson(pedido);

        SqsClient cliente = SqsConfig.criarCliente();

        SendMessageRequest request = SendMessageRequest.builder()
                .queueUrl(SqsConfig.FILA_PEDIDOS)
                .messageBody(json)
                .build();
        try {

            logger.info("========== PORTAL DE VENDAS ==========");
            logger.info("Conectando ao AWS SQS...");

            SendMessageResponse response = cliente.sendMessage(request);

            logger.info("Pedido criado com sucesso.");
            logger.info("Código: {}", pedido.getCodigo());
            logger.info("Produto: {}", pedido.getProduto());
            logger.info("Quantidade: {}", pedido.getQuantidade());
            logger.info("Valor: R$ {}", pedido.getValor());
            logger.info("Status: {}", pedido.getStatus());

            logger.debug("JSON enviado: {}", json);
            logger.debug("Fila: {}", SqsConfig.FILA_PEDIDOS);
            logger.debug("MessageId: {}", response.messageId());
        } catch (Exception e) {
            logger.error("Erro ao enviar pedido para a fila.", e);
        } finally {
            cliente.close();
            sc.close();
        }

    }

}
