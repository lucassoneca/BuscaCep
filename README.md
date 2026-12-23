# ✉️ Busca CEP

Descobre o endereço de um CEP e o CEP de uma rua. O resultado aparece como em um envelope dos Correios.

**[Buscar um CEP](https://lucas-buscacep.onrender.com)** · [Documentação da API](https://lucas-buscacep.onrender.com/api/docs)

A hospedagem é gratuita: a primeira abertura pode levar cerca de 1 minuto.

Começou como um programa de terminal para estudar consumo de APIs e JSON com Gson. Hoje é uma API com telas, sobre a mesma base.

![Endereço de um CEP](docs/envelope.png)

![CEP a partir da rua](docs/por-rua.png)

## O que ele faz

- Endereço a partir do CEP e CEP a partir de estado, cidade e rua.
- Download do endereço em JSON.
- Consultas recentes guardadas só no navegador.
- Respostas guardadas por 12 horas, para não repetir chamadas ao [ViaCEP](https://viacep.com.br).
- Mensagens claras para CEP inválido, CEP inexistente e ViaCEP fora do ar.

## Tecnologias

- **Backend:** Java 21, Spring Boot 3, Gson e cache com Caffeine
- **Dados:** API pública ViaCEP (sem banco de dados)
- **Frontend:** React, TypeScript e Vite
- **Testes:** JUnit e MockMvc

## Como rodar

### Com Docker

```bash
docker build -t buscacep .
docker run -p 8085:8085 buscacep
```

Abra http://localhost:8085. A documentação da API fica em http://localhost:8085/api/docs.

### Para desenvolver

Precisa de Java 21 e Node.js 22. Use dois terminais.

```bash
# 1. Backend, na porta 8085 (no Windows: mvnw.cmd spring-boot:run)
./mvnw spring-boot:run
```

```bash
# 2. Telas, na porta 5185
cd frontend
npm install
npm run dev
```

Abra http://localhost:5185. As telas se atualizam sozinhas quando você salva um arquivo.

### Testes

```bash
./mvnw verify
```

## Rotas principais

| Rota | O que faz |
| :--- | :--- |
| `GET /api/ceps/{cep}` | Endereço de um CEP, com ou sem traço |
| `GET /api/ceps?uf=SP&cidade=São Paulo&logradouro=Paulista` | CEPs de uma rua |
| `GET /api/ceps/{cep}/arquivo` | O endereço em um arquivo JSON |

## Organização

```text
src/main/java/br/com/lucasbezerra/buscacep
├── controller/    Rotas da API. Recebem o pedido e chamam o service
├── service/       Regras do sistema
├── client/        Conversa com APIs externas
├── model/         Os dados do endereço
├── dto/           O que a API recebe e devolve
├── exception/     Erros e a mensagem de cada um
└── config/        Configurações

frontend/src
├── pages/         Uma tela por arquivo
├── components/    Partes usadas nas telas
├── services/      Chamadas para a API
├── types/         Formato dos dados
└── styles/        tema.css (cores, igual em todos os meus projetos) e app.css (só deste)
```

## Onde mexer

| Para mudar | Abra |
| :--- | :--- |
| A chamada ao ViaCEP | `client/ConsultaCep.java` |
| As validações | `service/CepService.java` |
| O arquivo baixado | `service/GeradorDeArquivo.java` |
| O tempo do cache | `spring.cache.caffeine.spec` em `application.properties` |
| As telas | `frontend/src/pages` |

## Variáveis de ambiente

Nenhuma é obrigatória para testar.

| Nome | Para que serve |
| :--- | :--- |
| `PORT` | Porta do servidor (padrão 8085) |
| `VIACEP_URL` | Endereço do ViaCEP, se um dia mudar |

## Publicar

O `Dockerfile` gera uma imagem com a API e as telas juntas. Em serviços como o Render, crie um **Web Service** com Docker a partir deste repositório.
