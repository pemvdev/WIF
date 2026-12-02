# Regras da aplicação de avisos

## Decisões desta revisão

1. O histórico acadêmico com notas e frequência de alunos foi removido da navegação. Os tipos antigos continuam somente para decodificar arquivos locais existentes sem corromper a atualização.
2. O aluno tem um perfil, um curso e exatamente uma turma. O professor tem um perfil e pode atuar em vários cursos e turmas. A coordenação tem um curso e turmas coordenadas explícitas. A CAE tem abrangência de campus.
3. Apenas a CAE cadastra usuários, altera vínculos, transfere alunos e mantém turmas. Coordenadores consultam participantes e comunicados, sem administrar cadastros.
4. O catálogo local contém dez cursos de exemplo. Não há manutenção de cursos, disciplinas, períodos letivos ou grade curricular/horária.
5. As turmas permitem consultar alunos e professores. Selecionar o professor abre seus avisos no escopo daquela turma. O histórico geral permite filtrar turma, professor e período.
6. O professor publica para uma ou várias turmas ativas às quais está vinculado. Não há publicação administrativa pela CAE/coordenação neste escopo.
7. Comunicados admitem rascunhos, PDF, edição, versões e cancelamento com motivo. Uma publicação não volta a ser rascunho e suas turmas destinatárias não mudam.
8. Novos alunos não passam a receber retroativamente publicações antigas. Transferências preservam os avisos já recebidos. A audiência contém os alunos ativos na primeira publicação; nomes e prontuários são congelados nesse instante.
9. A confirmação de leitura pertence ao aluno e à versão do aviso, com horário da primeira confirmação. Editar limpa as confirmações atuais e preserva as anteriores na versão arquivada. A coordenação consulta somente destinatários das turmas autorizadas.
10. Cada alteração de vínculos registra estado anterior/posterior, responsável, motivo e instante. Essa gestão é exclusiva da CAE. A consulta de turmas pode indicar antigos participantes, sem disponibilizar a gestão do histórico de vínculos à coordenação.
11. Uma turma só pode ser inativada ou concluída após transferir ou inativar seus alunos ativos. O encerramento remove os vínculos docentes atuais e registra a alteração; os avisos, a audiência e os vínculos anteriores são preservados. Conclusão é definitiva; turma inativa pode ser reativada, sem restaurar automaticamente os vínculos docentes.
12. Permanece um único perfil por usuário. Não foi implementado backend, sincronização entre aparelhos ou push remoto.

## Indicador docente

O tipo do registro é escolhido explicitamente: comunicado, falta informada, aula realizada ou reposição realizada. Os três últimos exigem data válida `AAAA-MM-DD` e horário `HH:mm`. A categoria antiga do aviso não é convertida automaticamente em presença ou falta.

- Faltas informadas: quantidade de IDs distintos de avisos de falta ativos e publicados.
- Aulas realizadas: quantidade de IDs distintos de avisos de presença ativos e publicados.
- Faltas compensadas: faltas do conjunto filtrado com uma reposição ativa vinculada.
- Pendentes: faltas informadas menos faltas compensadas.
- Frequência por avisos: `(aulas realizadas + faltas compensadas) / (aulas realizadas + faltas informadas) × 100`, com uma casa decimal. Sem base, o valor é ausente, não zero.

Uma reposição deve pertencer ao mesmo professor, ter as mesmas turmas e ocorrer depois da falta. Uma falta admite no máximo uma reposição publicada ativa. O mesmo professor não pode publicar duas ocorrências no mesmo horário em turmas sobrepostas. Edições não aumentam o número de faltas, porque o ID é preservado. Rascunhos, cancelamentos e comunicados gerais não entram no cálculo.

Os filtros usam a data informada da ocorrência; comunicados sem data usam a data de publicação no fuso do aparelho. Para compensar dentro de um período, tanto a falta quanto a reposição precisam estar no conjunto filtrado. No filtro geral, um aviso para várias turmas conta uma vez; ao filtrar uma turma, ele participa daquele recorte. A ausência cancelada deixa de participar do cálculo mesmo que exista uma referência antiga a ela.

Este indicador depende somente das declarações registradas. Sem saber quantas aulas deveriam ocorrer, não se pode calcular frequência oficial, descobrir faltas não informadas ou inferir presença nos dias sem aviso.

## Contratos alterados e migração

- `User.courseIds` complementa o curso principal, preservando o construtor antigo; a gravação valida todos os cursos/turmas.
- `ClassRepository.members` devolve alunos/professores apenas no escopo autenticado. `SchoolClass.state` diferencia ativa, inativa e concluída.
- `NoticeInput.targetClassIds`, tipo de ocorrência e referência da reposição complementam o destinatário antigo. `Notice` mantém versões, audiência, autoria congelada, leitura com horário e cancelamento lógico. O método `delete` foi mantido por compatibilidade, mas cancela e exige autoria.
- `HistoryRepository` passa de consulta acadêmica do estudante para consulta de avisos do professor. Todos os consumidores da aplicação foram atualizados; a antiga tela acadêmica foi removida.
- `AppContainer.saveNoticeForm` centraliza a adaptação e a importação de PDF para evitar lógica duplicada entre publicação e edição no histórico.
- Contas, senhas e notificações da branch de interface permanecem integradas. Os alertas usam ID e versão; o identificador antigo da primeira publicação é reconhecido para evitar reenvio após atualizar.

Arquivos antigos recebem os novos campos por valores padrão. Uma migração única preenche as turmas da antiga coordenação por curso. Publicações antigas sem audiência recebem a audiência conhecida na migração: não é possível reconstruir quem estava na turma antes dessa atualização. Novas publicações sempre congelam os destinatários na criação. Prontuário antigo da CAE é migrado sem substituir usuários já existentes.

As estruturas acadêmicas antigas permanecem apenas no formato de armazenamento. Não há novas notas fictícias nem frequência de aluno apresentada. Dados locais e anexos não são enviados a outros aparelhos.

## Distribuição para revisão

| PR existente | Alteração e motivo |
| --- | --- |
| #10 | Detalhes/participantes, escopo explícito da coordenação e ciclo de vida de turmas; fornece os vínculos usados pelos demais fluxos |
| #11 | Aluno com uma turma, professor com vários cursos/turmas e histórico de transferências pela CAE |
| #12 | Publicação em várias turmas, registros estruturados, reposições, versões, cancelamento e audiência fixa |
| #13 | Caixa do aluno restrita a seus professores, audiência histórica e confirmação com horário |
| #14 | Histórico docente, filtros e indicador declaratório, substituindo o histórico acadêmico |
| #15 | Integração dos novos contratos à interface atual, preservando senha, logo, permissão e alertas Android; documentação e testes de ponta a ponta |

As dependências foram incorporadas por merge, preservando as branches e os autores originais das PRs. A PR #9 permanece sem mudanças deste conjunto de requisitos.
