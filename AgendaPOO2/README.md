# Agenda de compromissos — POO2

Aplicação desktop Java Swing com JDBC, padrão Command e java.util.logging.

## Como executar no NetBeans

1. Instale ou selecione um JDK 17 ou superior no NetBeans.
2. Descompacte o ZIP. No NetBeans, escolha **File > Open Project** e abra a pasta `AgendaPOO2` (a pasta que contém `pom.xml`).
3. Aguarde o Maven resolver as dependências na primeira abertura. É necessária internet na primeira compilação; não é necessário instalar um servidor de banco de dados.
4. Clique em **Run Project (F6)**. Se o NetBeans solicitar a classe principal, escolha `agenda.Main`.
5. A tabela é criada automaticamente na primeira execução. Os dados ficam na pasta `dados/` e os logs em `agenda.log`, na pasta de trabalho do projeto.

Alternativa, com Maven instalado no terminal:

```sh
mvn compile exec:java
```

## Como usar

- Preencha os campos e clique em Cadastrar. O código é gerado pelo banco.
- Clique numa linha, modifique os campos e clique em Alterar.
- Selecione uma linha e clique em Concluir para alterar o estado.
- Excluir solicita confirmação antes de apagar o registro.
- Os filtros Todos, Pendentes, Concluídos e Atrasados são aplicados ao selecionar. Para Por data, preencha a data e clique em Consultar. As linhas atrasadas são destacadas em vermelho claro.
- O botão WhatsApp utiliza o registro selecionado na tabela. Abre o navegador com texto preenchido; não envia automaticamente. Informe telefone com DDI e DDD, por exemplo 55 + 31 + número. Use seu próprio número na demonstração se desejar abrir uma conversa real.
- Limpar desmarca a linha e limpa os campos sem modificar o banco.

## Estrutura

| Arquivo | Função |
| --- | --- |
| Main.java | Inicializa logging, banco e interface gráfica. |
| TelaAgenda.java | JFrame, JTable, campos, eventos e invocação de comandos. |
| Compromisso.java | Modelo dos dados e regra de atraso. |
| Banco.java | Abre conexão JDBC e cria a tabela na primeira execução. |
| CompromissoDAO.java | Executa SQL parametrizado com PreparedStatement. |
| Command.java | Interface com o método executar(). |
| CadastrarCommand, AlterarCommand, ExcluirCommand | Encapsulam as operações de escrita. |
| WhatsAppCommand | Prepara o link e abre o navegador. |
| LogConfig.java | Configura Logger, FileHandler, Filter e nível FINEST. |
| MyFormatter.java | Formata o LogRecord em uma linha. |
| banco.sql | Script SQL solicitado, também incluído como recurso Maven. |

## Logging

O arquivo `agenda.log` é criado automaticamente e recebe eventos de digitação, seleção, botões, validação, execução dos comandos, abertura de conexão, consultas e atualização da JTable. Usa níveis FINE, FINER e FINEST, além de WARNING e SEVERE em falhas. O código não registra nomes, telefones ou conteúdo dos lembretes nos logs. A configuração acrescenta novas linhas ao arquivo existente; com o programa fechado, você pode renomear o arquivo antes de gravar o vídeo para começar uma demonstração limpa.

O formato segue o modelo do enunciado, com `getLongThreadID()` (JDK 17) no lugar do método antigo `getThreadID()` e `formatMessage()` para respeitar a formatação padrão das mensagens.

## Publicação no GitHub

Crie um repositório pessoal chamado `agenda-poo2`, sem dados reais de contatos. Envie `pom.xml`, `src/`, `banco.sql`, `README.md`, `testes/`, `.gitignore` e, se quiser, o roteiro. Não envie `dados/`, `target/`, `agenda.log` ou o arquivo ZIP como substituto do código-fonte. A publicação e a gravação do vídeo ainda precisam ser feitas por você.

## Verificações

O código foi compilado com `javac --release 17` no JDK 21. Os testes em `testes/` verificam cadastro, ID automático, leitura entre conexões, alteração, exclusão, filtros, construção da URL do WhatsApp e ações da tela Swing. Eles passaram com o driver HSQLDB 1.8 disponível no ambiente de teste. O `pom.xml` fixa HSQLDB 2.7.4 para o projeto final; não foi possível baixar essa versão ou executar o Maven neste ambiente. Rode o projeto no NetBeans antes de gravar. A abertura do navegador e a autenticação do WhatsApp não foram testadas ao vivo.

Para executar os testes separadamente, com Maven e JDK instalados (PowerShell no Windows):

```powershell
mvn compile dependency:copy-dependencies
javac -encoding UTF-8 -cp "target/classes;target/dependency/*" -d target/classes testes/TesteIntegracao.java testes/TesteTela.java
java -cp "target/classes;target/dependency/*" TesteIntegracao
java -cp "target/classes;target/dependency/*" TesteTela
```

Os testes usam bancos temporários; também registram eventos no `agenda.log` do diretório de execução.
