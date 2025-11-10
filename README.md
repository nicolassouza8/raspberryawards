# Golden Raspberry Awards API

API RESTful para consulta de produtores com maior e menor intervalo entre prêmios consecutivos do Golden Raspberry Awards (categoria Pior Filme).

## Tecnologias Utilizadas

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (in-memory)
- Apache Commons CSV
- JUnit 5
- Maven

## Funcionalidades

A API oferece um endpoint que retorna:
- Produtor(es) com o menor intervalo entre dois prêmios consecutivos
- Produtor(es) com o maior intervalo entre dois prêmios consecutivos

### Endpoint

**GET** `/api/awards/producer-intervals`

#### Resposta Exemplo

```json
{
  "min": [
    {
      "producer": "Joel Silver",
      "interval": 1,
      "previousWin": 1990,
      "followingWin": 1991
    }
  ],
  "max": [
    {
      "producer": "Matthew Vaughn",
      "interval": 13,
      "previousWin": 2002,
      "followingWin": 2015
    }
  ]
}
```

## Pré-requisitos

- Java 17 ou superior
- Maven 3.6 ou superior

## Como Executar

### 1. Clone o repositório (ou extraia os arquivos)

```bash
cd raspberryawards
```

### 2. Compile o projeto

```bash
mvn clean install
```

### 3. Execute a aplicação

```bash
mvn spring-boot:run
```

A aplicação estará disponível em `http://localhost:8080`

### 4. Acesse o endpoint

```bash
curl http://localhost:8080/api/awards/producer-intervals
```

Ou acesse pelo navegador: `http://localhost:8080/api/awards/producer-intervals`

## Como Executar os Testes de Integração

Execute o comando:

```bash
mvn test
```

Os testes de integração verificam:
- Se a API retorna HTTP 200
- Se a estrutura da resposta está correta
- Se os intervalos estão calculados corretamente
- Se os dados correspondem ao esperado com base no arquivo CSV de teste

## Console H2

Durante o desenvolvimento, você pode acessar o console do H2 para visualizar os dados:

1. Execute a aplicação
2. Acesse: `http://localhost:8080/h2-console`
3. Use as seguintes credenciais:
   - JDBC URL: `jdbc:h2:mem:goldenraspberry`
   - Username: `sa`
   - Password: (em branco)

## Observações

- O banco de dados é criado e destruído a cada execução (in-memory)
- A aplicação está configurada para rodar na porta 8080 (pode ser alterada em `application.properties`)
