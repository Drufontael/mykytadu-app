# MykytaDu — Roadmap de Desenvolvimento

## Objetivo

Organizar a evolução funcional do MykytaDu em fatias verificáveis. Este
documento contém planejamento e estado consolidado. Execução, evidências,
bloqueios e encerramentos ficam nos registros em
[`docs/sprints/`](sprints/README.md).

## Princípios de planejamento

- cada sprint entrega um resultado observável;
- infraestrutura surge junto de um consumidor real;
- critérios de aceite não são relaxados silenciosamente;
- planejamento não comprova implementação;
- alterações de escopo são registradas no arquivo da sprint;
- decisões arquiteturais relevantes apontam para ADRs;
- biblioteca e persistência seguem direção local-first;
- IDs de catálogo, IDs nativos de provedores, IDs locais e IDs de backend permanecem distintos;
- autenticação habilita sincronização, mas não condiciona o uso local.

## Estado consolidado

O roadmap possui 16 sprints funcionais, uma sprint técnica adicional, W1,
inserida entre as Sprints 5 e 6 sem renumeração, e registros de manutenção
arquitetural identificados por `M`.

| Sprint | Objetivo | Estado | Registro |
|---|---|---|---|
| S1 | Fundação do Projeto | Concluída | [S1](sprints/S1.md) |
| S2 | Design System | Concluída | [S2](sprints/S2.md) |
| S3 | Navegação | Concluída | [S3](sprints/S3.md) |
| S4 | Camada de Comunicação | Concluída | [S4](sprints/S4.md) |
| S5 | Domínio do Catálogo | Concluída | [S5](sprints/S5.md) |
| W1 | Fundação Web | Concluída | [W1](sprints/W1.md) |
| S6 | Busca de Animes End-to-End | Concluída | [S6](sprints/S6.md) |
| M1 | Desacoplamento da identidade do catálogo | Concluída | [M1](sprints/M1.md) |
| S7 | Detalhes do Anime End-to-End | Concluída | [S7](sprints/S7.md) |
| S8 | Persistência e Biblioteca Local | Concluída | [S8](sprints/S8.md) |
| S9 | Biblioteca End-to-End | Concluída | [S9](sprints/S9.md) |
| S10 | Home | Concluída | [S10](sprints/S10.md) |
| S11 | Configurações e Preferências | Concluída | [S11](sprints/S11.md) |
| S12 | Backend e Autenticação | Concluída | [S12](sprints/S12.md) |
| S13 | Sincronização e Perfil | Concluída | [S13](sprints/S13.md) |
| S14 | Cache e Experiência Offline | Concluída | [S14](sprints/S14.md) |
| S15 | Localização e Tradução | Concluída | [S15](sprints/S15.md) |
| S16 | Preparação para Lançamento | Concluída | [S16](sprints/S16.md) |
| M2 | Ambientes de API, DTOs e Tradução | Concluída | [M2](sprints/M2.md) |

## Diretrizes transversais

### Fatias verticais

Uma funcionalidade incorpora somente os modelos, repositories, estados,
ViewModels, interface e testes necessários para produzir seu resultado. Não se
preparam camadas completas sem consumidor.

### Modelagem sob demanda

Modelos nascem de casos de uso concretos. Campos de provedores externos não são
copiados automaticamente para o domínio.

### Repositories por funcionalidade

A UI consome contratos de domínio. Detalhes de rede, cache e persistência ficam
atrás dos repositories correspondentes.

### Biblioteca local-first

A biblioteca funciona e persiste localmente sem autenticação. O backend adiciona
sincronização quando existir sessão válida, sem substituir o estado local como
base da experiência.

---
# Sprint 6 — Busca de Animes End-to-End

**Status:** Concluída — validação manual em Android, Desktop e Web; iOS nativo pendente de ambiente

## Objetivo

Entregar a primeira funcionalidade completa do aplicativo: pesquisar animes na AniList e navegar para o item selecionado.

## Decomposição operacional

### S6.1 — Auditoria e plano de implementação

- [x] Base de domínio, repository, navegação, UI e dependências auditada
- [x] Estado, paginação, imagens e navegação com ID planejados
- [x] Divisão entre S6.2 e S6.6 definida e aceita

### S6.2 — Estado e primeira pesquisa funcional

**Estado:** Concluída e aceita

- [x] Integrar lifecycle e Koin, com testes em Desktop, Android, JS e WasmJS; iOS nativo pendente
- [x] Implementar estado específico da busca e `SearchViewModel`
- [x] Entregar consulta inicial observável com debounce de 800 ms, cancelamento, estados e retry
- [x] Invalidar e cancelar a consulta anterior ao mudar a consulta normalizada, exceto durante cooldown não vazio, que preserva o contador e usa o texto mais recente
- [x] Pesquisa automática a partir de três caracteres e submissão explícita de consultas curtas não vazias
- [x] Cooldown local de 15 segundos com uma tentativa automática, validado por tempo virtual

### S6.3 — Navegação de detalhes com identidade do catálogo

**Estado:** Concluída e aceita

- [x] Transportar e restaurar o `CatalogAnimeId` na rota de detalhes
- [x] Atualizar serialização, callbacks, deep links e histórico Web
- [x] Validar IDs ausentes, inválidos ou fora do intervalo sem criar IDs fictícios

### S6.4 — Resultados responsivos e imagens

**Estado:** Concluída e aceita

- [x] Implementar cards e grade responsiva com títulos e capas
- [x] Auditar o carregador: Coil 3 com Ktor 3 é o candidato para validação
- [x] Consolidar Coil 3.4.0 com Ktor 3 após compilação Android, Desktop, metadata iOS, JS e WasmJS
- [x] Criar componente específico de resultado com capa opcional e título
- [x] Manter as políticas padrão habilitadas de memória e disco do Coil, sem cache HTTP próprio
- [x] Cobrir URL de capa, grade compacta, seleção e restauração de scroll com testes automatizados
- [x] Validar visualmente imagens, grade compacta e expandida, seleção e retorno no Web WasmJS

### S6.5 — Paginação e recuperação incremental

**Estado:** Concluída e aceita — S6.5.1 a S6.5.7

- [x] Definir estado incremental e transportar `PageInfo` nos resultados
- [x] Solicitar a próxima página por `PageInfo.hasNextPage`, com bloqueio e invalidação de respostas obsoletas
- [x] Deduplicar páginas por `CatalogAnimeId`, preservando a primeira ocorrência
- [x] Repetir a página que falhou sem descartar resultados
- [x] Preservar resultados em loading e erro incrementais e rejeitar respostas de consultas anteriores
- [x] Integrar carregamento automático, estado de erro e retry à grade responsiva
- [x] Cobrir o gatilho, loading incremental, erro e retry em teste automatizado de UI
- [x] Validar visualmente a grade, capas e rolagem no Web WasmJS

### S6.6 — Validação End-to-End

**Estado:** Concluída — S6.6.1 a S6.6.8 concluídas e aceitas; iOS nativo pendente de ambiente

- [x] Confirmar a matriz de tasks e executar builds/testes locais dos targets aplicáveis
- [x] Compilar Desktop, Android debug, metadata comum/iOS, JavaScript e WasmJS
- [x] Executar testes de navegador JS e WasmJS
- [x] Executar smoke test manual Web WasmJS
- [x] Executar smoke tests manuais Android, Desktop e Web
- [x] Validar pesquisa, imagens, paginação, responsividade, teclado e navegação em Android, Desktop e Web
- [x] Verificar separadamente `SearchViewModel` e os modelos de domínio por regressão automatizada
- [x] Verificar resultados e posição de scroll ao retornar dos detalhes
- [x] Consolidar evidências, alcance e limitações por target
- [x] Remodelar o registro da sprint no padrão documental aprovado
- [x] Encerrar documentalmente a Sprint 6 após aceite

### Escopo

- [x] Estado assíncrono específico da busca
- [x] `SearchViewModel`
- [x] Campo de pesquisa
- [x] Normalização da consulta
- [x] Debounce
- [x] Cancelamento ou invalidação da pesquisa anterior
- [x] Lista de títulos da primeira página com capa opcional
- [x] Carregamento de imagens remotas
- [x] Cache padrão de imagens do Coil, sem política HTTP ou offline
- [x] Paginação baseada em `PageInfo.hasNextPage`
- [x] Loading inicial
- [x] Loading incremental
- [x] Estado vazio
- [x] Erro com nova tentativa
- [x] Navegação com a identidade real do catálogo

### Critérios de aceite

- [x] Consultas vazias não geram requisições.
- [x] Uma nova consulta não mistura resultados da anterior.
- [x] A paginação não duplica itens.
- [x] Falha ao carregar nova página não elimina resultados já exibidos.
- [x] Loading inicial e loading incremental são visualmente distintos.
- [x] Estados de erro e vazio utilizam o Design System.
- [x] O usuário consegue pesquisar e visualizar resultados.
- [x] O usuário consegue abrir a rota de detalhes com o ID correto.
- [x] Nenhum DTO remoto chega à UI.
- [x] O comportamento é validado nos targets disponíveis no ambiente atual.

### Divisão com a Sprint 7

A Sprint 6 transporta e restaura a identidade de catálogo selecionada na navegação. A Sprint 7 consumirá essa identidade para carregar e apresentar os detalhes completos do anime. A tradução para o ID nativo da AniList pertence exclusivamente à camada de dados.

Lifecycle e Koin estão integrados conforme [ADR-007](adr/ADR-007-escopar-viewmodels-por-entrada-navigation3.md), com evidências e limites no [registro S6](sprints/S6.md). A S6.3 transporta e restaura `CatalogAnimeId`, inclusive no histórico Web, e preserva a pesquisa no retorno. A S6.4 consolidou Coil 3.4.0 com rede Ktor 3 após compilar Android, Desktop, metadata iOS, JS e WasmJS. A grade usa duas ou quatro colunas conforme a largura disponível do conteúdo, com breakpoint de 600dp. Mantêm-se somente as políticas padrão habilitadas de memória e disco do Coil, sem cache HTTP, expiração, invalidação ou offline. A S6.4.5 cobriu URL de capa, grade compacta, seleção e restauração de scroll, e a S6.4.6 validou visualmente imagens, responsividade e navegação no Web WasmJS. A S6.5.1 definiu o estado incremental e passou a transportar `PageInfo` nos resultados. A S6.5.2 passou a solicitar `currentPage + 1` somente quando `hasNextPage` permite, bloqueando concorrência e rejeitando respostas obsoletas. A S6.5.3 passou a deduplicar resultados por `CatalogAnimeId`, preservando a primeira ocorrência. A S6.5.4 passou a preservar resultados durante falhas incrementais e repetir a página pendente. A S6.5.5 integrou o carregamento automático e o rodapé de loading, erro e retry à grade responsiva. A S6.5.6 adicionou cobertura automatizada de UI para o gatilho, loading, erro e retry. A S6.5.7 validou visualmente a grade, as capas e a rolagem no Web WasmJS. A S6.6 confirmou builds, testes automatizados e smoke tests manuais em Android, Desktop e Web. A manutenção [M1](sprints/M1.md) desacoplou essa identidade da AniList conforme [ADR-008](adr/ADR-008-desacoplar-identidade-do-catalogo-do-provedor.md) e removeu `idMal` sem consumidor conforme [ADR-009](adr/ADR-009-nao-solicitar-identificadores-externos-sem-consumidor.md). A validação nativa iOS permanece pendente de macOS/Xcode e aberta para contribuição. O próximo passo funcional é a Sprint 7.

---

# Sprint 7 — Detalhes do Anime End-to-End

**Status:** Concluída

## Objetivo

Transformar a rota de detalhes em uma funcionalidade completa baseada no anime selecionado.

### Escopo

- [x] Consumo do ID obrigatório transportado pela rota implementada na Sprint 6
- [x] Deep Link de detalhes por fragmento Web
- [x] `AnimeDetailsViewModel`
- [x] Carregamento pelo `AnimeRepository`
- [x] Capa
- [x] Banner
- [x] Título principal com fallback
- [x] Sinopse
- [x] Gêneros
- [x] Nota principal
- [x] Quantidade de episódios
- [x] Estúdios
- [x] Temporada e ano
- [x] Trailer quando disponível e reconhecido
- [x] Apresentação resumida de relações e link externo validado de trailer
- [x] Navegação por relações de anime aplicáveis preservando pilha e histórico
- [x] Loading
- [x] Erro e retry
- [x] Adaptação visual dos campos principais ausentes
- [x] Normalização segura da descrição para texto

### Critérios de aceite

- [x] A tela carrega o anime pelo ID recebido.
- [x] Nenhum DTO remoto é exposto à UI.
- [x] Campos nulos ou coleções vazias não quebram o layout principal.
- [x] Seções sem conteúdo são omitidas ou adaptadas.
- [x] O retorno preserva adequadamente o contexto da pesquisa.
- [x] Links externos somente são apresentados quando válidos.
- [x] Loading, erro e retry estão implementados.
- [x] O layout é validado nos temas claro e escuro.
- [x] O comportamento é validado nos targets disponíveis.

---

# Sprint 8 — Persistência e Biblioteca Local

**Status:** Concluída

## Objetivo

Criar a base local-first da biblioteca pessoal sem depender de autenticação ou backend.

### Escopo

- [x] Seleção fundamentada da solução de persistência multiplataforma
- [x] Esquema local
- [x] Migração inicial
- [x] Modelo `LibraryEntry`
- [x] Enum de status
- [x] Progresso
- [x] Favorito
- [x] Nota pessoal
- [x] Avaliação, somente se houver regra consolidada
- [x] `LibraryRepository`
- [x] Fonte de dados local
- [x] Testes de persistência e migração
- [x] Separação entre modelo persistido e modelo de domínio

### Status previstos

- Planejando
- Assistindo
- Pausado
- Concluído
- Abandonado

### Critérios de aceite

- [x] A biblioteca funciona sem conexão e sem autenticação.
- [x] Dados permanecem após reiniciar o aplicativo.
- [x] Progresso negativo não é aceito.
- [x] Progresso acima do total conhecido possui tratamento explícito.
- [x] IDs de catálogo, IDs nativos da AniList, IDs locais e futuros IDs de backend não são confundidos.
- [x] O modelo persistido não é automaticamente tratado como modelo de domínio.
- [x] Migrações e operações principais possuem testes.
- [x] Nenhum contrato fictício de backend é introduzido.

---

# Sprint 9 — Biblioteca End-to-End

**Status:** Concluída

## Objetivo

Entregar ao usuário o gerenciamento completo da biblioteca local.

### Escopo

- [x] Adicionar anime
- [x] Remover anime
- [x] Alterar status
- [x] Favoritar
- [x] Atualizar progresso
- [x] Registrar notas pessoais
- [x] Avaliação, se consolidada na Sprint 8
- [x] Filtros por status
- [x] Ordenação quando necessária
- [x] Estados vazio e erro
- [x] Confirmação de ações destrutivas
- [x] Navegação para detalhes

### Critérios de aceite

- [x] O fluxo completo funciona offline.
- [x] Alterações aparecem imediatamente na interface.
- [x] Dados sobrevivem à reinicialização.
- [x] Filtros preservam estado adequadamente.
- [x] Remoção exige confirmação.
- [x] A biblioteca permite abrir os detalhes do anime.
- [x] As regras de progresso possuem testes.
- [x] Nenhuma operação depende do backend.

---

# Sprint 10 — Home

**Status:** Concluída

## Objetivo

Criar uma Home híbrida, priorizando a continuidade pessoal e complementando-a com descoberta de conteúdo.

### Direção de produto

A Home deve priorizar:

1. Continuar assistindo
2. Atividade ou atualizações recentes da biblioteca
3. Descoberta por tendências, temporada atual ou lançamentos

### Escopo

- [x] Definição dos requisitos da Home
- [x] Seções pessoais baseadas na biblioteca local
- [x] Consultas AniList adicionais estritamente necessárias
- [x] Estados independentes por seção
- [x] Navegação para detalhes
- [x] Comportamento quando a biblioteca estiver vazia
- [x] Tratamento de indisponibilidade parcial

### Critérios de aceite

- [x] Conteúdo pessoal tem prioridade visual.
- [x] A Home continua útil quando a biblioteca está vazia.
- [x] Falha em uma seção não derruba toda a tela.
- [x] Novas operações AniList são isoladas na camada de dados.
- [x] A Home permite abrir detalhes.
- [x] Estados vazio, loading e erro são tratados por seção.

---

# Sprint 11 — Configurações e Preferências

**Status:** Concluída

## Objetivo

Permitir personalização local e preparar a aplicação para localização.

### Escopo

- [x] Tema claro
- [x] Tema escuro
- [x] Seguir o sistema
- [x] Idioma da interface
- [x] Preferência de título
- [x] Preferência sobre conteúdo adulto
- [x] Outras preferências justificadas
- [x] Persistência local
- [x] Tela Sobre
- [x] Recursos de string da aplicação

Logout não pertence a esta sprint porque ainda não existe autenticação.

### Critérios de aceite

- [x] Preferências permanecem após reiniciar o aplicativo.
- [x] Alterações de tema são aplicadas globalmente.
- [x] Textos da interface utilizam recursos apropriados.
- [x] A preferência de título é aplicada de forma consistente.
- [x] Configurações inválidas possuem fallback seguro.
- [x] Logout não é exibido sem sessão autenticada.

---

# Sprint 12 — Backend e Autenticação

**Status:** Concluída

## Objetivo

Integrar autenticação somente após existirem contratos reais do backend próprio.

### Pré-condição

Esta sprint não deve começar sem contrato documentado e backend disponível ou mockado de forma oficial.

### Escopo

- [x] `AuthApi`
- [x] `AuthRepository`
- [x] Modelo `User`
- [x] Cadastro
- [x] Login
- [x] Logout
- [x] Armazenamento seguro de credenciais
- [x] Refresh token
- [x] Restauração da sessão
- [x] Expiração da sessão
- [x] Aplicação efetiva de `RouteAccess`
- [x] Erros de autenticação
- [x] Testes dos fluxos principais

### Critérios de aceite

- [x] O usuário pode cadastrar-se, entrar e sair.
- [x] A sessão é restaurada após reiniciar o aplicativo.
- [x] Tokens não são armazenados em preferências comuns.
- [x] Dados sensíveis não aparecem em logs.
- [x] Refresh e expiração possuem comportamento definido.
- [x] Rotas protegidas verificam a sessão real.
- [x] Falhas de autenticação não apagam indevidamente dados locais.

---

# Sprint 13 — Sincronização e Perfil

**Status:** Concluída

## Objetivo

Associar a experiência local ao usuário autenticado e sincronizar a biblioteca com o backend.

### Escopo

- [x] Estratégia de sincronização
- [x] Vínculo entre registros locais e remotos
- [x] Fila de operações pendentes
- [x] Resolução de conflitos
- [x] Retry
- [x] Estados de sincronização
- [x] Comportamento offline
- [x] Perfil
- [x] Avatar
- [x] Nome
- [x] Quantidade de animes
- [x] Horas assistidas
- [x] Favoritos
- [x] Outras estatísticas comprovadamente disponíveis

### Critérios de aceite

- [x] Biblioteca local continua utilizável offline.
- [x] Alterações pendentes são sincronizadas posteriormente.
- [x] Conflitos possuem política explícita.
- [x] Falhas de sincronização não causam perda silenciosa.
- [x] O usuário consegue identificar o estado da sincronização.
- [x] Perfil usa dados reais do backend ou agregações locais documentadas.
- [x] Logout preserva ou remove dados locais conforme política explícita.

---

# Sprint 14 — Cache e Experiência Offline

**Status:** Concluída

## Objetivo

Aprimorar desempenho, resiliência e uso offline do catálogo.

### Escopo

- [x] Cache de pesquisas
- [x] Cache de detalhes
- [x] Revisão do cache de imagens
- [x] Política de expiração
- [x] Invalidação
- [x] Fallback offline
- [x] Diferenciação entre dado atual, cache válido e cache expirado
- [x] Limpeza controlada
- [x] Limites de armazenamento
- [x] Testes de política de cache

### Critérios de aceite

- [x] Dados armazenados possuem política de validade explícita.
- [x] O aplicativo apresenta conteúdo disponível quando estiver offline.
- [x] Dados expirados não são tratados silenciosamente como atuais.
- [x] Limpeza não remove dados permanentes da biblioteca.
- [x] Cache não replica indiscriminadamente a base da AniList.
- [x] Falhas de atualização preservam conteúdo útil já disponível.

---

# Sprint 15 — Localização e Tradução

**Status:** Concluída

## Objetivo

Localizar a interface e integrar tradução opcional do conteúdo externo.

### Separação obrigatória

Distinguir:

- Localização dos textos da interface
- Tradução de sinopses e outros conteúdos vindos da API

### Escopo

- [x] Idiomas suportados pela interface
- [x] Revisão dos recursos de string
- [x] `TranslationApi`
- [x] Repository ou serviço apropriado
- [x] Cache de traduções
- [x] Fallback para conteúdo original
- [x] Preferência de idioma
- [x] Preferência de título
- [x] Estados de carregamento e falha da tradução

### Critérios de aceite

- [x] A interface pode trocar de idioma sem textos fixos relevantes.
- [x] Falha de tradução não impede a exibição do conteúdo original.
- [x] Traduções são reutilizadas quando disponíveis.
- [x] Conteúdo original permanece preservado.
- [x] Tradução não altera os DTOs nem o contrato da AniList.
- [x] Idiomas não suportados possuem fallback definido.

---

# Sprint 16 — Preparação para Lançamento

**Status:** Concluída

## Objetivo

Preparar a primeira versão pública sem concentrar nesta sprint toda a qualidade que deveria ter sido construída anteriormente.

### Escopo

- [x] Revisão de UX e UI
- [x] Acessibilidade final
- [x] Performance
- [x] Testes de regressão
- [x] Correção de bugs
- [x] Refatorações justificadas
- [x] Documentação
- [x] Licenças e atribuições
- [x] Privacidade
- [x] Revisão de logs
- [x] Ícones e splash definitivos
- [x] Empacotamento por plataforma
- [x] Remoção ou isolamento do showcase no fluxo de produção
- [x] Checklist de release

### Critérios de aceite

- [x] Não existem falhas críticas conhecidas.
- [x] Fluxos principais possuem testes e validação manual.
- [x] Logs de produção não expõem dados sensíveis.
- [x] Acessibilidade básica foi revisada.
- [x] Performance dos fluxos principais é aceitável.
- [x] Ícones, splash, versão e metadados estão corretos.
- [x] Licenças e atribuições necessárias estão documentadas.
- [x] Documentação representa o estado real do projeto.
- [x] Builds de distribuição aplicáveis são gerados com sucesso.

---

# Manutenção M2 — Ambientes de API, DTOs e Tradução

**Status:** Concluída

## Objetivo

Prover alternância dinâmica de ambientes de API (Local, Mock e Produção), alinhar DTOs de autenticação com o backend real (`mykytadu-api`) e implementar segmentação inteligente em blocos (*text chunking*) para superar o limite de 500 caracteres da API MyMemory na tradução de sinopses.

## Decomposição operacional

- [x] Resolução dinâmica de endpoint (`ApiEndpointProvider`) e mapeamentos por plataforma (Android, Desktop, Web, iOS).
- [x] Configuração de segurança de rede Android (`network_security_config.xml`) permitindo tráfego claro local para desenvolvimento.
- [x] Alinhamento dos contratos DTO de autenticação (`LoginRequestDto.clientId`, `LoginResponseDto.csrfToken`, `displayName`, `UserDto` completo).
- [x] Utilitário `TranslationTextChunker` e integração em `KtorTranslationApi` com suporte a textos >1.000 caracteres.
- [x] Seção "Servidor e Ambiente" integrada à tela de configurações (`SettingsScreen` e `SettingsViewModel`).
- [x] Validação composta em todos os targets ativos.

---

# Definition of Done Transversal

Aplicável a todas as próximas sprints:

- [ ] O incremento possui resultado observável.
- [ ] Regras de negócio não ficam na UI.
- [ ] Tipos remotos não escapam da camada de dados.
- [ ] Loading, sucesso, vazio e erro são tratados quando aplicáveis.
- [ ] Cancelamento de coroutines é preservado.
- [ ] Regras, conversões e estados relevantes possuem testes.
- [ ] Desktop e Android são validados.
- [ ] Metadata iOS é compilada quando aplicável.
- [ ] Limitações da validação nativa iOS são registradas.
- [ ] Dados sensíveis não aparecem em logs.
- [ ] Componentes respeitam o Design System.
- [ ] Temas claro e escuro são verificados quando houver interface.
- [ ] Acessibilidade básica é considerada durante a implementação.
- [ ] A documentação registra apenas entregas comprovadas.
- [ ] Commits permanecem pequenos e descritivos.
- [ ] Não são antecipadas abstrações sem consumidor real.

---

# Critérios Gerais do Projeto

Todos os novos recursos deverão seguir as seguintes diretrizes:

- [ ] Componentes reutilizáveis antes de componentes específicos.
- [ ] Nenhuma regra de negócio dentro da UI.
- [ ] Toda comunicação externa passa pelos Repositories.
- [ ] Estados padronizados em todas as telas.
- [ ] Código desacoplado e testável.
- [ ] Commits pequenos e descritivos.
- [ ] Uma responsabilidade por classe.
- [ ] Evitar duplicação de código.
- [ ] Evolução incremental, sem antecipar funcionalidades futuras.

---

# Visão de Longo Prazo

Após a conclusão deste roadmap, o MykytaDu estará preparado para evoluir com recursos como:

- [ ] Recomendações personalizadas
- [ ] Sistema de amigos
- [ ] Feed de atividades
- [ ] Estatísticas avançadas
- [ ] Conquistas
- [ ] Notificações
- [ ] Sincronização com serviços externos
- [ ] Modo offline aprimorado
- [ ] Suporte completo a múltiplas plataformas
