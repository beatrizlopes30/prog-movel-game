# Herói contra o Rei Slime

Jogo 2D feito em **Java** (Swing) para a Prova Final, Desenvolvimento de um Jogo 2D.

O herói enfrenta os slimes, que são os ajudantes do vilão, e depois luta contra o **Rei Slime**.

## Como jogar

- Atire nos slimes. Eles surgem pelas bordas da tela e perseguem o herói.
- A cada **5 slimes derrotados** o nível sobe, e os slimes ficam mais rápidos e aparecem com mais frequência.
- No **nível 4** chega o vilão, o **Rei Slime**. Ele anda pelo topo da tela, dispara rajadas de 3 tiros e tem uma barra de vida. Acerte **30 tiros** nele para vencer.
- Você tem **3 vidas**. Encostar num slime ou no chefe, ou levar um tiro do chefe, tira uma vida. Depois disso o herói pisca e fica invencível por alguns instantes.
- As moedas dão pontos extras.

| Ação | Pontos |
|---|---|
| Derrotar um slime | +10 |
| Acertar o Rei Slime | +5 |
| Pegar moeda | +5 |
| Vencer o Rei Slime | +100 |

## Controles

| Tecla | Ação |
|---|---|
| Setas | Mover |
| Espaço | Atirar (na direção em que o herói andou por último) |
| P | Pausar / continuar |
| Botão **Iniciar jogo / Reiniciar** ou Enter | Começar ou recomeçar a partida |
| C | Atalho para a apresentação: chama o Rei Slime na hora |

## Como executar

Requisito: **Java 11 ou superior**. Escolha um dos jeitos:

1. **Duplo clique em `Jogo.jar`**: as imagens já vão dentro do arquivo.
2. **Duplo clique em `jogar.bat`** (Windows).
3. Pelo terminal, **dentro da pasta do projeto**:

```bash
java Jogo.java
```

ou compilando antes:

```bash
javac Jogo.java
java Jogo
```

## O que o enunciado pede e onde está

| Enunciado | Como foi atendido |
|---|---|
| Jogo 2D em Python ou Java | Java com Swing, sem nenhuma biblioteca externa |
| Programa pronto e funcionando completamente | Menu, partida, níveis, chefe, vitória, derrota, pausa e reinício |
| Arquivo zip com todos os sprites e imagens | `Jogo2D.zip`: código, `Jogo.jar` e a pasta `sprites/` com as 8 imagens |

## Estrutura

```
Jogo.java          todo o código do jogo (um arquivo só)
Jogo.jar           versão pronta para rodar com duplo clique
jogar.bat          atalho para rodar no Windows
sprites/           imagens: player, enemy, chefe, tiro, tiro_chefe, coin, heart, floor
APRESENTACAO.md    roteiro da apresentação e perguntas prováveis
LEIA-ME.txt        instruções rápidas
Jogo2D.zip         pacote completo para entrega
```

## Tecnologias

- Java
- Swing / AWT (janela, botão, desenho e teclado)
- `javax.swing.Timer` para o loop do jogo (~60 FPS), para criar os slimes e para os tiros do chefe
- `ImageIO` para carregar os sprites PNG
