# Pokédex (Naotendo) — Kotlin + Jetpack Compose + MVVM

App da Lista 6 de Programação para Dispositivos Mobile, usando a **PokéAPI**.

## Como rodar
1. Abra a pasta `Polkedex` no **Android Studio** (Koala ou mais novo) e aguarde o Gradle sync.
2. Rode em um emulador/aparelho (minSdk 24). Precisa de internet.

## Requisitos da lista
| Requisito | Onde |
|---|---|
| Tela inicial listando pokémons (grade **e** lista) | `ui/home/HomeScreen.kt` — botão no topo alterna o layout |
| Pesquisa por nome ou ID | `HomeViewModel` (debounce 400 ms) + `PokemonRepository.search` |
| Detalhes do pokémon | `ui/detail/DetailScreen.kt` |
| API PokéAPI | `data/remote/PokeApiService.kt` (Retrofit) |
| Arquitetura MVVM | `ui/*ViewModel` (StateFlow) → `data/repository` → `data/remote` |
| Cores seguindo o tipo principal | `ui/theme/TypeColors.kt` |
| **Desafio 1:** cores via ENUM com construtor | `domain/model/PokemonType.kt` |
| **Desafio 2:** evoluções e involuções | `EvolutionChain` + `ui/detail/EvolutionSection.kt` |

## Estrutura
```
data/      remote (Retrofit + DTOs), mapper (DTO -> domínio), repository, ServiceLocator
domain/    modelos puros (Pokemon, PokemonDetail, PokemonType enum, EvolutionChain...)
ui/        home, detail (Screen + ViewModel + UiState), components, theme
navigation/ NavHost (home -> detail/{id}, evoluções navegam para outro detail)
```

## Detalhes de lógica
- **Paginação infinita**: 24 por página; cada item busca seus tipos em paralelo (`async/awaitAll`).
- **Busca**: número = busca por ID; texto = filtra o índice de nomes (carregado 1x) e traz até 30 resultados.
  `collectLatest` cancela a busca anterior quando o usuário continua digitando.
- **Detalhes**: `pokemon/{id}` + `pokemon-species` (descrição) + `evolution-chain`. Se espécie/evolução falharem, a tela ainda abre.
- **Evolução**: a árvore da API vira estágios (BFS). Ramificações (Eevee) ficam empilhadas; tocar numa forma abre os detalhes dela.
- Estados de loading (skeleton), erro (com retry) e vazio tratados em todas as telas.

## Visual
Cabeçalho em degradê com pokébola vetorial girando, cards com degradê/borda do tipo, animações de entrada
e "mola" no toque, herói flutuando no detalhe, barras de status animadas, header que ganha cor ao rolar.
Fonte padrão do sistema; para usar a Poppins do protótipo, adicione os .ttf em `res/font` e crie um `FontFamily`.
