# Clínica API

API Spring Boot para cadastro de pacientes e agendamento de consultas. Permite consultar horários disponíveis, agendar, reagendar, cancelar e consultar os próprios agendamentos. O PostgreSQL armazena os registros e executa as regras de agendamento implementadas no banco.

## Como instalar no próprio dispositivo

O passo a passo usa Windows e PowerShell. A versão registrada no projeto é Spring Boot 3.5.7 com Java 26.0.2. Use o JDK indicado pelo `pom.xml` e confirme com `java -version`. O PostgreSQL foi usado na série 18. Instale o Git para clonar o código, o Maven se o projeto não incluir o Maven Wrapper e o Postman para testar as rotas. No instalador do PostgreSQL, inclua as ferramentas de linha de comando ou use o terminal SQL do instalador.

1. Obtenha uma cópia autorizada do projeto. Se recebeu acesso ao repositório, execute `git clone URL_DO_REPOSITORIO_AUTORIZADO clinica` e entre em `clinica\api`, onde está o `pom.xml`. Se recebeu um ZIP, extraia-o e abra a pasta que contém o `pom.xml`.
2. Inicie o PostgreSQL e abra o terminal com `psql -h 127.0.0.1 -U postgres -d postgres`. Se `psql` não estiver no PATH, abra o **SQL Shell (psql)** instalado com o PostgreSQL. Use a conta administrativa somente para criar o banco e a conta de aplicação. A porta usada nos exemplos é 5432.
3. No `psql`, crie uma conta dedicada e um banco vazio. Troque os nomes caso já existam. Use uma senha nova para essa conta.

   ```sql
   CREATE ROLE clinica_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
   \password clinica_app
   CREATE DATABASE clinica_local WITH OWNER = clinica_app TEMPLATE = template0;
   REVOKE CONNECT ON DATABASE clinica_local FROM PUBLIC;
   \q
   ```

4. Inicialize o banco com as migrações ou scripts SQL de estrutura da versão recebida. Caso a inicialização seja manual, aplique primeiro as extensões exigidas, depois tabelas e restrições, funções e, por fim, gatilhos. Use a ordem oficial das migrações quando ela estiver disponível. Se uma extensão exigir privilégios administrativos, instale-a na etapa de preparação e volte a usar a conta dedicada ao iniciar a API. O esquema precisa incluir a lógica SQL dos comandos de agendamento, inclusive o gatilho associado a `agendamento_comandos`. Confirme os nomes dos scripts no código distribuído. Criar o banco vazio e deixar o Hibernate criar as tabelas é insuficiente quando as funções e os gatilhos precisam de scripts.
5. Se você for distribuir o projeto e os scripts ainda estiverem em uma base de desenvolvimento, prepare uma cópia de referência com `pg_dump --schema-only --no-owner --no-privileges` a partir de uma base de desenvolvimento limpa. Revise o SQL gerado porque funções, definições e comentários ainda podem conter informações internas. Teste a restauração em um banco novo. Distribua as migrações ou o esquema revisado. Use registros inteiramente fictícios para demonstrações.

### Configuração do Spring Boot

Em `api/src/main/resources/application.properties`, substitua as três propriedades da conexão por estas. Remova valores fixos e padrões equivalentes de outros perfis ou arquivos de implantação.

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
```

Defina essas variáveis em cada instalação. Preserve as demais configurações do projeto. O código e o repositório devem conter somente a estrutura do banco e exemplos fictícios. Guarde dumps, backups, arquivos de credenciais e exportações do Postman com dados reais fora da pasta versionada. Separe a base de desenvolvimento da base utilizada pela clínica. Se uma credencial já foi publicada, troque-a e avalie a exposição antes de compartilhar a versão.

## Comandos

Execute na pasta que contém o `pom.xml`. Os exemplos usam o Maven Wrapper. Se o arquivo `mvnw.cmd` estiver ausente, substitua `.\mvnw.cmd` por `mvn` após instalar o Maven e adicioná-lo ao PATH.

| Comando | O que faz |
| --- | --- |
| `java -version` | Mostra o Java em uso. |
| `.\mvnw.cmd -v` | Verifica o Maven e o JDK com que ele está rodando. |
| `.\mvnw.cmd spring-boot:run` | Inicia a API depois de configurar a conexão. |
| `.\mvnw.cmd test` | Executa os testes disponíveis. Se exigirem banco, configure uma base exclusiva de testes. |
| `.\mvnw.cmd clean package` | Executa o build e gera o pacote na pasta `target`. Pode executar testes. |
| `psql -h 127.0.0.1 -U clinica_app -d clinica_local` | Abre a base local com a conta da API. Rode `SELECT current_database(), current_user;` para conferir a conexão. |
| `psql -h 127.0.0.1 -U clinica_app -d clinica_local -v ON_ERROR_STOP=1 -f CAMINHO_DO_SCRIPT.sql` | Aplica um script SQL manual, com interrupção ao primeiro erro. Substitua o caminho pelo arquivo correto. Use somente se a versão exigir inicialização manual. |

## URLs, bodies e funções

No Postman, configure `{{baseUrl}}` como `http://127.0.0.1:8080` (ou use a porta configurada). Nos POSTs, selecione **Body → raw → JSON**. Use uma conta fictícia e a senha cadastrada para ela. Preserve exatamente os nomes e o formato de data e hora do DTO usado por cada rota.

As URLs e as funções abaixo foram recuperadas da documentação anterior. Nos corpos em que os nomes das chaves de negócio estão indicados como modelo, confira o DTO recebido pelo parâmetro `@RequestBody` ou a requisição já usada no Postman antes de enviar. A chave `semana` é um parâmetro da URL.

| Método e URL | Body | O que faz |
| --- | --- | --- |
| `POST {{baseUrl}}/pacientes` | JSON de cadastro. Veja os campos abaixo. | Cadastra o paciente. A API foi planejada sem rota GET para listar dados cadastrais sensíveis. |
| `GET {{baseUrl}}/agendamentos/disponibilidade/0` | Sem body. | Consulta a disponibilidade a partir de hoje. O argumento `0` representa a janela inicial e `1` começa sete dias depois. O fuso é `America/Fortaleza`. |
| `POST {{baseUrl}}/agendamentos` | Credenciais e horário disponível. | Autentica o paciente e solicita o agendamento. Um horário ocupado deve ser rejeitado. |
| `POST {{baseUrl}}/agendamentos/reagendar` | Credenciais, identificador do agendamento e novo horário. | Altera o horário de um agendamento do próprio paciente. |
| `POST {{baseUrl}}/agendamentos/cancelar` | Credenciais e identificador do agendamento. | Cancela um agendamento do próprio paciente. |
| `POST {{baseUrl}}/agendamentos/meus` | Credenciais. | Lista os agendamentos do paciente autenticado. |

### Cadastro — modelo de body

```json
{
  "email": "paciente.teste@example.com",
  "senha": "<senha ficticia forte>",
  "nome": "Paciente de Teste",
  "nomeSocial": "Nome de Teste",
  "cpf": "<CPF aceito pelo ambiente de teste>",
  "nomeMae": "Responsavel de Teste",
  "cep": "<CEP de teste>",
  "paisNascimento": "Brasil",
  "sexo": "<valor aceito pelo DTO>"
}
```

O nome social é opcional. Escolha CPF e CEP de teste conforme a validação do sistema. Os valores entre sinais de menor e maior são marcadores para substituir.

### Agendar, reagendar, cancelar e listar

A base de autenticação do body é:

```json
{
  "email": "paciente.teste@example.com",
  "senha": "<senha cadastrada no teste>"
}
```

- **Agendar** — acrescente o campo de horário do DTO. Use um horário devolvido pela disponibilidade.
- **Reagendar** — acrescente o identificador retornado na consulta dos seus agendamentos e o campo de novo horário do DTO.
- **Cancelar** — acrescente o identificador do agendamento, no tipo aceito pelo DTO.
- **Meus agendamentos** — envie as credenciais. Use a resposta para conferir as mudanças após agendar, reagendar ou cancelar.

Os nomes exatos dos campos de horário e identificador e o contrato da troca de senha precisam ser confirmados no controller, no DTO ou na coleção do Postman. Erros registrados na documentação anterior incluem `400` para entrada inválida, `401` para credenciais inválidas, `404` quando o agendamento não é encontrado para a conta e `409` para conflitos como horário ocupado.

## Como rodar localmente

Na pasta `api`, com o banco já preparado, execute no PowerShell. A senha pedida pelo terminal é a da conta `clinica_app`. O processo Maven recebe a variável de ambiente durante a execução. O bloco a remove ao encerrar.

```powershell
$env:DB_URL = 'jdbc:postgresql://127.0.0.1:5432/clinica_local'
$env:DB_USER = 'clinica_app'
$env:SERVER_ADDRESS = '127.0.0.1'
$env:SERVER_PORT = '8080'
$senhaBanco = Read-Host 'Senha do PostgreSQL (clinica_app)' -AsSecureString

try {
    $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $senhaBanco).Password
    .\mvnw.cmd spring-boot:run
} finally {
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    $senhaBanco.Dispose()
}
```

Se a porta 8080 estiver ocupada, use `8081` em `SERVER_PORT` no mesmo bloco e mude a porta no Postman. Confira se apareceu a mensagem de inicialização do Spring Boot antes de testar. Comece pela disponibilidade, cadastre um paciente fictício e execute a sequência agendar → consultar → reagendar → cancelar → consultar. Para testes feitos no mesmo computador, mantenha o endereço de escuta em `127.0.0.1`. Se houver acesso por rede, configure HTTPS antes de enviar credenciais.

## Licença

O código próprio é proprietário. Consulte a [licença](LICENSE.md) e os [termos de uso](TERMOS_DE_SERVICO.md). A autorização de instalação e uso é concedida pelo titular nos termos da licença.
