# VoleiTech - Spec de Design

**Data:** 2026-03-26
**Status:** Aprovado
**Plataforma:** Android nativo (Kotlin + Jetpack Compose)

---

## 1. Visao Geral

App mobile Android para tecnicos e jogadores de volei indoor (6x6), cobrindo desde amadores ate profissionais. O app oferece ferramentas de gestao tatica: editor de quadra interativo, simulador de rodizio com posicoes de ataque e defesa, prancheta tatica, recomendacoes inteligentes baseadas no perfil dos atletas e geracao de papeleta.

### Publico-alvo

- Tecnicos e treinadores profissionais, semi-profissionais e amadores
- Tecnicos de categorias de base e universitarias
- Jogadores que estudam tatica por conta propria

### Principios de Design

- Intuitivo para o amador, com profundidade para o profissional
- 100% offline, sem necessidade de conta ou internet
- Dois modos de interface: planejamento completo e consulta rapida em beira de quadra
- Exportacao via imagem/PDF para compartilhamento

---

## 2. Stack Tecnologica

| Camada | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| UI | Jetpack Compose |
| Canvas/Desenho | Compose Canvas API |
| Persistencia | Room Database |
| Arquitetura | MVVM + Clean Architecture |
| DI | Hilt (Dagger) |
| Navegacao | Compose Navigation |
| Build | Gradle (Kotlin DSL) |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 |

### Justificativa

O core do app e manipulacao visual intensiva (drag-and-drop, canvas de desenho, animacoes de rodizio). Desenvolvimento nativo com Canvas API oferece a melhor performance e controle para essas operacoes. Android primeiro por ser a plataforma dominante no publico-alvo brasileiro. Kotlin Multiplatform (KMP) e uma opcao de migracao futura para iOS sem reescrita total.

---

## 3. Arquitetura

### Camadas

```
UI (Compose) --> ViewModel --> Use Cases --> Repository --> Room DB
```

- **UI Layer:** Composables stateless + ViewModels expondo StateFlow<UiState>
- **Domain Layer:** Use cases para logica tatica (calcular rodizio, gerar recomendacoes, validar posicoes)
- **Data Layer:** Room como unica fonte de verdade, repositories como abstracao

### Estrutura de Pacotes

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
      lineup/       # Geracao de papeleta
      theme/        # Tema, cores, tipografia
    di/             # Modulos Hilt
```

---

## 4. Modelo de Dados

### Entidades

```
Team
  |-- id: Long (PK)
  |-- name: String
  |-- createdAt: Long (timestamp)

Player
  |-- id: Long (PK)
  |-- teamId: Long (FK -> Team)
  |-- name: String
  |-- number: Int
  |-- photo: String? (URI local, opcional)
  |-- position: PlayerPosition (enum: SETTER, OPPOSITE, OUTSIDE_HITTER, MIDDLE_BLOCKER, LIBERO)
  |-- dominance: Dominance (enum: LEFT, RIGHT)
  |-- attackRating: Int (1-10)
  |-- blockRating: Int (1-10)
  |-- receptionRating: Int (1-10)
  |-- serveRating: Int (1-10)
  |-- defenseRating: Int (1-10)
  |-- settingRating: Int (1-10)
  |-- isCaptain: Boolean

Formation
  |-- id: Long (PK)
  |-- teamId: Long (FK -> Team)
  |-- name: String
  |-- type: FormationType (enum: FIVE_ONE, SIX_TWO, FOUR_TWO)
  |-- isDefault: Boolean
  |-- createdAt: Long (timestamp)

FormationSlot
  |-- id: Long (PK)
  |-- formationId: Long (FK -> Formation)
  |-- rotationPosition: RotationPosition (enum: P1, P2, P3, P4, P5, P6)
  |-- playerId: Long (FK -> Player)

FormationPositioning
  |-- id: Long (PK)
  |-- formationId: Long (FK -> Formation)
  |-- rotationPoint: Int (1-6)
  |-- phase: GamePhase (enum: BASE, ATTACK, DEFENSE)
  |-- playerId: Long (FK -> Player)
  |-- posX: Float (0f..1f normalizado)
  |-- posY: Float (0f..1f normalizado)

TacticBoard
  |-- id: Long (PK)
  |-- teamId: Long (FK -> Team)
  |-- name: String
  |-- description: String?
  |-- createdAt: Long (timestamp)

TacticElement
  |-- id: Long (PK)
  |-- boardId: Long (FK -> TacticBoard)
  |-- type: ElementType (enum: PLAYER, ARROW, CURVED_ARROW, DASHED_LINE, ZONE, TEXT)
  |-- posX: Float
  |-- posY: Float
  |-- endX: Float? (para setas)
  |-- endY: Float? (para setas)
  |-- color: Int
  |-- properties: String (JSON para dados extras)
  |-- zOrder: Int
```

### Relacoes

- Team 1:N Player
- Team 1:N Formation
- Team 1:N TacticBoard
- Formation 1:6 FormationSlot (exatamente 6 posicoes)
- Formation 1:N FormationPositioning (6 pontos x 3 fases = ate 108 posicoes por formacao, considerando 6 jogadores)
- TacticBoard 1:N TacticElement

### Pontos-chave

- Coordenadas da quadra normalizadas (0f..1f) em `FormationPositioning` e `TacticElement`, convertidas para pixels apenas na renderizacao
- `FormationPositioning` armazena a posicao exata de cada jogador em cada ponto do rodizio e cada fase (base, ataque, defesa), permitindo ao tecnico personalizar todas as movimentacoes
- `TacticElement.properties` usa JSON para flexibilidade (espessura de linha, tamanho de texto, etc.) sem necessidade de colunas extras

---

## 5. Funcionalidades

### 5.1 Editor de Quadra Interativo

- Renderizacao da quadra em Canvas: linhas de quadra, zona de ataque (3m), rede, zonas P1-P6 demarcadas
- 6 tokens de jogadores com numero, iniciais do nome e cor por funcao
- Drag-and-drop para posicionar jogadores
- Snap-to-position: ao soltar perto de uma zona, o jogador encaixa na posicao
- Validacao visual: alerta se dois jogadores ocupam a mesma posicao
- Salvar/carregar formacoes com nome customizado
- Opcao de visao espelhada da quadra adversaria para contexto tatico

### 5.2 Simulador de Rodizio

Para cada um dos 6 pontos do rodizio, exibir 3 estados:

1. **Posicao base (legal):** posicoes oficiais P1-P6 no momento do saque, para nao cometer falta de posicao
2. **Posicao de recepcao/ataque:** deslocamento apos o saque adversario (movimentacao de side-out)
3. **Posicao de defesa:** organizacao quando o time esta sacando e o adversario ataca

Navegacao:
- Botoes "Proximo rodizio" / "Rodizio anterior" para navegar os 6 pontos
- Dentro de cada ponto, alternar entre os 3 estados (Base > Ataque > Defesa)
- Animacao suave (~300ms) dos jogadores trocando de posicao, com setas de deslocamento
- Entrada automatica do libero: substitui o central quando este vai para a zona de defesa
- Indicador visual de ponto ativo (ex: "Ponto 3/6 - Ataque")
- Visao geral: tela com os 6 rodizios em miniatura lado a lado

### 5.3 Prancheta Tatica

- Canvas de desenho livre sobreposto a quadra
- Ferramentas:
  - Seta reta (movimentacao de jogador)
  - Seta curva (trajetoria de bola, deslocamentos nao lineares)
  - Linha tracejada (deslocamento sem bola)
  - Circulo/zona (area de responsabilidade)
  - Texto (anotacoes)
- Paleta de cores para diferenciar jogadores/funcoes
- Sistema de layers: quadra base (fixa) + jogadores (arrastavel) + desenhos (editavel)
- Undo/redo com historico de acoes
- Templates de jogadas comuns pre-carregados (ataque de meio, pipe, combinacoes de ponta)

### 5.4 Perfil de Atletas

- Cadastro: nome, numero, foto (opcional da galeria), posicao, dominancia (destro/canhoto)
- Ratings por fundamento (escala 1-10): ataque, bloqueio, recepcao, saque, defesa, levantamento
- Grafico radar para visualizacao rapida do perfil do atleta
- Marcacao de capitao
- Lista de elenco com filtro por posicao/funcao

### 5.5 Motor de Recomendacao Tatica

Sistema baseado em regras que analisa os ratings dos jogadores do elenco:

**Sugestao de formacao:**
- Se ha 1 levantador com rating >= 7 e os demais < 5, recomenda 5-1
- Se ha 2 levantadores com ratings >= 6, avalia se 6-2 distribui melhor a forca de ataque
- Considera a forca do banco e versatilidade dos jogadores

**Posicionamento de jogadores:**
- Ponteiro com melhor recepcao como passador principal (posicoes P1/P5)
- Ponteiro com melhor ataque na posicao de maior volume de bolas
- Central com melhor bloqueio posicionado para enfrentar o principal atacante adversario

**Analise de vulnerabilidade:**
- Identifica os pontos do rodizio onde a combinacao de jogadores em defesa e mais fraca
- Sugere ajustes compensatorios (ex: trocar a ordem dos centrais para equilibrar os pontos)

**Apresentacao:**
- Recomendacoes aparecem como sugestoes descartaveis com justificativa
- O tecnico sempre tem a decisao final
- Botao "Aplicar sugestao" para aceitar e "Ignorar" para descartar

### 5.6 Modo Jogo (Beira de Quadra)

- Interface simplificada com fontes grandes e alto contraste
- Mostra rodizio atual com os 3 estados (base, ataque, defesa)
- Navegacao por swipe horizontal entre pontos do rodizio ou botao grande
- Consulta rapida de formacoes salvas
- Sem edicao complexa -- apenas visualizacao e navegacao
- Orientacao em retrato, otimizado para uso com uma mao
- Tela sempre ligada (keep screen on) enquanto no modo jogo

### 5.7 Geracao de Papeleta

- Gera a ficha de formacao inicial (lineup sheet) no formato padrao CBV/FIVB
- Dados preenchidos automaticamente a partir da formacao salva:
  - Jogadores titulares nas posicoes P1-P6
  - Libero(s)
  - Jogadores no banco
  - Capitao
  - Formacao inicial
- Fluxo: selecionar formacao > "Gerar papeleta" > revisar dados > exportar
- Exportacao como imagem PNG ou PDF
- Compartilhamento via intent Android (WhatsApp, email, etc.)

### 5.8 Exportacao

- Captura do Canvas como imagem PNG (formacao, rodizio, prancheta)
- Geracao de PDF com relatorio completo de formacao (6 rodizios x 3 fases + elenco)
- Exportacao de papeleta como PNG ou PDF
- Compartilhamento via intent nativo do Android

---

## 6. Navegacao e Estrutura de Telas

### Bottom Navigation (4 abas)

```
[Elenco]  [Formacoes]  [Prancheta]  [Jogo]
```

### Fluxos

- **Elenco:** Lista de times > Selecionar time > Lista de jogadores > Editar jogador (ratings + grafico radar)
- **Formacoes:** Lista de formacoes > Selecionar formacao > Editor de quadra > Simulador de rodizio (6 pontos x 3 estados)
- **Formacoes (nova):** Lista de formacoes > Nova formacao > Selecionar time > Editor de quadra
- **Formacoes > Papeleta:** Selecionar formacao > Gerar papeleta > Revisar > Exportar
- **Formacoes > Recomendacao:** Selecionar time > Gerar recomendacao > Revisar sugestao > Aplicar ou ignorar
- **Prancheta:** Lista de pranchetas > Selecionar prancheta > Canvas tatico
- **Jogo:** Selecionar formacao > Modo simplificado (swipe entre rodizios e fases)

---

## 7. Identidade Visual

- **Cores primarias:** azul da quadra de volei como cor principal, laranja/amarelo das linhas como cor de destaque
- **Tema padrao:** escuro (reduz brilho em ginasios, melhor visibilidade em beira de quadra)
- **Tema alternativo:** claro, disponivel nas configuracoes
- **Tokens de jogadores:** coloridos por funcao, consistentes em todo o app:
  - Levantador: amarelo
  - Oposto: vermelho
  - Ponteiro: azul
  - Central: verde
  - Libero: laranja
- **Tipografia:** sans-serif com boa legibilidade em tamanhos pequenos (numeros dos jogadores nos tokens)
- **Modo jogo:** fontes 30-50% maiores que o modo planejamento, botoes com area de toque ampliada (min 48dp)

---

## 8. Primeira Experiencia (Onboarding)

1. Tela de boas-vindas com breve descricao do app
2. Criar primeiro time (nome)
3. Cadastrar jogadores (minimo 6 para uma formacao, sugestao de cadastrar 12-14)
4. Preencher ratings basicos por fundamento
5. App sugere primeira formacao com base nos ratings
6. Tecnico ajusta posicionamento no editor de quadra e salva
7. Acesso ao app completo

O onboarding pode ser pulado e retomado depois. O app e funcional mesmo sem completar todos os passos (ex: pode criar formacao sem ratings, mas sem recomendacoes).

---

## 9. Restricoes e Decisoes

- **Offline-only:** sem backend, sem autenticacao, sem sincronizacao na nuvem. Toda persistencia via Room local.
- **Android-only (v1):** sem iOS inicialmente. Kotlin Multiplatform como caminho futuro.
- **Sem estatisticas de jogo:** o app nao coleta dados em tempo real durante partidas (ex: contagem de ataques, erros). O foco e planejamento tatico, nao scout.
- **Sem funcionalidade de adversario:** o app gerencia apenas o time do tecnico, sem modelagem do time adversario (pode ser considerado em versao futura).
- **Recomendacoes baseadas em regras:** o motor de recomendacao usa heuristicas definidas, nao machine learning. Suficiente para v1 e mais previsivel.
- **Exportacao somente imagem/PDF:** sem formato proprietario de importacao/exportacao entre dispositivos na v1.
