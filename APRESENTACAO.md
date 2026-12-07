# Roteiro da apresentação (cerca de 5 a 7 minutos)

## 1. O que é o jogo (30 s)

"É um jogo 2D em Java chamado Herói contra o Rei Slime. São 3 mundos e 12 níveis. Em cada mundo o herói derrota slimes de vários tipos e no fim enfrenta um chefe. O último chefe é o vilão, o Rei Slime."

## 2. Mostrar jogando (3 min)

1. Abra o `Jogo.jar` (ou `jogar.bat`). Mostre o **menu**: a legenda de inimigos e de itens, os controles e o recorde.
2. Clique em **Iniciar jogo**. Mostre o **banner** do Mundo 1, o movimento (setas/WASD) e o tiro (**Espaço**).
3. Derrote alguns slimes. Aponte o **placar**, a **barra verde de progresso** do nível, os **números de pontos** que sobem e o **COMBO** no canto.
4. Pegue uma **moeda** e, se aparecer, um **power-up** (tiro triplo, rápido, escudo...).
5. Mostre o **dash** (**Shift**) e a barrinha de recarga embaixo do herói.
6. Aperte **P** para a **pausa** e **P** de novo para continuar.
7. Aperte **C** para chamar o **Slime Gigante** (chefe do Mundo 1). Mostre a **barra de vida**, os tiros em leque e os ajudantes que ele chama. Use uma **bomba** (**B**): clarão, tremida de tela e dano no chefe.
8. Aperte **N** algumas vezes até o Mundo 2 ou 3 para mostrar o **cenário com outra cor** e os slimes **roxo** (atira) e **azul** (aguenta 4 tiros). Aperte **C** de novo para mostrar a **Rainha Gelada** ou o **Rei Slime** e o modo **FÚRIA**.
9. Termine com **vitória** ou **derrota**, mostre a tela final com **NOVO RECORDE** e o botão **Reiniciar**.

## 3. Mostrar o código (2 a 3 min)

Abra o `Jogo.java`. Ele está dividido em blocos com títulos em comentário:

| Bloco | O que explicar |
|---|---|
| CONFIGURACOES | Constantes e os `enum`: `Mundo` (nome, cor do chão, chefe), `TipoSlime` (cor, tamanho, vida, velocidade, pontos) e `TipoItem` |
| OBJETOS DO JOGO | `Objeto` tem posição, velocidade e tamanho. `Slime`, `Chefe` e `Item` **herdam** de `Objeto`. A colisão usa `Rectangle.intersects` |
| SOM | Os sons são ondas geradas no código e tocadas com `Clip` |
| IMAGENS | `ImageIO.read` carrega os PNG; `tingir` cria os slimes coloridos e os chefes a partir do mesmo sprite |
| NIVEIS E MUNDOS | `comecarNivel`, `passarNivel` e `sortearTipo`: quanto maior o nível, mais tipos de slime entram no sorteio |
| LOOP PRINCIPAL | `actionPerformed`: move, cria slimes, verifica colisões e chama `repaint()` |
| SLIMES / CHEFES | Cada tipo se move de um jeito; cada chefe tem o seu padrão de ataque (`leque`, `anel`, espiral, `invocar`) |
| ITENS, MOEDA E BOMBA | Power-ups com tempo, escudo e a bomba que limpa a tela |
| COLISOES | Tiro x slime, tiro x chefe, herói x moeda/item, herói x inimigo |
| RECORDE | Lê e grava o recorde em `recorde.txt` |
| EFEITOS | Partículas das explosões e textos flutuantes |
| DESENHO | `paintComponent` desenha o fundo, os sprites, o HUD, o banner e as mensagens |
| TECLADO | `KeyListener` guarda quais teclas estão apertadas |

## 4. Fechar (15 s)

"O zip tem o código, o jar e a pasta `sprites` com todas as imagens do jogo."

---

# Perguntas prováveis e respostas

**Por que Java e Swing?**
O Swing já vem com o Java, então não precisa instalar nenhuma biblioteca. Ele tem janela, botão, desenho 2D e teclado. O som também vem do próprio Java (`javax.sound.sampled`).

**Como funciona o loop do jogo?**
Um `javax.swing.Timer` chama `actionPerformed` a cada 16 ms, cerca de 60 vezes por segundo. Em cada chamada o jogo move tudo, verifica colisões e chama `repaint()`, que redesenha a tela pelo `paintComponent`.

**Por que só um Timer?**
Tudo que depende de tempo (nascer slimes, ataques do chefe, duração dos power-ups, invencibilidade) é contado em **quadros**. Como o loop só atualiza o jogo quando o estado é JOGANDO, a pausa congela tudo sem precisar parar outros timers.

**Como funcionam os níveis e os mundos?**
O `nivel` vai de 1 a 12. O mundo é `(nivel - 1) / 4`, e o nível é de chefe quando `nivel % 4 == 0`. Nos outros níveis é preciso derrotar `5 + nivel` slimes para passar.

**Como os slimes ficam diferentes?**
O `enum TipoSlime` guarda os dados de cada tipo (cor, tamanho, vida, velocidade, pontos). Em `moverSlimes` o roxo tem um comportamento próprio: se está longe, se aproxima; se está perto, se afasta; senão anda em volta do herói e atira. O amarelo cria 2 mini slimes ao morrer (`matarSlime`).

**Como os slimes coloridos são feitos com uma imagem só?**
O método `tingir` percorre os pixels do sprite. Para cada pixel colorido ele mantém o brilho e troca a cor. Pixels cinzentos (olhos e contorno) ficam como estão.

**Como o slime persegue o herói?**
Ele calcula a diferença de posição até o herói (`dx`, `dy`), divide pela distância para ter uma direção de tamanho 1 e anda nessa direção com a sua velocidade.

**Como os chefes atacam?**
Com `Math.atan2` o chefe calcula o ângulo até o herói. O `leque` atira vários tiros em volta desse ângulo. O `anel` atira tiros espalhados em 360° (`2π / n` entre eles). A espiral dispara dois tiros opostos a cada 4 quadros, girando o ângulo um pouco a cada vez.

**O que é o modo fúria?**
Quando a vida do chefe fica abaixo da metade, `furia` vira `true`: ele se move mais rápido, ataca com menos intervalo e usa ataques mais fortes.

**Como funciona o combo?**
Cada abate soma 1 ao `combo` e reinicia `tempoCombo` (150 quadros). Se o tempo acabar ou o herói levar dano, o combo zera. O multiplicador é `1 + combo / 5`, no máximo 5.

**Como funciona o dash?**
Por 10 quadros o herói anda a 11 pixels por quadro na última direção e fica invencível. Depois precisa esperar 45 quadros (`dashRecarga`) para usar de novo.

**Como o som é feito sem arquivos de áudio?**
A classe `Som` gera uma onda quadrada (ou ruído, para explosões) cuja frequência desliza e o volume diminui, grava as amostras num vetor de bytes e abre isso num `Clip`. Se o computador não tiver som, o jogo continua funcionando mudo.

**Como o recorde é salvo?**
No fim da partida, se os pontos passaram do recorde, o jogo grava o número em `recorde.txt` com `Files.write`. Ao abrir, lê de novo com `Files.readAllBytes`.

**Como o herói pisca?**
Depois do dano, `invencivel` recebe 100 quadros. Enquanto for maior que zero, o herói não leva dano e é desenhado em quadros alternados.

**O que é a tremida de tela?**
`tremor` recebe um valor quando algo forte acontece. No desenho, `g.translate` desloca tudo alguns pixels para um lado aleatório, e o valor vai diminuindo a cada quadro.

**Como são as explosões?**
São várias `Particula`s que saem do centro em direções aleatórias, vão freando (multiplicadas por 0,93) e ficando transparentes até sumir.

**Como são os estados do jogo?**
Um `enum Estado` com MENU, JOGANDO, PAUSADO, VITORIA e DERROTA. O loop só move as coisas quando o estado é JOGANDO, e o desenho muda conforme o estado.

**Por que o botão não "rouba" o teclado?**
`botao.setFocusable(false)` faz o foco continuar no painel do jogo, então as teclas continuam funcionando depois do clique.

**Como as imagens chegam ao jogo?**
`ImageIO.read` lê o PNG. Primeiro o jogo procura a imagem dentro do `Jogo.jar` (`getResource`); se não achar, lê da pasta `sprites/`.

**Por que remover da lista de trás para frente?**
Ao remover o item `i`, os itens seguintes mudam de posição. Percorrendo do fim para o começo, os índices que ainda faltam não mudam. Na bomba o jogo percorre uma **cópia** da lista, porque `matarSlime` altera a lista original.
