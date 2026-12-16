# Changelog

Registro contínuo de alterações. Entradas novas devem indicar a branch exata e possuir ID único.

<!-- NOUS-CHANGELOG-ENTRIES -->
- [orbit-expand-test-runtime-006] [main] **Correções:** Corrige o ambiente de teste da expansão ao deslizar: valida persistência no JVM e restauração JSON no Android real, sem remover a cobertura ou modificar o comportamento do aplicativo.
- [orbit-expand-on-scroll-005] [main] **Novidades:** Adiciona a preferência Expandir ao deslizar, ativada por padrão, para solicitar expansão da janela adaptativa ao rolar o conteúdo. Preserva sessões, modo tela cheia e backups antigos. Depende do suporte do navegador.
- [orbit-partial-nav-known-004] [main] **Problemas conhecidos:** No Brave em janela parcial, a área de gestos pode exibir conteúdo do aplicativo anterior mesmo com cor opaca solicitada. Persistência observada na versão 62.1; sem correção confirmada.
- [orbit-native-chrome-helper-003] [main] **Correções:** Completa os auxiliares nativos da barra e unifica a aplicação de cores nos temas explícitos e padrão.
- [orbit-native-chrome-002] [main] **Design:** Harmoniza a barra superior com o Dock nos dois temas, usa ícone de fechar mais leve e cantos de até 16 dp; elimina compartilhamento superior duplicado quando o Dock está ativo e remove Orbit Actions redundante do menu. Solicita ocultação do botão nativo de abrir no navegador via AndroidX Browser 1.9.0; a entrada de menu nativa permanece dependente do provedor.
- [orbit-system-bars-001] [main] **Correções:** Solicita superfície opaca NOUS para a barra secundária, navegação do sistema e divisor das Custom Tabs em ambos os temas. Preserva janelas parciais e gestos; provedores podem ignorar as cores em modo parcial, sujeito à validação física.
- [orbit-identity-002] [main] **Design:** Usa a versão publicada .14 do NOUS Design System para estender a identidade do Orbit à tipografia, formas e scrim internos dos componentes contextuais. Mantém a engenharia óptica compartilhada.
- [orbit-identity-001] [main] **Design:** Recupera a paleta marfim/oliva e grafite, tipografia serifada e geometria histórica do Orbit. Centraliza identidade do produto, parametriza navegação, controles e overlays Artefact e harmoniza o Dock nativo. Candidato à avaliação visual, sem alteração do roteamento ou assinatura.
- [orbit-artefact-ink-002] [main] **Correções:** Vincula a cor de conteúdo do tema aos textos do Orbit e adapta a altura dos botões ao tamanho de fonte do sistema.
- [orbit-artefact-main-001] [main] **Design:** Migração candidata das telas e opções contextuais para a fundação Artefact oficial, com navegação GlassTabs, componentes remotos e cores do Dock nativo; preservados roteamento, dados e assinatura. Validação de compilação e física pendente.
- [hybrid-changelog-v1] [main] **Melhorias:** O histórico de mudanças combina notas registradas pelos agentes e commits não documentados, organizado por categoria na release e no Updates.
- [manual-consumer-sync-v1] [main] **Melhorias:** A publicação do Design System não dispara mais builds nem atualiza automaticamente a dependência; compilações automáticas ficam restritas a alterações relevantes do aplicativo.

- [orbit-main-ds-policy-001] [main] **Melhorias:** Atualiza as instruções do consumidor para usar a main oficial do NOUS Design System e versões Maven imutáveis, preservando pins legados até migração deliberada e bloqueando builds cruzados automáticos.

- [nous-coordination-v1] [main] **Infraestrutura:** Adota coordenação obrigatória por Issues privadas do Hub e Project #1; nenhuma alteração funcional ou de distribuição.

- [orbit-governance-20261216] [main] **Melhorias:** Centraliza tarefas, classifica planos antigos como históricos e reconcilia instruções com o pin atual .14, sem alterar o aplicativo.

- [orbit-immutable-pipeline-20261216] [main] **Melhorias:** Adota workflow de infraestrutura fixado por SHA com verificação de pin imutável e sem escrita de dependências pela CI. Mantém o pin atual e os gates de distribuição.

- [coordination-v2-20261216] [main] **Melhorias:** Adota leases temporárias e checkpoints não bloqueantes do NOUS v2, sem alterar aplicativo ou pin.
