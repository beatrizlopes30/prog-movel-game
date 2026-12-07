import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Random;

/**
 * HEROI CONTRA O REI SLIME - jogo 2D em Java Swing (Prova Final).
 *
 * O jogo tem 3 MUNDOS. Cada mundo tem 3 niveis de slimes e termina com um CHEFE (12 niveis no total).
 *   Mundo 1: Campo Verde    -> chefe Slime Gigante
 *   Mundo 2: Caverna Gelada -> chefe Rainha Gelada
 *   Mundo 3: Castelo do Rei -> chefe final, o Rei Slime
 *
 * Existem 6 tipos de slime, 5 power-ups, dash, bombas, sistema de combo, sons e recorde salvo em arquivo.
 *
 * Controles: setas/WASD movem, ESPACO atira, SHIFT da um dash, B solta bomba, P pausa, M liga/desliga o som,
 * botao "Iniciar/Reiniciar" (ou ENTER) comeca o jogo.
 * Atalhos para a apresentacao: C chama o chefe do mundo atual, N pula para o proximo nivel.
 */
public class Jogo extends JPanel implements ActionListener, KeyListener {

    // ===================== CONFIGURACOES =====================
    static final int LARGURA = 800, ALTURA = 600;   // tamanho da tela do jogo
    static final int TAM = 32;                      // tamanho do heroi na tela
    static final double VEL_HEROI = 4, VEL_DASH = 11, VEL_TIRO = 9;
    static final int VIDAS_INICIAIS = 3, VIDAS_MAX = 5, BOMBAS_MAX = 5;
    static final int NIVEIS_POR_MUNDO = 4;          // 3 niveis de slimes + 1 nivel de chefe
    static final int TOTAL_NIVEIS = NIVEIS_POR_MUNDO * 3;
    static final int DURACAO_PODER = 600;           // power-ups temporarios duram 600 quadros (10 s)
    static final String ARQUIVO_RECORDE = "recorde.txt";

    enum Estado { MENU, JOGANDO, PAUSADO, VITORIA, DERROTA }

    /** Os 3 mundos. Cada um tem a sua cor de chao e o seu chefe. */
    enum Mundo {
        //        nome              cor do chao (null = original)  chefe            cor do chefe (null = original)  vida tamanho
        CAMPO  ("Campo Verde",    new Color(150, 230, 110),      "Slime Gigante", new Color(110, 235, 90),         25,  96),
        CAVERNA("Caverna Gelada", new Color(130, 170, 255),      "Rainha Gelada", new Color(140, 215, 255),        40, 104),
        CASTELO("Castelo do Rei", null,                          "Rei Slime",     null,                            60, 120);

        final String nome, nomeChefe;
        final Color corChao, corChefe;
        final int vidaChefe, tamanhoChefe;

        Mundo(String nome, Color corChao, String nomeChefe, Color corChefe, int vidaChefe, int tamanhoChefe) {
            this.nome = nome; this.corChao = corChao; this.nomeChefe = nomeChefe;
            this.corChefe = corChefe; this.vidaChefe = vidaChefe; this.tamanhoChefe = tamanhoChefe;
        }
    }

    /** Os tipos de slime. A imagem de cada um e o sprite do slime pintado com a sua cor. */
    enum TipoSlime {
        //        nome        cor (null = original)       tam vida  vel  pontos  descricao
        VERDE   ("Verde",    null,                       32,  1, 1.2, 10, "comum, persegue o heroi"),
        VERMELHO("Vermelho", new Color(255,  70,  70),   28,  1, 2.3, 15, "pequeno e muito rapido"),
        AZUL    ("Azul",     new Color( 70, 130, 255),   46,  4, 0.8, 30, "grandao, aguenta 4 tiros"),
        ROXO    ("Roxo",     new Color(190,  80, 255),   32,  2, 1.0, 25, "fica longe e atira"),
        AMARELO ("Amarelo",  new Color(255, 210,  50),   38,  2, 1.1, 20, "divide em 2 ao morrer"),
        MINI    ("Mini",     new Color(255, 240, 150),   20,  1, 2.0,  5, "filhote do amarelo");

        final String nome, descricao;
        final Color cor;
        final int tamanho, vida, pontos;
        final double velocidade;

        TipoSlime(String nome, Color cor, int tamanho, int vida, double velocidade, int pontos, String descricao) {
            this.nome = nome; this.cor = cor; this.tamanho = tamanho; this.vida = vida;
            this.velocidade = velocidade; this.pontos = pontos; this.descricao = descricao;
        }

        Color corParticula() { return cor != null ? cor : new Color(90, 220, 90); }
    }

    /** Os power-ups que os slimes podem deixar cair. */
    enum TipoItem {
        TRIPLO("3", "Triplo", new Color(255, 150,  40), "3 tiros por 10 s"),
        RAPIDO("R", "Rapido", new Color( 60, 220, 255), "tiro 2x mais rapido"),
        ESCUDO("E", "Escudo", new Color( 90, 130, 255), "bloqueia 1 dano"),
        VIDA  ("+", "Vida",   new Color(255,  90, 140), "+1 coracao"),
        BOMBA ("B", "Bomba",  new Color(230,  50,  50), "+1 bomba (tecla B)");

        final String letra, nome, descricao;
        final Color cor;

        TipoItem(String letra, String nome, Color cor, String descricao) {
            this.letra = letra; this.nome = nome; this.cor = cor; this.descricao = descricao;
        }
    }

    // ===================== OBJETOS DO JOGO =====================
    /** Tudo que se move na tela (heroi, tiro, moeda...) e um Objeto. Slime, Chefe e Item herdam dele. */
    static class Objeto {
        double x, y;      // posicao (canto superior esquerdo)
        double vx, vy;    // velocidade (usada pelos tiros)
        int tamanho;

        Objeto(double x, double y, int tamanho) { this.x = x; this.y = y; this.tamanho = tamanho; }

        /** Retangulo de colisao, um pouco menor que a imagem para a colisao ficar justa. */
        Rectangle caixa() {
            int margem = tamanho / 6;
            return new Rectangle((int) x + margem, (int) y + margem, tamanho - 2 * margem, tamanho - 2 * margem);
        }

        boolean colide(Objeto outro) { return caixa().intersects(outro.caixa()); }

        boolean foraDaTela() { return x < -tamanho || x > LARGURA || y < -tamanho || y > ALTURA; }

        double centroX() { return x + tamanho / 2.0; }
        double centroY() { return y + tamanho / 2.0; }
    }

    static class Slime extends Objeto {
        final TipoSlime tipo;
        int vida;
        int flash;        // quadros piscando depois de levar um tiro
        int idade;        // quadros desde que nasceu
        int recargaTiro;  // so o slime roxo atira

        Slime(TipoSlime tipo, double x, double y, int recargaTiro) {
            super(x, y, tipo.tamanho);
            this.tipo = tipo;
            this.vida = tipo.vida;
            this.recargaTiro = recargaTiro;
        }
    }

    static class Chefe extends Objeto {
        final Mundo mundo;
        int vida, flash;
        int recarga = 90;        // quadros ate o proximo ataque
        int ataques;             // quantos ataques ja fez (para alternar os padroes)
        int espiral;             // tiros restantes do ataque em espiral
        double fase, anguloEspiral;
        boolean furia;           // com menos da metade da vida o chefe fica furioso

        Chefe(Mundo mundo) {
            super((LARGURA - mundo.tamanhoChefe) / 2.0, -mundo.tamanhoChefe, mundo.tamanhoChefe);
            this.mundo = mundo;
            this.vida = mundo.vidaChefe;
        }
    }

    static class Item extends Objeto {
        final TipoItem tipo;
        int tempo = 480;   // some depois de 8 segundos

        Item(TipoItem tipo, double x, double y) { super(x, y, 26); this.tipo = tipo; }
    }

    /** Pedacinho colorido usado nas explosoes, no dash e nos acertos. */
    static class Particula {
        double x, y, vx, vy, tamanho;
        int vida, vidaMax;
        Color cor;
    }

    /** Texto que sobe e some (ex.: "+20" quando um slime morre). */
    static class Texto {
        double x, y;
        String texto;
        Color cor;
        int vida = 50;

        Texto(double x, double y, String texto, Color cor) { this.x = x; this.y = y; this.texto = texto; this.cor = cor; }
    }

    // ===================== SOM =====================
    /** Efeito sonoro gerado pelo proprio programa (onda quadrada ou ruido), sem arquivos de audio. */
    static class Som {
        Clip clip;

        Som(double freqInicio, double freqFim, int milissegundos, double volume, boolean ruido) {
            try {
                int taxa = 22050, n = taxa * milissegundos / 1000;
                byte[] dados = new byte[n * 2];
                Random r = new Random(7);
                double fase = 0;
                for (int i = 0; i < n; i++) {
                    double p = (double) i / n;                                   // 0 -> 1 ao longo do som
                    fase += (freqInicio + (freqFim - freqInicio) * p) / taxa;      // a frequencia desliza
                    double onda = ruido ? r.nextDouble() * 2 - 1 : (fase % 1 < 0.5 ? 1 : -1);
                    short amostra = (short) (onda * (1 - p) * volume * 9000);     // o volume vai diminuindo
                    dados[2 * i] = (byte) amostra;
                    dados[2 * i + 1] = (byte) (amostra >> 8);
                }
                clip = AudioSystem.getClip();
                clip.open(new AudioFormat(taxa, 16, 1, true, false), dados, 0, dados.length);
            } catch (Throwable e) {
                clip = null;   // computador sem placa de som: o jogo roda mudo
            }
        }

        void tocar() {
            if (clip == null) return;
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    Som somTiro = new Som(900, 500, 50, 0.20, false);
    Som somAcerto = new Som(320, 160, 50, 0.30, false);
    Som somExplosao = new Som(0, 0, 200, 0.45, true);
    Som somDano = new Som(420, 70, 320, 0.50, false);
    Som somMoeda = new Som(900, 1600, 100, 0.25, false);
    Som somItem = new Som(500, 1300, 220, 0.30, false);
    Som somNivel = new Som(400, 1000, 450, 0.30, false);
    Som somChefe = new Som(160, 50, 800, 0.50, false);
    Som somBomba = new Som(0, 0, 700, 0.70, true);
    Som somDash = new Som(200, 700, 90, 0.20, true);

    void tocar(Som som) { if (!mudo) som.tocar(); }

    // ===================== IMAGENS (SPRITES) =====================
    BufferedImage imgHeroi = carregar("player"), imgSlimeBase = carregar("enemy"), imgChefeBase = carregar("chefe");
    BufferedImage imgTiro = carregar("tiro"), imgTiroChefe = carregar("tiro_chefe");
    BufferedImage imgMoeda = carregar("coin"), imgChao = carregar("floor"), imgCoracao = carregar("heart");
    BufferedImage[] imgSlimes = new BufferedImage[TipoSlime.values().length];   // um sprite pintado por tipo
    BufferedImage[] imgChefes = new BufferedImage[Mundo.values().length];       // um chefe por mundo
    BufferedImage[] fundos = new BufferedImage[Mundo.values().length];          // cenario pronto de cada mundo

    /** Carrega uma imagem: primeiro de dentro do Jogo.jar, senao da pasta sprites/. */
    static BufferedImage carregar(String nome) {
        try {
            java.net.URL dentroDoJar = Jogo.class.getResource("/sprites/" + nome + ".png");
            if (dentroDoJar != null) return ImageIO.read(dentroDoJar);
            return ImageIO.read(new File("sprites/" + nome + ".png"));
        } catch (Exception e) {
            throw new RuntimeException("Nao encontrei sprites/" + nome + ".png - rode o jogo dentro da pasta do projeto.", e);
        }
    }

    /**
     * Cria uma copia da imagem pintada com outra cor, mantendo o brilho de cada pixel.
     * Com manterCinzas, pixels sem cor (olhos brancos, contorno preto) ficam como estao.
     */
    static BufferedImage tingir(BufferedImage img, Color cor, boolean manterCinzas) {
        BufferedImage nova = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int argb = img.getRGB(x, y);
                int a = argb >>> 24, r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
                int maior = Math.max(r, Math.max(g, b)), menor = Math.min(r, Math.min(g, b));
                if (a == 0 || (manterCinzas && maior - menor < 40)) {
                    nova.setRGB(x, y, argb);
                    continue;
                }
                double brilho = Math.min(1, maior / 255.0 * (manterCinzas ? 1 : 1.5));
                int nr = (int) (cor.getRed() * brilho), ng = (int) (cor.getGreen() * brilho), nb = (int) (cor.getBlue() * brilho);
                nova.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        return nova;
    }

    void prepararImagens() {
        for (TipoSlime t : TipoSlime.values())
            imgSlimes[t.ordinal()] = t.cor == null ? imgSlimeBase : tingir(imgSlimeBase, t.cor, true);
        for (Mundo m : Mundo.values()) {
            imgChefes[m.ordinal()] = m.corChefe == null ? imgChefeBase : tingir(imgChefeBase, m.corChefe, true);
            fundos[m.ordinal()] = criarFundo(m);
        }
    }

    /** Desenha o cenario do mundo uma vez so numa imagem: chao repetido + bordas escurecidas. */
    BufferedImage criarFundo(Mundo m) {
        BufferedImage fundo = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = fundo.createGraphics();
        BufferedImage chao = m.corChao == null ? imgChao : tingir(imgChao, m.corChao, false);
        for (int x = 0; x < LARGURA; x += TAM)
            for (int y = 0; y < ALTURA; y += TAM)
                g.drawImage(chao, x, y, TAM, TAM, null);
        g.setPaint(new RadialGradientPaint(LARGURA / 2f, ALTURA / 2f, LARGURA * 0.7f,
                new float[]{0.45f, 1f}, new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 180)}));
        g.fillRect(0, 0, LARGURA, ALTURA);
        g.dispose();
        return fundo;
    }

    // ===================== ESTADO DO JOGO =====================
    Estado estado = Estado.MENU;
    Objeto heroi, moeda;
    Chefe chefe;
    ArrayList<Slime> slimes = new ArrayList<>();
    ArrayList<Objeto> tiros = new ArrayList<>();           // tiros do heroi
    ArrayList<Objeto> tirosInimigos = new ArrayList<>();   // tiros dos chefes e dos slimes roxos
    ArrayList<Item> itens = new ArrayList<>();
    ArrayList<Particula> particulas = new ArrayList<>();
    ArrayList<Texto> textos = new ArrayList<>();

    int pontos, recorde, vidas, bombas, nivel, abatesNivel, abatesTotal;
    boolean escudo, novoRecorde, mudo;
    int tempoTriplo, tempoRapido;     // quadros restantes dos power-ups temporarios
    int combo, tempoCombo;            // abates seguidos e tempo para o combo acabar
    int invencivel;                   // quadros de invencibilidade (depois de levar dano ou no dash)
    int recarga;                      // quadros ate poder atirar de novo
    int dashTempo, dashRecarga;
    int proximoSlime;                 // quadros ate nascer o proximo slime
    int tremor, flashTela;            // efeitos de tela (tremida e clarao branco)
    int quadro;                       // contador de quadros (usado nas animacoes)
    String banner = "", bannerSub = "";
    int tempoBanner;
    double dirX, dirY;                // direcao do tiro = ultima direcao em que o heroi andou
    boolean cima, baixo, esquerda, direita, atirando;   // teclas pressionadas
    Random sorteio = new Random();
    JButton botao;

    // Um unico Timer roda o jogo a ~60 quadros por segundo. Todo o resto (nascer slimes, ataques
    // do chefe, power-ups) e contado em quadros, entao a pausa congela tudo automaticamente.
    Timer timerJogo = new Timer(16, this);

    Jogo(JButton botao) {
        this.botao = botao;
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setFocusable(true);
        addKeyListener(this);
        prepararImagens();
        recorde = lerRecorde();
        timerJogo.start();
    }

    /** Chamado pelo botao (ou ENTER): zera tudo e comeca uma partida. */
    void iniciar() {
        heroi = new Objeto(LARGURA / 2.0 - TAM / 2.0, ALTURA - 110, TAM);
        chefe = null;
        slimes.clear(); tiros.clear(); tirosInimigos.clear(); itens.clear(); particulas.clear(); textos.clear();
        pontos = 0; vidas = VIDAS_INICIAIS; bombas = 1; nivel = 1; abatesNivel = 0; abatesTotal = 0;
        escudo = false; novoRecorde = false;
        tempoTriplo = 0; tempoRapido = 0; combo = 0; tempoCombo = 0;
        invencivel = 60; recarga = 0; dashTempo = 0; dashRecarga = 0; tremor = 0; flashTela = 0;
        dirX = 0; dirY = -1;   // comeca atirando para cima
        novaMoeda();
        estado = Estado.JOGANDO;
        comecarNivel();
        botao.setText("Reiniciar");
        requestFocusInWindow();
    }

    // ===================== NIVEIS E MUNDOS =====================
    Mundo mundo() { return Mundo.values()[Math.min((nivel - 1) / NIVEIS_POR_MUNDO, 2)]; }

    boolean nivelDeChefe() { return nivel % NIVEIS_POR_MUNDO == 0; }

    int abatesParaPassar() { return 5 + nivel; }

    void comecarNivel() {
        abatesNivel = 0;
        tirosInimigos.clear();
        Mundo m = mundo();
        int fase = (nivel - 1) % NIVEIS_POR_MUNDO + 1;   // 1, 2, 3 = slimes; 4 = chefe
        if (nivelDeChefe()) {
            chefe = new Chefe(m);
            mostrarBanner("CHEFE: " + m.nomeChefe.toUpperCase(), "Acerte " + m.vidaChefe + " tiros para derrota-lo!");
            tocar(somChefe);
            tremor = 20;
            proximoSlime = 240;
        } else {
            String titulo = fase == 1 ? "MUNDO " + (m.ordinal() + 1) + ": " + m.nome.toUpperCase() : "NIVEL " + nivel;
            mostrarBanner(titulo, "Fase " + fase + " de 3 - derrote " + abatesParaPassar() + " slimes");
            proximoSlime = 90;
        }
    }

    void passarNivel() {
        nivel++;
        tocar(somNivel);
        comecarNivel();
    }

    void mostrarBanner(String titulo, String subtitulo) {
        banner = titulo;
        bannerSub = subtitulo;
        tempoBanner = 150;
    }

    /** Quais slimes podem aparecer: quanto maior o nivel, mais tipos entram no sorteio. */
    TipoSlime sortearTipo() {
        ArrayList<TipoSlime> opcoes = new ArrayList<>();
        opcoes.add(TipoSlime.VERDE);
        opcoes.add(TipoSlime.VERDE);
        if (nivel >= 2) opcoes.add(TipoSlime.VERMELHO);
        if (nivel >= 3) opcoes.add(TipoSlime.AMARELO);
        if (nivel >= 5) { opcoes.add(TipoSlime.AZUL); opcoes.add(TipoSlime.VERMELHO); }
        if (nivel >= 6) opcoes.add(TipoSlime.ROXO);
        if (nivel >= 9) { opcoes.add(TipoSlime.ROXO); opcoes.add(TipoSlime.AZUL); opcoes.add(TipoSlime.AMARELO); }
        return opcoes.get(sorteio.nextInt(opcoes.size()));
    }

    // ===================== LOOP PRINCIPAL =====================
    /** Executado pelo timerJogo a cada 16 ms. */
    public void actionPerformed(ActionEvent e) {
        if (estado == Estado.JOGANDO) {
            moverHeroi();
            atirar();
            moverTiros();
            gerarSlimes();
            moverSlimes();
            moverChefe();
            atualizarItens();
            verificarColisoes();
            atualizarContadores();
        }
        atualizarEfeitos();
        quadro++;
        repaint();   // pede para redesenhar a tela (chama paintComponent)
    }

    void moverHeroi() {
        if (dashTempo > 0) {   // no dash o heroi dispara para a frente, rapido e invencivel
            dashTempo--;
            heroi.x += dirX * VEL_DASH;
            heroi.y += dirY * VEL_DASH;
            soltarParticulas(heroi.centroX(), heroi.centroY(), new Color(120, 220, 255), 2, 1);
        } else {
            double mx = 0, my = 0;
            if (esquerda) mx -= 1;
            if (direita) mx += 1;
            if (cima) my -= 1;
            if (baixo) my += 1;
            if (mx != 0 || my != 0) {
                double d = Math.hypot(mx, my);   // normaliza: na diagonal anda na mesma velocidade
                dirX = mx / d;
                dirY = my / d;
                heroi.x += dirX * VEL_HEROI;
                heroi.y += dirY * VEL_HEROI;
            }
        }
        // nao deixa o heroi sair da tela
        heroi.x = Math.max(0, Math.min(LARGURA - TAM, heroi.x));
        heroi.y = Math.max(40, Math.min(ALTURA - TAM, heroi.y));
    }

    void dash() {
        if (estado != Estado.JOGANDO || dashRecarga > 0) return;
        dashTempo = 10;
        dashRecarga = 45;
        invencivel = Math.max(invencivel, 14);
        tocar(somDash);
    }

    void atirar() {
        if (recarga > 0) recarga--;
        if (!atirando || recarga > 0) return;
        criarTiro(0);
        if (tempoTriplo > 0) {   // power-up: mais dois tiros abertos em leque
            criarTiro(-0.25);
            criarTiro(0.25);
        }
        recarga = tempoRapido > 0 ? 5 : 11;
        tocar(somTiro);
    }

    void criarTiro(double desvio) {
        double angulo = Math.atan2(dirY, dirX) + desvio;
        Objeto tiro = new Objeto(heroi.centroX() - 8, heroi.centroY() - 8, 16);
        tiro.vx = Math.cos(angulo) * VEL_TIRO;
        tiro.vy = Math.sin(angulo) * VEL_TIRO;
        tiros.add(tiro);
    }

    void moverTiros() {
        for (Objeto t : tiros) { t.x += t.vx; t.y += t.vy; }
        for (Objeto t : tirosInimigos) { t.x += t.vx; t.y += t.vy; }
        tiros.removeIf(Objeto::foraDaTela);
        tirosInimigos.removeIf(Objeto::foraDaTela);
    }

    void atualizarContadores() {
        if (invencivel > 0) invencivel--;
        if (dashRecarga > 0) dashRecarga--;
        if (tempoTriplo > 0) tempoTriplo--;
        if (tempoRapido > 0) tempoRapido--;
        if (tempoCombo > 0 && --tempoCombo == 0) combo = 0;   // demorou demais: o combo acaba
    }

    /** O combo multiplica os pontos: x2 com 5 abates seguidos, x3 com 10... ate x5. */
    int multiplicador() { return 1 + Math.min(combo, 20) / 5; }

    // ===================== SLIMES =====================
    void gerarSlimes() {
        if (--proximoSlime > 0) return;
        boolean lutaChefe = chefe != null;
        proximoSlime = lutaChefe ? 170 : Math.max(28, 90 - nivel * 6);   // nascem mais rapido a cada nivel
        int limite = lutaChefe ? 4 : 5 + nivel;
        if (slimes.size() < limite) criarSlimeNaBorda(lutaChefe ? TipoSlime.VERDE : sortearTipo());
    }

    /** Cria um slime em uma das 4 bordas da tela. */
    void criarSlimeNaBorda(TipoSlime tipo) {
        double x, y;
        switch (sorteio.nextInt(4)) {
            case 0:  x = sorteio.nextInt(LARGURA - tipo.tamanho); y = -tipo.tamanho; break;   // em cima
            case 1:  x = sorteio.nextInt(LARGURA - tipo.tamanho); y = ALTURA; break;          // embaixo
            case 2:  x = -tipo.tamanho; y = sorteio.nextInt(ALTURA - tipo.tamanho); break;    // esquerda
            default: x = LARGURA; y = sorteio.nextInt(ALTURA - tipo.tamanho);                 // direita
        }
        slimes.add(novoSlime(tipo, x, y));
    }

    Slime novoSlime(TipoSlime tipo, double x, double y) {
        return new Slime(tipo, x, y, 60 + sorteio.nextInt(90));
    }

    /** Cada tipo de slime se move do seu jeito, e todos ficam mais rapidos a cada nivel. */
    void moverSlimes() {
        double bonus = 1 + nivel * 0.05;
        for (Slime s : slimes) {
            s.idade++;
            if (s.flash > 0) s.flash--;
            double dx = heroi.centroX() - s.centroX(), dy = heroi.centroY() - s.centroY();
            double d = Math.hypot(dx, dy) + 0.001;
            double vel = s.tipo.velocidade * bonus;

            if (s.tipo == TipoSlime.ROXO) {
                // o roxo mantem distancia: se aproxima, se afasta ou anda em volta do heroi
                if (d > 230) { s.x += dx / d * vel; s.y += dy / d * vel; }
                else if (d < 170) { s.x -= dx / d * vel; s.y -= dy / d * vel; }
                else { s.x += -dy / d * vel * 0.7; s.y += dx / d * vel * 0.7; }
                if (s.idade > 60) {
                    s.x = Math.max(0, Math.min(LARGURA - s.tamanho, s.x));
                    s.y = Math.max(40, Math.min(ALTURA - s.tamanho, s.y));
                    if (--s.recargaTiro <= 0) {
                        s.recargaTiro = Math.max(70, 150 - nivel * 6);
                        tiroInimigo(s.centroX(), s.centroY(), Math.atan2(dy, dx), 3.2, 14);
                    }
                }
            } else {   // os outros vao direto no heroi
                s.x += dx / d * vel;
                s.y += dy / d * vel;
            }
        }
    }

    void tiroInimigo(double cx, double cy, double angulo, double vel, int tamanho) {
        Objeto t = new Objeto(cx - tamanho / 2.0, cy - tamanho / 2.0, tamanho);
        t.vx = Math.cos(angulo) * vel;
        t.vy = Math.sin(angulo) * vel;
        tirosInimigos.add(t);
    }

    void matarSlime(Slime s) {
        slimes.remove(s);
        explodir(s.centroX(), s.centroY(), s.tipo.corParticula(), 14, 3.5);
        tocar(somExplosao);
        combo++;
        tempoCombo = 150;
        int ganho = s.tipo.pontos * multiplicador();
        pontos += ganho;
        textos.add(new Texto(s.centroX(), s.y, "+" + ganho, Color.WHITE));

        if (s.tipo == TipoSlime.AMARELO)   // o amarelo se divide em 2 filhotes
            for (int lado = -1; lado <= 1; lado += 2)
                slimes.add(novoSlime(TipoSlime.MINI, s.centroX() - 10 + lado * 16, s.centroY() - 10));

        int chance = s.tipo == TipoSlime.AZUL ? 30 : 8;   // chance (%) de deixar cair um power-up
        if (sorteio.nextInt(100) < chance) soltarItem(s.centroX(), s.centroY());

        abatesTotal++;
        if (!nivelDeChefe()) {
            abatesNivel++;
            if (abatesNivel >= abatesParaPassar()) passarNivel();
        }
    }

    // ===================== CHEFES =====================
    void moverChefe() {
        if (chefe == null) return;
        Chefe c = chefe;
        if (c.flash > 0) c.flash--;
        if (c.y < 40 && c.fase == 0) {   // entrando na tela: ainda nao ataca
            c.y += 1.2;
            return;
        }
        c.fase += c.furia ? 0.03 : 0.018;
        double centro = (LARGURA - c.tamanho) / 2.0;
        c.x = centro + Math.sin(c.fase) * (LARGURA / 2.0 - c.tamanho / 2.0 - 30);   // vai e volta
        if (c.mundo == Mundo.CAVERNA) c.y = 40 + (1 - Math.cos(c.fase * 2)) * 35;        // desenha um "8"
        if (c.mundo == Mundo.CASTELO) c.y = 40 + Math.abs(Math.sin(c.fase * 0.6)) * 170; // as vezes desce

        // ataque em espiral do Rei Slime: tiros saindo girando, dois de cada vez
        if (c.espiral > 0 && quadro % 4 == 0) {
            c.espiral--;
            c.anguloEspiral += 0.38;
            tiroInimigo(c.centroX(), c.centroY(), c.anguloEspiral, 3.4, 18);
            tiroInimigo(c.centroX(), c.centroY(), c.anguloEspiral + Math.PI, 3.4, 18);
        }

        if (!c.furia && c.vida <= c.mundo.vidaChefe / 2) {
            c.furia = true;
            mostrarBanner("FURIA!", c.mundo.nomeChefe + " ficou furioso!");
            tocar(somChefe);
            tremor = 25;
        }
        if (--c.recarga <= 0) chefeAtaca();
    }

    /** Cada chefe tem seus proprios padroes de ataque, mais fortes no modo furia. */
    void chefeAtaca() {
        Chefe c = chefe;
        c.ataques++;
        double mira = Math.atan2(heroi.centroY() - c.centroY(), heroi.centroX() - c.centroX());
        switch (c.mundo) {
            case CAMPO:     // leque mirado no heroi e, de vez em quando, chama ajudantes
                leque(c, mira, c.furia ? 5 : 3, 0.3, 4);
                if (c.ataques % 3 == 0) invocar(c, TipoSlime.VERDE, 2);
                c.recarga = c.furia ? 42 : 62;
                break;
            case CAVERNA:   // alterna um anel de tiros para todos os lados com um leque mirado
                if (c.ataques % 2 == 0) anel(c, c.furia ? 16 : 12, 3, c.ataques * 0.2);
                else leque(c, mira, 5, 0.22, 4.5);
                if (c.furia && c.ataques % 4 == 0) invocar(c, TipoSlime.AZUL, 1);
                c.recarga = c.furia ? 38 : 55;
                break;
            case CASTELO:   // ciclo de 3 ataques: leque, espiral e ajudantes (+ anel na furia)
                switch (c.ataques % 3) {
                    case 0:  leque(c, mira, c.furia ? 7 : 5, 0.2, 5); break;
                    case 1:  c.espiral = c.furia ? 36 : 22; break;
                    default: invocar(c, c.furia ? TipoSlime.ROXO : TipoSlime.VERMELHO, 2);
                }
                if (c.furia && c.ataques % 2 == 0) anel(c, 20, 2.6, 0);
                c.recarga = c.furia ? 45 : 65;
                break;
        }
    }

    /** n tiros abertos em leque ao redor do angulo de mira. */
    void leque(Chefe c, double mira, int n, double abertura, double vel) {
        for (int i = 0; i < n; i++)
            tiroInimigo(c.centroX(), c.centroY(), mira + (i - (n - 1) / 2.0) * abertura, vel, 20);
    }

    /** n tiros espalhados igualmente em volta do chefe (um circulo completo). */
    void anel(Chefe c, int n, double vel, double desvio) {
        for (int i = 0; i < n; i++)
            tiroInimigo(c.centroX(), c.centroY(), desvio + i * 2 * Math.PI / n, vel, 18);
    }

    void invocar(Chefe c, TipoSlime tipo, int quantidade) {
        if (slimes.size() >= 12) return;
        for (int i = 0; i < quantidade; i++) {
            double x = c.centroX() - tipo.tamanho / 2.0 + (i - (quantidade - 1) / 2.0) * 60;
            slimes.add(novoSlime(tipo, x, c.y + c.tamanho - 10));
            explodir(x + tipo.tamanho / 2.0, c.y + c.tamanho, tipo.corParticula(), 8, 2);
        }
    }

    void acertarChefe(int dano) {
        chefe.vida -= dano;
        chefe.flash = 5;
        pontos += 5 * dano;
        tocar(somAcerto);
        if (chefe.vida <= 0) derrotarChefe();
    }

    void derrotarChefe() {
        Chefe c = chefe;
        chefe = null;
        explodir(c.centroX(), c.centroY(), new Color(255, 160, 30), 80, 7);
        explodir(c.centroX(), c.centroY(), Color.WHITE, 40, 4);
        tremor = 40;
        flashTela = 15;
        tocar(somBomba);
        int bonus = 100 * (c.mundo.ordinal() + 1);
        pontos += bonus;
        textos.add(new Texto(c.centroX(), c.centroY(), "+" + bonus, new Color(255, 215, 60)));
        for (Slime s : slimes) explodir(s.centroX(), s.centroY(), s.tipo.corParticula(), 10, 3);
        slimes.clear();
        tirosInimigos.clear();

        if (c.mundo == Mundo.CASTELO) {   // derrotou o Rei Slime: fim de jogo com vitoria
            estado = Estado.VITORIA;
            salvarRecorde();
            return;
        }
        // premio por vencer o chefe do mundo: +1 vida e +1 bomba
        vidas = Math.min(vidas + 1, VIDAS_MAX);
        bombas = Math.min(bombas + 1, BOMBAS_MAX);
        textos.add(new Texto(heroi.centroX(), heroi.y - 10, "+1 VIDA  +1 BOMBA", new Color(255, 120, 160)));
        passarNivel();
    }

    // ===================== ITENS, MOEDA E BOMBA =====================
    void novaMoeda() {
        moeda = new Objeto(20 + sorteio.nextInt(LARGURA - TAM - 40), 80 + sorteio.nextInt(ALTURA - TAM - 100), TAM);
    }

    void soltarItem(double cx, double cy) {
        // a vida e mais rara: aparece 1 vez em cada 8 sorteios
        TipoItem[] sorteaveis = {TipoItem.TRIPLO, TipoItem.TRIPLO, TipoItem.RAPIDO, TipoItem.RAPIDO,
                                 TipoItem.ESCUDO, TipoItem.ESCUDO, TipoItem.BOMBA, TipoItem.VIDA};
        TipoItem tipo = sorteaveis[sorteio.nextInt(sorteaveis.length)];
        double x = Math.max(0, Math.min(LARGURA - 26, cx - 13)), y = Math.max(40, Math.min(ALTURA - 26, cy - 13));
        itens.add(new Item(tipo, x, y));
    }

    void atualizarItens() {
        for (Item it : itens) it.tempo--;
        itens.removeIf(it -> it.tempo <= 0);
    }

    void pegarItem(Item it) {
        switch (it.tipo) {
            case TRIPLO: tempoTriplo = DURACAO_PODER; break;
            case RAPIDO: tempoRapido = DURACAO_PODER; break;
            case ESCUDO: escudo = true; break;
            case VIDA:   if (vidas < VIDAS_MAX) vidas++; else pontos += 50; break;
            case BOMBA:  bombas = Math.min(bombas + 1, BOMBAS_MAX); break;
        }
        textos.add(new Texto(heroi.centroX(), heroi.y - 10, it.tipo.nome.toUpperCase() + "!", it.tipo.cor));
        explodir(it.centroX(), it.centroY(), it.tipo.cor, 12, 2.5);
        tocar(somItem);
    }

    /** A bomba destroi todos os slimes e tiros inimigos da tela e tira 5 de vida do chefe. */
    void usarBomba() {
        if (estado != Estado.JOGANDO || bombas == 0) return;
        bombas--;
        flashTela = 20;
        tremor = 25;
        tocar(somBomba);
        for (Objeto t : tirosInimigos) explodir(t.centroX(), t.centroY(), new Color(255, 120, 200), 3, 2);
        tirosInimigos.clear();
        for (Slime s : new ArrayList<>(slimes))   // percorre uma copia porque matarSlime altera a lista
            if (slimes.contains(s)) matarSlime(s);
        if (chefe != null && chefe.y >= 0) acertarChefe(5);
    }

    // ===================== COLISOES =====================
    void verificarColisoes() {
        // 1) tiro do heroi acerta slime ou chefe
        for (int i = tiros.size() - 1; i >= 0; i--) {
            Objeto tiro = tiros.get(i);
            boolean acertou = false;
            for (int j = slimes.size() - 1; j >= 0 && !acertou; j--) {
                Slime s = slimes.get(j);
                if (tiro.colide(s)) {
                    acertou = true;
                    s.vida--;
                    s.flash = 6;
                    if (s.vida <= 0) matarSlime(s);
                    else {
                        tocar(somAcerto);
                        soltarParticulas(tiro.centroX(), tiro.centroY(), Color.WHITE, 4, 2);
                    }
                }
            }
            if (!acertou && chefe != null && tiro.colide(chefe)) {
                acertou = true;
                soltarParticulas(tiro.centroX(), tiro.centroY(), new Color(255, 200, 80), 5, 2.5);
                acertarChefe(1);
            }
            if (acertou && i < tiros.size()) tiros.remove(i);
        }
        if (estado != Estado.JOGANDO) return;   // o chefe final pode ter acabado de morrer

        // 2) heroi pega a moeda ou um power-up
        if (heroi.colide(moeda)) {
            int ganho = 5 * multiplicador();
            pontos += ganho;
            textos.add(new Texto(moeda.centroX(), moeda.y, "+" + ganho, new Color(255, 215, 60)));
            tocar(somMoeda);
            novaMoeda();
        }
        for (int j = itens.size() - 1; j >= 0; j--)
            if (heroi.colide(itens.get(j))) pegarItem(itens.remove(j));

        // 3) heroi e atingido (slime, tiro inimigo ou o proprio chefe)
        if (invencivel > 0) return;
        for (int j = slimes.size() - 1; j >= 0; j--) {
            Slime s = slimes.get(j);
            if (heroi.colide(s)) {
                slimes.remove(j);
                explodir(s.centroX(), s.centroY(), s.tipo.corParticula(), 12, 3);
                levarDano();
                return;
            }
        }
        for (int j = tirosInimigos.size() - 1; j >= 0; j--) {
            if (heroi.colide(tirosInimigos.get(j))) {
                tirosInimigos.remove(j);
                levarDano();
                return;
            }
        }
        if (chefe != null && heroi.colide(chefe)) levarDano();
    }

    void levarDano() {
        if (escudo) {   // o escudo absorve o golpe
            escudo = false;
            invencivel = 60;
            explodir(heroi.centroX(), heroi.centroY(), TipoItem.ESCUDO.cor, 16, 3);
            textos.add(new Texto(heroi.centroX(), heroi.y - 10, "ESCUDO!", TipoItem.ESCUDO.cor));
            tocar(somAcerto);
            return;
        }
        vidas--;
        combo = 0;
        tempoCombo = 0;
        invencivel = 100;   // ~1,6 segundo piscando sem levar dano
        tremor = 15;
        explodir(heroi.centroX(), heroi.centroY(), new Color(255, 70, 70), 20, 3);
        tocar(somDano);
        if (vidas <= 0) {
            estado = Estado.DERROTA;
            salvarRecorde();
        }
    }

    // ===================== RECORDE =====================
    int lerRecorde() {
        try {
            return Integer.parseInt(new String(Files.readAllBytes(Paths.get(ARQUIVO_RECORDE))).trim());
        } catch (Exception e) {
            return 0;   // ainda nao existe recorde salvo
        }
    }

    void salvarRecorde() {
        if (pontos <= recorde) return;
        recorde = pontos;
        novoRecorde = true;
        try {
            Files.write(Paths.get(ARQUIVO_RECORDE), String.valueOf(recorde).getBytes());
        } catch (Exception e) {
            // se nao der para gravar o arquivo, o recorde vale so ate fechar o jogo
        }
    }

    // ===================== EFEITOS (PARTICULAS E TEXTOS) =====================
    void explodir(double cx, double cy, Color cor, int quantidade, double forca) {
        soltarParticulas(cx, cy, cor, quantidade, forca);
    }

    void soltarParticulas(double cx, double cy, Color cor, int quantidade, double forca) {
        for (int i = 0; i < quantidade; i++) {
            Particula p = new Particula();
            double angulo = sorteio.nextDouble() * Math.PI * 2, vel = sorteio.nextDouble() * forca;
            p.x = cx; p.y = cy;
            p.vx = Math.cos(angulo) * vel;
            p.vy = Math.sin(angulo) * vel;
            p.tamanho = 3 + sorteio.nextInt(5);
            p.vidaMax = p.vida = 20 + sorteio.nextInt(20);
            p.cor = cor;
            particulas.add(p);
        }
    }

    void atualizarEfeitos() {
        for (Particula p : particulas) {
            p.x += p.vx; p.y += p.vy;
            p.vx *= 0.93; p.vy *= 0.93;   // atrito: as particulas vao freando
            p.vida--;
        }
        particulas.removeIf(p -> p.vida <= 0);
        for (Texto t : textos) { t.y -= 0.8; t.vida--; }
        textos.removeIf(t -> t.vida <= 0);
        if (estado == Estado.PAUSADO) return;
        if (tempoBanner > 0) tempoBanner--;
        if (tremor > 0) tremor--;
        if (flashTela > 0) flashTela--;
    }

    // ===================== DESENHO =====================
    static final Font FONTE_HUD = new Font("Monospaced", Font.BOLD, 15);
    static final Font FONTE_PEQUENA = new Font("Monospaced", Font.BOLD, 13);

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, LARGURA, ALTURA);

        // tremida de tela: desloca todo o desenho um pouquinho para um lado aleatorio
        int forca = Math.min(tremor, 12) / 2;
        int tx = forca > 0 ? sorteio.nextInt(forca * 2 + 1) - forca : 0;
        int ty = forca > 0 ? sorteio.nextInt(forca * 2 + 1) - forca : 0;
        g.translate(tx, ty);

        Mundo m = estado == Estado.MENU ? Mundo.CAMPO : mundo();
        g.drawImage(fundos[m.ordinal()], 0, 0, null);

        if (estado == Estado.MENU) {
            g.translate(-tx, -ty);
            desenharMenu(g);
            return;
        }

        // moeda flutuando
        int bob = (int) (Math.sin(quadro * 0.1) * 3);
        sombra(g, moeda);
        g.drawImage(imgMoeda, (int) moeda.x, (int) moeda.y + bob, TAM, TAM, null);
        for (Item it : itens) desenharItem(g, it);
        for (Slime s : slimes) desenharSlime(g, s);
        if (chefe != null) desenharChefe(g, chefe);
        for (Objeto t : tiros) g.drawImage(imgTiro, (int) t.x, (int) t.y, t.tamanho, t.tamanho, null);
        for (Objeto t : tirosInimigos) g.drawImage(imgTiroChefe, (int) t.x, (int) t.y, t.tamanho, t.tamanho, null);
        desenharHeroi(g);

        for (Particula p : particulas) {
            int alfa = 255 * p.vida / p.vidaMax;
            g.setColor(new Color(p.cor.getRed(), p.cor.getGreen(), p.cor.getBlue(), alfa));
            int t = (int) p.tamanho;
            g.fillOval((int) p.x - t / 2, (int) p.y - t / 2, t, t);
        }
        g.setFont(FONTE_PEQUENA);
        for (Texto t : textos) {
            int alfa = Math.min(255, t.vida * 8);
            int x = (int) t.x - g.getFontMetrics().stringWidth(t.texto) / 2;
            g.setColor(new Color(0, 0, 0, alfa));
            g.drawString(t.texto, x + 1, (int) t.y + 1);
            g.setColor(new Color(t.cor.getRed(), t.cor.getGreen(), t.cor.getBlue(), alfa));
            g.drawString(t.texto, x, (int) t.y);
        }
        g.translate(-tx, -ty);

        if (flashTela > 0) {   // clarao branco da bomba / explosao do chefe
            g.setColor(new Color(255, 255, 255, Math.min(200, flashTela * 12)));
            g.fillRect(0, 0, LARGURA, ALTURA);
        }

        desenharHud(g);
        desenharBanner(g);

        if (estado == Estado.VITORIA)
            desenharMensagem(g, "VITORIA!", "Voce derrotou o Rei Slime e salvou o reino!", new Color(255, 215, 60));
        if (estado == Estado.DERROTA)
            desenharMensagem(g, "FIM DE JOGO", "Os slimes venceram desta vez... (" + mundo().nome + ", nivel " + nivel + ")", new Color(255, 80, 80));
        if (estado == Estado.PAUSADO) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, LARGURA, ALTURA);
            escreverCentro(g, "PAUSADO", ALTURA / 2, 44, Color.WHITE);
            escreverCentro(g, "Aperte P para continuar", ALTURA / 2 + 40, 16, new Color(120, 220, 255));
        }
    }

    /** Sombra oval embaixo dos personagens, para dar sensacao de profundidade. */
    void sombra(Graphics2D g, Objeto o) {
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval((int) o.x + o.tamanho / 8, (int) (o.y + o.tamanho * 0.8), o.tamanho * 3 / 4, o.tamanho / 4);
    }

    void desenharHeroi(Graphics2D g) {
        if (estado == Estado.DERROTA) return;
        sombra(g, heroi);
        boolean piscando = invencivel > 0 && dashTempo == 0 && invencivel / 5 % 2 == 1;
        if (!piscando) g.drawImage(imgHeroi, (int) heroi.x, (int) heroi.y, TAM, TAM, null);

        if (escudo) {   // bolha de escudo pulsando
            int alfa = 140 + (int) (Math.sin(quadro * 0.2) * 60);
            g.setColor(new Color(110, 170, 255, alfa));
            g.setStroke(new BasicStroke(3));
            g.drawOval((int) heroi.centroX() - 24, (int) heroi.centroY() - 24, 48, 48);
            g.setStroke(new BasicStroke(1));
        }
        if (dashRecarga > 0) {   // barrinha de recarga do dash embaixo do heroi
            int w = TAM * (45 - dashRecarga) / 45;
            g.setColor(new Color(0, 0, 0, 140));
            g.fillRect((int) heroi.x, (int) heroi.y + TAM + 3, TAM, 4);
            g.setColor(new Color(120, 220, 255));
            g.fillRect((int) heroi.x, (int) heroi.y + TAM + 3, w, 4);
        }
    }

    void desenharSlime(Graphics2D g, Slime s) {
        sombra(g, s);
        // animacao de "gelatina": o slime estica e achata sem parar
        double onda = Math.sin(quadro * 0.15 + s.x * 0.05) * s.tamanho * 0.08;
        int w = (int) (s.tamanho + onda), h = (int) (s.tamanho - onda);
        if (s.flash > 0) { w += 6; h += 6; }   // incha quando leva um tiro
        int x = (int) (s.centroX() - w / 2.0), y = (int) (s.y + s.tamanho - h);
        g.drawImage(imgSlimes[s.tipo.ordinal()], x, y, w, h, null);

        if (s.vida < s.tipo.vida) {   // barrinha de vida para os slimes mais fortes
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect((int) s.x, (int) s.y - 7, s.tamanho, 4);
            g.setColor(new Color(120, 255, 120));
            g.fillRect((int) s.x, (int) s.y - 7, s.tamanho * s.vida / s.tipo.vida, 4);
        }
    }

    void desenharChefe(Graphics2D g, Chefe c) {
        if (c.furia) {   // aura vermelha pulsando no modo furia
            int r = (int) (c.tamanho * 0.7 + Math.sin(quadro * 0.3) * 8);
            g.setColor(new Color(255, 40, 40, 80));
            g.fillOval((int) c.centroX() - r, (int) c.centroY() - r, r * 2, r * 2);
        }
        sombra(g, c);
        int tremida = c.flash > 0 ? sorteio.nextInt(7) - 3 : 0;
        g.drawImage(imgChefes[c.mundo.ordinal()], (int) c.x + tremida, (int) c.y, c.tamanho, c.tamanho, null);
        if (c.flash > 0) {
            g.setColor(new Color(255, 255, 255, 90));
            g.fillOval((int) c.x + c.tamanho / 6, (int) c.y + c.tamanho / 4, c.tamanho * 2 / 3, c.tamanho * 2 / 3);
        }
    }

    void desenharItem(Graphics2D g, Item it) {
        if (it.tempo < 120 && it.tempo / 6 % 2 == 0) return;   // pisca quando esta para sumir
        int bob = (int) (Math.sin(quadro * 0.12 + it.x) * 3);
        desenharIconeItem(g, it.tipo, (int) it.x, (int) it.y + bob, it.tamanho);
    }

    void desenharIconeItem(Graphics2D g, TipoItem tipo, int x, int y, int tam) {
        if (tipo == TipoItem.VIDA) {
            g.drawImage(imgCoracao, x, y, tam, tam, null);
            return;
        }
        g.setColor(tipo.cor);
        g.fillOval(x, y, tam, tam);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawOval(x, y, tam, tam);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font("Monospaced", Font.BOLD, tam * 2 / 3));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(tipo.letra, x + (tam - fm.stringWidth(tipo.letra)) / 2, y + (tam + fm.getAscent()) / 2 - 2);
    }

    void desenharHud(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, LARGURA, 38);

        for (int i = 0; i < vidas; i++) g.drawImage(imgCoracao, 8 + i * 26, 8, 22, 22, null);
        int x = 8 + VIDAS_MAX * 26 + 4;
        if (escudo) desenharIconeItem(g, TipoItem.ESCUDO, x, 9, 20);
        x += 26;
        for (int i = 0; i < bombas; i++) desenharIconeItem(g, TipoItem.BOMBA, x + i * 18, 11, 16);

        g.setFont(FONTE_HUD);
        g.setColor(Color.WHITE);
        g.drawString("PONTOS " + pontos, 270, 25);
        g.setColor(new Color(255, 215, 60));
        g.drawString("RECORDE " + Math.max(recorde, pontos), 425, 25);
        g.setColor(Color.WHITE);
        String txtNivel = "MUNDO " + (mundo().ordinal() + 1) + "  NIVEL " + nivel + "/" + TOTAL_NIVEIS;
        g.drawString(txtNivel, LARGURA - 10 - g.getFontMetrics().stringWidth(txtNivel), 25);

        // barra de progresso do nivel (quantos slimes faltam)
        if (!nivelDeChefe()) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 38, LARGURA, 5);
            g.setColor(new Color(120, 230, 120));
            g.fillRect(0, 38, LARGURA * abatesNivel / abatesParaPassar(), 5);
        }

        // power-ups ativos com o tempo que falta
        int y = 52;
        if (tempoTriplo > 0) { barraPoder(g, TipoItem.TRIPLO, tempoTriplo, y); y += 20; }
        if (tempoRapido > 0) { barraPoder(g, TipoItem.RAPIDO, tempoRapido, y); }

        // combo
        if (multiplicador() > 1) {
            int tamanho = 18 + (tempoCombo > 140 ? 4 : 0);
            g.setFont(new Font("Monospaced", Font.BOLD, tamanho));
            String txt = "COMBO x" + multiplicador();
            g.setColor(new Color(255, 215, 60));
            g.drawString(txt, LARGURA - 10 - g.getFontMetrics().stringWidth(txt), 66);
            g.setColor(new Color(255, 215, 60, 160));
            g.fillRect(LARGURA - 110, 72, 100 * tempoCombo / 150, 3);
        }

        // barra de vida do chefe
        if (chefe != null) {
            int largura = 420, bx = (LARGURA - largura) / 2, by = ALTURA - 28;
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRect(bx - 3, by - 3, largura + 6, 18);
            g.setColor(chefe.furia ? new Color(255, 60, 30) : new Color(200, 30, 50));
            g.fillRect(bx, by, largura * Math.max(0, chefe.vida) / chefe.mundo.vidaChefe, 12);
            String nome = chefe.mundo.nomeChefe.toUpperCase() + (chefe.furia ? " - FURIA!" : "");
            escreverCentro(g, nome, by - 8, 15, Color.WHITE);
        }
    }

    void barraPoder(Graphics2D g, TipoItem tipo, int tempo, int y) {
        desenharIconeItem(g, tipo, 8, y, 16);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(30, y + 5, 100, 7);
        g.setColor(tipo.cor);
        g.fillRect(30, y + 5, 100 * tempo / DURACAO_PODER, 7);
    }

    void desenharBanner(Graphics2D g) {
        if (tempoBanner <= 0 || estado != Estado.JOGANDO) return;
        float alfa = Math.min(1f, tempoBanner / 30f);
        int y = ALTURA / 2 - 70;
        g.setColor(new Color(0, 0, 0, (int) (150 * alfa)));
        g.fillRect(0, y - 45, LARGURA, 82);
        escreverCentro(g, banner, y, 34, new Color(255, 215, 60, (int) (255 * alfa)));
        escreverCentro(g, bannerSub, y + 26, 16, new Color(255, 255, 255, (int) (255 * alfa)));
    }

    void desenharMenu(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRect(0, 0, LARGURA, ALTURA);
        int bob = (int) (Math.sin(quadro * 0.06) * 6);
        g.drawImage(imgChefes[0], LARGURA / 2 - 150, 50 + bob, 64, 64, null);
        g.drawImage(imgChefeBase, LARGURA / 2 - 48, 30 - bob, 96, 96, null);
        g.drawImage(imgChefes[1], LARGURA / 2 + 86, 50 + bob, 64, 64, null);
        escreverCentro(g, "HEROI CONTRA O REI SLIME", 165, 34, new Color(255, 215, 60));
        escreverCentro(g, "3 mundos, 12 niveis e 3 chefes. Derrote o Rei Slime!", 195, 16, Color.WHITE);

        // legenda dos inimigos
        g.setFont(FONTE_HUD);
        g.setColor(new Color(120, 220, 255));
        g.drawString("INIMIGOS", 40, 240);
        g.drawString("ITENS", 430, 240);
        g.setFont(FONTE_PEQUENA);
        int y = 255;
        for (TipoSlime t : TipoSlime.values()) {
            if (t == TipoSlime.MINI) continue;
            g.drawImage(imgSlimes[t.ordinal()], 40, y, 24, 24, null);
            g.setColor(t.corParticula());
            g.drawString(t.nome, 72, y + 17);
            g.setColor(Color.LIGHT_GRAY);
            g.drawString(t.descricao, 150, y + 17);
            y += 30;
        }
        // legenda dos power-ups
        y = 255;
        for (TipoItem t : TipoItem.values()) {
            desenharIconeItem(g, t, 430, y, 22);
            g.setFont(FONTE_PEQUENA);
            g.setColor(t.cor);
            g.drawString(t.nome, 462, y + 17);
            g.setColor(Color.LIGHT_GRAY);
            g.drawString(t.descricao, 530, y + 17);
            y += 30;
        }

        escreverCentro(g, "Setas/WASD: mover   Espaco: atirar   Shift: dash", 430, 16, Color.WHITE);
        escreverCentro(g, "B: bomba   P: pausar   M: som " + (mudo ? "(desligado)" : "(ligado)"), 456, 16, Color.WHITE);
        escreverCentro(g, "Abates seguidos fazem COMBO e multiplicam os pontos!", 486, 14, Color.LIGHT_GRAY);
        escreverCentro(g, "RECORDE: " + recorde, 520, 18, new Color(255, 215, 60));
        if (quadro / 30 % 2 == 0)
            escreverCentro(g, "Clique em \"Iniciar jogo\" ou aperte ENTER", 565, 16, new Color(120, 220, 255));
    }

    void desenharMensagem(Graphics2D g, String titulo, String subtitulo, Color cor) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, LARGURA, ALTURA);
        escreverCentro(g, titulo, ALTURA / 2 - 60, 48, cor);
        escreverCentro(g, subtitulo, ALTURA / 2 - 20, 16, Color.WHITE);
        escreverCentro(g, "Pontuacao final: " + pontos, ALTURA / 2 + 20, 20, Color.WHITE);
        escreverCentro(g, "Slimes derrotados: " + abatesTotal, ALTURA / 2 + 48, 16, Color.LIGHT_GRAY);
        if (novoRecorde && quadro / 20 % 2 == 0)
            escreverCentro(g, "NOVO RECORDE!", ALTURA / 2 + 85, 24, new Color(255, 215, 60));
        else if (!novoRecorde)
            escreverCentro(g, "Recorde: " + recorde, ALTURA / 2 + 85, 16, new Color(255, 215, 60));
        escreverCentro(g, "Clique em \"Reiniciar\" ou aperte ENTER", ALTURA / 2 + 130, 16, new Color(120, 220, 255));
    }

    void escreverCentro(Graphics2D g, String texto, int y, int tamanhoFonte, Color cor) {
        g.setFont(new Font("Monospaced", Font.BOLD, tamanhoFonte));
        int x = (LARGURA - g.getFontMetrics().stringWidth(texto)) / 2;
        g.setColor(new Color(0, 0, 0, cor.getAlpha() / 2));   // sombra do texto
        g.drawString(texto, x + 2, y + 2);
        g.setColor(cor);
        g.drawString(texto, x, y);
    }

    // ===================== TECLADO =====================
    public void keyPressed(KeyEvent e) { tecla(e.getKeyCode(), true); }

    public void keyReleased(KeyEvent e) { tecla(e.getKeyCode(), false); }

    public void keyTyped(KeyEvent e) {}

    void tecla(int codigo, boolean pressionada) {
        switch (codigo) {
            case KeyEvent.VK_LEFT:  case KeyEvent.VK_A: esquerda = pressionada; break;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: direita = pressionada; break;
            case KeyEvent.VK_UP:    case KeyEvent.VK_W: cima = pressionada; break;
            case KeyEvent.VK_DOWN:  case KeyEvent.VK_S: baixo = pressionada; break;
            case KeyEvent.VK_SPACE: atirando = pressionada; break;
            case KeyEvent.VK_SHIFT: if (pressionada) dash(); break;
            case KeyEvent.VK_B:     if (pressionada) usarBomba(); break;
            case KeyEvent.VK_M:     if (pressionada) mudo = !mudo; break;
            case KeyEvent.VK_P:     if (pressionada) pausar(); break;
            case KeyEvent.VK_ENTER:
                if (pressionada && estado != Estado.JOGANDO && estado != Estado.PAUSADO) iniciar();
                break;
            case KeyEvent.VK_C:   // atalho da apresentacao: vai direto para o chefe do mundo atual
                if (pressionada && estado == Estado.JOGANDO && !nivelDeChefe()) {
                    nivel = (mundo().ordinal() + 1) * NIVEIS_POR_MUNDO;
                    comecarNivel();
                }
                break;
            case KeyEvent.VK_N:   // atalho da apresentacao: pula para o proximo nivel
                if (pressionada && estado == Estado.JOGANDO && !nivelDeChefe()) passarNivel();
                break;
        }
    }

    /** Congela o jogo: como tudo e contado em quadros, basta o loop parar de atualizar. */
    void pausar() {
        if (estado == Estado.JOGANDO) estado = Estado.PAUSADO;
        else if (estado == Estado.PAUSADO) estado = Estado.JOGANDO;
    }

    // ===================== JANELA =====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Heroi contra o Rei Slime");
            JButton botao = new JButton("Iniciar jogo");
            Jogo jogo = new Jogo(botao);

            botao.setFocusable(false);               // o teclado continua indo para o jogo
            botao.addActionListener(e -> jogo.iniciar());
            JPanel barra = new JPanel();
            barra.add(botao);

            janela.add(jogo, BorderLayout.CENTER);
            janela.add(barra, BorderLayout.SOUTH);
            janela.pack();
            janela.setResizable(false);
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
            jogo.requestFocusInWindow();
        });
    }
}
