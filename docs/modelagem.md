# MykytaDu — Modelagem

> Arquitetura, modelos e fluxos vigentes ou explicitamente propostos.
>
> Este arquivo concentra os diagramas do sistema utilizando **Mermaid**, acompanhados de explicações sobre decisões de domínio, navegação, arquitetura e fluxos.
>
> Histórico de execução e evidências pertencem aos registros em `docs/sprints/`.

---

# 1. Objetivo

Este documento registra visualmente a estrutura do **MykytaDu**, um aplicativo multiplataforma para controle e acompanhamento de animes.

Os diagramas aqui presentes devem servir como apoio para:

- compreender a estrutura do sistema;
- discutir decisões antes da implementação;
- registrar relações entre entidades;
- documentar fluxos importantes;
- visualizar estados e transições;
- manter alinhamento entre UI, domínio, dados e navegação;
- distinguir arquitetura implementada de propostas ainda não comprovadas.

A modelagem acompanha o código vigente. Mudanças históricas pertencem ao registro
da sprint e decisões arquiteturais duráveis apontam para ADRs.

---

# 2. Princípios de Modelagem

A documentação do MykytaDu segue os mesmos princípios gerais adotados no desenvolvimento:

- Evolução incremental;
- Evitar antecipação de funcionalidades futuras;
- Uma responsabilidade clara por elemento;
- Baixo acoplamento;
- Reutilização;
- Regras de negócio fora da UI;
- Comunicação externa abstraída por repositories;
- Modelos imutáveis sempre que possível;
- Código e implementação real têm prioridade sobre documentação desatualizada.

Quando houver divergência entre modelagem e implementação, a ordem de prioridade é:

```text
Código atual
    ↓
Builds e testes executados
    ↓
Implementações e validações recentes
    ↓
Documento Mestre
    ↓
Modelagem
    ↓
Roadmap
    ↓
Documentos históricos
```

Após uma decisão arquitetural relevante ser consolidada no código, este documento deve ser atualizado.

---

# 3. Convenções dos Diagramas

Os diagramas deste documento utilizam **Mermaid**.

## 3.1 Tipos previstos

Conforme a necessidade da representação, podem ser utilizados:

- `flowchart` — navegação e fluxos;
- `classDiagram` — modelos e relações de domínio;
- `stateDiagram-v2` — estados e transições;
- `sequenceDiagram` — interação entre camadas;
- `erDiagram` — persistência e estrutura de dados, quando necessário.

Diagramas arquiteturais de alto nível podem utilizar `flowchart` quando a representação for mais clara do que uma notação UML tradicional.

## 3.2 Diretrizes

Cada diagrama deve:

1. Ter um objetivo claro;
2. Representar apenas elementos relevantes naquele momento;
3. Possuir uma explicação textual;
4. Diferenciar decisões consolidadas de propostas;
5. Ser atualizado quando a implementação alterar o fluxo representado.

---

# 4. Navegação compartilhada

> **Estado:** Implementado.

## 4.1 Contrato atual

A navegação compartilhada define as seguintes rotas:

As rotas implementadas são:

- Splash;
- Login;
- Home;
- Pesquisa;
- Detalhes do Anime;
- Biblioteca;
- Perfil;
- Configurações.

Também fazem parte do contrato:

- preparação de rotas protegidas;
- estrutura para Deep Links.

A navegação principal da experiência é formada por:

- Home;
- Biblioteca;
- Pesquisa;
- Perfil.

`Splash`, `Login`, `Detalhes do Anime` e `Configurações` são tratados como destinos auxiliares ou externos à navegação principal.

---

## 4.2 Diagrama de Navegação

```mermaid
flowchart TD
    Splash["Splash"]

    Login["Login"]
    Home["Home"]
    Search["Pesquisa"]
    AnimeDetails["Detalhes do Anime"]
    Library["Biblioteca"]
    Profile["Perfil"]
    Settings["Configurações"]

    MainNavigation["MainNavigationBar"]

    Splash -->|limpa o back stack| Login
    Login -->|limpa o back stack| Home

    MainNavigation -.-> Home
    MainNavigation -.-> Search
    MainNavigation -.-> Library
    MainNavigation -.-> Profile

    Search -->|CatalogAnimeId| AnimeDetails
    AnimeDetails -->|relação anime| AnimeDetails

    Profile --> Settings

    AnimeDetails -->|voltar| Search
    Settings -->|voltar| Profile
```

---

## 4.3 Interpretação

O fluxo começa pela tela `Splash` e segue para `Login`. Após o avanço, cada uma dessas rotas é removida do back stack:

```text
Splash
  ↓
Login
  ↓
Home
```

Após o acionamento do placeholder de Login, o usuário entra na área principal do aplicativo.

Após a Sprint 12, a autenticação e sessão local-first foram consolidadas através do `AuthRepository`, permitindo uso anônimo/local ou autenticado com sincronização em nuvem.

---

## 4.4 Área Principal

A navegação principal pode ser entendida conceitualmente como:

```text
Área autenticada
├── Home
├── Pesquisa
├── Biblioteca
└── Perfil
```

Esses quatro destinos representam as áreas de uso recorrente do aplicativo.

Eles são centralizados em `MainDestination` e apresentados por `MainNavigationBar`. A troca entre eles substitui a aba atual, evitando acumular todas as abas visitadas no back stack. A barra não é exibida em `Splash`, `Login`, `AnimeDetails` ou `Settings`.

O fluxo conceitual completo fica:

```text
Navegação raiz
├── Splash
├── Login
└── Área autenticada
    ├── Home
    ├── Pesquisa
    │   └── Detalhes do Anime
    ├── Biblioteca
    └── Perfil
        └── Configurações
```

---

## 4.5 Detalhes do Anime

`Detalhes do Anime` é uma rota secundária da pesquisa e recebe um
`CatalogAnimeId` obrigatório:

```text
Pesquisa ── CatalogAnimeId ──> Detalhes do Anime
```

A rota também suporta navegação direta para obras relacionadas quando a relação
representa anime (`MediaType.ANIME`):

```text
Detalhes do Anime ── CatalogAnimeId (relação) ──> Detalhes do Anime
```

Relações de outras mídias (como mangá) permanecem apenas informativas e não
clicáveis. Ao retornar, o back stack é desempilhado em ordem preservando as
instâncias visitadas e o contexto original da pesquisa.

No futuro, outras áreas, como a Home, também poderão abrir diretamente os detalhes de um anime.

Essa expansão somente deve ser adicionada ao diagrama quando fizer parte da implementação real.

---

## 4.6 Configurações

A rota `Configurações` está relacionada ao contexto do usuário e é acessada inicialmente através de:

```text
Perfil
  ↓
Configurações
```

Essa organização evita transformar a navegação principal em uma lista excessiva de destinos.

---

## 4.7 Rotas públicas e protegidas

`RouteAccess` consolida a seguinte classificação:

```text
PUBLIC
├── Splash
└── Login

PROTECTED
├── Home
├── Search
├── AnimeDetails
├── Library
├── Profile
└── Settings
```

Essa classificação é somente declarativa. A validação de sessão será implementada na Sprint 12.

---

## 4.8 Deep Links

`AppDeepLink` fornece uma resolução compartilhada para:

```text
mykytadu://app/home
mykytadu://app/search
mykytadu://app/library
mykytadu://app/profile
mykytadu://app/settings
mykytadu://app/anime/20
```

Trailing slash é aceito nas rotas sem parâmetros e endereços desconhecidos
retornam `null`. O caminho de detalhes aceita somente dígitos decimais ASCII que
representem um inteiro positivo no intervalo de `Int`; zeros à esquerda são
aceitos e canonicamente removidos na URL Web. Integrações de entrada específicas
para Android e iOS ainda não foram implementadas.

---

# 5. Domínio do Catálogo

> **Estado:** Implementado.

O domínio contém somente os conceitos exigidos pelos casos de uso de pesquisa e detalhes. Ele permanece separado dos DTOs da AniList, com conversões explícitas para campos opcionais, coleções vazias e enums externos desconhecidos.

O escopo implementado inclui:

- resultados de pesquisa;
- detalhes de anime;
- títulos alternativos;
- imagens;
- gêneros;
- estúdios;
- datas parciais;
- trailer;
- relações entre obras;
- paginação;
- enums do domínio;
- `AnimeRepository`.

Não fazem parte desta modelagem inicial `Character`, `User`, `LibraryEntry`, `Review` ou regras detalhadas de temporadas e episódios sem consumidor atual. Esses conceitos deverão surgir somente nas sprints em que forem necessários.

## 5.1 Fronteiras do catálogo

As fronteiras vigentes são:

- separar `AnimeSummary` de `AnimeDetails`;
- preservar títulos e campos opcionais sem escolher idioma no mapper;
- manter gêneros como `List<String>`;
- converter enums remotos no mapper, com fallback seguro para valores desconhecidos;
- distinguir semanticamente IDs AniList e MyAnimeList, sem confundi-los com IDs locais ou de backend;
- manter `NetworkResult` na camada remota e expor pelo repository um resultado independente de transporte;
- adiar campos e modelos sem consumidor comprovado.

## 5.2 Contratos fundamentais

`CatalogAnimeId` é um identificador opaco baseado em `String` não vazia. A camada de dados traduz o ID numérico positivo da AniList para esse contrato e valida a conversão inversa antes de consultar detalhes. O tipo não representa IDs locais nem do backend. `RepositoryResult` e sete categorias de `RepositoryFailure` permanecem independentes da infraestrutura. `NetworkFailure` é convertido internamente na camada de dados, com preservação opcional da causa técnica.

`PageInfo` valida página atual, tamanho da página, última página e total. `PagedResult<T>` aceita páginas vazias, preserva `hasNextPage` sem inferência pelo número de itens e mantém um snapshot da lista recebida. Esses tipos não são serializáveis e o domínio não depende de rede, GraphQL, Ktor ou DTOs.

---

## 5.3 Modelos do catálogo

`AnimeSummary` e `AnimeDetails` são independentes, sem herança nem composição entre eles. Ambos declaram seus próprios campos e reutilizam `CatalogAnimeId`, `AnimeTitles` e `AnimeImages`. Identificadores externos auxiliares não são solicitados nem modelados sem consumidor concreto.

- `AnimeTitles` preserva romaji, inglês, nativo e um snapshot dos sinônimos, sem selecionar o título exibido.
- `AnimeImages` mantém capa large, extraLarge, banner e cor opcionais.
- `PartialDate` aceita componentes independentes e valida apenas mês entre 1–12 e dia entre 1–31, sem conversão para data completa ou restrição de ano.
- `AnimeDetails` acrescenta descrição original, duração, indicação de conteúdo adulto, datas, gêneros como `List<String>`, estúdios, trailer e relações. Gêneros, estúdios e relações mantêm snapshots das listas recebidas e aceitam vazio.
- `Studio` contém ID, nome e indicação opcional de estúdio de animação. `Trailer` contém identificador, site e thumbnail opcional; a validação de strings pertence ao mapper.
- `AnimeRelation` mantém `CatalogAnimeId`, tipo da relação, tipo da mídia, títulos, formato, status e capa medium. Não referencia objetos completos e pode representar obras de mangá, reutilizando a identidade de catálogo existente.
- `AnimeFormat`, `AnimeReleaseStatus`, `AnimeSeason`, `MediaType` e `AnimeRelationType` possuem `UNKNOWN`. As propriedades de enum são anuláveis, distinguindo ausência de valor desconhecido.

Os contratos não possuem serialização, dependências de infraestrutura ou regras de apresentação. A seleção de título na apresentação segue inglês, romaji, nativo, primeiro sinônimo e recurso localizado de título indisponível. Conversões remotas descartam trailers incompletos e relações sem nó ou ID válido individualmente.

## 5.4 Diagrama de Classes

Os diagramas representam os contratos implementados em `domain/model`. `?` indica propriedade opcional e `0..*` indica coleção que aceita vazio. As associações mostram referências entre contratos, sem implicar propriedade exclusiva ou ciclo de vida compartilhado.

### Catálogo e modelos auxiliares

`AnimeSummary` e `AnimeDetails` declaram seus campos independentemente. `AnimeRelation` identifica a obra relacionada por ID, sem referenciar um resumo ou detalhes completos.

```mermaid
classDiagram
    direction LR

    class CatalogAnimeId {
        <<value class>>
        +String value
    }

    class AnimeSummary {
        +CatalogAnimeId id
        +AnimeTitles titles
        +AnimeImages images
        +AnimeFormat? format
        +AnimeReleaseStatus? status
        +Int? episodes
        +AnimeSeason? season
        +Int? seasonYear
        +Int? averageScore
    }

    class AnimeDetails {
        +CatalogAnimeId id
        +AnimeTitles titles
        +AnimeImages images
        +String? description
        +AnimeFormat? format
        +AnimeReleaseStatus? status
        +Int? episodes
        +Int? duration
        +AnimeSeason? season
        +Int? seasonYear
        +Boolean? isAdult
        +PartialDate? startDate
        +PartialDate? endDate
        +List~String~ genres
        +Int? averageScore
        +List~Studio~ studios
        +Trailer? trailer
        +List~AnimeRelation~ relations
    }

    class AnimeTitles {
        +String? romaji
        +String? english
        +String? native
        +List~String~ synonyms
    }

    class AnimeImages {
        +String? coverLarge
        +String? coverExtraLarge
        +String? banner
        +String? color
    }

    class PartialDate {
        +Int? year
        +Int? month
        +Int? day
    }

    class Studio {
        +Int id
        +String name
        +Boolean? isAnimationStudio
    }

    class Trailer {
        +String id
        +String site
        +String? thumbnail
    }

    class AnimeRelation {
        +CatalogAnimeId id
        +AnimeRelationType? relationType
        +MediaType? mediaType
        +AnimeTitles titles
        +AnimeFormat? format
        +AnimeReleaseStatus? status
        +String? coverMedium
    }

    AnimeSummary --> "1" CatalogAnimeId : id
    AnimeSummary --> "1" AnimeTitles : titles
    AnimeSummary --> "1" AnimeImages : images
    AnimeDetails --> "1" CatalogAnimeId : id
    AnimeDetails --> "1" AnimeTitles : titles
    AnimeDetails --> "1" AnimeImages : images
    AnimeDetails --> "0..1" PartialDate : startDate
    AnimeDetails --> "0..1" PartialDate : endDate
    AnimeDetails --> "0..*" Studio : studios
    AnimeDetails --> "0..1" Trailer : trailer
    AnimeDetails --> "0..*" AnimeRelation : relations
    AnimeRelation --> "1" CatalogAnimeId : id
    AnimeRelation --> "1" AnimeTitles : titles
```

### Enums do catálogo

`AnimeFormat` e `AnimeReleaseStatus` são utilizados por pesquisa, detalhes e relações; `AnimeSeason`, por pesquisa e detalhes. `MediaType` e `AnimeRelationType` são utilizados pelas relações. Todos possuem `UNKNOWN`, sem conversão de valores remotos nos próprios enums.

```mermaid
classDiagram
    class AnimeFormat {
        <<enumeration>>
        TV
        TV_SHORT
        MOVIE
        SPECIAL
        OVA
        ONA
        MUSIC
        MANGA
        NOVEL
        ONE_SHOT
        UNKNOWN
    }

    class AnimeReleaseStatus {
        <<enumeration>>
        FINISHED
        RELEASING
        NOT_YET_RELEASED
        CANCELLED
        HIATUS
        UNKNOWN
    }

    class AnimeSeason {
        <<enumeration>>
        WINTER
        SPRING
        SUMMER
        FALL
        UNKNOWN
    }

    class MediaType {
        <<enumeration>>
        ANIME
        MANGA
        UNKNOWN
    }

    class AnimeRelationType {
        <<enumeration>>
        ADAPTATION
        PREQUEL
        SEQUEL
        PARENT
        SIDE_STORY
        CHARACTER
        SUMMARY
        ALTERNATIVE
        SPIN_OFF
        OTHER
        SOURCE
        COMPILATION
        CONTAINS
        UNKNOWN
    }
```

### Paginação

`PagedResult<out T>` é genérico e pode representar páginas de `AnimeSummary`, sem depender desse tipo. A lista de itens mantém um snapshot e `hasNextPage` não é inferido pela quantidade de itens.

```mermaid
classDiagram
    class PageInfo {
        +Int currentPage
        +Int? lastPage
        +Boolean hasNextPage
        +Int perPage
        +Int? total
    }

    class PagedResult~T~ {
        +List~T~ items
        +PageInfo pageInfo
    }

    PagedResult --> "1" PageInfo : pageInfo
```

---

## 5.5 Mapeadores AniList → domínio

Mapeadores internos em `data.mapper` convertem os contratos remotos reais para títulos, imagens, datas parciais, estúdios, trailers, enums, pesquisa, paginação, detalhes e relações resumidas.

Os mapeadores preservam nulabilidade e coleções vazias, mantêm valores desconhecidos como `UNKNOWN` e não expõem DTOs, GraphQL, Ktor ou tipos de rede ao domínio. Relações sem nó ou ID válido são descartadas individualmente, sem criar um grafo recursivo.

## 5.6 AnimeRepository

`AnimeRepository` pertence ao domínio e oferece pesquisa paginada e consulta de detalhes por `CatalogAnimeId`. `AniListAnimeRepository` permanece na camada de dados, converte a identidade opaca para o ID numérico positivo exigido pela AniList, depende de `AnimeApi` e dos mapeadores e converte falhas remotas para `RepositoryFailure`.

A pesquisa normaliza a consulta com `trim` e rejeita consulta vazia, página ou tamanho inválidos. Falhas de mapeamento por `IllegalArgumentException` resultam em `InvalidData`; cancelamentos e exceções inesperadas não são interceptados. `RepositoryModule` registra uma instância singleton de `AnimeRepository` e reutiliza `AnimeApi` pelo Koin.

## 5.7 Consumidores planejados

A pesquisa integra esses contratos por meio de estado, ViewModel e UI. Os detalhes possuem `AnimeDetailsViewModel` parametrizado por `CatalogAnimeId`, com carregamento automático, estados de loading, conteúdo e falha e retry após falha. A apresentação compartilhada deriva título, imagens, sinopse normalizada, metadados, gêneros, datas parciais, estúdios, trailer e relações resumidas do domínio, omite campos opcionais ausentes e alterna entre composições compacta e expandida. Gêneros e estúdios são limpos e deduplicados na apresentação; datas não fabricam componentes ausentes. URLs externas são construídas somente para IDs válidos de YouTube e Dailymotion. As relações ainda não iniciam navegação.

# 6. Plataforma Web

> **Estado:** Implementado.

O suporte Web permanece no módulo `:composeApp`, sem duplicar domínio,
repositories, UI ou Navigation 3.

```text
commonMain
├── Android
├── Desktop
├── iOS
└── webMain
    ├── jsMain
    └── wasmJsMain

commonTest
└── webTest
```

WasmJS é o target principal e JavaScript é a alternativa de compatibilidade.
`webMain` e `webTest` compartilham o código aplicável aos dois targets; não
existe motivo comprovado para modularização adicional.

O entrypoint Web inicializa Koin uma vez antes de `ComposeViewport`. A engine
Ktor `Js`, baseada em Fetch, atende JS e WasmJS; logging HTTP permanece
desabilitado. CIO é usado somente no Desktop.

Navigation 3 permanece em `commonMain`. Um codec em `webMain` converte
`AppRoute` em fragmentos, enquanto adapters de `jsMain` e `wasmJsMain`
acessam History API, `location` e eventos do navegador. A integração cobre
canonicalização, reload, deep links, Back e Forward sem criar um segundo sistema
de navegação.

O shell compartilhado usa `NavigationBar` abaixo de `600.dp` e
`NavigationRail` a partir desse limite. O conteúdo expandido é centralizado e
limitado a `1200.dp`; cada tela continua responsável pelo próprio scroll.
`App()` aplica `AppTheme` e uma `Surface` raiz para que todos os entrypoints e
modos técnicos usem os mesmos tokens visuais.

Os parâmetros `network-smoke=true` e `design-system-showcase=true` selecionam
modos técnicos no entrypoint, fora das rotas de produto. O diagnóstico de rede
tem precedência. Esses modos não compõem funcionalidades do usuário.

As distribuições JS e WasmJS são independentes e servidas por HTTP estático.
Fragment routing não exige fallback de paths para SPA. PWA, service worker,
offline, deploy e hospedagem definitiva permanecem fora da arquitetura atual.

---

# 7. Biblioteca local

> **Estado:** Modelos de domínio, persistência local, repositório e DI implementados (S8.1 a S8.4).

A biblioteca segue a estratégia local-first:

- funciona sem autenticação;
- persiste alterações localmente;
- continua disponível sem conexão ou backend;
- habilita sincronização somente após autenticação futura;
- mantém IDs locais (`LibraryEntryId`), IDs do catálogo (`CatalogAnimeId`), IDs AniList e futuros IDs de backend semanticamente distintos.

## 7.1 Modelos de Domínio da Biblioteca

Os contratos residem em `br.com.mykytadu.domain.model` em `commonMain` e são completamente puros, sem anotações de banco de dados, serialização ou dependência de infraestrutura.

- **`LibraryEntryId`**: Value class tipada que representa o identificador local da entrada na biblioteca. Rejeita valores vazios ou compostos exclusivamente por espaços em branco.
- **`LibraryStatus`**: Enum representando os estados de acompanhamento da obra: `PLANNING`, `WATCHING`, `PAUSED`, `COMPLETED` e `DROPPED`.
- **`LibraryProgress`**: Representa o progresso de consumo em episódios. Valida que `current >= 0` e `total >= 0` (quando informado). Trata episódios excedentes (`isOverTotal`), fornece `clampedCurrent`, `completionRatio` e métodos de progressão imutáveis (`increment`, `decrement` com piso zero).
- **`LibraryRating`**: Value class representando a nota pessoal do usuário no intervalo fechado de 0 a 100.
- **`LibraryEntry`**: Entidade de domínio imutável contendo a associação com o anime (`CatalogAnimeId`), status, progresso, nota opcional, notas em texto (`notes` com limite de 5000 caracteres) e marcas temporais de criação e atualização (`updatedAt >= createdAt`). Métodos `withProgress`, `withStatus`, `withRating` e `withNotes` garantem evolução consistente do estado.

## 7.2 Diagrama de Classes da Biblioteca

```mermaid
classDiagram
    direction LR

    class LibraryEntryId {
        <<value class>>
        +String value
    }

    class CatalogAnimeId {
        <<value class>>
        +String value
    }

    class LibraryStatus {
        <<enumeration>>
        PLANNING
        WATCHING
        PAUSED
        COMPLETED
        DROPPED
    }

    class LibraryProgress {
        +Int current
        +Int? total
        +Boolean isOverTotal
        +Int clampedCurrent
        +Float? completionRatio
        +increment(step: Int) LibraryProgress
        +decrement(step: Int) LibraryProgress
    }

    class LibraryRating {
        <<value class>>
        +Int value
    }

    class LibraryEntry {
        +LibraryEntryId id
        +CatalogAnimeId animeId
        +LibraryStatus status
        +LibraryProgress progress
        +LibraryRating? rating
        +String? notes
        +Instant createdAt
        +Instant updatedAt
        +withProgress(progress: LibraryProgress, updatedAt: Instant) LibraryEntry
        +withStatus(status: LibraryStatus, updatedAt: Instant) LibraryEntry
        +withRating(rating: LibraryRating?, updatedAt: Instant) LibraryEntry
        +withNotes(notes: String?, updatedAt: Instant) LibraryEntry
    }

    LibraryEntry --> "1" LibraryEntryId : id
    LibraryEntry --> "1" CatalogAnimeId : animeId
    LibraryEntry --> "1" LibraryStatus : status
    LibraryEntry --> "1" LibraryProgress : progress
    LibraryEntry --> "0..1" LibraryRating : rating
```

---

## 7.3 Diagrama de Estados de LibraryEntry

```mermaid
stateDiagram-v2
    [*] --> PLANNING

    PLANNING --> WATCHING : iniciar
    WATCHING --> PAUSED : pausar
    PAUSED --> WATCHING : retomar

    WATCHING --> COMPLETED : concluir
    WATCHING --> DROPPED : abandonar
    PAUSED --> DROPPED : abandonar

    COMPLETED --> [*]
    DROPPED --> [*]
```

> As regras de transição de status no nível de caso de uso e repositório serão integradas e validadas nas subtasks subsequentes da Sprint 8.

---

## 7.4 Camada de Dados da Biblioteca (Persistência Local e Mapeamento)

> **Estado:** Implementado (S8.2).

Para garantir estrita separação entre modelos de domínio e infraestrutura de armazenamento, os contratos de persistência residem em `data.local` e `data.mapper`:

- **`LibraryEntryEntity`**: DTO serializável contendo apenas primitivos (`id`, `animeId`, `status`, `progressCurrent`, `progressTotal`, `isFavorite`, `rating`, `notes`, `createdAtEpochMillis`, `updatedAtEpochMillis`, `schemaVersion`). Permite serialização limpa e evolução de esquema sem alterar o domínio.
- **`LibrarySchemaMigration`**: Valida a integridade dos dados e migra versões legadas de esquema para `CURRENT_SCHEMA_VERSION = 1`.
- **`LibraryEntryMapper`**: Mapeador bidirecional robusto e defensivo:
  - `toEntity()`: Converte `LibraryEntry` em `LibraryEntryEntity`.
  - `toDomain()`: Converte `LibraryEntryEntity` em `LibraryEntry`, fornecendo fallback para status desconhecido (para `PLANNING`), saneamento de progresso negativo (com piso zero), higienização de notas (limite de 5000 caracteres) e garantia de que `updatedAt >= createdAt`.
- **`LibraryLocalDataSource`**: Interface com operações CRUD reativas (`observeAllEntries`, `observeEntryByAnimeId`, `observeEntriesByStatus`, `upsertEntry`, `deleteEntry`, etc.).
- **`InMemoryLibraryLocalDataSource`**: Implementação concorrente segura via `Mutex` e `MutableStateFlow`, assegurando unicidade de no máximo 1 entrada por `animeId`.

```mermaid
classDiagram
    direction LR

    class LibraryLocalDataSource {
        <<interface>>
        +getEntryById(id: String) LibraryEntryEntity?
        +getEntryByAnimeId(animeId: String) LibraryEntryEntity?
        +getAllEntries() List~LibraryEntryEntity~
        +getEntriesByStatus(status: String) List~LibraryEntryEntity~
        +upsertEntry(entry: LibraryEntryEntity)
        +deleteEntry(id: String) Boolean
        +deleteEntryByAnimeId(animeId: String) Boolean
        +clearAll()
        +observeAllEntries() Flow~List~LibraryEntryEntity~~
        +observeEntryByAnimeId(animeId: String) Flow~LibraryEntryEntity?~
        +observeEntriesByStatus(status: String) Flow~List~LibraryEntryEntity~~
    }

    class InMemoryLibraryLocalDataSource {
        -Mutex mutex
        -MutableStateFlow entriesFlow
    }

    class LibraryEntryEntity {
        <<serializable>>
        +String id
        +String animeId
        +String status
        +Int progressCurrent
        +Int? progressTotal
        +Boolean isFavorite
        +Int? rating
        +String? notes
        +Long createdAtEpochMillis
        +Long updatedAtEpochMillis
        +Int schemaVersion
    }

    class LibraryEntryMapper {
        <<mapper>>
        +toEntity(domain: LibraryEntry) LibraryEntryEntity
        +toDomain(entity: LibraryEntryEntity) LibraryEntry
    }

    LibraryLocalDataSource <|.. InMemoryLibraryLocalDataSource : implements
    LibraryLocalDataSource --> "0..*" LibraryEntryEntity : manipula
    LibraryEntryMapper ..> LibraryEntryEntity : converte
    LibraryEntryMapper ..> LibraryEntry : converte
```

---

## 7.5 LibraryRepository e Fluxo Reativo

> **Estado:** Implementado (S8.3).

O contrato `LibraryRepository` reside no domínio (`domain/repository`), provendo acesso às entradas da biblioteca através de consultas pontuais protegidas por `RepositoryResult` e fluxos contínuos de emissão através de Kotlin Coroutines `Flow`:

- **Consultas e mutações pontuais:**
  - `saveEntry(entry: LibraryEntry): RepositoryResult<Unit>`
  - `getEntryById(id: LibraryEntryId): RepositoryResult<LibraryEntry?>`
  - `getEntryByAnimeId(animeId: CatalogAnimeId): RepositoryResult<LibraryEntry?>`
  - `getAllEntries(): RepositoryResult<List<LibraryEntry>>`
  - `getEntriesByStatus(status: LibraryStatus): RepositoryResult<List<LibraryEntry>>`
  - `deleteEntry(id: LibraryEntryId): RepositoryResult<Boolean>`
  - `deleteEntryByAnimeId(animeId: CatalogAnimeId): RepositoryResult<Boolean>`
- **Fluxos contínuos (`Flow`):**
  - `observeAllEntries(): Flow<List<LibraryEntry>>`
  - `observeEntryByAnimeId(animeId: CatalogAnimeId): Flow<LibraryEntry?>`
  - `observeEntriesByStatus(status: LibraryStatus): Flow<List<LibraryEntry>>`

A implementação `DefaultLibraryRepository` na camada de dados (`data/repository`) orquestra as conversões bidirecionais via `LibraryEntryMapper` e delega as operações físicas para `LibraryLocalDataSource`, capturando e mapeando exceções defensivamente para `RepositoryResult.Failure`.

```mermaid
classDiagram
    direction LR

    class LibraryRepository {
        <<interface>>
        +saveEntry(entry: LibraryEntry) RepositoryResult~Unit~
        +getEntryById(id: LibraryEntryId) RepositoryResult~LibraryEntry?~
        +getEntryByAnimeId(animeId: CatalogAnimeId) RepositoryResult~LibraryEntry?~
        +getAllEntries() RepositoryResult~List~LibraryEntry~~
        +getEntriesByStatus(status: LibraryStatus) RepositoryResult~List~LibraryEntry~~
        +deleteEntry(id: LibraryEntryId) RepositoryResult~Boolean~
        +deleteEntryByAnimeId(animeId: CatalogAnimeId) RepositoryResult~Boolean~
        +observeAllEntries() Flow~List~LibraryEntry~~
        +observeEntryByAnimeId(animeId: CatalogAnimeId) Flow~LibraryEntry?~
        +observeEntriesByStatus(status: LibraryStatus) Flow~List~LibraryEntry~~
    }

    class DefaultLibraryRepository {
        -LibraryLocalDataSource localDataSource
    }

    class LibraryLocalDataSource {
        <<interface>>
    }

    LibraryRepository <|.. DefaultLibraryRepository : implements
    DefaultLibraryRepository --> "1" LibraryLocalDataSource : localDataSource
    LibraryRepository ..> LibraryEntry : expõe
```

---

## 7.6 Injeção de Dependências e Drivers Multiplataforma

> **Estado:** Implementado (S8.4).

Para integrar a persistência local com o ecossistema Koin sem acoplar a camada de dados ou o domínio a detalhes físicos dos diferentes sistemas operacionais e runtimes, a injeção foi modularizada:

- **`StorageModule`**: Módulo Koin em `commonMain` responsável por expor `LibraryLocalDataSource` como singleton (`single<LibraryLocalDataSource> { provideLibraryLocalDataSource() }`).
- **`PlatformStorageDriver`**: Padrão expect/actual para instanciar a fonte de dados local de acordo com o target:
  - `expect fun provideLibraryLocalDataSource(): LibraryLocalDataSource` em `commonMain`.
  - `actual fun provideLibraryLocalDataSource(): LibraryLocalDataSource` nos source sets específicos (`androidMain`, `desktopMain`, `iosMain` e `webMain`, atendendo conjuntamente JS e WasmJS).
- **`RepositoryModule`**: Atualizado para registrar `LibraryRepository` como singleton, recebendo `localDataSource = get()` injetado via `DefaultLibraryRepository`.
- **`initializeKoin()`**: Inclui `StorageModule` na lista de módulos carregados na inicialização do aplicativo.

```mermaid
flowchart TD
    subgraph DI["Injeção de Dependências (Koin)"]
        SM["StorageModule"]
        RM["RepositoryModule"]
        Driver["PlatformStorageDriver (expect/actual)"]
    end

    subgraph PlatformDrivers["Implementações por Plataforma"]
        AndroidDriver["androidMain"]
        DesktopDriver["desktopMain"]
        IosDriver["iosMain"]
        WebDriver["webMain (JS + WasmJS)"]
    end

    subgraph DataDomain["Dados & Domínio"]
        LDS["LibraryLocalDataSource"]
        LR["LibraryRepository"]
        DLR["DefaultLibraryRepository"]
    end

    SM --> Driver
    Driver -.-> AndroidDriver
    Driver -.-> DesktopDriver
    Driver -.-> IosDriver
    Driver -.-> WebDriver
    AndroidDriver --> LDS
    DesktopDriver --> LDS
    IosDriver --> LDS
    WebDriver --> LDS

    RM --> DLR
    DLR --> LR
    DLR -.->|injeta via get()| LDS
```

---

# 8. Fatias Verticais e Fluxos entre Camadas

> **Estado:** Parcialmente implementado na busca; demais fluxos propostos.

Repositories, fontes de dados, ViewModels e estados serão criados por funcionalidade, quando necessários para entregar um resultado observável. Não serão preparados antecipadamente para todas as telas.

Arquitetura conceitual esperada:

```text
UI
 ↓
ViewModel
 ↓
Repository
 ├── Remote Data Source
 └── Local Data Source
```

A UI não deverá acessar APIs diretamente.

---

## 8.1 Pesquisa de Anime

> **Estado:** Primeira página, paginação incremental deduplicada, recuperação de falha no estado, integração visual na grade, imagens e navegação de detalhes com ID implementadas.

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as SearchScreen
    participant VM as SearchViewModel
    participant Repo as AnimeRepository
    participant API as AnimeApi

    User->>UI: Alterar texto ou submeter pesquisa
    UI->>VM: onQueryChange ou submit
    Note over VM: trim e debounce de 800 ms para 3 ou mais caracteres
    Note over VM: Submissão explícita aceita consulta curta não vazia
    VM->>Repo: searchAnime(query, page = 1, perPage = 20)
    Repo->>API: Requisitar dados
    API-->>Repo: Resposta remota
    Repo-->>VM: RepositoryResult com modelos de domínio
    Note over VM: Verificar cancelamento, geração e consulta atual
    VM-->>UI: Publicar SearchUiState via StateFlow
    opt RateLimited na primeira tentativa
        Note over VM: Cooldown local de 15 segundos
        VM->>Repo: Uma tentativa com a consulta mais recente
        Repo-->>VM: Resultado ou falha, sem novo retry automático
        VM-->>UI: Atualizar estado
    end
```

A UI consome `AnimeSummary`, sem DTO remoto. A primeira página solicita até 20
itens e apresenta títulos em grade, com duas colunas quando a largura disponível
do conteúdo fica abaixo de 600dp e quatro a partir desse limite, com prioridade inglês, romaji, nativo,
sinônimos e texto de indisponibilidade. `AnimeSearchResultCard` exibe a capa
remota com prioridade para `coverExtraLarge` e fallback para `coverLarge`; URL
a ausência, vazia ou falha de imagem mantém uma superfície neutra. Cada resultado
selecionável encaminha seu `CatalogAnimeId` à rota de detalhes. Não há
carregamento incremental.

### Lifecycle e escopo

`SearchViewModel` pertence a `commonMain`, recebe `AnimeRepository` e executa
trabalho em `viewModelScope`. `ViewModelModule` usa a definição `viewModel` do
Koin, não singleton; `SearchScreen` resolve a instância com `koinViewModel()` e
observa o estado com `collectAsStateWithLifecycle()`.

`NavDisplay` aplica `rememberSaveableStateHolderNavEntryDecorator()` seguido de
`rememberViewModelStoreNavEntryDecorator()`. O `ViewModelStore` é da entrada do
Navigation 3: recompor a tela não cria uma instância global nem muda seu escopo;
remover a entrada encerra esse escopo e cancela o trabalho do ViewModel. A troca
atual entre destinos principais remove a entrada anterior, portanto não promete
preservar a busca entre abas. Coleta condicionada ao lifecycle não significa que
a requisição é cancelada apenas porque a tela deixou de estar ativa.

A decisão está no [ADR-007](adr/ADR-007-escopar-viewmodels-por-entrada-navigation3.md).
No retorno dos detalhes pela navegação interna ou histórico Web, a entrada da
pesquisa preserva ViewModel, resultados e posição de scroll. A entrada direta ou
reload de detalhes reconstrói uma pilha com Pesquisa e Detalhes, sem prometer a
consulta anterior. Build e execução nativos iOS exigem macOS com Xcode.

### Estados da busca

> **Estado:** Implementado para a primeira página; cooldown coberto com tempo virtual.

```mermaid
stateDiagram-v2
    state "Inicial ou consulta curta" as Initial
    state "Debounce de 800 ms" as Debouncing
    state "Carregando" as Loading
    state "Resultados" as Results
    state "Sem resultados" as Empty
    state "Falha" as Failure
    state "Cooldown local de 15 s" as Cooldown
    state "Única tentativa automática" as AutomaticRetry

    [*] --> Initial
    Initial --> Debouncing: Consulta com 3 ou mais caracteres
    Initial --> Loading: Submeter consulta curta não vazia
    Debouncing --> Debouncing: Alterar consulta com 3 ou mais caracteres
    Debouncing --> Loading: Decorrer 800 ms ou submeter
    Debouncing --> Initial: Limpar ou reduzir para menos de 3 caracteres
    Loading --> Results: Sucesso com itens
    Loading --> Empty: Sucesso sem itens
    Loading --> Failure: Outra falha esperada
    Loading --> Cooldown: RateLimited
    Cooldown --> Cooldown: Alterar texto não vazio sem reiniciar contador
    Cooldown --> Initial: Limpar e cancelar espera
    Cooldown --> AutomaticRetry: Decorrer 15 s com consulta mais recente
    AutomaticRetry --> Results: Sucesso com itens
    AutomaticRetry --> Empty: Sucesso sem itens
    AutomaticRetry --> Failure: Qualquer falha inclusive RateLimited
    Failure --> Loading: Retry explícito da consulta atual
    Loading --> Debouncing: Alterar para 3 ou mais caracteres
    AutomaticRetry --> Debouncing: Alterar para 3 ou mais caracteres
    Results --> Debouncing: Alterar para 3 ou mais caracteres
    Empty --> Debouncing: Alterar para 3 ou mais caracteres
    Failure --> Debouncing: Alterar para 3 ou mais caracteres
    Loading --> Initial: Limpar ou reduzir para menos de 3 caracteres
    AutomaticRetry --> Initial: Limpar ou reduzir para menos de 3 caracteres
    Results --> Initial: Limpar ou reduzir para menos de 3 caracteres
    Empty --> Initial: Limpar ou reduzir para menos de 3 caracteres
    Failure --> Initial: Limpar ou reduzir para menos de 3 caracteres
```

- O texto digitado é preservado; a consulta efetiva recebe `trim`. Texto vazio
  após normalização não gera requisição. Alterações equivalentes atualizam o
  texto sem reiniciar a execução.
- Fora do cooldown, mudar a consulta normalizada cancela o job e incrementa a
  geração imediatamente; os resultados anteriores saem do estado. O debounce
  atrasa somente a nova chamada e a pesquisa automática requer três caracteres.
- `submit()` ignora o debounce ou envia uma consulta curta não vazia no estado
  inicial. Não duplica chamadas em loading, resultados, vazio, falha ou cooldown.
  A recuperação de falha ocorre por `retry()`.
- Somente a geração e a consulta atuais podem publicar resultados. Após o
  repository, `ensureActive()` preserva cancelamento, que não vira erro de UI.
- `RateLimited` inicia contador de 15 segundos, atualizado a cada segundo.
  Alterar para outro texto não vazio durante esse estado preserva job, geração
  e contador; ao final usa a consulta mais recente **mesmo com um ou dois
  caracteres**, sem novo debounce ou submissão. Esse caso curto decorre do
  código; o teste de alteração durante cooldown usa uma consulta longa.
- Limpar durante o cooldown cancela a espera e a tentativa pendente, retornando
  ao inicial. Digitar novamente segue as regras normais: não existe bloqueio
  global de rede que sobreviva à limpeza ou à remoção da entrada.
- Há apenas uma tentativa automática após cada cooldown. Se ela receber outro
  `RateLimited`, publica `Failure`, sem ciclo indefinido. Um retry explícito
  posterior inicia uma nova execução e pode ter seu próprio cooldown.
- `AutomaticRetry` no diagrama é uma fase comportamental; a UI usa `Loading`.
  Falhas esperadas são apresentadas com mensagens seguras, sem causas técnicas.

### Limite remoto e evolução planejada

Os 15 segundos são uma política local fixa, não um prazo determinado pelo
servidor. `NetworkFailure.Http` carrega status e causa, sem campo de headers;
`NetworkFailureMapper` converte HTTP 429 em `RepositoryFailure.RateLimited`,
que não transporta prazo. `Retry-After` não é considerado pela implementação
atual e está indisponível no contrato tipado consumido pelo ViewModel. Isso não
comprova ausência do header na resposta AniList nem restrição CORS a ele.
Respeitá-lo continua uma intenção no [contrato AniList](api-externa-anilist.md#13-limites-e-uso-responsável).

Paginação por `PageInfo.hasNextPage`, mesclagem deduplicada por
`CatalogAnimeId` e preservação de resultados em loading/falha incremental estão
implementadas. O estado de resultados
transporta `PageInfo` e `SearchPaginationState` distingue ocioso, carregamento
e falha incremental. `SearchViewModel.loadNextPage()` solicita `currentPage + 1`
uma única vez por vez, quando `hasNextPage` está ativo, e invalida respostas de
consultas anteriores. `retryNextPage()` repete a página pendente após falha sem
descartar os itens já exibidos. A grade responsiva dispara a próxima página
próximo ao fim da rolagem e exibe loading, falha e retry em um rodapé de
largura completa. Esse fluxo possui cobertura automatizada de UI no Desktop e
validação visual da grade e das capas no Web WasmJS.
Coil 3 (consolidado inicialmente em 3.4.0 e atualizado para 3.7.0 em `gradle/libs.versions.toml`) com Ktor 3
compilou na versão 3.4.0 para Android, Desktop, metadata iOS, JS e WasmJS, e na versão 3.7.0 para metadata comum/iOS, Desktop, JS e WasmJS (Android e testes em navegador aguardam ambiente com SDK/browser). No Web WasmJS, a
validação visual confirmou capas remotas e a grade com duas ou quatro colunas
conforme a largura disponível do conteúdo; a execução nativa iOS permanece
pendente de macOS/Xcode. A UI usa o singleton padrão do Coil, cujas políticas
de memória e disco permanecem habilitadas; não há configuração de tamanho,
diretório, expiração, invalidação, offline ou `Cache-Control`. A Sprint 7 já
consome `CatalogAnimeId` transportado pela rota para carregar os detalhes e
apresenta sua estrutura visual principal de forma responsiva, incluindo gêneros,
datas parciais, estúdios, trailer reconhecido e relações resumidas. A navegação
por relações permanece incremental.

---

## 8.2 Apresentação e Atualização da Biblioteca

> **Estado:** Modelos de apresentação, filtros, ordenação e `LibraryViewModel` implementados (S9.1); componentes de UI e detalhes em integração (S9.2 a S9.4).

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as LibraryScreen
    participant VM as LibraryViewModel
    participant LibRepo as LibraryRepository
    participant AnimeRepo as AnimeRepository

    User->>UI: abre tela de biblioteca / altera filtro / altera ordenação
    UI->>VM: onFilterSelected(filter) / onSortSelected(sort)
    Note over VM: Observa reativamente observeAllEntries()
    LibRepo-->>VM: Lista de LibraryEntry atualizada
    opt Cache de metadados ausente para animeId
        VM->>AnimeRepo: getAnimeDetails(animeId)
        AnimeRepo-->>VM: AnimeDetails (títulos e capas)
    end
    VM-->>UI: Emite LibraryUiState.Content com LibraryItemUiState ordenado e filtrado
    User->>UI: incrementProgress / updateStatus / updateRating / toggleFavorite
    UI->>VM: disparar mutação
    Note over VM: Mutação atômica e otimista no estado local
    VM->>LibRepo: saveEntry(entry)
    LibRepo-->>VM: Resultado persistido
```

- **`LibraryUiState`**: `Loading`, `Content(items, filter, sort)` e `Failure(message)`.
- **`LibraryFilter`**: `ALL`, `WATCHING`, `PLANNING`, `COMPLETED`, `PAUSED` e `DROPPED`.
- **`LibrarySort`**: `RECENT_UPDATED` (padrão), `TITLE` (alfabético), `RATING` (nota decrescente) e `PROGRESS` (percentual decrescente).
- **`LibraryItemUiState`**: Consolida `entry: LibraryEntry`, `titles: AnimeTitles?` e `images: AnimeImages?`, fornecendo métodos utilitários de exibição (`displayTitle`, `coverUrl`, `completionPercentage`, `statusLabel`).
- **Resiliência e Reatividade**: Mutação otimista imediata para feedback instantâneo na UI, com persistência assíncrona delegada ao repositório e cache inteligente de metadados do catálogo.


---

# 9. Arquitetura de Alto Nível

> **Status:** Conceitual.

A estrutura atual do projeto é organizada em torno de responsabilidades como:

```text
br/com/mykytadu/

├── app/
├── core/
├── data/
├── di/
├── domain/
├── features/
└── presentation/
```

Uma visão simplificada da arquitetura pretendida é:

```mermaid
flowchart TD
    UI["Presentation / Compose"]
    VM["ViewModels"]
    Domain["Domain"]
    Repo["Repositories"]
    Remote["Remote Data Source"]
    Local["Local Data Source"]
    API["Backend / APIs externas"]

    UI --> VM
    VM --> Domain
    Domain --> Repo

    Repo --> Remote
    Repo --> Local

    Remote --> API
```

Essa visão deve ser refinada apenas quando as responsabilidades reais das camadas estiverem consolidadas no código.

---

# 10. ERD / Persistência Local-First

> **Status:** Implementado (Biblioteca e Preferências do Usuário).

O armazenamento local opera de forma local-first e resiliente nos 5 targets ativos (Android, Desktop, iOS, JS e WasmJS). As entidades de persistência preservam os dados serializados em JSON de forma atômica e desacoplada dos modelos de domínio.

```mermaid
erDiagram
    PreferencesEntity {
        string theme
        string titleLanguage
        boolean adultContent
        string appLanguage
        long updatedAtEpochMillis
    }

    LibraryEntity {
        string id PK
        string animeId
        string status
        int progressCurrent
        int progressTotal
        int rating
        boolean favorite
        string notes
        long createdAtEpochMillis
        long updatedAtEpochMillis
    }
```

---

# 11. Autenticação e Sessão

> **Estado:** Implementado (Sprint 12).

## 11.1 Modelo de Domínio e Contratos

A autenticação é desacoplada de detalhes de transporte e utiliza o padrão RFC 9457 para tratamento de erros remotos da API MykytaDu.

```mermaid
classDiagram
    class User {
        +UserId id
        +String email
        +String name
        +Long createdAtEpochMillis
    }

    class UserId {
        +String value
    }

    class AuthTokens {
        +String accessToken
        +String tokenType
        +Long expiresInSeconds
        +String? refreshToken
    }

    class AuthState {
        <<sealed>>
    }
    class Initializing {
    }
    class Unauthenticated {
    }
    class Authenticated {
        +User user
    }

    AuthState <|-- Initializing
    AuthState <|-- Unauthenticated
    AuthState <|-- Authenticated
    User *-- UserId
    Authenticated *-- User
```

### Contratos de DTOs e Alinhamento com o Backend (`mykytadu-api`)

Os DTOs em `AuthDtos.kt` refletem os contratos vigentes da API:
- **`LoginRequestDto`**: inclui `clientId: String = "mykytadu-desktop"` e `platform: String = "NATIVE"`.
- **`LoginResponseDto`**: inclui `csrfToken: String?` para suporte a sessões web protegidas, além de `accessToken`, `tokenType`, `expiresIn`, `refreshToken` e `user: UserDto?`.
- **`RegisterRequestDto`**: suporta `displayName: String?` e `name: String = ""`.
- **`RegisterResponseDto`**: inclui `user: UserDto?` e `nextAction: String?`.
- **`UserDto`**: mapeia campos do backend (`id`, `email`, `name`, `displayName`, `status`, `roles`, `emailVerifiedAt`, `createdAt`, `updatedAt`, `createdAtEpochMillis`) e expõe a propriedade computada `effectiveName` (`displayName ?: name ?: email.substringBefore('@')`), utilizada no mapeamento para a entidade de domínio `User`.

## 11.2 Arquitetura e Armazenamento Seguro

- **`accessToken`**: Vida curta (10 min), mantido estritamente em memória volátil (`DefaultAuthRepository`).
- **`refreshToken`**: Longa duração, armazenado de forma protegida via `SecureStorageDriver` (`expect/actual` em Android Keystore, Desktop, iOS Keychain e Web).
- **`RouteAccess`**: Rotas públicas (`Splash`, `Login`) vs protegidas (`Home`, `Search`, `AnimeDetails`, `Library`, `Profile`, `Settings`). Redirecionamento automático ao login quando não autenticado.

```mermaid
sequenceDiagram
    participant UI as LoginScreen / Splash
    participant VM as AuthViewModel
    participant Repo as AuthRepository
    participant Storage as SecureStorageDriver
    participant API as AuthApi (Ktor)

    UI->>VM: submit(email, password)
    VM->>Repo: login(email, password)
    Repo->>API: login(LoginRequestDto)
    API-->>Repo: LoginResponseDto (accessToken, refreshToken, user)
    Repo->>Storage: saveRefreshToken(token)
    Note over Repo: accessToken mantido apenas em memória
    Repo-->>VM: AuthResult.Success(user)
    Repo-->>UI: AuthState.Authenticated(user)
    UI->>UI: Redireciona para Home
```

## 11.3 Gerenciamento de Ambientes de API e Endpoints Dinâmicos

Para viabilizar testes locais com o backend em desenvolvimento (`mykytadu-api`), mocks de contrato via Prism (OpenAPI) e conexão em produção, a aplicação provê resolução dinâmica de URLs base através de `ApiEndpointProvider`.

### Diagrama de Seleção de Ambiente

```mermaid
flowchart TD
    UI["SettingsScreen (Seção Servidor e Ambiente)"] -->|onServerEnvironmentSelected| VM[SettingsViewModel]
    VM -->|setEnvironment| EP[ApiEndpointProvider / DefaultApiEndpointProvider]
    EP -->|currentEnvironment StateFlow| VM
    EP -->|getBaseUrl| AuthApi[KtorAuthApi]
    EP -->|getBaseUrl| SyncApi[KtorSyncApi]

    subgraph Plataforma [Resolução de BaseUrl por Plataforma]
        EP -->|getPlatformDefaultApiBaseUrl| EnvConfig[PlatformApiEnvironment]
        EnvConfig -->|Android Emulator| AndroidUrl["LOCAL: http://10.0.2.2:8081<br/>MOCK: http://10.0.2.2:8082<br/>PROD: https://api.mykytadu.com"]
        EnvConfig -->|Desktop JVM| DesktopUrl["LOCAL: http://localhost:8081<br/>MOCK: http://127.0.0.1:8082<br/>PROD: https://api.mykytadu.com<br/>(Override via sysprop/env)"]
        EnvConfig -->|Web / iOS| WebIosUrl["LOCAL: http://localhost:8081<br/>MOCK: http://127.0.0.1:8082<br/>PROD: https://api.mykytadu.com"]
    end
```

### Detalhes de Plataforma e Segurança de Rede
1. **Ambientes Suportados (`ServerEnvironment`):**
   - `LOCAL`: Backend local em execução na máquina de desenvolvimento (porta `:8081`);
   - `MOCK`: Servidor mock OpenAPI executando Prism (porta `:8082`);
   - `PRODUCTION`: Endpoint remoto de produção (`https://api.mykytadu.com`).
2. **Android Emulator (`10.0.2.2`):**
   - O emulador Android mapeia o host local através do IP especial `10.0.2.2`.
   - Adicionada configuração explícita de segurança de rede (`network_security_config.xml`) referenciada no `AndroidManifest.xml` com `cleartextTrafficPermitted="true"` especificamente para os domínios `10.0.2.2`, `localhost` e `127.0.0.1`, viabilizando o tráfego HTTP sem TLS durante desenvolvimento local sem comprometer a segurança em produção.
3. **Desktop JVM Override:**
   - Suporte a substituição dinâmica da URL base via propriedade de sistema Java (`-Dmykytadu.api.url=...`) ou variável de ambiente (`MYKYTADU_API_URL`).
4. **Interface de Configuração (`SettingsScreen`):**
   - Nova seção "Servidor e Ambiente" em `SettingsScreen` com chips de seleção direta entre os 3 ambientes e exibição em tempo real da URL base ativa.

---

# 12. Arquitetura de Sincronização e Domínio de Perfil

> **Estado:** Implementada e validada em todos os targets (Sprint 13).

A sincronização no MykytaDu opera sob a filosofia **Local-First**, garantindo que a biblioteca local continue
100% funcional sem conexão de rede e sem autenticação. Quando autenticado, as mutações locais são enfileiradas de
forma transparente e convergidas com o backend (`mykytadu-api`) com resolução explícita de conflitos baseada em
*Last-Write-Wins* (LWW). O domínio de Perfil agrega estatísticas reais calculadas dinamicamente a partir dos
dados locais e exibe os controles de sincronização.

## 12.1 Fluxo de Sincronização Local-First com Fila e LWW

```mermaid
sequenceDiagram
    autonumber
    actor User as Usuário
    participant UI as ProfileScreen / LibraryScreen
    participant VM as ProfileViewModel
    participant SyncRepo as SyncRepository (DefaultSyncRepository)
    participant LibRepo as LibraryRepository (DefaultLibraryRepository)
    participant Queue as SyncQueueLocalDataSource
    participant LocalDB as LibraryLocalDataSource
    participant AuthRepo as AuthRepository
    participant API as SyncApi (KtorSyncApi)

    Note over User,LocalDB: 1. Operação Offline / Mutação Local
    User->>UI: Atualiza status/progresso de anime
    UI->>LibRepo: saveEntry(entry)
    LibRepo->>LocalDB: upsertEntry(entity)
    LibRepo->>Queue: enqueue(SyncQueueEntryEntity [UPSERT/DELETE])

    Note over User,API: 2. Disparo de Sincronização (Manual ou Automático)
    User->>UI: Clica em "Sincronizar"
    UI->>VM: triggerSync()
    VM->>SyncRepo: synchronize()
    SyncRepo->>AuthRepo: currentAccessToken()
    alt Desautenticado
        SyncRepo-->>VM: SyncResult.Unauthenticated
    else Autenticado
        SyncRepo->>SyncRepo: Emit SyncStatus.Syncing
        SyncRepo->>Queue: getPendingEntries()
        SyncRepo->>API: syncLibrary(accessToken, SyncBatchRequestDto)
        alt Falha de Rede / Erro HTTP
            API-->>SyncRepo: NetworkResult.Failure(error)
            SyncRepo-->>VM: SyncResult.Failure(message)
            SyncRepo->>SyncRepo: Emit SyncStatus.Error (Fila preservada intacta)
        else Sucesso no Servidor
            API-->>SyncRepo: NetworkResult.Success(SyncBatchResponseDto)
            loop Para cada serverChange remota
                SyncRepo->>LocalDB: getEntry(animeId)
                Note over SyncRepo,LocalDB: Resolução de Conflito Last-Write-Wins (LWW)<br/>remote.updatedAtEpochMillis >= local.updatedAtEpochMillis
                opt Versão remota mais recente
                    SyncRepo->>LocalDB: upsertEntry(remoteEntity)
                end
            end
            loop Para cada deletedAnimeId
                SyncRepo->>LocalDB: deleteEntry(animeId)
            end
            SyncRepo->>Queue: remove(pushedIds)
            SyncRepo->>SyncRepo: Atualiza lastSyncedEpochMillis e Emit SyncStatus.Idle
            SyncRepo-->>VM: SyncResult.Success(appliedCount, serverChangesCount)
        end
    end
```

## 12.2 Diagrama de Classes e Domínio de Perfil

```mermaid
classDiagram
    class ProfileViewModel {
        +StateFlow~ProfileUiState~ uiState
        +triggerSync()
        +logout()
    }

    class ProfileUiState {
        +User? user
        +String userInitials
        +UserStats stats
        +SyncStatus syncStatus
        +Long? lastSyncedEpochMillis
        +Int pendingMutationsCount
        +Boolean isSyncing
        +String? syncErrorMessage
    }

    class UserStats {
        +Int totalAnimeCount
        +Int watchingCount
        +Int completedCount
        +Int planningCount
        +Int pausedCount
        +Int droppedCount
        +Int favoriteCount
        +Int totalEpisodesWatched
        +Double estimatedHoursWatched
        +Double averageScore
        +fromEntries(entries) UserStats
    }

    class ProfileRepository {
        <<interface>>
        +StateFlow~AuthState~ authState
        +observeUserStats() Flow~UserStats~
    }

    class SyncRepository {
        <<interface>>
        +StateFlow~SyncStatus~ syncStatus
        +StateFlow~Long?~ lastSyncedEpochMillis
        +Flow~Int~ pendingMutationsCount
        +synchronize() SyncResult
        +clearPendingQueue()
    }

    class SyncQueueLocalDataSource {
        <<interface>>
        +enqueue(entry)
        +getPendingEntries() List~SyncQueueEntryEntity~
        +remove(ids)
        +clear()
        +observePendingCount() Flow~Int~
    }

    class SyncApi {
        <<interface>>
        +syncLibrary(accessToken, request) NetworkResult~SyncBatchResponseDto~
    }

    ProfileViewModel --> ProfileRepository
    ProfileViewModel --> SyncRepository
    ProfileViewModel --> ProfileUiState
    ProfileUiState --> UserStats
    ProfileRepository <|.. DefaultProfileRepository
    SyncRepository <|.. DefaultSyncRepository
    DefaultSyncRepository --> SyncApi
    DefaultSyncRepository --> SyncQueueLocalDataSource
```

---

# 13. Arquitetura de Cache e Resiliência Offline

> Implementado na **Sprint S14**.

A resiliência e o desempenho do catálogo do MykytaDu são sustentados por uma camada de cache local com políticas explícitas de validade (TTL), limites de capacidade LRU (evitando replicação descontrolada da base externa da AniList), mecanismo de fallback offline *Stale-While-Revalidate* e garantia de isolamento absoluto dos dados permanentes do usuário.

## 13.1 Políticas de Validade e Capacidade

1. **TTL de Pesquisas e Em Alta:** 1 hora (`3_600_000 ms`), acomodando a dinâmica de lançamentos sem chamadas repetitivas de rede;
2. **TTL de Detalhes do Anime:** 24 horas (`86_400_000 ms`), visto que metadados detalhados de títulos são substancialmente estáveis;
3. **Limites de Capacidade LRU:** o datasource mantém até 50 pesquisas e 200 animes detalhados. Ao atingir o limite, a entrada menos recentemente acessada é automaticamente descartada;
4. **Isolamento de Dados:** o `CatalogCacheManager` limpa exclusivamente o cache transitório do catálogo. Registros permanentes da biblioteca (`LibraryEntry`) e preferências do usuário residem em fontes desacopladas e nunca são afetados.

## 13.2 Fluxo Stale-While-Revalidate com Fallback Offline

```mermaid
flowchart TD
    Req([Requisição de Busca ou Detalhes]) --> CheckCache{Cache presente?}
    CheckCache -- Sim: Fresh (<= TTL) --> ReturnFresh([Retorna dado em cache\nisOfflineFallback = false])
    CheckCache -- Sim: Expirado (> TTL) --> FetchNetwork[Consulta API AniList]
    CheckCache -- Não --> FetchNetwork
    FetchNetwork --> NetworkSuccess{Rede respondeu com sucesso?}
    NetworkSuccess -- Sim --> SaveCache[Salva no Cache com novo TTL\nRespeita limites LRU]
    SaveCache --> ReturnNetwork([Retorna dado da rede\nisOfflineFallback = false])
    NetworkSuccess -- Não: Falha de conexão/timeout --> FallbackCheck{Existe dado prévio em cache?}
    FallbackCheck -- Sim --> ReturnFallback([Retorna fallback offline\nisOfflineFallback = true])
    FallbackCheck -- Não --> ReturnFailure([Retorna RepositoryFailure.NetworkError])
```

## 13.3 Diagrama de Classes e Componentes do Cache

```mermaid
classDiagram
    class CatalogCacheLocalDataSource {
        <<interface>>
        +getSearch(key, currentTime) CachedValue~PagedResult~AnimeSummary~~
        +putSearch(key, result, expiresAt, currentTime)
        +getDetails(id, currentTime) CachedValue~AnimeDetails~
        +putDetails(id, details, expiresAt, currentTime)
        +clearAll()
        +clearExpired(currentTime)
    }

    class InMemoryCatalogCacheLocalDataSource {
        -maxSearchEntries: Int = 50
        -maxDetailsEntries: Int = 200
        -searchCache: LinkedHashMap
        -detailsCache: LinkedHashMap
        -mutex: Mutex
    }

    class CatalogCacheManager {
        <<interface>>
        +clearCatalogCache()
    }

    class DefaultCatalogCacheManager {
        -catalogCacheDataSource: CatalogCacheLocalDataSource
    }

    class AniListAnimeRepository {
        -animeApi: AnimeApi
        -catalogCacheDataSource: CatalogCacheLocalDataSource
        -timeProvider: () -> Long
        +searchAnime(query, page, perPage) RepositoryResult
        +getAnimeDetails(id) RepositoryResult
        +getTrendingAnime(page, perPage) RepositoryResult
    }

    CatalogCacheLocalDataSource <|.. InMemoryCatalogCacheLocalDataSource
    CatalogCacheManager <|.. DefaultCatalogCacheManager
    DefaultCatalogCacheManager --> CatalogCacheLocalDataSource
    AniListAnimeRepository --> AnimeApi
    AniListAnimeRepository --> CatalogCacheLocalDataSource
```

---

# 14. Arquitetura de Localização e Tradução

> **Estado:** Implementado (Sprint 15).

A internacionalização e localização do MykytaDu é dividida estritamente em duas frentes independentes:
1. **Localização da Interface (Textos Estáticos e Catálogos):** Suporte nativo em Compose Multiplatform com catálogos em Português (`values/strings.xml`), Inglês (`values-en/strings.xml`) e Espanhol (`values-es/strings.xml`). O idioma da aplicação é gerenciado dinamicamente via `ProvideAppLocale` e delegadores de plataforma (`PlatformLocaleDelegate`), garantindo reatividade instantânea no runtime sem reiniciar a aplicação.
2. **Tradução de Conteúdo Externo Sob Demanda (Sinopses):** O conteúdo dinâmico (sinopses vindas da API da AniList) não altera os contratos remotos nem muta o modelo de domínio `AnimeDetails`. A tradução é disparada expressamente pelo usuário na tela de detalhes, orquestrada por `TranslationRepository` com cache LRU em memória (`TranslationCacheLocalDataSource`) e fallback gracioso que preserva o texto original intacto mesmo em caso de erro de rede.

### Diagrama de Arquitetura de Tradução

```mermaid
flowchart TD
    UI[AnimeDetailsScreen] -->|toggleTranslation| VM[AnimeDetailsViewModel]
    VM -->|translateSynopsis| TR[TranslationRepository]
    TR -->|getTranslation| TC[(TranslationCacheLocalDataSource)]
    TC -.->|Cache Hit| TR
    TR -->|Cache Miss: translate| TA[TranslationApi / KtorTranslationApi]
    TA -->|HTTP GET| RemoteService[Serviço de Tradução Remoto]
    RemoteService --> TA
    TA -->|putTranslation| TC
    TA -.->|Falha de Rede| TR
    TR -->|Sucesso ou Fallback Seguro| VM
    VM -->|AnimeDetailsUiState.Content| UI
```

### 14.1 Segmentação Inteligente de Sinopses (Text Chunking)

A API pública MyMemory impõe um limite estrito de 500 caracteres por requisição (`q`). Para viabilizar a tradução íntegra de sinopses longas (frequentemente superiores a 1.000 caracteres) sem truncamento ou corrupção de formatação, a camada de comunicação incorpora o utilitário `TranslationTextChunker`:

- **Divisão Hierárquica e Semântica:**
  1. Segmenta primeiro por quebras duplas de parágrafo (`\n\n`), preservando a estrutura textual;
  2. Caso o parágrafo exceda o limite seguro de 450 caracteres, divide por quebras de linha simples (`\n`);
  3. Caso a linha ainda exceda o limite, divide nas pontuações de fim de sentença (`[.!?]`);
  4. Caso uma sentença permaneça excessiva, divide em palavras individuais delimitadas por espaços (` `), ou em fatias se uma única palavra ultrapassar o limite.
- **Reconstrução Fiel:** Cada `TextChunk` armazena seu separador posterior original (`trailingSeparator`). As respostas traduzidas são reunidas e concatenadas com seus respectivos separadores, garantindo a reprodução exata dos parágrafos e pontuações originais.
- **Fail-Fast com Interrupção:** Caso qualquer chamada intermediária retorne falha de rede ou erro HTTP (ex: 403, 503), o laço de tradução é imediatamente interrompido, evitando requisições adicionais desnecessárias e acionando o fallback gracioso para a sinopse original.

```mermaid
flowchart LR
    Original["Sinopse Original (> 1000 chars)"] --> Chunker["TranslationTextChunker.splitIntoChunks(max=450)"]
    Chunker --> C1["Chunk 1 + sep"]
    Chunker --> C2["Chunk 2 + sep"]
    Chunker --> CN["Chunk N + sep"]
    C1 --> API["KtorTranslationApi (HTTP GET)"]
    C2 --> API
    CN --> API
    API --> Rebuild["Reconstrução e Concatenação"]
    Rebuild --> Translated["Sinopse Traduzida Completa"]
```

### Provedor de Locale Dinâmico Multiplataforma

```mermaid
classDiagram
    class AppLanguagePreference {
        <<enumeration>>
        SYSTEM
        PT_BR
        EN_US
        ES_ES
        +tag: String
    }

    class PlatformLocaleDelegate {
        <<expect/actual>>
        +applyPlatformLocale(language: AppLanguagePreference)
    }

    class ProvideAppLocale {
        <<composable>>
        +ProvideAppLocale(language: AppLanguagePreference, content: Composable)
    }

    ProvideAppLocale --> PlatformLocaleDelegate : sincroniza locale
    ProvideAppLocale --> AppLanguagePreference : chave de recomposição
```

---

# 15. Preparação para Lançamento e Metadados de Distribuição

> **Estado:** Implementado (Sprint 16).

A versão 1.0.0 do MykytaDu consolida os artefatos de distribuição, diretrizes de privacidade *local-first*, acessibilidade e metadados de empacotamento:

1. **Acessibilidade e Semântica de UI:**
   - Adicionada propriedade semântica explícita (`semantics { selected = ... }`) para componentes de seleção (tema, idioma e filtros), garantindo suporte a leitores de tela e tecnologias assistivas.
   - Navegação por teclado e foco preservados nos modais roláveis (`AppInfoDialog`).

2. **Transparência, Licenças e Atribuição Legal:**
   - O aplicativo adota modelo 100% *local-first*, armazenando dados exclusivamente no dispositivo do usuário quando não autenticado, sem rastreamento ou telemetria intrusiva.
   - Diálogos informativos na tela de configurações (`SettingsScreen`) expõem:
     - **Política de Privacidade Local-First:** Esclarecimento transparente sobre armazenamento local e isolamento de credenciais;
     - **Licenças de Código Aberto:** Reconhecimento das bibliotecas sob licença Apache 2.0 (Compose Multiplatform, Koin, Ktor, Coil, Kotlinx);
     - **Atribuição da API AniList:** Atribuição à API pública GraphQL da AniList como provedora dos metadados de catálogo.

3. **Arquitetura de Empacotamento Multiplataforma:**

```mermaid
flowchart TD
    Source[Código Fonte KMP / composeApp] --> Gradle[Gradle Multiplatform Build]
    Gradle -->|createDistributable| DesktopPkg[Desktop / JVM Binário Nativo]
    Gradle -->|wasmJsBrowserDistribution| WebPkg[Web / WasmJS Produção Estática]
    Gradle -->|assembleDebug / Release| AndroidPkg[Android APK / AAB]
    Gradle -->|compileIosMainKotlinMetadata| IosPkg[iOS Metadata / Framework]
```

---

# 16. Regras de Manutenção

Ao atualizar este documento:

1. Não adicionar uma arquitetura futura como se já estivesse implementada;
2. Marcar explicitamente diagramas conceituais ou propostas;
3. Atualizar diagramas quando uma decisão mudar;
4. Preferir diagramas pequenos e focados;
5. Evitar duplicar informações já explicadas no Documento Mestre;
6. Registrar principalmente relações, fluxos e decisões que se beneficiem de representação visual;
7. Manter nomes próximos aos utilizados no código;
8. Remover diagramas que tenham deixado de representar o sistema.

---

# 17. Fontes do Projeto

Este documento deve ser mantido em conjunto com:

- [`documento-mestre.md`](documento-mestre.md) — especificações e direção estável;
- [`identidade-visual.md`](identidade-visual.md) — direção de UX e Design System;
- [`roadmap.md`](roadmap.md) — planejamento e estado consolidado;
- [`sprints/`](sprints/README.md) — execução, evidências e histórico;
- [`adr/`](adr/README.md) — decisões arquiteturais e consequências;
- código atual do projeto — fonte definitiva do estado real da implementação.

---

> **Princípio do documento**
>
> Modelar o suficiente para reduzir ambiguidades e orientar a implementação, sem transformar a documentação em uma arquitetura imaginária do futuro.


