# VoleiTech - App de Gestao Tatica para Volei

## Sobre o Projeto

App mobile Android nativo para tecnicos e jogadores de volei indoor (6x6). Focado em gestao tatica: posicionamento de atletas, simulacao de rodizio, prancheta tatica e recomendacoes inteligentes baseadas no perfil dos jogadores.

## Stack Tecnologica

- **Linguagem:** Kotlin
- **UI Framework:** Jetpack Compose
- **Desenho/Canvas:** Canvas API nativa (Compose Canvas)
- **Persistencia:** Room Database (offline-first, sem backend)
- **Arquitetura:** MVVM com Clean Architecture
- **DI:** Hilt (Dagger)
- **Navegacao:** Compose Navigation
- **Build:** Gradle com Kotlin DSL
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 35

## Convencoes de Codigo

### Kotlin

- Seguir Kotlin Coding Conventions oficiais
- Usar coroutines e Flow para operacoes assincronas
- Data classes para modelos de dominio
- Sealed classes/interfaces para estados de UI (UiState)
- Extension functions para logica reutilizavel
- Nomeacao em ingles para codigo, comentarios em portugues quando necessario

### Jetpack Compose

- Composables com prefixo maiusculo (PascalCase): `CourtEditor()`, `RotationSimulator()`
- State hoisting: estado gerenciado no ViewModel, composables sao stateless quando possivel
- Previews (`@Preview`) para todos os componentes visuais
- Usar `remember` e `derivedStateOf` para otimizar recomposicoes
- Temas via MaterialTheme com tokens customizados para cores da quadra

### Canvas e Desenho

- Operacoes de canvas encapsuladas em funcoes de extensao de `DrawScope`
- Coordenadas da quadra normalizadas (0f..1f) e convertidas para pixels apenas na renderizacao
- Separar logica de posicionamento (dominio) da logica de desenho (UI)

### Arquitetura de Pacotes

```
app/
  src/main/kotlin/com/voleitech/
    core/           # Utilitarios, extensoes, constantes do volei
    data/           # Room entities, DAOs, repositories
    domain/         # Models, use cases, logica tatica
    ui/
      court/        # Editor de quadra interativo
      rotation/     # Simulador de rodizio
      tactics/      # Prancheta tatica
      roster/       # Gestao de elenco e perfis
      match/        # Modo beira de quadra (jogo)
      theme/        # Tema, cores, tipografia
    di/             # Modulos Hilt
```

### Persistencia (Room)

- Entities com sufixo `Entity`: `PlayerEntity`, `FormationEntity`
- DAOs com sufixo `Dao`: `PlayerDao`, `FormationDao`
- Repositories abstraem o acesso ao Room do dominio
- Migrations explicitas, nunca usar `fallbackToDestructiveMigration`

### Testes

- JUnit 5 para testes unitarios
- Compose Testing para testes de UI
- Logica tatica e de rodizio com cobertura > 80%
- Testes parametrizados para validacao de rotacoes e posicoes

## Dominio de Volei - Glossario

- **Rodizio:** rotacao dos jogadores no sentido horario a cada side-out (6 posicoes: P1-P6)
- **Posicoes em quadra:** P1 (sacador), P2 (ponta direita), P3 (meio de rede direita), P4 (ponta esquerda), P5 (defesa esquerda), P6 (defesa centro)
- **Funcoes:** Levantador, Oposto, Ponteiro (Ponta), Central (Meio), Libero
- **Formacoes:** 5-1 (1 levantador), 6-2 (2 levantadores), 4-2 (2 levantadores fixos)
- **Libero:** jogador especialista em defesa, substitui centrais na zona de defesa, nao pode atacar acima da rede nem sacar (regra internacional)
- **Side-out:** quando a equipe receptora ganha o ponto e conquista o saque

## Modos de Uso

O app possui dois modos distintos de interface:

1. **Modo Planejamento:** interface completa para preparacao pre-jogo, com edicao detalhada de formacoes, esquemas e perfis
2. **Modo Jogo:** interface simplificada para beira de quadra, consulta rapida de rodizio e formacoes, otimizada para uso com uma mao

## Funcionalidades Core

1. **Editor de Quadra Interativo** - arrastar jogadores, definir posicoes, salvar formacoes
2. **Simulador de Rodizio** - visualizacao completa dos 6 pontos com entradas de libero
3. **Prancheta Tatica** - desenhar jogadas com setas, movimentacoes e combinacoes
4. **Perfil de Atletas** - posicao, dominancia, ratings por fundamento (escala numerica)
5. **Recomendacoes Taticas** - sugestoes de formacao/posicionamento baseadas nos perfis dos atletas
6. **Exportacao** - gerar imagem/PDF de formacoes e esquemas taticos
