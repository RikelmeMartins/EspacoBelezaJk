# Espaço de Beleza JK – Sistema de Agendamento

Sistema de agendamento online para o **Espaço de Beleza JK** (Nails Design).
A cliente escolhe o serviço, o dia e o horário e informa só **nome e telefone**, sem criar conta.
A dona do salão tem um login próprio para cuidar da agenda, dos serviços e do expediente.

## Funcionalidades

**Para as clientes**
- Lista de serviços com duração e preço
- Calendário com os horários livres, calculados pelo expediente, pelos bloqueios e pela duração do serviço
- Agendamento só com nome e telefone (um agendamento ativo por telefone)
- Link pessoal para ver, **remarcar** ou **cancelar** o horário, com pelo menos **3 horas de antecedência**

**Para a administradora** (API pronta; painel no frontend em desenvolvimento)
- Login com e-mail e senha (JWT), com limite de 5 tentativas a cada 15 minutos
- Agenda do dia ou do período: marcar como concluído, falta ou cancelado
- Cadastro de serviços (criar, editar, ativar e desativar)
- Expediente por dia da semana e bloqueios de horário (folgas, feriados)
- Relatório de atendimentos e faturamento por período

## Tecnologias

| Parte    | Tecnologias |
|----------|-------------|
| Backend  | Java 25, Spring Boot 4.2, Spring Security (JWT), Spring Data JPA, Flyway, Bean Validation |
| Banco    | PostgreSQL |
| Frontend | React 19, Vite, React Router, Axios, Lucide, Oxlint |

## Estrutura

```
.
├── backend/    API REST em Spring Boot
└── Frontend/   Site em React + Vite
```

## Como rodar

### Pré-requisitos
- Java 25
- Node.js 20 ou mais novo
- PostgreSQL rodando, com um banco vazio criado

### 1. Backend

Copie o arquivo de exemplo e preencha com os seus dados:

```bash
cd backend
cp .env.example .env
```

| Variável       | Para que serve |
|----------------|----------------|
| `DB_URL`       | Endereço do banco, ex.: `jdbc:postgresql://localhost:5432/espaco_beleza` |
| `DB_USER`      | Usuário do PostgreSQL |
| `DB_PASSWORD`  | Senha do PostgreSQL |
| `ADMIN_NOME`   | Nome da administradora |
| `ADMIN_EMAIL`  | E-mail de login da administradora |
| `ADMIN_SENHA`  | Senha inicial da administradora |
| `JWT_SECRET`   | Chave para assinar o login. Gere com `openssl rand -hex 32` |
| `FRONTEND_URL` | Endereço do site, liberado no CORS (padrão: `http://localhost:5173`) |

> O `.env` nunca deve ir para o Git: ele já está no `.gitignore`.

Suba a API:

```bash
./mvnw spring-boot:run
```

Na primeira vez:
- o **Flyway** cria as tabelas sozinho (`src/main/resources/db/migration`);
- se ainda não existir nenhuma administradora, ela é criada com `ADMIN_EMAIL` e `ADMIN_SENHA`.

A API fica em `http://localhost:8080/api`.

### 2. Frontend

```bash
cd Frontend
npm install
npm run dev
```

O site abre em `http://localhost:5173`. Ele usa a API em `http://localhost:8080/api`.
Para apontar para outro endereço, crie `Frontend/.env` com:

```
VITE_API_URL=https://seu-dominio.com/api
```

### 3. Primeiros dados

Sem expediente cadastrado, o calendário não mostra horários livres.
Cadastre os serviços e o expediente pelas rotas de administração (`/api/admin/servicos` e `/api/admin/horarios`).
Em `horario_trabalho`, `dia_semana` vai de 1 (segunda) a 7 (domingo).
Um intervalo de almoço é feito com duas faixas no mesmo dia, ex.: 09:00–12:00 e 13:00–18:00.

## Testes

Os testes de integração usam o banco configurado no `.env`, então o PostgreSQL precisa estar rodando.

```bash
cd backend
./mvnw test
```

No frontend:

```bash
cd Frontend
npm run lint
npm run build
```

## API

### Rotas públicas

| Método | Rota | Descrição |
|--------|------|-----------|
| GET    | `/api/servicos` | Serviços ativos |
| GET    | `/api/disponibilidade?data=AAAA-MM-DD&servicoId=` | Horários livres no dia |
| POST   | `/api/agendamentos` | Cria um agendamento e devolve o `token` |
| GET    | `/api/agendamentos/{token}` | Consulta o agendamento |
| GET    | `/api/agendamentos/{token}/horarios?data=` | Horários livres para remarcar |
| PATCH  | `/api/agendamentos/{token}/remarcar` | Remarca (até 3 h antes) |
| PATCH  | `/api/agendamentos/{token}/cancelar` | Cancela (até 3 h antes) |
| POST   | `/api/login` | Login da administradora (devolve o JWT) |

### Rotas da administradora (exigem `Authorization: Bearer <token>`)

| Método | Rota | Descrição |
|--------|------|-----------|
| GET    | `/api/admin/eu` | Dados de quem está logada |
| GET    | `/api/admin/agenda?inicio=&fim=` | Agenda do período |
| PATCH  | `/api/admin/agenda/{id}/concluir` · `/falta` · `/cancelar` | Atualiza a situação |
| GET · POST | `/api/admin/servicos` | Lista e cria serviços |
| PUT    | `/api/admin/servicos/{id}` | Edita um serviço |
| PATCH  | `/api/admin/servicos/{id}/ativar` · `/desativar` | Ativa ou desativa |
| GET · POST · DELETE | `/api/admin/horarios` | Expediente semanal |
| GET · POST · DELETE | `/api/admin/bloqueios` | Bloqueios de horário |
| GET    | `/api/admin/relatorio?inicio=&fim=` | Relatório do período |

Os erros voltam como `{ "erro": "mensagem" }`. Os erros de validação também trazem `detalhes` por campo.

## Regras de negócio

- O salão tem uma única profissional: dois atendimentos nunca se sobrepõem (garantido também no banco).
- Cada telefone pode ter só um agendamento ativo por vez.
- A cliente só remarca ou cancela com pelo menos 3 horas de antecedência. A administradora pode alterar a qualquer momento.
- Os horários usam o fuso `America/Sao_Paulo`.

## Fluxo de trabalho no Git

- `main`: versão em produção
- `develop`: integração
- `feature/*`: cada funcionalidade, com Pull Request para `develop`

## Próximos passos

- [ ] Painel da administradora no frontend
- [ ] Limite de agendamentos por IP
- [ ] Deploy (API, banco e site)
- [ ] Mensagem automática no WhatsApp com o link de agendamento