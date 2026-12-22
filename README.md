# 💜 Amavye
### Cuidado que acompanha você.

O **Amavye** é uma plataforma digital desenvolvida para auxiliar pessoas idosas na organização e no acompanhamento de sua rotina de medicamentos, promovendo mais autonomia, praticidade e segurança no dia a dia.

A solução também permite o acompanhamento familiar, possibilitando que pessoas de confiança participem do cuidado quando necessário.

## 🎯 Problema

A organização de medicamentos pode ser um desafio para pessoas idosas, especialmente quando envolve diferentes medicamentos, horários e a necessidade de acompanhar as doses já tomadas.

Além disso, familiares e cuidadores nem sempre conseguem acompanhar essa rotina de perto.

## 💡 Nossa solução

O Amavye busca tornar essa organização mais simples e acessível, reunindo em uma única plataforma recursos para gerenciamento de medicamentos, acompanhamento da rotina e apoio familiar.

## ✨ Funcionalidades

- **Gerenciamento de medicamentos:** cadastro, edição e organização dos medicamentos.
- **Organização de horários:** configuração dos horários de cada medicamento.
- **Rotina diária:** visualização dos medicamentos e compromissos relacionados à medicação.
- **Registro de tomadas:** acompanhamento dos medicamentos registrados como tomados.
- **Histórico:** consulta aos registros anteriores.
- **Acompanhamento familiar:** possibilidade de compartilhar o acesso com familiares autorizados.
- **Informações com IA:** apoio à compreensão de informações sobre medicamentos em linguagem simplificada.

## 🛠️ Tecnologias utilizadas

### Backend
- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- Maven
- PostgreSQL
- Flyway

### Frontend
- HTML5
- CSS3
- JavaScript

### Serviços e infraestrutura
- Neon — banco de dados PostgreSQL.
- Render — hospedagem do backend.
- HostGator — hospedagem do frontend.
- Google Gemini — integração de inteligência artificial.

## 🏗️ Arquitetura do projeto

O projeto está organizado em duas partes principais:

```text
amavye/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   ├── pom.xml
│   └── Dockerfile
│
└── frontend/
    ├── index.html
    └── assets/
        ├── css/
        └── js/
```

**Backend:** responsável pelas regras de negócio, autenticação, persistência de dados e disponibilização dos serviços por meio de uma API REST.

**Frontend:** responsável pela interface e pela interação dos usuários com a plataforma.

## 🚀 Acesso ao projeto

**Repositório:**  
https://github.com/leticiasantosol/amavye

**Backend:**  
https://amavye-api.onrender.com

## 💻 Como executar localmente

### Pré-requisitos

- Java 21
- Maven
- PostgreSQL

### Backend

1. Clone o repositório:

```bash
git clone https://github.com/leticiasantosol/amavye.git
```

2. Entre na pasta do backend:

```bash
cd amavye/backend
```

3. Configure as variáveis de ambiente necessárias:

```text
DB_URL=
DB_USERNAME=
DB_PASSWORD=
JWT_SECRET=
GEMINI_API_KEY=
```

4. Execute a aplicação:

```bash
./mvnw spring-boot:run
```

No Windows, utilize:

```powershell
.\mvnw.cmd spring-boot:run
```

### Frontend

Abra o arquivo `frontend/index.html` em um navegador e configure o endereço da API no arquivo `frontend/assets/js/config.js`, conforme o ambiente utilizado.

## 🌱 Propósito

Mais do que organizar medicamentos, o Amavye busca contribuir para uma rotina de cuidado mais simples, acessível e acolhedora.

Acreditamos que a tecnologia pode aproximar pessoas, fortalecer a autonomia e tornar o cuidado mais presente no cotidiano.

---

**Desenvolvido para o Hackathon Tech Girls.**

💜 *Amavye — Cuidado que acompanha você.*

> O Amavye é uma ferramenta de apoio à organização de medicamentos e não substitui orientações, prescrições ou acompanhamento de profissionais de saúde.
