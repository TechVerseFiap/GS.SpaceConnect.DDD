# Space Mining Monitor

Aplicacao Java 21 para monitoramento de mineracao espacial por robos autonomos.
O projeto usa DDD, Arquitetura Hexagonal, JDBC, H2 e uma interface interativa
de console. Nao ha dependencia de Spring Boot, Spring Web, Spring Data JPA ou
container de injecao de dependencias.

## Requisitos

- Java 21
- Maven 3.9 ou superior

## Executar

```bash
mvn clean compile
mvn exec:java
```

Na primeira execucao, o banco e criado em `./data/space_mining_db` e recebe
dados demonstrativos equivalentes aos dados iniciais da aplicacao original.
A carga e idempotente: ela so ocorre quando nao existem robos nem missoes.

O menu principal disponibiliza robos, corpos celestes, minerios, missoes,
extracoes, telemetrias, alertas, relatorios e condicoes ambientais.

Cada submenu oferece cadastro, consulta, atualizacao ou acao de dominio e
exclusao. Telemetrias e condicoes ambientais continuam imutaveis como objetos:
uma correcao cria uma nova representacao com o mesmo ID e timestamp, sem
setters de estado.

## Testes

```bash
mvn clean test
```

Os testes usam JUnit 5 e repositorios em memoria. Eles nao dependem do H2 e
cobrem cenarios de sucesso e erro dos casos de uso.

## Banco H2

Configuracao padrao:

```text
URL: jdbc:h2:./data/space_mining_db
Usuario: sa
Senha: vazia
```

A URL pode ser sobrescrita:

```bash
mvn exec:java -Dspace.mining.db.url=jdbc:h2:./outro/diretorio/space_mining_db
```

Para consultar o banco depois de encerrar a aplicacao, use o H2 Shell ou uma
ferramenta JDBC com a URL acima. O schema e criado por
`infrastructure/database/DatabaseInitializer`.

## Arquitetura

```text
com.spacemining
|-- domain
|   |-- entity
|   |-- valueobject
|   |-- service
|   `-- exception
|-- application
|   |-- port
|   |   |-- input
|   |   `-- output
|   `-- usecase
|-- infrastructure
|   |-- database
|   `-- persistence/jdbc
|-- console
|   |-- input
|   `-- menu
|-- config
`-- Main
```

### DDD

- Entidades possuem identidade e comportamento, como `Robot`, `Mission`,
  `Alert` e `Report`.
- Value Objects validam conceitos do dominio, como `BatteryLevel`,
  `Coordinate` e `OreQuantity`.
- Servicos de dominio concentram ciclo de vida de missao, validacao de
  extracao, geracao de alertas e consolidacao de relatorios.
- Os nomes do codigo seguem a linguagem do dominio de mineracao espacial.

### Arquitetura Hexagonal

- Input adapters: `console`, seus menus e o leitor de entrada.
- Input ports: interfaces em `application/port/input`.
- Application services: implementacoes em `application/usecase`.
- Output ports: interfaces em `application/port/output`.
- Output adapters: implementacoes em `infrastructure/persistence/jdbc`.
- Bootstrap: `config/ApplicationBootstrap` conecta manualmente todos os
  componentes.

O dominio e a aplicacao nao importam classes de console, JDBC, H2 ou qualquer
framework.

## POO, SOLID e Clean Code

- Abstracao e polimorfismo: console e use cases dependem de ports.
- Encapsulamento: transicoes de status e validacoes ficam nas entidades.
- Heranca: menus especializados reutilizam o ciclo de `ConsoleMenu`.
- Composicao: use cases recebem repositorios e servicos pelo construtor.
- Responsabilidade unica: leitura, apresentacao, regras, orquestracao e
  persistencia estao separadas.
- Inversao de dependencia: use cases conhecem interfaces, nunca adapters JDBC.

## Funcionalidades Preservadas

- CRUD e filtro de robos, incluindo transicoes de status.
- CRUD de minerios.
- CRUD, designacao de robos e ciclo de vida de missoes.
- Registro e consulta de extracoes por missao ou robo.
- Registro e consulta de telemetria.
- Geracao automatica de alertas por bateria, temperatura e sinal.
- Criacao manual, consulta, resolucao e exclusao de alertas.
- Geracao, envio, confirmacao e exclusao de relatorios consolidados.
- Persistencia dos dados demonstrativos originais.
- Gestao de corpos celestes e condicoes ambientais, que existiam no modelo
  persistente original sem uma entrada REST correspondente.

## Ponto de Entrada

`Main` apenas inicia o bootstrap e executa o console:

```java
public static void main(String[] args) {
    new ApplicationBootstrap().start().run();
}
```
