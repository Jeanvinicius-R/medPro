# MedPro

API REST de uma clínica médica, em Spring Boot.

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

4. Clique em *Deploy*. Na primeira subida, o Flyway cria as tabelas e o usuário de teste. O deploy deu certo quando o log mostrar `Started MedproApplication`.

### Como testar depois do deploy

```bash
curl -X POST https://SEU-SERVICO.onrender.com/login \
  -H "Content-Type: application/json" \
  -d '{"login":"jean.oliveira@medpro.com","senha":"medPro@123"}'
```

A resposta é um token. Sem ele, `GET /medicos` retorna 401; com `Authorization: Bearer <token>`, retorna 200.
No Insomnia, troque `base_url` no Base Environment pela URL do Render.

Atenção: nos planos gratuitos, o serviço hiberna sem uso (a primeira requisição demora) e o banco tem prazo de validade. Confira as condições atuais no painel antes da avaliação.
