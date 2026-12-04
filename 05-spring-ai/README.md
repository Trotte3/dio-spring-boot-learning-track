# 🎙️ API Inteligente com Reconhecimento de Fala e Spring Boot: minha entrega

> Desafio de projeto **"Desenvolvendo sua API Inteligente com Reconhecimento de Fala e Spring Boot"**, da formação **Globant: Java & Spring Boot AI Developer** ([DIO](https://www.dio.me/)).
> Fork do projeto do expert Thiago Poiani, com as melhorias descritas abaixo.

## 📌 O que o projeto faz

É uma API de orçamento pessoal que entende **comandos de voz**:

1. o cliente envia um áudio (ex.: *"gastei cinquenta reais no mercado"*);
2. o áudio é transcrito para texto (**Transcription API / Whisper**);
3. o **ChatClient** do Spring AI interpreta a intenção e, via **Tool Calling**, chama um caso de uso real da aplicação;
4. a transação é salva ou consultada no **MySQL** (JPA + Docker Compose);
5. a resposta final é convertida em áudio (**Text-to-Speech**) e devolvida como MP3.

## 🚀 Melhorias que implementei

| # | Melhoria | Onde |
|---|----------|------|
| 1 | **Nova ferramenta de IA `summarize-expenses`**: responde "quanto eu gastei?" e "em que categoria gastei mais?" com total geral, quantidade e total/percentual por categoria | `application/SummarizeExpensesUseCase.java`, `application/output/ExpensesSummaryOutput.java` |
| 2 | **Novo endpoint REST `GET /transactions/summary`** com o mesmo resumo | `infrastructure/http/TransactionController.java` |
| 3 | **Validações antes de salvar** uma transação: descrição obrigatória, categoria obrigatória, valor maior que zero e limite de R$ 100.000,00. Na API REST o erro vira **HTTP 400**; no fluxo por voz, a mensagem volta para o modelo, que explica o problema para a pessoa | `application/PersistTransactionUseCase.java`, `domain/InvalidTransactionException.java` |
| 4 | **Correção de conversão de valores**: o valor é salvo em centavos, mas era devolvido como se fosse reais (15050 aparecia como `15050.0`). Agora a saída é `150.5` | `application/output/TransactionOutput.java` |
| 5 | **Prompt de sistema melhorado**: valores em centavos para as ferramentas, uso da ferramenta de resumo, respostas curtas em português (pensadas para virar áudio) e explicação quando a transação é recusada | `resources/prompts/system-message.st` |
| 6 | **Testes unitários** dos casos de uso com um repositório em memória, que rodam **sem banco e sem chave da OpenAI** | `src/test/java/dio/budgeting/application/` |

Também adicionei `findAll()` ao contrato `TransactionRepository` (domínio) e o implementei no adaptador JPA, mantendo a separação de camadas do projeto.

## 🛠️ Tecnologias

Java 25 · Spring Boot 4 · Spring AI (OpenAI: `gpt-4o-mini`, `whisper-1`, `gpt-4o-mini-tts`) · Spring Data JPA · MySQL · Docker Compose · JUnit 5 · Gradle

## ▶️ Como executar

```bash
export OPENAI_API_KEY="sua_chave_aqui"
cd 05-spring-ai
./gradlew bootRun     # o Docker Compose sobe o MySQL automaticamente
```

Testes unitários das melhorias (não precisam de chave nem de banco):

```bash
./gradlew test --tests "dio.budgeting.application.*"
```

## 🧪 Como testar o fluxo principal

```bash
# 1) criar transações pela API REST (valor em centavos)
curl -X POST localhost:8080/transactions -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":15050}'

curl -X POST localhost:8080/transactions -H "Content-Type: application/json" \
  -d '{"description":"Gasolina","category":"AUTO","amount":20000}'

# 2) validação: valor inválido retorna 400
curl -i -X POST localhost:8080/transactions -H "Content-Type: application/json" \
  -d '{"description":"Teste","category":"AUTO","amount":0}'
# {"error":"O valor da transação deve ser maior que zero."}

# 3) listar por categoria
curl localhost:8080/transactions/GROCERIES

# 4) novo resumo de gastos
curl localhost:8080/transactions/summary

# 5) fluxo por voz: envia um áudio e recebe a resposta em MP3
curl -X POST localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  --output resposta.mp3
```

Exemplo de resposta do resumo:

```json
{
  "total": 350.5,
  "quantity": 2,
  "categories": [
    { "category": "AUTO", "total": 200.0, "quantity": 1, "percentage": 57.1 },
    { "category": "GROCERIES", "total": 150.5, "quantity": 1, "percentage": 42.9 }
  ]
}
```

Exemplos de comandos de voz que passam a funcionar com a nova ferramenta:
- *"Quanto eu gastei no total?"*
- *"Em qual categoria eu gastei mais?"*

## 🧠 O que aprendi

- Com o **Tool Calling**, a IA não acessa o banco diretamente: ela só escolhe **casos de uso** que eu exponho com `@Tool`. Assim as regras de negócio continuam no lugar certo.
- A **descrição da ferramenta** é praticamente um prompt: deixar claro quando usar e o formato dos parâmetros (centavos) melhora muito a escolha do modelo.
- As **validações precisam ficar no caso de uso**, não no controller, porque o mesmo caso de uso é chamado pela API REST e pela IA.
- Um **repositório em memória** permite testar a lógica sem depender de banco nem de chamadas pagas à OpenAI.
- Para respostas que viram áudio, vale pedir no prompt de sistema frases curtas e valores por extenso.

---

# DIO Spring Boot - Final Project 05: Spring AI (budgeting)

## Introduction

This final module applies Spring AI in a budgeting API while preserving the same layered architecture used across the track.

The goal is to integrate AI capabilities without bypassing domain and use case boundaries.

## Code Context

The project processes voice commands to create and query financial transactions.

Primary flow:

1. Client uploads an audio file.
2. Audio is transcribed into text.
3. The model selects an application tool/use case.
4. The use case persists or queries transaction data.
5. The final response is converted to audio.

## Project Structure

- `src/main/java/dio/budgeting/domain`
  - Domain model and repository contract.
- `src/main/java/dio/budgeting/application`
  - Use cases used by both REST and AI tool calling.
- `src/main/java/dio/budgeting/infrastructure`
  - HTTP adapters, JPA adapters, and integration glue.

## Module-Specific Topics

### Speech-to-text

- Uses `TranscriptionModel` for audio transcription.
- Model settings are configured in `application.properties`.

### Tool calling

- `ChatClient` registers use-case tools.
- `@Tool` methods expose business capabilities to the model.

### Text-to-speech

- `TextToSpeechModel` produces MP3 output from final text.
- AI endpoint returns generated audio.

## Spring AI Documentation

- Spring AI Reference: https://docs.spring.io/spring-ai/reference/index.html
- ChatModel API: https://docs.spring.io/spring-ai/reference/api/chatmodel.html
- ChatClient API: https://docs.spring.io/spring-ai/reference/api/chatclient.html
- Tools API: https://docs.spring.io/spring-ai/reference/api/tools.html
- Audio Transcriptions API: https://docs.spring.io/spring-ai/reference/api/audio/transcriptions.html
- Audio Speech API: https://docs.spring.io/spring-ai/reference/api/audio/speech.html

## Shared Architecture References

Common architecture concepts are documented in the root README:

- [DDD layers](../README.md#ddd-layered-architecture)
- [Class vs record](../README.md#java-class-vs-java-record-in-domain-modeling)
- [Strong typed identifiers](../README.md#strong-typed-identifiers)
- [Repository pattern](../README.md#repository-pattern)
- [Use cases and Clean Architecture](../README.md#use-cases-and-clean-architecture)
- [Docker Compose support](../README.md#docker-compose-support-in-development)

## How to Run

Set your OpenAI API key:

```bash
export OPENAI_API_KEY="your_api_key_here"
```

Run the application and tests:

```bash
./gradlew bootRun
./gradlew test
```

## Notes

- Educational final project focused on AI plus architectural discipline.
- External provider integration tests may require active credentials.
