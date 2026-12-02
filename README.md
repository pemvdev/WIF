# WIF — WarnIF

Aplicativo Android em Kotlin e Jetpack Compose para avisos entre professores e alunos. Não gerencia notas, frequência de alunos, currículo ou grade de horários.

## Executar

Abra `app-android` no Android Studio, faça **Sync Now** e execute a variante `debug` em Android 7.0 ou superior. O projeto usa SDK 37 e o JDK configurado pelo Android Studio.

As contas fictícias iniciais usam a senha pública `ifsp2026`:

| Perfil | Prontuário |
| --- | --- |
| Aluno — Mariana Oliveira | `SL3012456` |
| Professor — Ricardo Almeida | `SL1023871` |
| Coordenadora — Ana Beatriz Costa | `SL1021456` |
| Equipe CAE | `SL1000100` |

O perfil vem do cadastro autenticado, sem seletor de demonstração. A CAE define a senha inicial dos novos usuários e pode redefini-la. Não utilize credenciais reais do SUAP.

```powershell
cd app-android
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

## Fluxos por perfil

| Perfil | Acesso |
| --- | --- |
| Aluno | Apenas avisos recebidos dos próprios professores, PDF autorizado, confirmação de leitura e perfil; um curso e uma turma |
| Professor | Turmas vinculadas, publicação para uma ou várias turmas e histórico dos próprios avisos; vários cursos e turmas |
| Coordenador | Consulta das turmas explicitamente coordenadas no seu curso, participantes, avisos gerais nesse escopo e histórico por professor/turma/período |
| CAE | Cadastro e manutenção de usuários e turmas, transferências, histórico de vínculos e consulta dos avisos dos professores no campus |

Somente professores publicam avisos. Os destinatários são fixados na primeira publicação: transferir um aluno não altera quem recebeu o comunicado original. Uma edição cria nova versão e reinicia as confirmações de leitura dessa versão. Cancelar preserva o conteúdo e a auditoria.

A **frequência por avisos** é um indicador declaratório: `(aulas realizadas informadas + faltas compensadas) ÷ (aulas realizadas informadas + faltas informadas) × 100`. Sem registros, aparece “Sem registros”. Não representa frequência oficial: não há grade de horários nem registro de aulas que deixaram de ser comunicadas. As permissões e os contratos estão descritos abaixo.

## Dados e notificações

Os dados ficam no armazenamento privado deste aparelho, no banco SQLite `warnif.db`, acessado pelo Room; PDFs importados ficam em arquivos privados. A sessão permanece somente na memória do processo. As senhas são persistidas como salt e hash PBKDF2-HMAC-SHA256, nunca em texto puro. O ViewModel não expõe hashes de credenciais. Backup e transferência automática dos dados estão desabilitados.

O Android solicita permissão de notificação para o aluno quando necessário. Os alertas são **locais**, sem envio entre celulares. Para testar, publique como professor, saia e entre como aluno no mesmo aparelho. Negar a permissão não bloqueia a consulta dos avisos. Edições podem gerar novo alerta; avisos lidos, cancelados ou sem autorização deixam de ter alerta ativo. A notificação usa texto genérico e revalida o acesso ao abrir. As instruções de demonstração estão no manual abaixo.

Não há backend, Firebase ou integração SUAP nesta entrega, conforme o escopo acordado. Uma implantação compartilhada deverá autenticar e autorizar cada operação no servidor. As regras atuais são validadas nos repositórios locais; não fornecem proteção contra modificação do aplicativo no próprio aparelho.

## Arquitetura e contratos

As telas, os componentes e o tema foram adaptados da [referência WarnIF](https://github.com/ThalesAndre/warnif-app), commit `f74f347`. Os arquivos são organizados por funcionalidade dentro de cada camada:

```text
com.example.wif
├── ui
│   ├── login
│   ├── avisos
│   ├── turmas
│   ├── usuarios
│   ├── historico
│   ├── perfil
│   ├── components
│   ├── theme
│   ├── WifApp.kt
│   └── AppViewModel.kt
├── domain
│   ├── auth
│   ├── avisos
│   ├── turmas
│   ├── usuarios
│   ├── historico
│   ├── model
│   ├── java
│   ├── Models.kt
│   └── DemoStore.kt
└── data
    └── room
```

`ui` agrupa as telas e seus adaptadores por funcionalidade. `components` e `theme` são compartilhados; `WifApp` mantém a navegação e `AppViewModel` continua coordenando o estado da aplicação. `domain` reúne contratos, validações e permissões de cada funcionalidade; `Models.kt`, `DemoStore`, os modelos de apresentação e os auxiliares Java permanecem compartilhados. `data` implementa armazenamento, hashes, PDFs e notificações; o banco, as entidades e os DAOs ficam em `data.room`. `AppContainer`, instanciado por `WifApplication`, registra as dependências por interface.

A reorganização altera pacotes e imports, preservando os contratos existentes, o identificador do aplicativo e o esquema do Room. As referências dos testes acompanham os novos pacotes. Para acompanhar o cadastro de um aviso: `ui/avisos/PublishNoticeScreen.kt` → `ui/avisos/NoticeFormActions.kt` → `domain/avisos/NoticeRepository.kt` → `data/RoomDemoStore.kt` → `data/room`.

| Contrato | Entrada e resultado | Regra principal |
| --- | --- | --- |
| `AuthRepository` | Prontuário/senha → sessão | Conta ativa, senha de 8 a 128 caracteres, limitação de tentativas e logout |
| `ClassRepository` | Turma → gravação; turma → participantes | CAE escreve; coordenação consulta vínculos explícitos; conclusão é definitiva |
| `UserRepository` | Usuário/senha opcional → gravação | CAE, prontuário único, aluno com uma turma, professor com vários cursos e histórico de vínculos |
| `NoticeRepository` | Conteúdo/turmas/ocorrência/PDF → publicação ou rascunho | Professor autenticado; turmas ativas; audiência fixa, versões e cancelamento lógico |
| `NoticeReader` | ID → leitura/PDF autorizado | Apenas publicação autorizada; confirmação individual com horário |
| `HistoryRepository` | Professor/turma/período → avisos e indicador | Professor próprio, coordenação nas turmas coordenadas, CAE no campus; aluno sem acesso |

Operações de escrita retornam `Unit`; as atualizações chegam por `Flow` do Room. A autorização é revalidada na alteração atômica, inclusive após logout. Senhas e validação criptográfica são processadas fora da interface. Erros internos recebem mensagem genérica. Anexos têm assinatura PDF validada e limite de 10 MB. Arquivos abandonados permanecem privados até limpar os dados do app; não há coleta automática de PDFs nesta versão.

## Validação

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug :app:lintRelease '-Pkotlin.incremental=false' --max-workers=2
```

Os testes unitários cobrem autorização, vínculos, hashes, migração, audiência fixa, leitura, versões, cancelamento e indicadores. A suíte Android cobre acesso, turmas, cadastro, consulta por professor, publicação/leitura, PDFs e notificações. Execute `:app:connectedDebugAndroidTest` em um dispositivo de testes: os cenários restauram os dados fictícios.

## Persistência com Room

A estrutura parte da atualização do [warnif-app, commit 6aeff99](https://github.com/ThalesAndre/warnif-app/commit/6aeff99be9a7a1a47edf521adda19fdc885d9a5f), que separa entidades, DAOs e `WifRoomDatabase`. Foram mantidos os modelos e as regras atuais do WIF: IDs textuais, professores com múltiplos vínculos, destinatários congelados, versões, cancelamentos, leitura e credenciais com hash. A interface em Compose continua usando os repositórios existentes.

| Arquivo | Papel |
| --- | --- |
| `app-android/app/src/main/java/com/example/wif/data/room/Entities.kt` | Tabelas de usuários, turmas, cursos/vínculos, avisos, destinatários por turma, leitura, credenciais, auditoria e estado da base |
| `data/room/Daos.kt` no mesmo pacote | Consultas parametrizadas e operações de inclusão, atualização e remoção, agrupadas por assunto |
| `data/room/WifRoomDatabase.kt` | Banco Room, versão do esquema, configuração e criação dos DAOs |
| `data/room/RoomConverters.kt` | Conversão dos snapshots históricos e coleções auxiliares; os dados principais possuem colunas próprias e os vínculos possuem tabelas |
| `data/room/RoomMapping.kt` | Tradução entre entidades e modelos de domínio e gravação transacional |
| `app-android/app/src/main/java/com/example/wif/data/RoomDemoStore.kt` | Implementação Room do contrato de armazenamento e fluxo observado pelo ViewModel |
| `app-android/app/src/main/java/com/example/wif/data/LegacyDataImporter.kt` | Importação única do antigo arquivo `demo-v1.json` |
| `app-android/app/schemas/` | Esquemas exportados para revisão e futuras migrações |

`AppContainer` registra `RoomDemoStore` pela interface `DemoStore`. O banco não é exposto às telas. O nome do contrato foi mantido para preservar os repositórios e seus testes; os registros agora são persistidos em Room. Não há consultas de banco na thread principal nem `runBlocking` nas operações de produção.

```mermaid
flowchart LR
    Tela[Jetpack Compose] --> VM[AppViewModel]
    VM --> Repo[Repositórios e regras]
    Repo --> Store[RoomDemoStore]
    Store --> DAO[DAOs]
    DAO --> DB[(SQLite / Room)]
    DB -. Flow .-> VM
```

O modelo físico principal pode ser lido assim (relações de chave estrangeira):

```mermaid
erDiagram
    users ||--o{ user_classes : participa
    classes ||--o{ user_classes : possui
    users ||--o{ user_courses : vincula
    users ||--o| credentials : autentica
    notices ||--o{ notice_targets : destina
    notices ||--o{ notice_reads : registra
```

Destinatários e versões guardam snapshots históricos; vínculos atuais não devem alterar retroativamente a audiência. Por isso, referências históricas não são todas chaves estrangeiras para cadastros atuais.

As escritas são atômicas: o estado é consultado, validado e atualizado em uma transação. `@Upsert` insere ou atualiza usuários, turmas e avisos; os vínculos e as coleções relacionadas são sincronizados na mesma transação. Esse adaptador mantém o contrato de atualização por agregado já usado pelos casos de uso. Para uma base grande, o próximo passo seria alterar o contrato para operações específicas por entidade; essa ampliação não faz parte da entrega acadêmica local.

A primeira abertura importa o JSON antigo, se existir, com as migrações já utilizadas pela aplicação. O arquivo anterior é preservado e não volta a ser a fonte de dados após inicializar o Room. Se a importação falhar, ela não é substituída silenciosamente por dados fictícios. Credenciais sem usuário correspondente não são importadas; credenciais das contas existentes são preservadas. Uma base já inicializada, inclusive vazia, não é populada novamente. Não há migração destrutiva automática. PDFs continuam em arquivos privados; o banco armazena seus metadados.

Não foram trazidos da referência o armazenamento de senha em texto puro, contadores fictícios de leitura ou a funcionalidade de notas/frequência do aluno. Estruturas acadêmicas antigas são preservadas somente para compatibilidade com dados locais anteriores, sem reintroduzir essa tela.

Referências técnicas: [Room e KSP](https://developer.android.com/jetpack/androidx/releases/room), [acesso por DAOs](https://developer.android.com/training/data-storage/room/accessing-data).

Validação local desta adaptação: builds debug/release, lint debug/release e 39 testes unitários aprovados. A suíte Android reportou 23 cenários sem falhas no emulador, incluindo oito testes Room de reabertura, importação única, preservação do arquivo anterior, erro sem repopulação silenciosa, rollback, concorrência, `Flow` e identificadores. O cenário da solicitação nativa de notificação depende de iniciar sem permissão; com a permissão já concedida, sua pré-condição encerra o teste.

## Manual de uso

1. Entre com uma das contas fictícias da tabela inicial. O perfil vem do cadastro.
2. Como CAE, cadastre uma turma e um usuário com a autoridade correta. Aluno: um curso e uma turma; professor: cursos e turmas; coordenador: seu curso e as turmas coordenadas. Novas turmas precisam ser atribuídas explicitamente à coordenação.
3. Como professor, abra Avisos e publique para uma ou mais turmas ativas. Para falta, aula realizada ou reposição, preencha data `AAAA-MM-DD` e horário `HH:mm`. Uma reposição precisa referenciar uma falta própria anterior das mesmas turmas.
4. Saia e entre como aluno no mesmo aparelho. Consulte o comunicado e confirme a leitura. A permissão de notificação permite o alerta local, mas não é necessária para consultar o mural.
5. Como coordenador ou CAE, abra a turma, consulte os participantes e selecione o professor. O histórico permite filtrar por turma, professor e período. O diálogo do indicador explica a fórmula declaratória.
6. Para corrigir um aviso, o professor edita sua publicação. Para retirar sua validade, cancela com motivo. As versões anteriores e a audiência são preservadas.
7. A CAE pode transferir ou inativar usuários. Antes de encerrar uma turma, transfira ou inative seus alunos ativos. Turmas concluídas permanecem para consulta.

Campos são validados novamente nos repositórios: nomes e prontuários, unicidade, cursos/turmas autorizados, comprimento de títulos e mensagens, datas/horários e PDF real de até 10 MB. Cadastro e login aceitam o mesmo formato de prontuário: duas letras e de cinco a dez dígitos. Senhas exigem de 8 a 128 caracteres. As mensagens de erro orientam a correção sem mostrar detalhes internos.

## Guia de implantação local

1. Abra `app-android` no Android Studio e aguarde a sincronização do Gradle. Instale o SDK 37 quando solicitado. Use o JDK configurado pelo projeto/Android Studio.
2. Selecione um emulador ou aparelho Android 7.0+ e execute a configuração `app` em debug.
3. Para instalar por arquivo, gere `:app:assembleDebug`. O APK fica em `app-android/app/build/outputs/apk/debug/app-debug.apk`; instale com `adb install -r` para atualizar preservando os dados. O APK debug é destinado à demonstração.
4. A variante release pode ser compilada com `:app:assembleRelease`. Para distribuir uma versão release instalável, configure a assinatura no Android Studio, mantendo o keystore e suas senhas fora do Git.
5. A primeira execução prepara o banco ou importa os dados anteriores. As contas iniciais são fictícias. Não é necessário configurar backend ou Firebase para a demonstração no mesmo aparelho.
6. Para inspecionar o Room, execute o app e abra **App Inspection → Database Inspector** no Android Studio. Selecione `com.example.wif` e o banco `warnif.db`; observe `users`, `classes`, `notices`, `user_classes` e `notice_reads`.
7. Fechar o processo não apaga os cadastros; será necessário entrar novamente porque a sessão fica em memória. Desinstalar ou limpar os dados apaga o banco e os anexos locais. Não use essas ações para atualizar uma instalação com dados que precisam ser preservados.

## Roteiro de testes e checklist de entrega

Use um dispositivo de testes: os cenários instrumentados restauram os dados fictícios do aplicativo.

| Verificação | Resultado esperado |
| --- | --- |
| Login correto/incorreto e conta inativa | Acesso apenas com conta ativa e senha correta; perfil carregado do cadastro |
| Cadastro e vínculos | CAE administra; prontuário único; aluno com uma turma; professor com vários vínculos |
| Publicação e leitura | Somente alunos destinatários recebem o aviso; confirmação persiste e é individual |
| Edição/cancelamento | Nova versão preserva a anterior; cancelamento mantém auditoria |
| Consulta do professor | Coordenação fica limitada às suas turmas; professor acessa seus próprios avisos |
| PDF | Arquivo real até 10 MB; acesso somente por aviso autorizado |
| Persistência Room | Dados sobrevivem ao fechamento/reabertura do banco e do processo |
| Migração | JSON antigo importado uma vez e preservado; erro não provoca limpeza silenciosa |
| Atomicidade | Falha de vínculo/identificador não deixa tabelas parcialmente gravadas |
| Notificações | Permissão negada não bloqueia o mural; alerta local abre somente aviso autorizado |

Antes da apresentação:

- Conferir os documentos de requisitos e o diagrama contra o escopo atual de avisos, pois versões antigas ainda podem mencionar histórico acadêmico.
- Conferir backlog, responsáveis e situação das atividades na planilha e no GitHub.
- Executar a compilação, os testes unitários, os testes Android e o lint; guardar o resultado da rodada usada na entrega.
- Instalar e abrir o APK no aparelho da demonstração, preparar as contas e conferir a permissão de notificações.
- Revisar este manual, o guia de implantação e o roteiro abaixo com os integrantes.
- Separar os artefatos solicitados pelo professor; a presença dos arquivos no repositório não confirma, sozinha, a aprovação dos critérios de planejamento.

## Correspondência com a avaliação

| Critério do enunciado | Evidência disponível / providência |
| --- | --- |
| Sprint 1 — planejamento e requisitos | Documentos em `1. Requisitos`, atas e planilha em `3. Gerenciamento de Projeto`, diagrama em `2. Análise e Design`; o conteúdo e a atualização do backlog precisam ser conferidos pela equipe |
| Sprint 2 — primeiro incremento | Arquitetura acima, entidades/esquema Room, roteiro de testes e APK gerado; revisar se os demais diagramas de modelagem exigidos foram entregues |
| Sprint 3 — produto final | Fluxos de avisos, testes, manual, guia de implantação e checklist deste README; executar a rodada final na versão da entrega |
| Requisitos técnicos e aulas | Kotlin nos casos de uso/ViewModel, telas em Compose, Room com entidades/DAOs/transações e validação de formulários; há pequenos utilitários Java herdados da referência |
| Apresentação | Demonstração sugerida abaixo e explicação do fluxo de dados; o domínio individual do código depende do estudo dos integrantes |

## Roteiro para demonstrar e explicar

1. Mostrar CAE criando um aluno vinculado à turma e explicar a validação.
2. Mostrar o professor publicando e o aluno consultando/confirmando no mesmo aparelho.
3. Mostrar a coordenação consultando o professor pela turma, os indicadores e as versões.
4. Encerrar e reabrir o processo, entrar novamente e comprovar a persistência. Mostrar o registro correspondente no Database Inspector.
5. Explicar uma gravação: Compose recebe o preenchimento → ViewModel executa a ação → repositório valida identidade, conteúdo e escopo → `RoomDemoStore` abre a transação → DAO grava as entidades → `Flow` atualiza a interface.
6. Explicar as limitações: dados fictícios, armazenamento local, sem envio entre aparelhos e indicador docente baseado apenas nos avisos informados.

## Organização dos pacotes

Todo o código da aplicação está sob `com.example.wif`, incluindo as telas, os componentes, os modelos de apresentação, as regras e o Room. O nome do pacote anterior foi removido do código e dos testes. Os subpacotes organizam as responsabilidades dentro da mesma aplicação.

A configuração `applicationId = "com.example.wif"`, o banco `warnif.db` e seu esquema SQL foram mantidos para preservar a instalação e os dados existentes. `ui/theme/Theme.kt` mantém a entrada pública `WIFTheme`; `ui/theme/WarnifTheme.kt` contém o tema visual. Os testes unitários e Android ficam nos respectivos source sets, também em `com.example.wif`.
