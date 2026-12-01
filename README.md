# Agenda de Serviços

Este projeto consiste em um sistema de agendamento de serviços desenvolvido com Java, Spring Boot e React, permitindo que clientes marquem horários com profissionais e que o administrador gerencie serviços, profissionais e a agenda através de uma interface web. O sistema pode ser usado por salões, clínicas, oficinas, professores particulares e outros negócios que trabalham com horário marcado.

O sistema possui dois perfis de acesso: **Cliente** e **Administrador**.

O cliente pode:

* Cadastrar uma conta e fazer login;
* Visualizar os serviços e profissionais disponíveis;
* Consultar os horários livres de um profissional em uma data;
* Agendar um serviço;
* Listar seus agendamentos;
* Reagendar um agendamento;
* Cancelar um agendamento.

O administrador pode:

* Cadastrar, editar e desativar serviços;
* Cadastrar, editar e desativar profissionais;
* Listar todos os agendamentos;
* Filtrar agendamentos por profissional, status e data;
* Concluir ou cancelar agendamentos;
* Visualizar o resumo da agenda (total por status e faturamento previsto);
* Visualizar o relatório de faturamento por serviço e por profissional em um período.

## Tecnologias

### Backend

* Java 21 ou superior (desenvolvido com Java 26)
* Spring Boot 4
* Spring Web
* Spring Data JPA
* Spring Security com autenticação JWT
* Bean Validation
* OpenAPI / Swagger (springdoc)
* Banco de Dados H2
* Maven
* JUnit e MockMvc (testes de integração)

### Frontend

* React
* JavaScript (JSX)
* React Router DOM
* Vite

## Principais Classes e Componentes

### Backend

* AuthController
* ServicoController
* ProfissionalController
* AgendamentoController
* RelatorioController
* AgendamentoService
* RelatorioService
* TokenService
* UsuarioRepository
* ServicoRepository
* ProfissionalRepository
* AgendamentoRepository
* SecurityConfig
* OpenApiConfig
* DataLoader
* TratadorDeErros

### Frontend

* App
* Login
* Registro
* Agendar
* MeusAgendamentos
* Admin (abas Agendamentos, Serviços, Profissionais e Relatório)

## Regras de Negócio

* Não é permitido haver dois agendamentos sobrepostos para o mesmo profissional, considerando a duração do serviço;
* Não é possível agendar no passado nem fora do horário de funcionamento (09:00 às 18:00);
* O cliente só pode cancelar ou reagendar com, no mínimo, 2 horas de antecedência;
* O cliente só pode alterar os próprios agendamentos;
* O preço do serviço é gravado no agendamento, preservando o histórico caso o valor seja alterado depois;
* Serviços e profissionais são desativados, e não excluídos, para não afetar agendamentos antigos;
* Senhas são armazenadas criptografadas (BCrypt) e o acesso à API é controlado por token JWT e perfis.

## Modelo de Dados

```mermaid
classDiagram
    class Usuario {
        Long id
        String nome
        String email
        String senha
        String telefone
        Perfil perfil
    }
    class Servico {
        Long id
        String nome
        String descricao
        int duracaoMinutos
        BigDecimal preco
        boolean ativo
    }
    class Profissional {
        Long id
        String nome
        String especialidade
        boolean ativo
    }
    class Agendamento {
        Long id
        LocalDateTime dataHoraInicio
        LocalDateTime dataHoraFim
        StatusAgendamento status
        BigDecimal precoCobrado
    }
    Usuario "1" --> "*" Agendamento : cliente
    Profissional "1" --> "*" Agendamento
    Servico "1" --> "*" Agendamento
```

## Como Executar o Projeto

### Pré-requisitos

Antes de iniciar, é necessário ter instalado:

* Java 17 ou superior
* Node.js 20 ou superior (versão LTS recomendada) e NPM
* Git (ou baixe o projeto como ZIP no GitHub)

Não é necessário instalar Maven nem banco de dados: o projeto inclui o Maven Wrapper e usa o H2 embutido. Na primeira execução é necessária conexão com a internet, para baixar as dependências.

### Clonando o Repositório

```
git clone https://github.com/joaopasj/agenda-servicos.git
```

Acesse a pasta do projeto:

```
cd agenda-servicos
```

### Executando o Backend

Acesse a pasta do backend:

```
cd backend/agendamento
```

Execute a aplicação:

```
./mvnw spring-boot:run
```

No Windows (Prompt de Comando ou PowerShell), use:

```
mvnw.cmd spring-boot:run
```

Ou execute diretamente a classe principal na sua IDE:

```
AgendamentoApplication
```

Aguarde a mensagem `Started AgendamentoApplication`. Na primeira execução, o banco de dados é criado automaticamente, junto com o usuário administrador e alguns serviços e profissionais de exemplo.

### Executando o Frontend

Abra outro terminal, na raiz do projeto, e acesse a pasta do frontend:

```
cd frontend
```

Instale as dependências:

```
npm install
```

Execute a aplicação:

```
npm run dev
```

A aplicação estará disponível em:

```
http://localhost:5173
```

No Windows, também é possível dar um clique duplo no arquivo `iniciar.bat`, que executa os dois passos acima em janelas separadas.

## Acessos

| Recurso | Endereço |
|---|---|
| Aplicação | http://localhost:5173 |
| API / Swagger | http://localhost:8080/swagger-ui.html |
| Console do H2 | http://localhost:8080/h2-console |

Para acessar o console do H2, utilize a URL JDBC `jdbc:h2:file:./data/agenda`, o usuário `sa` e a senha em branco.

Usuário administrador:

```
E-mail: admin@agenda.com
Senha: admin123
```

Para acessar como cliente, basta criar uma conta na tela de cadastro.

## Testando a API pelo Swagger

1. Acesse `http://localhost:8080/swagger-ui.html`;
2. Execute `POST /auth/login` com o usuário administrador;
3. Copie o valor do campo `token` retornado;
4. Clique no botão **Authorize**, cole o token e confirme;
5. Os demais endpoints ficam liberados de acordo com o perfil do usuário.

## Utilização

Com o backend e o frontend em execução, o sistema permitirá:

* Criar uma conta e fazer login;
* Agendar serviços escolhendo profissional, data e horário;
* Reagendar e cancelar agendamentos;
* Cadastrar, editar e desativar serviços e profissionais;
* Filtrar agendamentos por profissional, status e data;
* Concluir e cancelar agendamentos pelo painel;
* Consultar o relatório de faturamento.

## Testes

O projeto possui testes de integração que cobrem autenticação, controle de acesso por perfil e as regras de agendamento (conflito de horário, horário no passado, fora do expediente, cancelamento e reagendamento). Eles utilizam um banco H2 em memória, separado do banco da aplicação.

Para executar, com o backend parado:

```
cd backend/agendamento
./mvnw test
```

## Observação

O projeto utiliza o banco de dados H2 em arquivo, armazenado na pasta `backend/agendamento/data`. Dessa forma, os dados cadastrados são mantidos entre as execuções. Para reiniciar o sistema com o banco limpo, encerre o backend e apague essa pasta; ela será recriada na próxima execução, com os dados de exemplo.
