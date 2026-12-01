# WIF — WarnIF

Aplicativo Android em Kotlin e Jetpack Compose para comunicação acadêmica do IFSP Campus Salto.

## Executar

Abra `app-android` no Android Studio e aguarde a sincronização. Execute a variante `debug` em um dispositivo ou emulador Android 7.0 ou superior. O projeto utiliza o SDK 37 e o JDK indicado pelo Gradle/Android Studio.

Entre com prontuário e senha. Não há escolha manual de perfil: o perfil vem do cadastro autenticado. As quatro contas de teste usam a senha pública `ifsp2026`, como na versão de referência:

| Perfil | Prontuário |
| --- | --- |
| Aluno — Mariana Oliveira | `SL3012456` |
| Professor — Ricardo Almeida | `SL1023871` |
| Coordenadora — Ana Beatriz Costa | `SL1021456` |
| Equipe CAE | `SL1000100` |

Essas contas são fictícias e funcionam nas variantes debug e release. Não utilize senhas reais do SUAP. A CAE pode definir senhas diferentes para novos usuários ou redefinir as existentes. Veja [login local e notificações](docs/login-notificacoes.md) para os contratos, a migração e as limitações.

```powershell
cd app-android
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

## Arquitetura

`br.edu.ifsp.salto.wif.ui` contém as telas, componentes e tema adaptados da referência; `com.example.wif.ui` contém o ViewModel e os adaptadores dos casos de uso. `domain` contém modelos, contratos de repositórios e validações. `data` implementa a persistência local com DataStore e JSON. `AppContainer`, instanciado uma vez em `WifApplication`, registra as dependências por interface. A sessão fica somente em memória e é revalidada em cada operação. São armazenados somente salt e hash das senhas, nunca a senha original; nenhum token é persistido. A derivação PBKDF2-HMAC-SHA256 usa Bouncy Castle para manter compatibilidade com Android 7/8 e é executada fora da thread de interface.

## Escopo acordado

Implementação local com contas autenticadas e dados acadêmicos fictícios enquanto a integração SUAP está pendente. Existem alertas nativos do Android, mas não envio entre aparelhos: backend compartilhado e Firebase ainda não foram disponibilizados. As regras de autorização são aplicadas nos repositórios locais; um futuro backend também deverá validar identidade, permissões e escopos sem confiar no cliente.

Permissões combinam o diagrama com o Documento de Visão e o TAP, conforme alinhado: CAE administra campus, coordenador administra seu curso, professor opera suas turmas e aluno consulta apenas os próprios dados e comunicados destinados a ele. O perfil é carregado do usuário autenticado e não pode ser escolhido na tela de acesso.

## Entregas

- #8 Ver Histórico: consulta por período ou completa, disciplinas, nota, frequência, situação e médias simples; aluno próprio, professor por vínculo de turma, coordenador por curso e CAE por campus. Nenhum lançamento ou alteração acadêmica.
- #7 Ver Avisos: busca, filtros Todos/Minha turma/Campus, detalhe, abertura de PDF autorizado, contagem de não lidos e marcação idempotente por usuário. Rascunhos não são apresentados aos destinatários.
- #6 Cadastrar Aviso: publicação, edição de avisos próprios, rascunhos, categoria, destinatários por escopo, disciplina/data/horário opcionais e anexo PDF validado de até 10 MB. A opção de notificar gera alertas locais para a conta de aluno autorizada, quando houver permissão no Android; não há envio remoto. Republicar um aviso reinicia a contagem de leitura.
- #5 Manter Usuários: cadastro, edição, busca, perfis, vínculos e inativação restritos à CAE; proteção contra duplicidade e bloqueio da própria conta administrativa; senha obrigatória para novos usuários e redefinição opcional nas edições.
- #4 Manter Turma: busca, cadastro, edição e inativação; CAE por campus, coordenador por curso e professor com consulta das turmas vinculadas.
- #3 Login: prontuário e senha, validação do usuário ativo, limitação de tentativas, sessão em memória e encerramento. A integração SUAP permanece separada e pendente.

## Integração futura

Antes de disponibilizar para uso real, fornecer o contrato homologado do SUAP e um backend com autenticação institucional, autorização por escopo, limites de requisição, auditoria e armazenamento seguro. Implementar novos adaptadores dos contratos de repositórios, remover dados fictícios e validar em homologação. O aplicativo não lança nem altera notas ou frequência.


## Contratos e decisões para revisão

| Contrato | Entrada e resultado | Regra principal |
|---|---|---|
| `AuthRepository` | Prontuário e senha → sessão local | Senha de 8 a 128 caracteres; hash salgado; usuário ativo; cinco falhas bloqueiam novas tentativas por cinco minutos no processo atual |
| `ClassRepository` | Dados da turma → criação/atualização; consulta → turmas autorizadas | Curso existente não muda; nomes únicos por curso; inativação preserva vínculos |
| `UserRepository` | Dados do usuário e senha opcional → criação/atualização; consulta → usuários | Somente CAE; senha obrigatória na criação; vazio mantém a senha na edição; prontuário único; turmas do curso; sem bloqueio da própria conta CAE |
| `NoticeRepository` | Categoria, destinatário, título, mensagem, PDF e publicação → aviso/rascunho | Autor vem da sessão; professor por turma, coordenador por curso, CAE por campus |
| `NoticeReader` | Identificador → aviso autorizado; leitura → confirmação persistida | Sem rascunhos; leitura individual idempotente; PDF exige acesso ao aviso |
| `HistoryRepository` | Estudante → histórico ou ausência de dados | Consulta sem alteração; estudante próprio, docente por turma, coordenação por curso, CAE por campus |

Os métodos de persistência são suspensos e retornam `Unit`: o estado atualizado é recebido pelo fluxo do DataStore. `DomainException` contém mensagens de validação apresentáveis; falhas internas recebem mensagem genérica. A sessão é revalidada também dentro da atualização atômica para impedir gravações pendentes após logout. A interface bloqueia submissões simultâneas, preserva formulários na rotação e informa operações em andamento. As senhas digitadas permanecem somente em memória e são limpas ao enviar; seus hashes não são expostos no estado de apresentação do ViewModel.

Dados antigos da demonstração recebem novas coleções pelos valores padrão de serialização, sem perder os usuários existentes. Os dados locais não são sincronizados entre celulares: para observar publicação, alerta e leitura, saia da conta de professor e entre na conta de aluno no mesmo dispositivo. PDFs permanecem no armazenamento privado, com compartilhamento temporário de leitura; backup e transferência dos dados estão desabilitados. Arquivos importados que sejam abandonados ou removidos de um rascunho permanecem locais até limpar os dados do aplicativo; a demonstração não implementa coleta desses arquivos.

As médias do histórico são médias aritméticas das notas disponíveis e das frequências fictícias. Nota ainda não informada aparece como “Não disponível”; não é convertida para zero. Os indicadores oficiais e eventuais ponderações dependerão do contrato SUAP.

## Roteiro de validação

1. Entre com cada conta da tabela e encerre a sessão. Teste senha incorreta, usuário inativo e redefinição pela CAE; a seleção de perfil foi removida.
2. Como CAE ou coordenador, abra Turmas, cadastre e edite uma turma. Teste duplicidade e inativação. Coordenador não acessa outro curso; professor apenas consulta seus vínculos.
3. Como CAE, abra Usuários, cadastre um aluno com prontuário único, senha de 8 a 128 caracteres e turma do curso. Busque pelo prontuário, edite e inative. A própria conta administrativa não pode ser desativada ou perder o perfil CAE.
4. Como professor, abra Avisos → Meus avisos, salve um rascunho e publique para sua turma. Teste PDF válido, falso PDF e arquivo acima de 10 MB. Ative a opção de gerar alerta local; não existe envio entre celulares.
5. Saia e entre como Aluno no mesmo dispositivo. Permita notificações, confira o alerta na barra do aparelho e toque para abrir o aviso. Marque como lido. Volte como professor e confira a contagem. Rascunhos e avisos de outro curso não aparecem ao aluno.
6. Abra Histórico. Como aluno, consulte disciplinas por período e histórico completo. Como servidor, selecione apenas estudantes disponíveis no seu escopo. Dados de demonstração não equivalem a uma consulta SUAP.

Os testes unitários cobrem regras, hashes, credenciais, migração e contratos; os testes Android cobrem os quatro perfis, manutenção de turmas, cadastro de aluno, publicação/leitura, consulta do histórico, validação real de PDFs e notificação nativa com abertura protegida do aviso. Execute `./gradlew :app:connectedDebugAndroidTest` com emulador ou dispositivo conectado. A suíte restaura os dados fictícios antes dos cenários; use um dispositivo de demonstração. GitHub Actions executa compilação debug, testes unitários e lint em cada PR.

## Ordem das PRs

As PRs são encadeadas para que cada diff apresente o respectivo caso de uso: #9 Login → #10 Turmas → #11 Usuários → #12 Publicação → #13 Consulta de avisos → #14 Histórico. Revise nessa ordem e retargete a próxima PR para `main` após integrar sua base, preservando os commits das dependências. Nenhuma PR foi mesclada automaticamente. A branch de histórico contém a aplicação completa para testes locais.


## Origem da interface

Interface adaptada de https://github.com/ThalesAndre/warnif-app, commit `f74f347`. São reutilizados modelos de apresentação, componentes, identidade visual, telas e utilitários Java; os contratos de domínio, a autenticação demonstrativa e a persistência local do WIF continuam em uso para preservar os dados e as permissões já validados. Não incorporamos o banco com senhas em texto puro ou mensagens de sincronização sem serviço configurado.

A adaptação mantém os mesmos números, autores e responsáveis das PRs #9–#14 e os mesmos nomes de branches. As bases foram incorporadas às branches dependentes com commits, sem force-push e sem substituir PRs. As versões anteriores também foram preservadas em referências Git locais `refs/backup/antes-warnif/`.

Diferenças intencionais da referência: conta institucional continua indisponível até homologação; senhas são armazenadas apenas como hashes e a CAE define credenciais locais; professor pode vincular múltiplas turmas; o total de estudantes e a contagem de leitura são calculados dos vínculos; histórico ausente não exibe notas de terceiros; anexos são copiados e validados; exclusão de aviso exige autoria e confirmação. O alerta automático de possíveis dados pessoais é preventivo, sem garantia de conformidade legal. Campos opcionais de data/horário são rótulos informativos, limitados a 80 caracteres, sem agendamento remoto.

A adaptação adiciona `material-icons-core` para reutilizar os ícones da referência; a configuração de SDK/Gradle existente é preservada. Também atualizamos DataStore para 1.3.0 e estabelecemos graphics-path 1.1.0 como mínimo da dependência transitiva, corrigindo o aviso nativo observado no emulador de páginas de 16 KB. A tipografia deixa a cor dos textos herdar o contexto do Material, garantindo contraste correto nos botões verdes. As buscas ficam limitadas a 120 caracteres e erros de metadados do seletor de PDF são tratados antes da importação validada.

Após atualizar as branches no Android Studio, faça **Sync Now**, **Build → Clean Project** e execute a variante `debug`. Uma compilação limpa evita reaproveitar artefatos anteriores à troca da interface e das bibliotecas nativas. A compatibilidade foi conferida abrindo o app no Pixel 9 / Android 17 com páginas de 16 KB (`getconf PAGE_SIZE = 16384`), sem o aviso inicial. Referências técnicas: [DataStore](https://developer.android.com/jetpack/androidx/releases/datastore), [Graphics](https://developer.android.com/jetpack/androidx/releases/graphics) e [páginas de 16 KB](https://developer.android.com/guide/practices/page-sizes).

## Refinamento de UX/UI

A revisão visual aplica a logo fornecida ao acesso, aos cabeçalhos e aos ícones Android e padroniza a experiência de todos os perfis. Veja [as alterações, os motivos e as capturas](docs/design/README.md). A nova branch `feat/refinar-ux-ui-identidade-visual` depende da aplicação completa da PR #14; as PRs #9–#14 e seus autores permanecem preservados.
