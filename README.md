# Sistema de Processamento de Pedidos com AWS SQS

## Projetos

- Portal de Vendas
- Analisador de Crédito
- Sistema de Logística

## Tecnologias

- Java 21
- Maven
- AWS SDK
- LocalStack
- Amazon SQS
- Gson
- Log4j2

## Fluxo

Portal de Vendas \
↓\
Fila pedidos-novos \
↓\
Analisador de Crédito\
↓\
Fila pedidos-aprovados\
↓\
Sistema de Logística
