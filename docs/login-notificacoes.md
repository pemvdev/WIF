# Login local e notificações Android

Esta atualização permanece na branch `feat/refinar-ux-ui-identidade-visual` e na PR #15. Não cria PRs, não mescla a cadeia anterior e não altera seus autores ou responsáveis.

## O que mudou e por quê

| Arquivos / área | Alteração e motivo |
| --- | --- |
| `domain/AuthRepository.kt` | Substitui a entrada por perfil por `suspend login(registration, password)`. O perfil vem do cadastro ativo, o prontuário é normalizado e erros de credencial são genéricos. Cinco falhas válidas para tentativa de senha bloqueiam novos acessos por cinco minutos no processo atual. Um logout durante a verificação cancela a criação da sessão. |
| `domain/PasswordHasher.kt` e `data/Pbkdf2PasswordHasher.kt` | Contrato de hash e implementação PBKDF2-HMAC-SHA256, 600 mil iterações, salt aleatório de 16 bytes e chave de 256 bits. Comparação por `MessageDigest.isEqual`. A biblioteca Bouncy Castle 1.87 mantém o mesmo algoritmo no Android 24/25, onde a implementação nativa SHA256 de `SecretKeyFactory` não está disponível. Não registramos um provider global. |
| `domain/Models.kt` e `data/LocalAccountMigration.kt` | Acrescenta credenciais salgadas e versões de avisos já notificados como propriedades com valores padrão, preservando JSONs antigos. O cadastro inicial da CAE usa `SL1000100`; o antigo `SL1000001` é migrado apenas no registro de id `cae` e sem sobrescrever um prontuário já ocupado. Outros usuários, turmas e avisos são preservados. |
| `domain/UserRepository.kt`, `ui/UserScreen.kt` e `UserFormScreen.kt` | A CAE define senha inicial obrigatória ou nova senha opcional na edição. Campo vazio preserva o hash existente. Cadastro e hash são gravados juntos na mesma atualização atômica e os controles de autorização continuam vigentes. O formulário recebe a senha separadamente, sem adicioná-la ao modelo de apresentação. |
| `ui/WifApp.kt` e `ui/screens/LoginScreen.kt` | Remove o botão Explorar demonstração, os cartões de perfis e o bloqueio por variante. Login e recuperação explicam o acesso local; a senha do SUAP não é solicitada nem alterada. Campos de senha não usam estado salvável, limitam 128 caracteres e desabilitam sugestões/correção do teclado. |
| `ui/AppViewModel.kt` | Remove hashes do estado coletado pela interface. A verificação e a criação de hash executam fora da thread principal; o bloqueio de submissões simultâneas continua em vigor. |
| `domain/NoticeNotifications.kt` | Coordena alertas somente para o aluno autenticado e ativo, respeitando turmas, publicação, leitura e opção de notificar. Persiste a combinação aviso/data de publicação por usuário para evitar repetir alertas em cada recomposição ou login. Sem permissão, não marca o aviso como entregue. Leitura, logout, inativação e perda de escopo retiram alertas pendentes da barra. |
| `data/AndroidNoticeNotifications.kt`, manifesto e ícone de notificação | Cria o canal Avisos acadêmicos, declara a permissão e publica alertas nativos com ícone monocromático próprio. O texto do alerta é genérico, não revela a mensagem acadêmica na tela bloqueada e usa PendingIntent imutável. A imagem colorida do launcher continua separada do ícone pequeno do Android. |
| `ui/NotificationPermission.kt` e perfil | No Android 13+, a primeira entrada de aluno solicita a permissão. Se o usuário negar ou bloquear o canal, a interface oferece acesso às configurações, sem impedir o uso do mural e sem repetir a solicitação a cada login. Androids anteriores usam as configurações de notificação do sistema. |
| `MainActivity.kt`, `ui/WifApp.kt` e `ui/NoticeScreen.kt` | O toque no alerta encaminha somente os identificadores de destinatário e aviso, com limites de formato. Sem sessão, exige login. A conta deve corresponder ao destinatário e o leitor verifica novamente o escopo; um Intent externo não concede acesso a outra turma. O novo evento é consumido pelo controlador sem sobrescrever o Intent original da Activity; recriar a tela não reprocessa o alerta antigo. |
| `AppContainer.kt` e Gradle | Registra o contrato de hash nas duas dependências e mantém um coordenador de notificações no escopo do aplicativo. Falhas de alerta são isoladas para não derrubar o aplicativo, preservando cancelamentos de corrotinas. Remove `DEMO_MODE`, pois as mesmas contas locais autenticam em debug e release. A única biblioteca adicionada é Bouncy Castle. |

## Contas e persistência

As contas principais usam os mesmos prontuários da referência: aluno `SL3012456`, professor `SL1023871`, coordenadora `SL1021456` e CAE `SL1000100`, com senha de teste pública `ifsp2026`. São contas fictícias para uso local, não credenciais institucionais. Usuários cadastrados anteriormente sem credenciais precisam receber uma senha pela CAE. Na edição de um cadastro inicial, a credencial permanece ligada ao id do usuário, mesmo se o prontuário for alterado.

`demo-v1.json` continua no armazenamento privado do aplicativo. Ele guarda cadastros, hashes, avisos, leitura, histórico e registros de entrega local; não armazena a senha digitada. Não há criptografia adicional do arquivo pelo aplicativo. Backup/transferência continuam desabilitados. A sessão fica em memória: encerrar o processo exige novo login. A limitação de tentativas também pertence ao processo e não substitui proteção no servidor.

## Como validar o alerta

1. Entre como professor, publique para ADS 2024 e mantenha marcada a opção Gerar alerta local para os destinatários.
2. Saia e entre como aluno no mesmo aparelho, com `SL3012456` e `ifsp2026`.
3. No Android 13+, permita notificações quando o sistema perguntar. Se já negou, use Ativar notificações ou Perfil → Configurar notificações do aparelho.
4. Confira a barra de notificações e toque no alerta. O detalhe autorizado deve abrir; marcar como lido retira o alerta. Ao entrar pela primeira vez, outros avisos locais ainda não lidos também podem gerar alertas.
5. Negar a permissão não bloqueia o mural. Ativá-la depois permite entregar avisos ainda pendentes. Avisos com a opção desmarcada, lidos, rascunhos ou de outra turma não geram alertas.

## Limite atual: entrega entre aparelhos

A equipe informou que ainda não possui backend nem projeto Firebase. Esta implementação entrega **notificações locais**, observando os dados do próprio aparelho; não recebe mensagens externas nem busca dados com o processo encerrado. Um professor em um celular ainda não envia avisos para outro celular. Para isso são necessários backend compartilhado com autenticação/autorização, registro protegido dos tokens dos dispositivos e serviço de push como FCM. Chaves administrativas nunca devem ficar no APK. O contrato de notificações permite acrescentar o transporte remoto quando essa infraestrutura estiver disponível.

## Testes

Os testes existentes passam a preencher prontuário e senha. Foram acrescentados cenários para credenciais inválidas, usuário inativo, bloqueio temporário, logout durante a verificação, hashes com salt, senha Unicode, criação/redefinição pela CAE, migração sem perda de dados, permissão negada sem perda de entrega, deduplicação e filtragem de alertas. Os testes Android verificam o alerta publicado no NotificationManager, o toque abrindo o detalhe e a rejeição de Intent com aviso fora do escopo.

Execute na pasta `app-android`:

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:testDebugUnitTest :app:lintDebug :app:lintRelease
.\gradlew.bat :app:connectedDebugAndroidTest
```

Os testes restauram os dados fictícios; use um emulador de teste. Os testes de fluxo concedem a permissão de notificação para exercitar a entrega nativa. Isso é separado da solicitação interativa feita pela interface em uma instalação sem a permissão.

Referências: [permissão Android](https://developer.android.com/develop/ui/compose/notifications/notification-permission), [canal e publicação](https://developer.android.com/develop/ui/compose/notifications/create-notification), [algoritmos no Android](https://developer.android.com/reference/javax/crypto/SecretKeyFactory), [Bouncy Castle](https://www.bouncycastle.org/download/bouncy-castle-java/), [armazenamento de senhas OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html) e [ambiente de envio do FCM](https://firebase.google.com/docs/cloud-messaging/server-environment).

## Resultado e capturas da revisão anterior

Registro da entrega de login/notificações, anterior à revisão de escopo dos avisos: builds debug/release, lint debug/release e 33 testes unitários aprovados. Os 14 cenários Android de fluxo passaram no Pixel 9 / Android 17 com páginas de 16 KB; o cenário adicional de solicitação, negação e habilitação da permissão foi executado separadamente, iniciando sem a permissão. Na suíte completa, esse cenário é ignorado quando a permissão já foi concedida pelo preparo dos demais testes. O APK debug também passou no alinhamento de páginas de 16 KB.

| Login por conta local | Solicitação nativa de permissão | Alertas na barra do aparelho |
| --- | --- | --- |
| ![Login local](screenshots/login-local.webp) | ![Permissão Android](screenshots/notification-permission.webp) | ![Alertas locais](screenshots/native-alerts.webp) |
