# Roteiro da apresentação (cerca de 5 minutos)

## 1. O que é o jogo (30 s)

"É um jogo 2D em Java chamado Herói contra o Rei Slime. O herói derrota os slimes, sobe de nível e no nível 4 enfrenta o chefe, o Rei Slime."

## 2. Mostrar jogando (2 min)

1. Abra o `Jogo.jar` (ou `jogar.bat`). Mostre o **menu**.
2. Clique em **Iniciar jogo**. Mostre o movimento com as **setas** e o tiro com **Espaço**.
3. Derrote alguns slimes. Aponte o **placar** (pontos, abates, nível) e os **corações** (vidas).
4. Pegue uma **moeda**: +5 pontos.
5. Encoste num slime de propósito: perde uma vida e o herói **pisca** (fica invencível).
6. Aperte **P** para mostrar a **pausa**, e P de novo para continuar.
7. Aperte **C** para chamar o **Rei Slime** sem esperar o nível 4. Mostre a **barra de vida** e os tiros em leque.
8. Termine com **vitória** ou **derrota** e mostre o botão **Reiniciar**.

## 3. Mostrar o código (2 min)

Abra o `Jogo.java`. Ele está dividido em blocos com títulos em comentário:

| Bloco | O que explicar |
|---|---|
| CONFIGURACOES | Constantes: tamanho da tela, velocidades, nível do chefe |
| `class Objeto` | Tudo na tela é um Objeto com posição, velocidade e tamanho. A colisão usa `Rectangle.intersects` |
| IMAGENS | Os sprites PNG são carregados com `ImageIO.read` |
| TEMPORIZADORES | 3 `Timer`: loop do jogo (16 ms, ~60 FPS), criação de slimes e tiros do chefe |
| LOOP PRINCIPAL | `actionPerformed`: move, verifica colisões e chama `repaint()` |
| COLISOES | Tiro x slime, tiro x chefe, herói x moeda, herói x inimigo |
| DESENHO | `paintComponent` desenha o fundo, os sprites, o placar e as mensagens |
| TECLADO | `KeyListener` guarda quais teclas estão apertadas |

## 4. Fechar (15 s)

"O zip tem o código, o jar e a pasta `sprites` com todas as imagens do jogo."

---

# Perguntas prováveis e respostas

**Por que Java e Swing?**
O Swing já vem com o Java, então não precisa instalar nenhuma biblioteca. Ele tem janela, botão, desenho 2D e teclado.

**Como funciona o loop do jogo?**
Um `javax.swing.Timer` chama `actionPerformed` a cada 16 ms, cerca de 60 vezes por segundo. Em cada chamada o jogo move tudo, verifica colisões e chama `repaint()`, que redesenha a tela pelo `paintComponent`.

**Como é feita a colisão?**
Cada objeto tem uma caixa (`Rectangle`) um pouco menor que a imagem. Se duas caixas se cruzam (`intersects`), houve colisão.

**Como o slime persegue o herói?**
Ele calcula a diferença de posição até o herói (`dx`, `dy`), divide pela distância para ter uma direção de tamanho 1 e anda nessa direção com a velocidade do nível.

**Por que o herói não anda mais rápido na diagonal?**
O vetor de movimento é normalizado com `Math.hypot`, então o tamanho do passo é sempre o mesmo.

**Como funciona a dificuldade?**
A cada 5 abates o nível sobe. O slime fica mais rápido (`1 + nivel * 0.35`, com limite de 3,2) e o `timerSlimes` diminui o intervalo de criação.

**Como o chefe mira?**
Com `Math.atan2` ele calcula o ângulo até o herói e atira 3 bolas: uma nesse ângulo e duas desviadas 0,3 radiano para cada lado.

**Como o herói pisca?**
Depois do dano, `invencivel` recebe 90 quadros (1,5 s). Enquanto for maior que zero, o herói não leva dano e só é desenhado em quadros alternados (`invencivel / 5 % 2 == 0`).

**Como são os estados do jogo?**
Um `enum Estado` com MENU, JOGANDO, PAUSADO, VITORIA e DERROTA. O loop só move as coisas quando o estado é JOGANDO, e o desenho muda conforme o estado.

**Por que o botão não "rouba" o teclado?**
`botao.setFocusable(false)` faz o foco continuar no painel do jogo, então as setas continuam funcionando depois do clique.

**Como as imagens chegam ao jogo?**
`ImageIO.read` lê o PNG. Primeiro o jogo procura a imagem dentro do `Jogo.jar` (`getResource`); se não achar, lê da pasta `sprites/`.

**Por que remover da lista de trás para frente?**
Ao remover o item `i`, os itens seguintes mudam de posição. Percorrendo do fim para o começo, os índices que ainda faltam não mudam.

**O que é a explosão?**
Um círculo laranja que cresce e fica transparente em 20 quadros. Não usa imagem, é desenhado com `fillOval`.
