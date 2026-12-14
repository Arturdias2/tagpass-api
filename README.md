API REST desenvolvida em Java 17 com Spring Boot 3 e MySQL para simular o processamento e o cálculo tarifário de passagens automáticas via Tag eletrônica em praças de pedágio e estacionamentos.

Objetivo do Projeto
Demonstrar boas práticas de desenvolvimento back-end aplicadas a sistemas de mobilidade e meios de pagamento, incluindo:
- Arquitetura em camadas (`Controller`, `Service`, `Repository`, `DTO`, `Model`)
- Regras de negócio desacopladas com precisão decimal (`BigDecimal`)
- Persistência relacional com Spring Data JPA e MySQL

Como Executar Localmente

Pré-requisitos
- JDK 17+
- Maven 3.8+
- MySQL rodando localmente na porta `3306`

Passos
1. Clone o repositório:
   git clone [https://github.com/SEU-USUARIO/tagpass-api.git](https://github.com/SEU-USUARIO/tagpass-api.git)
   cd tagpass-api
2. Configure usuário e senha do MySQL em src/main/resources/application.properties.
3. Execute a aplicação: ./mvnw spring-boot:run
4. Rode os testes unitários: ./mvnw test


Endpoints da API
1. Registrar Passagem (POST /api/v1/passagens)
Exemplo de Request (Estacionamento):
{
  "placa": "ABC1D23",
  "tagCodigo": "TAG-2026001",
  "tipoServico": "ESTACIONAMENTO",
  "tipoVeiculo": "PASSEIO",
  "local": "Estacionamento Shopping Centro - BH",
  "minutosPermanencia": 95
}

Resposta (201 Created):
{
  "id": 1,
  "placa": "ABC1D23",
  "tagCodigo": "TAG-2026001",
  "tipoServico": "ESTACIONAMENTO",
  "tipoVeiculo": "PASSEIO",
  "local": "Estacionamento Shopping Centro - BH",
  "minutosPermanencia": 95,
  "valorCobrado": 19.95,
  "dataHora": "2026-12-14T09:00:00"
}

2. Listar Todas as Passagens (GET /api/v1/passagens): Retorna o histórico completo de transações registradas.

3. Consultar Extrato por Placa (GET /api/v1/passagens/veiculo/{placa}): Retorna todas as passagens ordenadas da mais recente para a mais antiga.

Desenvolvido por Artur Dias Alves Pires