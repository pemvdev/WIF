# WIF — WarnIF

Aplicativo Android em Kotlin e Jetpack Compose para comunicação acadêmica do IFSP Campus Salto.

## Executar

Abra `app-android` no Android Studio e aguarde a sincronização. Execute a variante `debug` em um dispositivo ou emulador Android 7.0 ou superior. O projeto utiliza o SDK 37 e o JDK indicado pelo Gradle/Android Studio.

Na tela de acesso, toque em **Explorar demonstração** e selecione Aluno, Professor, Coordenador ou Equipe CAE. Não use credenciais reais: não existe integração institucional configurada. O modo de demonstração está desabilitado na variante `release`.

```powershell
cd app-android
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

## Arquitetura

`ui` contém as telas Compose e o ViewModel. `domain` contém modelos, contratos de repositórios e validações. `data` implementa a persistência local com DataStore e JSON. `AppContainer`, instanciado uma vez em `WifApplication`, registra as dependências por interface. A sessão fica somente em memória e é revalidada em cada operação. Não são armazenadas senhas ou tokens.

## Escopo acordado

Implementação de demonstração autorizada enquanto documentação e homologação SUAP não estão disponíveis. Todos os dados são fictícios e locais. Sincronização web, autenticação institucional e notificações remotas dependem de serviços ainda não fornecidos. As regras de autorização locais servem à demonstração; o futuro backend deverá validar identidade, permissões e escopos sem confiar no cliente.

Permissões combinam o diagrama com o Documento de Visão e o TAP, conforme alinhado: CAE administra campus, coordenador administra seu curso, professor opera suas turmas e aluno consulta apenas os próprios dados e comunicados destinados a ele. A seleção manual de perfil existe apenas na demonstração.

## Entregas

- #8 Ver Histórico: consulta por período ou completa, disciplinas, nota, frequência, situação e médias simples; aluno próprio, professor por vínculo de turma, coordenador por curso e CAE por campus. Nenhum lançamento ou alteração acadêmica.
- #7 Ver Avisos: busca, filtros Todos/Minha turma/Campus, detalhe, abertura de PDF autorizado, contagem de não lidos e marcação idempotente por usuário. Rascunhos não são apresentados aos destinatários.
- #6 Cadastrar Aviso: publicação, edição de avisos próprios, rascunhos, categoria, destinatários por escopo e anexo PDF validado de até 10 MB. A opção de notificar é simulada; não há envio remoto. Republicar um aviso reinicia a contagem de leitura.
- #5 Manter Usuários: cadastro, edição, busca, perfis, vínculos e inativação restritos à CAE; proteção contra duplicidade e bloqueio da própria conta administrativa.
- #4 Manter Turma: busca, cadastro, edição e inativação; CAE por campus, coordenador por curso e professor com consulta das turmas vinculadas.
- #3 Login: acesso demonstrativo, sessão, perfis, encerramento e bloqueio explícito de integração não configurada.

## Integração futura

Antes de disponibilizar para uso real, fornecer o contrato homologado do SUAP e um backend com autenticação institucional, autorização por escopo, limites de requisição, auditoria e armazenamento seguro. Implementar novos adaptadores dos contratos de repositórios, remover dados fictícios e validar em homologação. O aplicativo não lança nem altera notas ou frequência.


## Contratos e decisões para revisão

| Contrato | Entrada e resultado | Regra principal |
|---|---|---|
| `AuthRepository` | Perfil demonstrativo → sessão; login institucional → indisponibilidade explícita | Não transmite nem persiste credenciais; cada operação revalida usuário ativo |
| `ClassRepository` | Dados da turma → criação/atualização; consulta → turmas autorizadas | Curso existente não muda; nomes únicos por curso; inativação preserva vínculos |
| `UserRepository` | Dados do usuário → criação/atualização; consulta → usuários | Somente CAE; prontuário único; turmas do curso; sem bloqueio da própria conta CAE |
| `NoticeRepository` | Categoria, destinatário, título, mensagem, PDF e publicação → aviso/rascunho | Autor vem da sessão; professor por turma, coordenador por curso, CAE por campus |
| `NoticeReader` | Identificador → aviso autorizado; leitura → confirmação persistida | Sem rascunhos; leitura individual idempotente; PDF exige acesso ao aviso |
| `HistoryRepository` | Estudante → histórico ou ausência de dados | Consulta sem alteração; estudante próprio, docente por turma, coordenação por curso, CAE por campus |

Os métodos de persistência são suspensos e retornam `Unit`: o estado atualizado é recebido pelo fluxo do DataStore. `DomainException` contém mensagens de validação apresentáveis; falhas internas recebem mensagem genérica. A sessão é revalidada também dentro da atualização atômica para impedir gravações pendentes após logout. A interface bloqueia submissões simultâneas, preserva formulários na rotação e informa operações em andamento. Senhas permanecem somente em memória e são limpas ao enviar ou entrar na demonstração.

Dados antigos da demonstração recebem novas coleções pelos valores padrão de serialização, sem perder os usuários existentes. Os dados locais não são sincronizados entre celulares: para observar publicação e leitura na demonstração, alterne os perfis no mesmo dispositivo. PDFs permanecem no armazenamento privado, com compartilhamento temporário de leitura; backup e transferência dos dados estão desabilitados. Arquivos importados que sejam abandonados ou removidos de um rascunho permanecem locais até limpar os dados do aplicativo; a demonstração não implementa coleta desses arquivos.

As médias do histórico são médias aritméticas das notas disponíveis e das frequências fictícias. Nota ainda não informada aparece como “Não disponível”; não é convertida para zero. Os indicadores oficiais e eventuais ponderações dependerão do contrato SUAP.

## Roteiro de validação

1. Entre como cada perfil e encerre a sessão. A seleção manual é exclusiva de `debug`; `release` bloqueia demonstração e aguarda SUAP.
2. Como CAE ou coordenador, abra Turmas, cadastre e edite uma turma. Teste duplicidade e inativação. Coordenador não acessa outro curso; professor apenas consulta seus vínculos.
3. Como CAE, abra Usuários, cadastre um aluno com prontuário único e turma do curso. Busque pelo prontuário, edite e inative. A própria conta administrativa não pode ser desativada ou perder o perfil CAE.
4. Como professor, abra Avisos → Meus avisos, salve um rascunho e publique para sua turma. Teste PDF válido, falso PDF e arquivo acima de 10 MB. A preferência de notificação não envia mensagens reais.
5. Saia e entre como Aluno no mesmo dispositivo. Busque o aviso, abra o detalhe e marque como lido. Volte como professor e confira a contagem. Rascunhos e avisos de outro curso não aparecem ao aluno.
6. Abra Histórico. Como aluno, consulte disciplinas por período e histórico completo. Como servidor, selecione apenas estudantes disponíveis no seu escopo. Dados de demonstração não equivalem a uma consulta SUAP.

Os testes unitários cobrem regras e contratos; os testes Android cobrem os quatro perfis, manutenção de turmas, cadastro de aluno, publicação/leitura, consulta do histórico e validação real de PDFs. Execute `./gradlew :app:connectedDebugAndroidTest` com emulador ou dispositivo conectado. A suíte restaura os dados fictícios antes dos cenários; use um dispositivo de demonstração. GitHub Actions executa compilação debug, testes unitários e lint em cada PR.

## Ordem das PRs

As PRs são encadeadas para que cada diff apresente o respectivo caso de uso: #9 Login → #10 Turmas → #11 Usuários → #12 Publicação → #13 Consulta de avisos → #14 Histórico. Revise nessa ordem e retargete a próxima PR para `main` após integrar sua base, preservando os commits das dependências. Nenhuma PR foi mesclada automaticamente. A branch de histórico contém a aplicação completa para testes locais.
