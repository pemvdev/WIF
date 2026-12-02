# Refinamento visual e de experiência do WarnIF

## Revisão atual das telas de avisos

As telas de turmas, histórico docente, vínculos e formulários agora seguem os cards brancos, bordas suaves, verde institucional e cabeçalhos da aplicação. O objetivo desta revisão é distinguir identidade, estado, conteúdo e ação sem depender de blocos longos de texto. As demais seções deste documento registram versões anteriores.

| Área | Alteração | Motivo |
| --- | --- | --- |
| Detalhe da turma | Resumo com ícone, situação e ingresso; contadores de alunos/professores; avatares, prontuários e status em cards individuais | Facilitar a leitura dos participantes e destacar o acesso aos avisos do professor |
| Histórico docente | Frequência em destaque com indicador circular quando há base, quatro indicadores numéricos e explicação em diálogo | Separar resultado e metodologia; ausência de registros continua sem percentual e sem barra indicando zero |
| Filtros | Painel recolhível com turma, professor e período, mantendo o recorte atual visível | Priorizar os resultados e liberar espaço no celular |
| Lista de avisos | Tipo em badge, data legível, título em destaque, autor e versão separados da ação | Tornar os comunicados fáceis de comparar e abrir |
| Detalhe do aviso | Conteúdo principal em card, leitura com progresso, destinatários expansíveis e versões em cards próprios | Separar a mensagem da auditoria e mostrar a confirmação de leitura sem uma lista longa imediata |
| Formulários | Grupos para identificação, acesso, cursos/turmas, conteúdo, data, anexo e notificação | Reduzir o esforço de preenchimento e evidenciar o que está selecionado |
| Histórico de vínculos | Linha do tempo com motivo, data, vínculo anterior/novo, situação e responsável | Explicar transferências e alterações sem misturar todos os dados num parágrafo |

### Organização do código e contratos

`FeatureComponents.kt` reúne cabeçalho de página, títulos de seção, avatares, estados vazios, seleções e avisos auxiliares. `RecordCard.kt` usa explicitamente a superfície branca e a borda do WarnIF, evitando cartões que se confundem com o fundo. `HistoryVisuals.kt` concentra os indicadores e a apresentação dos comunicados, mantendo consultas e autorização no fluxo já existente.

Os componentes são funções de apresentação: não criam serviços nem dependências no container. Os repositórios, a fórmula, as permissões, a persistência e as notificações permanecem com seus contratos atuais. `UserEditor` recebe um callback opcional `onHistoryClick`, com valor padrão, para colocar a ação de vínculos dentro do formulário; seu único consumidor foi atualizado. As datas dos comunicados são apresentadas como `DD/MM/AAAA`, sem alterar os valores ISO armazenados.

Os testes existentes acompanham o botão de retorno do cabeçalho, o novo agrupamento visual do indicador e a abertura da metodologia e dos filtros. O preparo de login utiliza a ação semântica do botão após fechar o teclado para evitar cliques deslocados durante a animação da IME; o formulário e a autenticação reais continuam sendo exercitados. A revisão utiliza a branch e a PR #15 existentes, sem criar uma nova PR. As capturas abaixo registram a conferência desta revisão no emulador.

| Participantes da turma | Histórico docente |
| --- | --- |
| ![Participantes com avatares, status e contadores](participantes-avisos.png) | ![Histórico com resumo, indicadores e filtros recolhíveis](historico-avisos.png) |

Validação desta revisão: builds debug/release, 39 testes unitários e lint debug/release aprovados; a suíte Android reportou 15 cenários sem falhas (a solicitação nativa depende de iniciar sem permissão). Quatro cenários adicionais passaram com fonte do sistema em 130%, incluindo cadastro, edição de turma e consulta docente com metodologia/filtros. A escala original foi restaurada. Essa conferência não é uma certificação completa de acessibilidade.

| Cadastro de usuário • fonte 130% | Edição de turma • fonte 130% |
| --- | --- |
| ![Formulário de usuário organizado em seções](formulario-usuario-130.png) | ![Formulário de turma organizado em seções](formulario-turma-130.png) |

---

Este documento registra a revisão visual original, anterior à troca para login local e alertas nativos. Para o comportamento atual, consulte [login e notificações](../login-notificacoes.md). As capturas históricas podem exibir a entrada de demonstração já removida.

Esta revisão mantém os casos de uso da aplicação e organiza a interface em torno da identidade do IFSP e das tarefas de cada perfil. A implementação parte da branch completa `feat/consultar-historico-academico`; as PRs anteriores permanecem com seus autores e responsáveis.

## Alterações e motivos

| Área / arquivos | Alteração | Motivo |
| --- | --- | --- |
| `ui/theme/Theme.kt` | Verde principal com contraste para texto branco, verde escuro no acesso, fundo neutro, textos secundários mais escuros, tipografia com maior entrelinha e formas compartilhadas. | Dar unidade à aplicação e melhorar a leitura de textos e ações. |
| `ui/components/WifComponents.kt` | Cabeçalho com marca, campus, contexto e título; logo original; cartões de indicadores maiores; busca com botão de limpar; filtros com estado semântico selecionado; controles de retorno e sino com 48 dp; seletor com mínimo de 56 dp. | Separar identidade, localização e ação, reduzir toques imprecisos e comunicar o estado dos filtros aos serviços de acessibilidade. |
| `res/drawable-nodpi` e recursos do launcher | PNG anexado preservado em `warnif_logo.png`; export quadrado para o ícone adaptativo e máscara de transparência para o ícone temático; exports por densidade e ícones normal, redondo e temático. | Substituir os desenhos aproximados e o ícone Android padrão pela marca fornecida, sem reinterpretar suas cores ou geometria. |
| `ui/screens/LoginScreen.kt` e `com/example/wif/ui/WifApp.kt` | Acesso à demonstração antes das credenciais, explicação das limitações antes dos campos e cartões por perfil com descrição das permissões. | Facilitar o primeiro acesso e evitar que a demonstração seja confundida com autenticação SUAP real. |
| `com/example/wif/ui/WifApp.kt` | Conteúdo centralizado com largura máxima de 840 dp, ajuste ao teclado, faixa de demonstração e navegação inferior sem reaplicar o espaço das barras de sistema. | Conter linhas excessivamente largas e aproveitar melhor a área útil em celulares e telas maiores. |
| `com/example/wif/ui/NoticeScreen.kt` | Abas Material para Recebidos e Meus avisos. | Substituir marcadores textuais por seleção visual e semântica própria de abas. |
| `ui/screens/NoticesFeedScreen.kt` | Novo filtro Não lidos, sino abre esse filtro e limpa a busca, marcador textual Novo, filtros que quebram linha, busca/filtro restauráveis na recriação da Activity, espaço inferior para o botão flutuante e remoção de insets duplicados. | Destacar pendências, preservar o contexto e evitar sobreposição de ações com cartões. |
| `ui/screens/TurmasListScreen.kt` e `UserManagementScreen.kt` | Busca/filtro restauráveis, estados sem resultado com recuperação, cartões e indicadores padronizados, filtros flexíveis e remoção do semestre fixo no resumo de turmas. | Explicar listas vazias e oferecer um caminho claro para voltar aos dados. |
| `ui/screens/FormFields.kt`, `TurmaFormScreen.kt`, `UserFormScreen.kt` e `PublishNoticeScreen.kt` | Campos com descrição acessível, indicação de próxima ação no teclado, contador na mensagem, ações com altura mínima flexível, espaçamento consistente e área maior para remover o anexo. | Orientar o preenchimento e manter botões legíveis quando textos ocupam mais de uma linha. Os limites existentes continuam vigentes. |
| `ui/screens/ProfessorHomeScreen.kt` | Painel, indicadores e cartões padronizados; etiquetas podem quebrar linha; editar e ver todos têm áreas de toque maiores. | Tornar publicação, leitura e manutenção dos comunicados mais claras. |
| `ui/screens/NoticeDetailScreen.kt` | Hierarquia e espaçamento do comunicado, metadados e ações revisados; ações com altura mínima flexível; sino sem ação removido. | Priorizar o conteúdo e a confirmação de leitura. |
| `ui/screens/AcademicHistoryScreen.kt` e `com/example/wif/ui/HistoryScreen.kt` | Indicadores e disciplinas padronizados, identificação do estudante com margem, seletor de período maior e espaçamento entre notas e situação. | Facilitar a leitura do histórico sem misturar dados de estudantes. |
| `ui/screens/ProfileScreen.kt` | Turmas do perfil carregadas do mesmo estado usado pelas demais telas, e-mail explicitamente fictício, identificação com quebras naturais, etiquetas flexíveis e explicação de conexões e privacidade no lugar do interruptor local de push. | Evitar sugerir que existe uma preferência persistida ou um serviço de notificações configurado. |
| Telas de gestão, histórico e detalhe | Sinos sem ação foram removidos; textos auxiliares passam a ter pelo menos 12 sp nas telas da referência. | Eliminar controles inativos e melhorar a legibilidade. |

## Contratos e escopo

Não há mudanças em repositórios, container de dependências, autenticação, regras de autorização ou formato dos dados persistidos. Os callbacks dos formulários e os limites de entrada continuam os mesmos. Os composables compartilhados continuam sendo consumidos pelas telas existentes; o sino fica oculto por padrão e só aparece onde há callback de navegação ou filtragem.

O filtro de não lidos é aplicado à lista já autorizada pelo domínio. O registro de leitura continua usando `NoticeReader`; nenhum estudante recebe acesso a rascunhos, outras turmas ou históricos fora do seu escopo. SUAP, push e sincronização web continuam pendentes; todos os dados são fictícios e locais. A variante release continua sem entrada nos perfis demonstrativos.

A imagem `warnif_logo.png` é uma cópia binariamente idêntica ao novo anexo (sino verde com indicador vermelho). Os exports do launcher apenas redimensionam e acrescentam margem, mantendo a proporção; não usam geração de imagem. Não foram adicionadas bibliotecas.

## Verificação

Execute na pasta `app-android`:

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:testDebugUnitTest :app:lintDebug :app:lintRelease
.\gradlew.bat :app:connectedDebugAndroidTest
```

Use um emulador de demonstração: os testes instrumentados restauram os dados fictícios antes dos cenários. Além dos testes anteriores, `DesignExperienceTest` verifica o filtro de não lidos após confirmar a leitura, a restauração de busca/filtro ao recriar a Activity e a recuperação de buscas vazias. As capturas abaixo documentam a inspeção visual; não são testes de comparação de pixels nem uma certificação completa de acessibilidade.

## Capturas da aplicação

A galeria abaixo registra a revisão inicial de UX/UI com a logo anterior. A prévia atualizada ao final mostra a nova logo; a navegação continua disponível conforme o perfil autenticado.

| Acesso | Perfis | Mural |
| --- | --- | --- |
| ![Acesso](login-refinado.webp) | ![Perfis](perfis-refinados.webp) | ![Mural](mural-refinado.webp) |

| Usuários | Turmas | Histórico |
| --- | --- | --- |
| ![Usuários](usuarios.webp) | ![Turmas](turmas.webp) | ![Histórico](historico.webp) |

| Comunicado | Perfil | Busca sem resultado |
| --- | --- | --- |
| ![Comunicado](aviso-refinado.webp) | ![Perfil](perfil-refinado.webp) | ![Busca sem resultado](busca-vazia.webp) |

Resultado da revisão inicial de UX/UI: builds debug/release, lint debug/release, 26 testes unitários e 12 testes Android aprovados no Pixel 9 / Android 17 com páginas de 16 KB. Os dois cenários de experiência também passaram com fonte do sistema em 130%; a escala original foi restaurada após a verificação. O APK debug passou no `zipalign -c -P 16`. A logo original foi comparada por SHA-256 com o anexo e é idêntica.


## Atualização da logo

A nova imagem substitui a anterior no acesso, nos cabeçalhos e no seletor de perfis pelo componente compartilhado `WarnifLogo`, com descrição acessível “Logo do WarnIF”. Os recursos passam a usar o nome `warnif` para identificar a marca do aplicativo. O PNG original é preservado; as cópias do launcher são redimensionadas com margem de segurança. Uma máscara derivada das áreas coloridas permite ao Android aplicar a cor do ícone temático sem incluir o fundo branco. Os callbacks, as permissões e os dados não mudam.

![Acesso com a nova logo](logo-atual.webp)
