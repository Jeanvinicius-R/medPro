# MedPro

API REST de uma clínica médica: cadastro de médicos e pacientes, agendamento e cancelamento de consultas, com autenticação por token JWT. Projeto da disciplina de Aplicações Web (ADS).

- **Repositório no GitHub:** https://github.com/Jeanvinicius-R/medPro
- **API no Render:** https://medpro-1tu6.onrender.com

## Tecnologias

Java 25, Spring Boot 4.1.2 (Web, Validation, Data JPA, Security), PostgreSQL 17, Flyway, java-jwt 4.5.0, Lombok, Maven, Docker.

## Como rodar com Docker Compose

Requisito: Docker em execução.

```bash
docker compose up -d --build
```

A API fica em `http://localhost:8080`. O Flyway cria as tabelas e o usuário de teste na primeira subida.

```bash
docker compose logs -f app   # acompanhar o log
docker compose down          # parar (os dados continuam no volume)
```

### Rodar fora do container e testes

Requisito: JDK 25. O banco precisa estar no ar, inclusive para os testes.

```bash
docker compose up -d db
./mvnw spring-boot:run
./mvnw test
```

## Usuário de teste

| Login | Senha |
|---|---|
| `jean.oliveira@medpro.com` | `medPro@123` |

## Autenticação

`POST /login` é a única rota aberta. As demais exigem o cabeçalho `Authorization: Bearer <token>`. O token vale por 2 horas.

```json
{ "login": "jean.oliveira@medpro.com", "senha": "medPro@123" }
```

Resposta 200:

```json
{ "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." }
```

## Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/login` | Autenticar | 200 |
| POST | `/medicos` | Cadastrar médico | 201 + `Location` |
| GET | `/medicos` | Listar médicos ativos | 200 |
| GET | `/medicos/{id}` | Detalhar médico | 200 |
| PUT | `/medicos` | Atualizar médico | 200 |
| DELETE | `/medicos/{id}` | Excluir médico (lógica) | 204 |
| POST | `/pacientes` | Cadastrar paciente | 201 + `Location` |
| GET | `/pacientes` | Listar pacientes ativos | 200 |
| GET | `/pacientes/{id}` | Detalhar paciente | 200 |
| PUT | `/pacientes` | Atualizar paciente | 200 |
| DELETE | `/pacientes/{id}` | Excluir paciente (lógica) | 204 |
| POST | `/consultas` | Agendar consulta | 201 + `Location` |
| DELETE | `/consultas` | Cancelar consulta | 204 |
| GET | `/consultas` | Listar consultas | 200 |
| GET | `/consultas/{id}` | Detalhar consulta | 200 |

As listagens são paginadas (10 por página). Médicos e pacientes vêm ordenados por nome, consultas por data. Aceitam `?page=`, `?size=` e `?sort=`.

### Médicos

`POST /medicos`. Todos os campos são obrigatórios, menos `numero` e `complemento`. Especialidades: `ORTOPEDIA`, `CARDIOLOGIA`, `GINECOLOGIA`, `DERMATOLOGIA`. CRM com 4 a 6 dígitos, CEP com 8. E-mail e CRM são únicos.

```json
{
  "nome": "Ana Lima",
  "email": "ana@medpro.com",
  "telefone": "16999990000",
  "crm": "123456",
  "especialidade": "CARDIOLOGIA",
  "endereco": {
    "logradouro": "Rua São João",
    "numero": "10",
    "complemento": "Sala 2",
    "bairro": "Centro",
    "cidade": "São Carlos",
    "uf": "SP",
    "cep": "13560000"
  }
}
```

Resposta 201 (o detalhamento também é devolvido pelo `GET /medicos/{id}` e pelo `PUT`):

```json
{
  "id": 1,
  "nome": "Ana Lima",
  "email": "ana@medpro.com",
  "telefone": "16999990000",
  "crm": "123456",
  "especialidade": "CARDIOLOGIA",
  "endereco": { "logradouro": "Rua São João", "numero": "10", "complemento": "Sala 2", "bairro": "Centro", "cidade": "São Carlos", "uf": "SP", "cep": "13560000" }
}
```

`GET /medicos`, resposta 200 (campos de paginação resumidos):

```json
{
  "content": [
    { "id": 1, "nome": "Ana Lima", "email": "ana@medpro.com", "crm": "123456", "especialidade": "CARDIOLOGIA" }
  ],
  "size": 10, "number": 0, "totalElements": 1, "totalPages": 1
}
```

`PUT /medicos`. Só `nome`, `telefone` e `endereco` podem mudar. Campo não enviado fica como está; o endereço, se enviado, precisa vir completo.

```json
{ "id": 1, "telefone": "16977776666" }
```

`DELETE /medicos/1` responde 204, sem corpo. O médico fica inativo e sai da listagem.

### Pacientes

Mesmas regras e respostas dos médicos, com `cpf` (11 dígitos, só números) no lugar de `crm` e `especialidade`. E-mail e CPF são únicos e não podem ser alterados.

```json
{
  "nome": "Marcos Reis",
  "email": "marcos@email.com",
  "telefone": "16988880000",
  "cpf": "11122233344",
  "endereco": { "logradouro": "Rua São João", "bairro": "Centro", "cidade": "São Carlos", "uf": "SP", "cep": "13560000" }
}
```

Resposta 201:

```json
{
  "id": 1,
  "nome": "Marcos Reis",
  "email": "marcos@email.com",
  "telefone": "16988880000",
  "cpf": "11122233344",
  "endereco": { "logradouro": "Rua São João", "numero": null, "complemento": null, "bairro": "Centro", "cidade": "São Carlos", "uf": "SP", "cep": "13560000" }
}
```

`GET /pacientes` devolve `id`, `nome`, `email` e `cpf` de cada paciente ativo.

### Consultas

`POST /consultas`. A data usa o formato `AAAA-MM-DDTHH:MM:SS`, no horário de Brasília. `idMedico` é opcional: sem ele, a API sorteia um médico ativo e livre.

```json
{ "idPaciente": 1, "idMedico": 1, "data": "2027-03-15T10:00:00" }
```

Resposta 201:

```json
{ "id": 1, "idMedico": 1, "idPaciente": 1, "data": "2027-03-15T10:00:00" }
```

`GET /consultas/{id}` (o endereço enviado no `Location`) responde 200 com o mesmo corpo do agendamento, ou 404 se a consulta não existir.

`DELETE /consultas`. Motivos: `PACIENTE_DESISTIU`, `MEDICO_CANCELOU`, `OUTROS`. Responde 204.

```json
{ "idConsulta": 1, "motivo": "PACIENTE_DESISTIU" }
```

`GET /consultas`, resposta 200 (inclui as canceladas):

```json
{
  "content": [
    {
      "id": 1,
      "paciente": { "id": 1, "nome": "Marcos Reis" },
      "medico": { "id": 1, "nome": "Ana Lima" },
      "data": "2027-03-15T10:00:00",
      "motivoCancelamento": "PACIENTE_DESISTIU",
      "cancelada": true
    }
  ],
  "size": 10, "number": 0, "totalElements": 1, "totalPages": 1
}
```

## Regras de negócio das consultas

Agendamento:

- A clínica funciona de segunda a sábado, das 07:00 às 19:00. A consulta dura 1 hora, então o último início é 18:00.
- Antecedência mínima de 30 minutos.
- Paciente e médico precisam estar ativos.
- No máximo uma consulta por dia para cada paciente.
- O médico não pode ter consultas sobrepostas: como cada uma dura 1 hora, não pode haver outra começando menos de 1 hora antes ou depois. Com uma consulta às 10:00, 09:30 e 10:30 são recusados; 09:00 e 11:00 são aceitos. O sorteio segue a mesma regra.
- Sem médico livre, a API responde "Nenhum médico disponível nesta data/hora".

Cancelamento:

- Antecedência mínima de 24 horas.
- Uma consulta cancelada não pode ser cancelada de novo.
- O cancelamento é lógico: a consulta continua na base, com o motivo. Consultas canceladas não contam nas regras de agendamento.

## Erros

| Situação | Status | Corpo |
|---|---|---|
| Campos inválidos | 400 | `[{"campo":"cpf","mensagem":"..."}]` |
| Regra de negócio, duplicata ou corpo ilegível | 400 | `{"mensagem":"..."}` |
| Login ou senha errados | 401 | `{"mensagem":"Login ou senha inválidos"}` |
| Token inválido ou expirado | 401 | `{"mensagem":"Token JWT inválido ou expirado!"}` |
| Sem token | 401 | vazio |
| Id inexistente de médico, paciente ou consulta | 404 | vazio |

## Limitação conhecida

As regras de agendamento são conferidas pela aplicação, sem trava nem restrição no banco. Duas requisições feitas exatamente ao mesmo tempo podem passar pela conferência e gravar consultas conflitantes.

## Testar com o Insomnia

1. *Import* > arquivo [`insomnia/MedPro.json`](insomnia/MedPro.json).
2. Para a API local, use o *Base Environment* (`http://localhost:8080`). Para a API publicada, selecione o ambiente **Render**.
3. Execute **Login correto** primeiro. Um script grava o `token` no ambiente; se isso não acontecer, copie o token da resposta para a variável `token`.
4. Execute as pastas e as requisições na ordem em que aparecem. O número no nome é o status esperado.

Os cadastros gravam os ids criados no ambiente, e as requisições seguintes os usam. Se os scripts não rodarem, os ids padrão só valem para um banco vazio.

Observações:

- As datas fixas (`data_consulta`, `data_domingo` etc.) são de março de 2027. Depois disso, troque-as no ambiente, mantendo os dias da semana.
- A última requisição, "nenhum médico disponível", só dá o resultado esperado se não houver outros médicos ativos no banco.
- Os testes de 30 minutos e de 24 horas usam a hora atual. Fora do horário da clínica, a mensagem do primeiro muda para a de horário de funcionamento.

## Deploy no Render

1. **Banco:** em *New > PostgreSQL*, crie o banco e anote a **região**. Ao final, abra a página do banco e copie os dados de *Connections*.
2. **Aplicação:** em *New > Web Service*, conecte o repositório do GitHub e escolha:
   - *Language / Runtime*: **Docker** (o Render usa o `Dockerfile` da raiz);
   - *Branch*: `main`;
   - *Region*: **a mesma do banco** (a Internal Database URL só funciona na mesma região);
   - *Health Check Path*: deixe em branco (todas as rotas, menos o login, exigem token).
3. **Variáveis de ambiente** (*Environment*):

   A *Internal Database URL* tem o formato `postgresql://USUARIO:SENHA@HOST/BANCO`. Monte as variáveis a partir dela:

   | Variável | Valor |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://HOST:5432/BANCO` |
   | `DB_USER` | `USUARIO` |
   | `DB_PASSWORD` | `SENHA` |
   | `JWT_SECRET` | um valor longo e aleatório, diferente do padrão (ex.: saída de `openssl rand -base64 48`) |
   | `JAVA_TOOL_OPTIONS` | `-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:TieredStopAtLevel=1` |

   `JAVA_TOOL_OPTIONS` é necessária no plano Free: sem ela o deploy travava na inicialização por falta de memória; com ela a aplicação sobe em cerca de 60 s.

4. Clique em *Deploy*. Na primeira subida, o Flyway cria as tabelas e o usuário de teste. O deploy deu certo quando o log mostrar `Started MedproApplication`.

### Como testar depois do deploy

```bash
curl -X POST https://medpro-1tu6.onrender.com/login \
  -H "Content-Type: application/json" \
  -d '{"login":"jean.oliveira@medpro.com","senha":"medPro@123"}'
```

A resposta é um token. Sem ele, `GET /medicos` retorna 401; com `Authorization: Bearer <token>`, retorna 200.
No Insomnia, selecione o ambiente **Render** e faça o login de novo, porque o token local não vale na API publicada.

Atenção: nos planos gratuitos, o serviço hiberna sem uso (a primeira requisição demora) e o banco tem prazo de validade. Confira as condições atuais no painel antes da avaliação.
