# Herói contra o Rei Slime

Jogo 2D de ação feito em **Java (Swing)**, sem nenhuma biblioteca externa, para a Prova Final da disciplina: Desenvolvimento de um Jogo 2D.

O herói atravessa **3 mundos** e **12 níveis** cheios de slimes, enfrenta um **chefe** no fim de cada mundo e, no Castelo do Rei, luta contra o vilão: o **Rei Slime**.

![Menu do jogo](capturas/menu.png)

---

## Sumário

- [Como executar](#como-executar)
- [Controles](#controles)
- [Mundos e chefes](#mundos-e-chefes)
- [Inimigos](#inimigos)
- [Itens](#itens)
- [Pontuação, combo e recorde](#pontuação-combo-e-recorde)
- [Capturas de tela](#capturas-de-tela)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Como o código funciona](#como-o-código-funciona)
- [Novidades da versão 2.0](#novidades-da-versão-20)

---

## Como executar

Requisito: **Java 11 ou superior**.

| Jeito | Como |
|---|---|
| Mais fácil | Duplo clique em **`Jogo.jar`** (as imagens já estão dentro dele) |
| Windows | Duplo clique em **`jogar.bat`** |
| Terminal | Dentro da pasta do projeto: `java Jogo.java` |
| Compilando | `javac Jogo.java` e depois `java Jogo` |

Depois de abrir, clique em **Iniciar jogo** ou aperte **Enter**.

---

## Controles

| Tecla | Ação |
|---|---|
| Setas ou **WASD** | Mover |
| **Espaço** | Atirar (na direção em que o herói andou por último) |
| **Shift** | Dash: corrida rápida em que o herói fica invencível |
| **B** | Soltar uma bomba |
| **P** | Pausar / continuar |
| **M** | Ligar / desligar o som |
| **Enter** ou botão **Iniciar / Reiniciar** | Começar ou recomeçar a partida |

**Atalhos para a apresentação**

| Tecla | Ação |
|---|---|
| **C** | Vai direto para o chefe do mundo atual |
| **N** | Pula para o próximo nível |

---

## Mundos e chefes

Cada mundo tem **3 níveis de slimes** e termina com um **chefe**. Para passar de nível é preciso derrotar `5 + nível` slimes. A barra verde no topo da tela mostra quanto falta.

| Mundo | Níveis | Chefe | Vida | Como ataca |
|---|---|---|---|---|
| 1. Campo Verde | 1 a 4 | Slime Gigante | 25 | Leque de tiros mirados no herói e chama slimes verdes |
| 2. Caverna Gelada | 5 a 8 | Rainha Gelada | 40 | Anéis de tiros para todos os lados, leques de 5 tiros e slimes azuis |
| 3. Castelo do Rei | 9 a 12 | **Rei Slime** | 60 | Leque, espiral giratória, ajudantes e anéis |

- **Fúria:** com menos da metade da vida o chefe ganha uma aura vermelha, se move mais rápido e ataca mais forte.
- **Prêmio:** vencer um chefe dá **+1 vida** e **+1 bomba**.
- **Vitória:** derrotar o Rei Slime vence o jogo.

---

## Inimigos

| Slime | Comportamento | Vida | Pontos | Aparece no |
|---|---|---|---|---|
| Verde | Persegue o herói | 1 | 10 | nível 1 |
| Vermelho | Pequeno e muito rápido | 1 | 15 | nível 2 |
| Amarelo | Ao morrer se divide em 2 mini slimes | 2 | 20 | nível 3 |
| Azul | Grandão e lento, aguenta 4 tiros | 4 | 30 | nível 5 |
| Roxo | Mantém distância, anda em volta do herói e atira | 2 | 25 | nível 6 |

A cada nível os slimes ficam mais rápidos e aparecem com mais frequência. Slimes com mais de 1 de vida mostram uma barrinha de vida quando são atingidos.

Encostar num slime, no chefe ou levar um tiro tira **1 vida**. Depois disso o herói pisca e fica invencível por alguns instantes. Você começa com **3 vidas** e pode chegar a **5**.

---

## Itens

Slimes derrotados às vezes deixam cair um item. O slime azul deixa com mais frequência. O item pisca e some depois de 8 segundos.

| Item | Efeito |
|---|---|
| **3** Triplo | Atira 3 tiros em leque por 10 s |
| **R** Rápido | Atira 2x mais rápido por 10 s |
| **E** Escudo | Bloqueia o próximo dano |
| ❤ Vida | +1 vida (se já tiver 5, vale 50 pontos) |
| **B** Bomba | +1 bomba (máximo 5) |

A **bomba** destrói todos os slimes e tiros inimigos da tela e tira 5 de vida do chefe. O jogo começa com 1 bomba.

---

## Pontuação, combo e recorde

| Ação | Pontos |
|---|---|
| Derrotar um slime | 5 a 30, conforme o tipo, × combo |
| Pegar uma moeda | 5 × combo |
| Acertar um chefe | +5 por tiro |
| Vencer um chefe | +100 (mundo 1), +200 (mundo 2), +300 (mundo 3) |

**Combo:** derrotar slimes seguidos, sem passar mais de 2,5 s entre um abate e outro, multiplica os pontos: **x2** com 5 abates, **x3** com 10, até **x5**. Levar dano zera o combo.

**Recorde:** a maior pontuação fica salva no arquivo `recorde.txt`, na pasta do jogo, e aparece no menu e durante a partida.

---

## Capturas de tela

| | |
|---|---|
| ![Campo Verde](capturas/campo-verde.png) | ![Inimigos e itens](capturas/inimigos-e-itens.png) |
| **Mundo 1: Campo Verde** | **Tipos de slime e itens** (com escudo e combo ativos) |
| ![Rainha Gelada](capturas/rainha-gelada.png) | ![Rei Slime em fúria](capturas/rei-slime-furia.png) |
| **Chefe do Mundo 2: Rainha Gelada** | **Rei Slime em modo fúria** |

![Tela de vitória](capturas/vitoria.png)

---

## Estrutura do projeto

```
Jogo.java          todo o código do jogo (um arquivo só)
Jogo.jar           versão pronta para rodar com duplo clique
jogar.bat          atalho para rodar no Windows
sprites/           as 8 imagens do jogo: player, enemy, chefe, tiro, tiro_chefe, coin, heart, floor
capturas/          capturas de tela usadas neste README
APRESENTACAO.md    roteiro da apresentação e perguntas prováveis
LEIA-ME.txt        instruções rápidas
Jogo2D.zip         pacote completo para entrega
```

### O que o enunciado pede e onde está

| Enunciado | Como foi atendido |
|---|---|
| Jogo 2D em Python ou Java | Java com Swing, sem nenhuma biblioteca externa |
| Programa pronto e funcionando completamente | Menu, 12 níveis, 3 chefes, power-ups, pausa, vitória, derrota, recorde e reinício |
| Arquivo zip com todos os sprites e imagens | `Jogo2D.zip`: código, `Jogo.jar` e a pasta `sprites/` com as 8 imagens |

---

## Como o código funciona

O `Jogo.java` é dividido em blocos com títulos em comentário (`// ===== NOME =====`):

| Bloco | O que faz |
|---|---|
| CONFIGURACOES | Constantes e os `enum` `Mundo`, `TipoSlime` e `TipoItem`, que guardam os dados de cada mundo, slime e item |
| OBJETOS DO JOGO | `Objeto` (posição, velocidade, tamanho e colisão). `Slime`, `Chefe` e `Item` **herdam** de `Objeto` |
| SOM | Classe `Som`: gera ondas sonoras no código e toca com `Clip` |
| IMAGENS | Carrega os PNG com `ImageIO`. O método `tingir` cria os slimes coloridos, os chefes e os cenários a partir dos mesmos sprites |
| NIVEIS E MUNDOS | `comecarNivel`, `passarNivel` e `sortearTipo` |
| LOOP PRINCIPAL | `actionPerformed`: move tudo, verifica colisões e chama `repaint()` |
| SLIMES / CHEFES | Movimento de cada tipo e os padrões de ataque (`leque`, `anel`, espiral, `invocar`) |
| ITENS, MOEDA E BOMBA | Power-ups, escudo e bomba |
| COLISOES | Tiro × slime, tiro × chefe, herói × item, herói × inimigo |
| RECORDE | Lê e grava o `recorde.txt` |
| EFEITOS | Partículas das explosões e textos flutuantes |
| DESENHO | `paintComponent`: fundo, sprites, HUD, avisos e telas de menu/pausa/fim |
| TECLADO | `KeyListener` guarda quais teclas estão apertadas |

**Um único `Timer`** chama o loop a cada 16 ms (~60 quadros por segundo). Os outros tempos (nascer slimes, ataques do chefe, duração dos power-ups, invencibilidade) são contados em **quadros**. Por isso a pausa congela tudo automaticamente.

### Tecnologias

- Java 11+
- Swing / AWT: janela, botão, desenho 2D e teclado
- `javax.swing.Timer`: loop do jogo
- `ImageIO`: leitura dos sprites PNG
- `javax.sound.sampled`: efeitos sonoros gerados pelo código, sem arquivos de áudio
- `java.nio.file.Files`: gravação do recorde

---

## Novidades da versão 2.0

Comparado com a primeira versão (4 níveis, 1 tipo de slime e 1 chefe):

- **12 níveis em 3 mundos**, cada um com cenário e chefe próprios.
- **3 chefes** com ataques diferentes e **modo fúria**.
- **5 tipos de slime** com comportamentos diferentes.
- **Power-ups**: tiro triplo, tiro rápido, escudo, vida e bomba.
- **Dash**, **bomba**, **combo** e **recorde salvo**.
- **Efeitos visuais**: partículas, tremida de tela, clarão, pontos flutuantes, sombras e slimes que balançam.
- **Sons** gerados pelo próprio código.
- Tela maior (800×600), menu com legenda, avisos de nível e tela final com estatísticas.
- Código organizado com **herança** (`Slime`, `Chefe` e `Item` herdam de `Objeto`) e **enums** para os dados do jogo.
