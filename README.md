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

A **frequência por avisos** é um indicador declaratório: `(aulas realizadas informadas + faltas compensadas) ÷ (aulas realizadas informadas + faltas informadas) × 100`. Sem registros, aparece “Sem registros”. Não representa frequência oficial: não há grade de horários nem registro de aulas que deixaram de ser comunicadas. Veja [regras, decisões e contratos](docs/requisitos-avisos.md).

## Dados e notificações

Os dados ficam no armazenamento privado deste aparelho, em DataStore com JSON; PDFs importados ficam em arquivos privados. A sessão permanece somente na memória do processo. As senhas são persistidas como salt e hash PBKDF2-HMAC-SHA256, nunca em texto puro. O ViewModel não expõe hashes de credenciais. Backup e transferência automática dos dados estão desabilitados.

O Android solicita permissão de notificação para o aluno quando necessário. Os alertas são **locais**, sem envio entre celulares. Para testar, publique como professor, saia e entre como aluno no mesmo aparelho. Negar a permissão não bloqueia a consulta dos avisos. Edições podem gerar novo alerta; avisos lidos, cancelados ou sem autorização deixam de ter alerta ativo. A notificação usa texto genérico e revalida o acesso ao abrir. Veja [login e notificações](docs/login-notificacoes.md).

Não há backend, Firebase ou integração SUAP nesta entrega, conforme o escopo acordado. Uma implantação compartilhada deverá autenticar e autorizar cada operação no servidor. As regras atuais são validadas nos repositórios locais; não fornecem proteção contra modificação do aplicativo no próprio aparelho.

## Arquitetura e contratos

`br.edu.ifsp.salto.wif.ui` reúne componentes e telas adaptados da [referência WarnIF](https://github.com/ThalesAndre/warnif-app), commit `f74f347`. `com.example.wif.ui` integra esses componentes aos casos de uso. `domain` contém contratos e regras; `data` implementa armazenamento, hashes, PDFs e notificações. `AppContainer`, instanciado por `WifApplication`, registra as dependências por interface.

| Contrato | Entrada e resultado | Regra principal |
| --- | --- | --- |
| `AuthRepository` | Prontuário/senha → sessão | Conta ativa, senha de 8 a 128 caracteres, limitação de tentativas e logout |
| `ClassRepository` | Turma → gravação; turma → participantes | CAE escreve; coordenação consulta vínculos explícitos; conclusão é definitiva |
| `UserRepository` | Usuário/senha opcional → gravação | CAE, prontuário único, aluno com uma turma, professor com vários cursos e histórico de vínculos |
| `NoticeRepository` | Conteúdo/turmas/ocorrência/PDF → publicação ou rascunho | Professor autenticado; turmas ativas; audiência fixa, versões e cancelamento lógico |
| `NoticeReader` | ID → leitura/PDF autorizado | Apenas publicação autorizada; confirmação individual com horário |
| `HistoryRepository` | Professor/turma/período → avisos e indicador | Professor próprio, coordenação nas turmas coordenadas, CAE no campus; aluno sem acesso |

Operações de escrita retornam `Unit`; as atualizações chegam pelo fluxo do DataStore. A autorização é revalidada na alteração atômica, inclusive após logout. Senhas e validação criptográfica são processadas fora da interface. Erros internos recebem mensagem genérica. Anexos têm assinatura PDF validada e limite de 10 MB. Arquivos abandonados permanecem privados até limpar os dados do app; não há coleta automática de PDFs nesta versão.

## Validação

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug :app:lintRelease '-Pkotlin.incremental=false' --max-workers=2
```

Os testes unitários cobrem autorização, vínculos, hashes, migração, audiência fixa, leitura, versões, cancelamento e indicadores. A suíte Android cobre acesso, turmas, cadastro, consulta por professor, publicação/leitura, PDFs e notificações. Execute `:app:connectedDebugAndroidTest` em um dispositivo de testes: os cenários restauram os dados fictícios.

## Revisão das PRs existentes

As PRs permanecem encadeadas e com seus autores: [#9 Login](https://github.com/pemvdev/WIF/pull/9) → [#10 Turmas](https://github.com/pemvdev/WIF/pull/10) → [#11 Usuários](https://github.com/pemvdev/WIF/pull/11) → [#12 Publicação](https://github.com/pemvdev/WIF/pull/12) → [#13 Leitura](https://github.com/pemvdev/WIF/pull/13) → [#14 Histórico docente](https://github.com/pemvdev/WIF/pull/14) → [#15 Integração da interface, login e notificações](https://github.com/pemvdev/WIF/pull/15).

A versão completa para testes está em `feat/refinar-ux-ui-identidade-visual`. Os nomes das branches existentes foram preservados; o antigo nome de histórico acadêmico não descreve mais o fluxo final. Nenhuma PR nova é necessária. Após integrar uma base, retargete a próxima para `main`, respeitando a ordem.

O refinamento visual e a logo fornecida estão documentados em [design](docs/design/README.md). Capturas antigas que mostrem notas ou seleção de demonstração são históricas e não descrevem o escopo atual. DataStore 1.3.0, graphics-path 1.1.0 e o suporte a páginas de 16 KB são preservados.
