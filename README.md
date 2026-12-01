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
