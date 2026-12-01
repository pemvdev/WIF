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

- #7 Ver Avisos: busca, filtros Todos/Minha turma/Campus, detalhe, abertura de PDF autorizado, contagem de não lidos e marcação idempotente por usuário. Rascunhos não são apresentados aos destinatários.
- #6 Cadastrar Aviso: publicação, edição de avisos próprios, rascunhos, categoria, destinatários por escopo e anexo PDF validado de até 10 MB. A opção de notificar é simulada; não há envio remoto. Republicar um aviso reinicia a contagem de leitura.
- #5 Manter Usuários: cadastro, edição, busca, perfis, vínculos e inativação restritos à CAE; proteção contra duplicidade e bloqueio da própria conta administrativa.
- #4 Manter Turma: busca, cadastro, edição e inativação; CAE por campus, coordenador por curso e professor com consulta das turmas vinculadas.
- #3 Login: acesso demonstrativo, sessão, perfis, encerramento e bloqueio explícito de integração não configurada.

## Integração futura

Antes de disponibilizar para uso real, fornecer o contrato homologado do SUAP e um backend com autenticação institucional, autorização por escopo, limites de requisição, auditoria e armazenamento seguro. Implementar novos adaptadores dos contratos de repositórios, remover dados fictícios e validar em homologação. O aplicativo não lança nem altera notas ou frequência.


## Origem da interface

Telas, componentes e identidade visual adaptados de https://github.com/ThalesAndre/warnif-app, commit `f74f347`. Mantemos o pacote Android, os dados locais e os contratos de domínio do WIF para preservar o funcionamento e as permissões já validados. Não copiamos o banco com senhas em texto puro nem mensagens de integração inexistente. A seleção de perfil continua exclusiva da demonstração.
