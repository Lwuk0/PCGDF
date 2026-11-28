package dev.pcgdf;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import dev.pcgdf.entities.Car;
import dev.pcgdf.entities.Player;
import dev.pcgdf.fase.Decoration;

import java.util.Arrays;
import com.badlogic.gdx.utils.Align;

public class Game extends ScreenAdapter {
    private static final float GRID_SIZE = 50f;

    private static final float WORLD_LARGURA = 1280f;
    private static final float WORLD_ALTURA = 720f;

    private final ShapeRenderer shapeRender;
    private final SpriteBatch batch;
    private final Viewport viewport;
    private final Player player;
    private final Array<Entidade> entidades;
    private final Array<Decoration> decorations = new Array<>();

    private static final int ARVORE = 0;
    private static final int LAGO = 1;
    private static final int FLOR = 2;
    private static final int ARBUSTO = 3;
    private static final int TUFO = 4;
    private static final int PEDRA = 5;
    private static final int COGUMELO = 6;

    private static final int PINHEIRO = 3;

    private static final Color[] CORES_FLOR = {
        Color.RED, Color.PINK, Color.WHITE, Color.ORANGE, Color.PURPLE
    };

    private static final Color[] COPA_ESCURA = {
        new Color(0.10f, 0.42f, 0.17f, 1f),
        new Color(0.08f, 0.45f, 0.35f, 1f),
        new Color(0.80f, 0.40f, 0.10f, 1f)
    };

    private static final Color[] COPA_CLARA = {
        new Color(0.30f, 0.68f, 0.28f, 1f),
        new Color(0.30f, 0.72f, 0.55f, 1f),
        new Color(0.95f, 0.70f, 0.20f, 1f)
    };

    private static final Color[] CORES_BANDEIRINHA = {
        new Color(0.90f, 0.15f, 0.15f, 1f),
        new Color(0.98f, 0.82f, 0.15f, 1f),
        new Color(0.25f, 0.55f, 0.90f, 1f),
        new Color(1f, 1f, 1f, 1f)
    };

    private static class Enfeite {
        final int tipo;
        final float x, y;
        final int cor;

        Enfeite(int tipo, float x, float y, int cor) {
            this.tipo = tipo;
            this.x = x;
            this.y = y;
            this.cor = cor;
        }
    }

    private final Array<Enfeite> enfeites = new Array<>();

    private Music musica;
    private final FloatArray lanes;
    private final FloatArray lanesSentido;
    private float[] laneSpeeds;
    private float[] laneSpawnTimers;

    private float goalY;

    private static final float FAIXA_LARGURA = GRID_SIZE * 2f;
    private static final float FAIXA_X_DO_SEMAFORO = 200f;
    private static final float MARGEM_FAIXA = 6f;
    private static final float DISTANCIA_FILA = 24f;
    private static final float TEMPO_SINAL_VERMELHO = 3f;
    private static final float CALCADA_ALTURA = 14f;
    private static final float TEMPO_FAIXA = 4f;
    private static final int MAX_RUAS = 5;
    private static final int PISTAS_MAX = 4;

    private static final String[] DICAS = {
        "Dica: use a faixa de pedestre!",
        "Dica: os carros azuis param na faixa!",
        "Dica: espere o sinal vermelho!",
        "Dica: olhe antes de atravessar!"
    };

    private final Array<Car> carrosAzuis = new Array<>();

    private boolean sinalVermelho = false;
    private float sinalTimer = 0f;

    private float[] faixaTimers = new float[0];
    private boolean[] jogadorNaFaixaAntes = new boolean[0];
    private boolean usouFaixa = false;

    private int pontos = 0;
    private int fase = 1;
    private boolean gameOver = false;

    private String mensagem = "";
    private float mensagemTimer = 0f;

    // ===== MENSAGENS CONSCIENTIZADORAS =====
    private static final float LARGURA_TELA_MSG = 760f;

    private static final String[] MSG_VITORIA_COMPLETA = {
        "Parabéns! Respeitar a sinalização e utilizar a faixa de pedestres são atitudes que salvam vidas. Continue sendo um exemplo no trânsito!",
        "Você chegou ao seu destino com segurança! Lembre-se: atravessar na faixa e respeitar o semáforo é um direito e também uma responsabilidade.",
        "Uma travessia segura começa com escolhas conscientes. Você demonstrou que paciência e atenção fazem toda a diferença!"
    };

    private static final String[] MSG_VITORIA_INCOMPLETA = {
        "Você conseguiu chegar ao destino, mas será que fez o caminho mais seguro? Utilize sempre a faixa de pedestres!",
        "Chegar ao outro lado é importante, mas chegar com segurança é essencial. Não deixe a pressa colocar sua vida em risco!",
        "Nem sempre o caminho mais rápido é o melhor. Respeite as sinalizações e lembre-se de que sua segurança vem primeiro!"
    };

    private static final String[] MSG_PERDEU_VIDA = {
        "Atenção! Um segundo de distração pode causar um acidente. Olhe para os dois lados antes de atravessar!",
        "No trânsito, todo cuidado é pouco. Aguarde o momento certo e nunca atravesse sem verificar se é seguro!",
        "Essa foi por pouco! Lembre-se: os veículos nem sempre conseguem parar a tempo. Respeite a sinalização e proteja sua vida!"
    };

    // frase fixa mostrada quando o jogador perde todas as vidas
    private static final String MSG_FIM_DE_JOGO = "Você perdeu suas 4 vidas nesta partida, mas lembre-se: na vida real, você só tem uma. Cuide dela! Respeite as sinalizações, tenha atenção ao atravessar e faça escolhas seguras. Sua vida vale mais que qualquer pressa!";

    private boolean mostrandoTelaMensagem = false;  // true = jogo pausado mostrando a tela
    private String telaTitulo = "";
    private String telaTexto = "";
    private Color telaCor = Color.WHITE;            // cor do título e da borda do painel
    private float telaTempoBloqueio = 0f;           // evita fechar a tela sem querer ao apertar tecla na hora


    public Game() {
        shapeRender = new ShapeRenderer();
        batch = new SpriteBatch();
        viewport = new FitViewport(WORLD_LARGURA, WORLD_ALTURA);
        lanes = new FloatArray();
        lanesSentido = new FloatArray();

        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        player = new Player(worldW / 2f, 0f, GRID_SIZE, worldW, worldH);
        entidades = new Array<>();

        entidades.add(player);

        setupLanes();
        setupDecorations();

        FileHandle arquivoMusica = Gdx.files.internal("musica.mp3");

        if (arquivoMusica.exists()) {
            musica = Gdx.audio.newMusic(arquivoMusica);
            musica.setLooping(true);
            musica.setVolume(0.4f);
            musica.play();
        } else {
            Gdx.app.log("AUDIO", "musica.mp3 nao encontrada na pasta assets");
        }
    }

    @Override
    public void render(float delta) {
        handleInput();
        update(delta);

        ScreenUtils.clear(0.33f, 0.68f, 0.32f, 1f);
        viewport.apply();
        shapeRender.setProjectionMatrix(viewport.getCamera().combined);
        shapeRender.begin(ShapeRenderer.ShapeType.Filled);

        desenharGramado();
        desenharRuas();
        desenharMarcacoesDasRuas();
        desenharMeta();
        desenharEnfeites();
        desenharPainelDoHud();

        desenharCalcadas();
        desenharFaixasDePedestre();
        desenharSombrasDosCarros();

        for (int i = 0; i < entidades.size; i++) entidades.get(i).render(shapeRender);

        shapeRender.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        for (Decoration decoration : decorations) decoration.render(batch);
        for (int i = 0; i < entidades.size; i++) if (entidades.get(i) instanceof Car car) car.render(batch);

        player.render(batch);
        batch.end();

        shapeRender.begin(ShapeRenderer.ShapeType.Filled);
        desenharSinais();
        desenharBarraDeAviso();
        desenharPainelFimDeJogo();
        desenharPainelMensagem();
        shapeRender.end();

        Main.getInstance().batch.setProjectionMatrix(viewport.getCamera().combined);
        Main.getInstance().batch.begin();
        Main.getInstance().font.getData().setScale(1.0f);
        Main.getInstance().font.setColor(Color.WHITE);
        Main.getInstance().font.draw(Main.getInstance().batch, "VIDAS: " + player.getVidas() + "   PONTOS: " + pontos + "   FASE: " + fase, 10, 15);

        String aviso = getAviso();

        if (aviso != null) {
            Main.getInstance().font.setColor(getFaixaTimerMax() > 0f ? Color.YELLOW : Color.WHITE);
            desenharTextoCentralizado(Main.getInstance().font, aviso, viewport.getWorldHeight() - 7f);
            Main.getInstance().font.setColor(Color.WHITE);
        }

        if (gameOver) desenharTextoFimDeJogo();
        if (mostrandoTelaMensagem) desenharTextoTelaMensagem();

        Main.getInstance().batch.end();
    }

    private void handleInput() {
        if (mostrandoTelaMensagem) {
    // qualquer tecla fecha a tela e o jogo continua
        if (telaTempoBloqueio <= 0f && Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
        mostrandoTelaMensagem = false;
    }
        return; // enquanto a tela está aberta, o jogador não se move
}
        if (gameOver) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) Main.getInstance().setScreen(new Game());
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Main.getInstance().setScreen(new TitleScreen());

            return;
        }

        boolean up = Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W);
        boolean down = Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S);
        boolean left = Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A);
        boolean right = Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D);

        int dx = (right ? 1 : 0) - (left ? 1 : 0);
        int dy = (up ? 1 : 0) - (down ? 1 : 0);

        if (dx != 0) dy = 0;
        if (dx != 0 || dy != 0) player.move(dx, dy);

        if (musica != null && Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            if (musica.isPlaying()) musica.pause();
            else musica.play();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Main.getInstance().setScreen(new TitleScreen());
    }

    private void update(float delta) {
        if (gameOver) return;
        if (mostrandoTelaMensagem) {
        if (telaTempoBloqueio > 0f) telaTempoBloqueio -= delta;
            return; // pausa carros, sinal e tudo mais
}

        if (mensagemTimer > 0f) mensagemTimer -= delta;

        atualizarSinal(delta);
        atualizarFaixas(delta);
        atualizarVelocidadeDosCarros();

        for (int i = 0; i < entidades.size; i++) entidades.get(i).update(delta);

        for (int i = 0; i < lanes.size; i++) {
            laneSpawnTimers[i] -= delta;

            if (laneSpawnTimers[i] <= 0) {
                spawnCar(i);
                laneSpawnTimers[i] = MathUtils.random(1.2f, 2.8f);
            }
        }

        for (int i = entidades.size - 1; i >= 0; i--) {
            Entidade e = entidades.get(i);

            if (e instanceof Car car) {
                if (car.isCollidingWith(player)) {
                    Gdx.app.log("EVENT", "atropelado. Vidas restantes: " + (player.getVidas() - 1));
                    player.perderVida();
                    respawn();

                    // só mostra a mensagem se ainda restam vidas (senão aparece o FIM DE JOGO)
                    if (!gameOver) {
                    abrirTelaMensagem("ATENÇÃO!", MSG_PERDEU_VIDA[MathUtils.random(MSG_PERDEU_VIDA.length - 1)], Color.ORANGE);
                    }

                    return;
                }

                if (car.isOffScreen(viewport.getWorldWidth())) {
                    carrosAzuis.removeValue(car, true);
                    entidades.removeIndex(i);
                }
            }
        }

      if (player.getY() >= goalY) {
    Gdx.app.log("EVENT", "nice");

    // guarda antes do respawn(), que zera o usouFaixa
    boolean pisouNaFaixa = usouFaixa;

    int ganho = pisouNaFaixa ? 15 : 10; // 15 pontos se pisou na faixa
    pontos += ganho;
    fase++;

    String extra;

    if (fase <= MAX_RUAS) extra = "Nova rua e carros mais rapidos!";
    else if (pisouNaFaixa) extra = "Usou a faixa, muito bem!";
    else extra = DICAS[MathUtils.random(DICAS.length - 1)];

    mostrarMensagem("+" + ganho + " pontos - " + extra);

    respawn();

    if (pisouNaFaixa) {
        // sorteia UMA frase do grupo 1
        abrirTelaMensagem("PARABÉNS!",
            MSG_VITORIA_COMPLETA[MathUtils.random(MSG_VITORIA_COMPLETA.length - 1)],
            Color.GREEN);
    } else {
        // sorteia UMA frase do grupo 2
        abrirTelaMensagem("CAMINHO SEGURO?",
            MSG_VITORIA_INCOMPLETA[MathUtils.random(MSG_VITORIA_INCOMPLETA.length - 1)],
            Color.YELLOW);
    }
}
}


    private void setupLanes() {
        for (int i = entidades.size - 1; i >= 0; i--) {
            if (entidades.get(i) instanceof Car) entidades.removeIndex(i);
        }

        lanes.clear();
        lanesSentido.clear();
        carrosAzuis.clear();

        float worldH = viewport.getWorldHeight();
        int totalRows = (int) (worldH / GRID_SIZE);
        int maxRoadRow = totalRows - 3;
        int ruasDesejadas = Math.min(fase, MAX_RUAS);
        int linhaAtual = 2;

        for (int rua = 0; rua < ruasDesejadas; rua++) {
            int ruasRestantes = ruasDesejadas - rua - 1;
            int linhasLivres = maxRoadRow - linhaAtual + 1 - ruasRestantes * 2;
            int maxPistas = Math.min(PISTAS_MAX, linhasLivres);

            if (maxPistas < 1) break;

            int pistas = MathUtils.random(1, maxPistas);
            float sentidoDaRua = (rua % 2 == 0) ? 1f : -1f;

            for (int p = 0; p < pistas; p++) {
                float sentido = sentidoDaRua;

                if (pistas > 1 && p * 2 < pistas) sentido = -sentidoDaRua;

                lanes.add((linhaAtual + p) * GRID_SIZE);
                lanesSentido.add(sentido);
            }

            linhaAtual += pistas + 1;
        }

        float ultimaPista = lanes.size > 0 ? lanes.peek() : 0f;
        float metaMaxima = (totalRows - 1) * GRID_SIZE;
        goalY = Math.min(ultimaPista + GRID_SIZE * 3f, metaMaxima);

        laneSpeeds = new float[lanes.size];
        laneSpawnTimers = new float[lanes.size];

        faixaTimers = new float[getTotalRuas()];
        jogadorNaFaixaAntes = new boolean[getTotalRuas()];

        for (int i = 0; i < lanes.size; i++) {
            int ongoing = MathUtils.random(1, 3);

            laneSpeeds[i] = lanesSentido.get(i) * MathUtils.random(120f, 260f) * getMultiplicadorDeVelocidade();
            laneSpawnTimers[i] = MathUtils.random(0.2f, 1.5f);

            for (int c = 0; c < ongoing; c++) spawnCar(i, MathUtils.random(0f, viewport.getWorldWidth()));
        }
    }

    private void spawnCar(int idx, float startX) {
        float height = GRID_SIZE - 10f;
        float width = height * 2f;
        float y = lanes.get(idx) + 5f;

        for (Entidade e : entidades) {
            if (e instanceof Car car && Math.abs(car.getY() - y) < 1f && startX < car.getX() + car.bounds.width + 30f && startX + width > car.getX() - 30f) return;
        }

        Car novoCarro = new Car(startX, y, width, height, laneSpeeds[idx]);
        entidades.add(novoCarro);

        if (MathUtils.randomBoolean(0.5f)) carrosAzuis.add(novoCarro);
    }

    private void spawnCar(int idx) {
        float startX = (laneSpeeds[idx] > 0) ? -(GRID_SIZE - 10f) * 2f : viewport.getWorldWidth();

        spawnCar(idx, startX);
    }

    private void respawn() {
        Arrays.fill(faixaTimers, 0f);
        Arrays.fill(jogadorNaFaixaAntes, false);
        usouFaixa = false;

        if (player.getVidas() <= 0) {
            gameOver = true;
            if (musica != null) musica.pause();
            return;
        }

        player.reset(viewport.getWorldWidth() / 2f, 0f);
        setupLanes();
        setupDecorations();
    }

    private boolean ehLinhaDeRua(float y) {
        for (int i = 0; i < lanes.size; i++) {
            if (lanes.get(i) == y) return true;
        }

        return false;
    }

    private void setupDecorations() {
        decorations.clear();
        enfeites.clear();

        int colunas = (int) (viewport.getWorldWidth() / GRID_SIZE);
        int linhas = (int) (viewport.getWorldHeight() / GRID_SIZE);

        for (int row = 0; row < linhas; row++) {
            float y = row * GRID_SIZE;

            if (ehLinhaDeRua(y)) continue;
            if (ehLinhaDeRua(y + GRID_SIZE) || ehLinhaDeRua(y - GRID_SIZE)) continue;
            if (y >= goalY - GRID_SIZE && y < goalY + GRID_SIZE) continue;

            boolean podeGrande = row >= 1;

            for (int col = 0; col < colunas; col++) {
                float x = col * GRID_SIZE;
                float sorte = MathUtils.random();

                if (podeGrande && sorte < 0.025f && col < colunas - 1) {
                    enfeites.add(new Enfeite(LAGO, x, y, 0));
                    col++;
                } else if (podeGrande && sorte < 0.075f) {
                    enfeites.add(new Enfeite(ARVORE, x, y, MathUtils.random(0, 3)));
                } else if (sorte < 0.115f) {
                    enfeites.add(new Enfeite(ARBUSTO, x, y, 0));
                } else if (sorte < 0.175f) {
                    enfeites.add(new Enfeite(FLOR, x, y, MathUtils.random(0, CORES_FLOR.length - 1)));
                } else if (sorte < 0.205f) {
                    enfeites.add(new Enfeite(PEDRA, x, y, 0));
                } else if (sorte < 0.22f) {
                    enfeites.add(new Enfeite(COGUMELO, x, y, 0));
                } else if (sorte < 0.34f) {
                    enfeites.add(new Enfeite(TUFO, x, y, 0));
                } else if (MathUtils.randomBoolean(0.05f)) {
                    decorations.add(new Decoration(x, y, GRID_SIZE, GRID_SIZE));
                }
            }
        }
    }

    private void desenharGramado() {
        int colunas = (int) (viewport.getWorldWidth() / GRID_SIZE) + 1;
        int linhas = (int) (viewport.getWorldHeight() / GRID_SIZE) + 1;

        shapeRender.setColor(0.30f, 0.64f, 0.29f, 1f);

        for (int row = 0; row < linhas; row++) {
            for (int col = 0; col < colunas; col++) {
                if ((row + col) % 2 == 0) shapeRender.rect(col * GRID_SIZE, row * GRID_SIZE, GRID_SIZE, GRID_SIZE);
            }
        }
    }

    private void desenharRuas() {
        for (int i = 0; i < lanes.size; i++) {
            if (i % 2 == 0) shapeRender.setColor(0.22f, 0.22f, 0.25f, 1f);
            else shapeRender.setColor(0.25f, 0.25f, 0.28f, 1f);

            shapeRender.rect(0, lanes.get(i), viewport.getWorldWidth(), GRID_SIZE);
        }
    }

    private void desenharMarcacoesDasRuas() {
        float largura = viewport.getWorldWidth();

        for (int rua = 0; rua < getTotalRuas(); rua++) {
            float base = getRuaBaseY(rua);
            float topo = getRuaTopoY(rua);
            int pistas = Math.round((topo - base) / GRID_SIZE);

            shapeRender.setColor(0.85f, 0.85f, 0.85f, 1f);
            shapeRender.rect(0, base + 3f, largura, 2f);
            shapeRender.rect(0, topo - 5f, largura, 2f);

            if (pistas == 1) {
                for (float x = 0; x < largura; x += 60f) {
                    shapeRender.rect(x, base + GRID_SIZE / 2f - 1f, 30f, 3f);
                }
            }
        }

        for (int i = 1; i < lanes.size; i++) {
            if (getRuaDaFaixa(i) != getRuaDaFaixa(i - 1)) continue;

            float y = lanes.get(i);

            if (lanesSentido.get(i) != lanesSentido.get(i - 1)) {
                shapeRender.setColor(0.95f, 0.78f, 0.15f, 1f);
                shapeRender.rect(0, y - 3f, largura, 2f);
                shapeRender.rect(0, y + 1f, largura, 2f);
            } else {
                shapeRender.setColor(0.85f, 0.85f, 0.85f, 1f);

                for (float x = 0; x < largura; x += 60f) {
                    shapeRender.rect(x, y - 1f, 30f, 2f);
                }
            }
        }
    }

    private void desenharSombrasDosCarros() {
        shapeRender.setColor(0.10f, 0.10f, 0.13f, 1f);

        for (int i = 0; i < entidades.size; i++) {
            if (entidades.get(i) instanceof Car car) {
                shapeRender.ellipse(car.getX() + 4f, car.getY() - 1f, car.bounds.width - 8f, 9f);
            }
        }
    }

    private void desenharPainelDoHud() {
        shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);
        shapeRender.rect(0, 0, 300f, 22f);
        shapeRender.circle(300f, 11f, 11f);

        shapeRender.setColor(0.95f, 0.75f, 0.15f, 1f);
        shapeRender.rect(0, 22f, 300f, 2f);
    }

    private void desenharMeta() {
        float quad = GRID_SIZE / 2f;
        int colunas = (int) (viewport.getWorldWidth() / quad) + 1;

        shapeRender.setColor(0.20f, 0.50f, 0.22f, 1f);
        shapeRender.rect(0, goalY - 4f, viewport.getWorldWidth(), 4f);

        for (int i = 0; i < colunas; i++) {
            for (int j = 0; j < 2; j++) {
                if ((i + j) % 2 == 0) shapeRender.setColor(0.95f, 0.75f, 0.15f, 1f);
                else shapeRender.setColor(1f, 1f, 1f, 1f);

                shapeRender.rect(i * quad, goalY + j * quad, quad, quad);
            }
        }

        desenharBandeirinhas();
        desenharBandeira(10f, goalY);
        desenharBandeira(viewport.getWorldWidth() - 20f, goalY);
    }

    private void desenharBandeirinhas() {
        float largura = viewport.getWorldWidth();
        float yCorda = goalY + 58f;

        shapeRender.setColor(0.35f, 0.25f, 0.15f, 1f);
        shapeRender.rect(14f, yCorda, largura - 28f, 2f);

        int cor = 0;

        for (float x = 40f; x < largura - 60f; x += 40f) {
            shapeRender.setColor(CORES_BANDEIRINHA[cor % CORES_BANDEIRINHA.length]);
            shapeRender.triangle(x, yCorda, x + 18f, yCorda, x + 9f, yCorda - 12f);
            cor++;
        }
    }

    private void desenharBandeira(float x, float y) {
        shapeRender.setColor(0.85f, 0.85f, 0.88f, 1f);
        shapeRender.rect(x, y, 4f, 62f);

        shapeRender.setColor(0.90f, 0.15f, 0.15f, 1f);
        shapeRender.triangle(x + 4f, y + 62f, x + 4f, y + 48f, x + 24f, y + 55f);

        shapeRender.setColor(1f, 0.85f, 0.1f, 1f);
        shapeRender.circle(x + 2f, y + 63f, 3f);
    }

    private void desenharEnfeites() {
        for (int i = 0; i < enfeites.size; i++) {
            Enfeite e = enfeites.get(i);

            switch (e.tipo) {
                case ARVORE -> desenharArvore(e.x, e.y, e.cor);
                case LAGO -> desenharLago(e.x, e.y);
                case FLOR -> desenharFlores(e.x, e.y, e.cor);
                case ARBUSTO -> desenharArbusto(e.x, e.y);
                case TUFO -> desenharTufo(e.x, e.y);
                case PEDRA -> desenharPedra(e.x, e.y);
                case COGUMELO -> desenharCogumelo(e.x, e.y);
            }
        }
    }

    private void desenharArvore(float x, float y, int cor) {
        if (cor == PINHEIRO) {
            desenharPinheiro(x, y);
            return;
        }

        shapeRender.setColor(0.20f, 0.50f, 0.22f, 1f);
        shapeRender.ellipse(x + 8f, y + 2f, 34f, 10f);

        shapeRender.setColor(0.42f, 0.26f, 0.12f, 1f);
        shapeRender.rect(x + 21f, y + 5f, 8f, 18f);

        shapeRender.setColor(0.52f, 0.34f, 0.17f, 1f);
        shapeRender.rect(x + 21f, y + 5f, 3f, 18f);

        shapeRender.setColor(COPA_ESCURA[cor]);
        shapeRender.circle(x + 25f, y + 32f, 15f);
        shapeRender.circle(x + 14f, y + 26f, 11f);
        shapeRender.circle(x + 36f, y + 26f, 11f);

        shapeRender.setColor(COPA_CLARA[cor]);
        shapeRender.circle(x + 21f, y + 36f, 8f);
        shapeRender.circle(x + 32f, y + 31f, 5f);
        shapeRender.circle(x + 12f, y + 28f, 4f);
    }

    private void desenharPinheiro(float x, float y) {
        shapeRender.setColor(0.20f, 0.50f, 0.22f, 1f);
        shapeRender.ellipse(x + 10f, y + 2f, 30f, 9f);

        shapeRender.setColor(0.42f, 0.26f, 0.12f, 1f);
        shapeRender.rect(x + 22f, y + 5f, 6f, 10f);

        shapeRender.setColor(0.07f, 0.34f, 0.20f, 1f);
        shapeRender.triangle(x + 8f, y + 13f, x + 42f, y + 13f, x + 25f, y + 31f);
        shapeRender.triangle(x + 12f, y + 24f, x + 38f, y + 24f, x + 25f, y + 40f);
        shapeRender.triangle(x + 16f, y + 34f, x + 34f, y + 34f, x + 25f, y + 48f);

        shapeRender.setColor(0.15f, 0.50f, 0.28f, 1f);
        shapeRender.triangle(x + 14f, y + 14f, x + 25f, y + 14f, x + 25f, y + 28f);
        shapeRender.triangle(x + 17f, y + 25f, x + 25f, y + 25f, x + 25f, y + 37f);
        shapeRender.triangle(x + 20f, y + 35f, x + 25f, y + 35f, x + 25f, y + 45f);
    }

    private void desenharLago(float x, float y) {
        float largura = GRID_SIZE * 2f - 8f;

        shapeRender.setColor(0.60f, 0.48f, 0.28f, 1f);
        shapeRender.ellipse(x + 2f, y + 6f, largura + 4f, 38f);

        shapeRender.setColor(0.20f, 0.55f, 0.85f, 1f);
        shapeRender.ellipse(x + 5f, y + 9f, largura - 2f, 32f);

        shapeRender.setColor(0.32f, 0.68f, 0.92f, 1f);
        shapeRender.ellipse(x + 10f, y + 15f, largura - 12f, 20f);

        shapeRender.setColor(0.75f, 0.90f, 1f, 1f);
        shapeRender.ellipse(x + 22f, y + 26f, 28f, 8f);

        shapeRender.setColor(0.15f, 0.55f, 0.25f, 1f);
        shapeRender.ellipse(x + 14f, y + 20f, 12f, 6f);
        shapeRender.ellipse(x + 62f, y + 28f, 12f, 6f);

        shapeRender.setColor(1f, 0.6f, 0.75f, 1f);
        shapeRender.circle(x + 68f, y + 31f, 2f);
        shapeRender.circle(x + 20f, y + 23f, 2f);
    }

    private void desenharFlores(float x, float y, int cor) {
        desenharUmaFlor(x + 14f, y + 16f, CORES_FLOR[cor]);
        desenharUmaFlor(x + 34f, y + 30f, CORES_FLOR[(cor + 1) % CORES_FLOR.length]);
    }

    private void desenharUmaFlor(float cx, float cy, Color corPetala) {
        shapeRender.setColor(0.12f, 0.45f, 0.18f, 1f);
        shapeRender.rect(cx - 1f, cy - 8f, 2f, 8f);

        shapeRender.setColor(corPetala);
        shapeRender.circle(cx - 3f, cy, 3f);
        shapeRender.circle(cx + 3f, cy, 3f);
        shapeRender.circle(cx, cy + 3f, 3f);
        shapeRender.circle(cx, cy - 3f, 3f);

        shapeRender.setColor(1f, 0.85f, 0.1f, 1f);
        shapeRender.circle(cx, cy, 2f);
    }

    private void desenharArbusto(float x, float y) {
        shapeRender.setColor(0.20f, 0.50f, 0.22f, 1f);
        shapeRender.ellipse(x + 6f, y + 4f, 38f, 9f);

        shapeRender.setColor(0.12f, 0.45f, 0.18f, 1f);
        shapeRender.circle(x + 16f, y + 18f, 11f);
        shapeRender.circle(x + 34f, y + 18f, 11f);
        shapeRender.circle(x + 25f, y + 24f, 13f);

        shapeRender.setColor(0.28f, 0.65f, 0.28f, 1f);
        shapeRender.circle(x + 21f, y + 27f, 5f);
        shapeRender.circle(x + 35f, y + 21f, 4f);

        shapeRender.setColor(0.85f, 0.15f, 0.20f, 1f);
        shapeRender.circle(x + 14f, y + 16f, 2f);
        shapeRender.circle(x + 30f, y + 14f, 2f);
        shapeRender.circle(x + 38f, y + 22f, 2f);
    }

    private void desenharTufo(float x, float y) {
        shapeRender.setColor(0.18f, 0.50f, 0.22f, 1f);
        shapeRender.triangle(x + 20f, y + 15f, x + 24f, y + 15f, x + 21f, y + 24f);
        shapeRender.triangle(x + 24f, y + 15f, x + 28f, y + 15f, x + 26f, y + 26f);
        shapeRender.triangle(x + 28f, y + 15f, x + 32f, y + 15f, x + 32f, y + 23f);
    }

    private void desenharPedra(float x, float y) {
        shapeRender.setColor(0.20f, 0.48f, 0.22f, 1f);
        shapeRender.ellipse(x + 14f, y + 12f, 26f, 6f);

        shapeRender.setColor(0.52f, 0.54f, 0.56f, 1f);
        shapeRender.ellipse(x + 15f, y + 15f, 24f, 14f);

        shapeRender.setColor(0.68f, 0.70f, 0.72f, 1f);
        shapeRender.ellipse(x + 20f, y + 21f, 10f, 5f);
    }

    private void desenharCogumelo(float x, float y) {
        shapeRender.setColor(0.20f, 0.48f, 0.22f, 1f);
        shapeRender.ellipse(x + 17f, y + 12f, 18f, 5f);

        shapeRender.setColor(0.96f, 0.93f, 0.85f, 1f);
        shapeRender.rect(x + 23f, y + 14f, 5f, 8f);

        shapeRender.setColor(0.88f, 0.18f, 0.18f, 1f);
        shapeRender.ellipse(x + 17f, y + 20f, 18f, 12f);

        shapeRender.setColor(1f, 1f, 1f, 1f);
        shapeRender.circle(x + 22f, y + 26f, 2f);
        shapeRender.circle(x + 29f, y + 25f, 1.5f);
    }

    private float getMultiplicadorDeVelocidade() {
        return Math.min(1f + (fase - 1) * 0.3f, 4f);
    }

    // Liga a tela de mensagem e pausa o jogo
private void abrirTelaMensagem(String titulo, String texto, Color cor) {
    mostrandoTelaMensagem = true;
    telaTitulo = titulo;
    telaTexto = texto;
    telaCor = cor;
    telaTempoBloqueio = 0.6f; // por 0,6s a tecla não fecha a tela
}

// Desenha o painel (retângulos). Chamado dentro do bloco do shapeRender
private void desenharPainelMensagem() {
    if (!mostrandoTelaMensagem) return;

    float cx = viewport.getWorldWidth() / 2f;
    float cy = viewport.getWorldHeight() / 2f;

    shapeRender.setColor(telaCor);                                        // borda
    shapeRender.rect(cx - LARGURA_TELA_MSG / 2f - 4f, cy - 144f, LARGURA_TELA_MSG + 8f, 318f);

    shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);                         // fundo
    shapeRender.rect(cx - LARGURA_TELA_MSG / 2f, cy - 140f, LARGURA_TELA_MSG, 310f);
}

// Desenha os textos do painel. Chamado dentro do bloco do batch
private void desenharTextoTelaMensagem() {
    Main m = Main.getInstance();
    float cy = viewport.getWorldHeight() / 2f;
    float larguraTexto = LARGURA_TELA_MSG - 60f;

    // título
    m.fonteGrande.getData().setScale(0.7f);
    m.fonteGrande.setColor(telaCor);
    desenharTextoCentralizado(m.fonteGrande, telaTitulo, cy + 150f);
    m.fonteGrande.getData().setScale(1f);

    // mensagem, com quebra de linha automática
    m.fonteMedia.getData().setScale(0.8f);
    GlyphLayout layout = new GlyphLayout(m.fonteMedia, telaTexto, Color.WHITE, larguraTexto, Align.center, true);
    m.fonteMedia.draw(m.batch, layout, (viewport.getWorldWidth() - larguraTexto) / 2f, cy + 75f);
    m.fonteMedia.getData().setScale(1f);

    // instrução (só aparece depois do bloqueio)
    if (telaTempoBloqueio <= 0f) {
        m.font.setColor(Color.YELLOW);
        desenharTextoCentralizado(m.font, "Pressione qualquer tecla para continuar", cy - 110f);
        m.font.setColor(Color.WHITE);
    }
}

    private void mostrarMensagem(String texto) {
        mensagem = texto;
        mensagemTimer = 3.5f;
    }

    private float getFaixaTimerMax() {
        float maior = 0f;

        for (int i = 0; i < faixaTimers.length; i++) {
            if (faixaTimers[i] > maior) maior = faixaTimers[i];
        }

        return maior;
    }

    private String getAviso() {
        float faixaTimerMax = getFaixaTimerMax();

        if (faixaTimerMax > 0f) return "Carros azuis parados: " + (int) Math.ceil(faixaTimerMax) + "s";
        if (mensagemTimer > 0f) return mensagem;

        if (sinalVermelho && getTotalRuas() > 1) {
            int restante = (int) Math.ceil(Math.max(0f, TEMPO_SINAL_VERMELHO - sinalTimer));
            return "Sinal vermelho: carros parados " + restante + "s";
        }

        return null;
    }

    private int getRuaDaFaixa(int faixa) {
        int rua = 0;

        for (int i = 1; i <= faixa; i++) {
            if (lanes.get(i) - lanes.get(i - 1) > GRID_SIZE + 1f) rua++;
        }

        return rua;
    }

    private int getTotalRuas() {
        if (lanes.size == 0) return 0;

        return getRuaDaFaixa(lanes.size - 1) + 1;
    }

    private float getRuaBaseY(int rua) {
        for (int i = 0; i < lanes.size; i++) {
            if (getRuaDaFaixa(i) == rua) return lanes.get(i);
        }

        return 0f;
    }

    private float getRuaTopoY(int rua) {
        float topo = 0f;

        for (int i = 0; i < lanes.size; i++) {
            if (getRuaDaFaixa(i) == rua) topo = lanes.get(i) + GRID_SIZE;
        }

        return topo;
    }

    private boolean temSinal(int rua) {
        return rua % 2 == 1;
    }

    private float getFaixaX(int rua) {
        if (temSinal(rua)) return FAIXA_X_DO_SEMAFORO;

        return viewport.getWorldWidth() / 2f - FAIXA_LARGURA / 2f;
    }

    private void atualizarSinal(float delta) {
        sinalTimer += delta;

        float tempoDoSinal = sinalVermelho ? TEMPO_SINAL_VERMELHO : 5f;

        if (sinalTimer >= tempoDoSinal) {
            sinalTimer = 0f;
            sinalVermelho = !sinalVermelho;
        }
    }

    private void atualizarFaixas(float delta) {
        for (int rua = 0; rua < getTotalRuas(); rua++) {
            if (jogadorAtravessandoNaFaixa(rua)) usouFaixa = true;

            if (temSinal(rua)) continue;

            boolean naFaixa = jogadorNaFaixa(rua);

            if (naFaixa && !jogadorNaFaixaAntes[rua]) faixaTimers[rua] = TEMPO_FAIXA;

            jogadorNaFaixaAntes[rua] = naFaixa;

            if (faixaTimers[rua] > 0f) faixaTimers[rua] -= delta;
        }
    }

    private void atualizarVelocidadeDosCarros() {
        for (int i = 0; i < entidades.size; i++) {
            if (!(entidades.get(i) instanceof Car car)) continue;

            int faixa = getFaixaDoCarro(car);
            if (faixa < 0) continue;

            int rua = getRuaDaFaixa(faixa);
            float velocidadeNormal = laneSpeeds[faixa];
            boolean deveParar = false;

            if (temSinal(rua)) {
                if (sinalVermelho) deveParar = estaChegandoNaFaixa(car, velocidadeNormal, getFaixaX(rua));
            } else if (carrosAzuis.contains(car, true) && faixaTimers[rua] > 0f) {
                deveParar = estaChegandoNaFaixa(car, velocidadeNormal, getFaixaX(rua));
            }

            if (!deveParar) deveParar = temCarroParadoNaFrente(car, faixa, velocidadeNormal);

            car.velocidade.x = deveParar ? 0f : velocidadeNormal;
        }
    }

    private boolean temCarroParadoNaFrente(Car car, int faixa, float velocidadeNormal) {
        for (int i = 0; i < entidades.size; i++) {
            if (!(entidades.get(i) instanceof Car outro)) continue;
            if (outro == car || outro.velocidade.x != 0f) continue;
            if (getFaixaDoCarro(outro) != faixa) continue;

            float distancia;

            if (velocidadeNormal > 0) distancia = outro.getX() - (car.getX() + car.bounds.width);
            else distancia = car.getX() - (outro.getX() + outro.bounds.width);

            if (distancia >= 0f && distancia < DISTANCIA_FILA) return true;
        }

        return false;
    }

    private int getFaixaDoCarro(Car car) {
        for (int i = 0; i < lanes.size; i++) {
            if (Math.abs(car.getY() - (lanes.get(i) + 5f)) < 1f) return i;
        }

        return -1;
    }

    private boolean jogadorNaColunaDaFaixa(int rua) {
        float centroDoJogador = player.getX() + GRID_SIZE / 2f;
        float faixaX = getFaixaX(rua);

        return centroDoJogador >= faixaX && centroDoJogador <= faixaX + FAIXA_LARGURA;
    }

    private boolean jogadorNaFaixa(int rua) {
        float base = getRuaBaseY(rua);
        float topo = getRuaTopoY(rua);

        boolean pertoDaRuaNoY = player.getY() >= base - GRID_SIZE - 1f && player.getY() <= topo - GRID_SIZE + 1f;

        return jogadorNaColunaDaFaixa(rua) && pertoDaRuaNoY;
    }

    private boolean jogadorAtravessandoNaFaixa(int rua) {
        float base = getRuaBaseY(rua);
        float topo = getRuaTopoY(rua);

        boolean naRuaNoY = player.getY() >= base - 1f && player.getY() <= topo - GRID_SIZE + 1f;

        return jogadorNaColunaDaFaixa(rua) && naRuaNoY;
    }

    private boolean estaChegandoNaFaixa(Car car, float velocidadeNormal, float faixaX) {
        float janela = Math.max(10f, Math.abs(velocidadeNormal) * 0.05f);

        if (velocidadeNormal > 0) {
            float frente = car.getX() + car.bounds.width;
            float linhaDeParada = faixaX - MARGEM_FAIXA;

            return frente >= linhaDeParada - janela && frente <= linhaDeParada;
        } else {
            float frente = car.getX();
            float linhaDeParada = faixaX + FAIXA_LARGURA + MARGEM_FAIXA;

            return frente <= linhaDeParada + janela && frente >= linhaDeParada;
        }
    }

    private void desenharCalcadas() {
        float largura = viewport.getWorldWidth();

        for (int rua = 0; rua < getTotalRuas(); rua++) {
            float base = getRuaBaseY(rua);
            float topo = getRuaTopoY(rua);

            shapeRender.setColor(0.12f, 0.12f, 0.15f, 1f);
            shapeRender.rect(0, base, largura, 4f);
            shapeRender.rect(0, topo - 4f, largura, 4f);

            shapeRender.setColor(0.80f, 0.80f, 0.77f, 1f);
            shapeRender.rect(0, base - CALCADA_ALTURA, largura, CALCADA_ALTURA);
            shapeRender.rect(0, topo, largura, CALCADA_ALTURA);

            shapeRender.setColor(0.68f, 0.68f, 0.65f, 1f);

            for (float x = 0; x < largura; x += 25f) {
                shapeRender.rect(x, base - CALCADA_ALTURA, 1f, CALCADA_ALTURA - 2f);
                shapeRender.rect(x, topo + 2f, 1f, CALCADA_ALTURA - 2f);
            }

            shapeRender.setColor(0.90f, 0.90f, 0.87f, 1f);
            shapeRender.rect(0, base - CALCADA_ALTURA, largura, 2f);
            shapeRender.rect(0, topo + CALCADA_ALTURA - 2f, largura, 2f);

            shapeRender.setColor(0.55f, 0.55f, 0.55f, 1f);
            shapeRender.rect(0, base - 2f, largura, 2f);
            shapeRender.rect(0, topo, largura, 2f);
        }
    }

    private void desenharFaixasDePedestre() {
        shapeRender.setColor(0.95f, 0.95f, 0.95f, 1f);

        for (int rua = 0; rua < getTotalRuas(); rua++) {
            float x = getFaixaX(rua);
            float base = getRuaBaseY(rua);
            float topo = getRuaTopoY(rua);
            int listras = (int) ((topo - base) / 10f);

            for (int i = 0; i < listras; i++) {
                shapeRender.rect(x, base + 2f + i * 10f, FAIXA_LARGURA, 6f);
            }
        }
    }

    private void desenharSinais() {
        for (int rua = 0; rua < getTotalRuas(); rua++) {
            if (!temSinal(rua)) continue;

            float faixaX = getFaixaX(rua);
            float y = getRuaTopoY(rua) + CALCADA_ALTURA - 8f;

            desenharSemaforo(faixaX - 34f, y);
            desenharSemaforo(faixaX + FAIXA_LARGURA + 12f, y);
        }
    }

    private void desenharSemaforo(float x, float y) {
        float cx = x + 11f;

        shapeRender.setColor(0.35f, 0.35f, 0.38f, 1f);
        shapeRender.rect(x + 9f, y - 4f, 4f, 6f);
        shapeRender.rect(x - 2f, y - 2f, 26f, 42f);

        shapeRender.setColor(0.08f, 0.08f, 0.08f, 1f);
        shapeRender.rect(x, y, 22f, 38f);

        if (sinalVermelho) {
            shapeRender.setColor(1f, 0.55f, 0.55f, 1f);
            shapeRender.circle(cx, y + 30f, 7f);
            shapeRender.setColor(1f, 0.15f, 0.15f, 1f);
        } else {
            shapeRender.setColor(0.3f, 0.05f, 0.05f, 1f);
        }
        shapeRender.circle(cx, y + 30f, 5f);

        shapeRender.setColor(0.3f, 0.25f, 0.05f, 1f);
        shapeRender.circle(cx, y + 19f, 5f);

        if (!sinalVermelho) {
            shapeRender.setColor(0.6f, 1f, 0.65f, 1f);
            shapeRender.circle(cx, y + 8f, 7f);
            shapeRender.setColor(0.2f, 1f, 0.3f, 1f);
        } else {
            shapeRender.setColor(0.05f, 0.3f, 0.08f, 1f);
        }
        shapeRender.circle(cx, y + 8f, 5f);
    }

    private void desenharBarraDeAviso() {
        if (getAviso() == null) return;

        shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);
        shapeRender.rect(0, viewport.getWorldHeight() - 28f, viewport.getWorldWidth(), 28f);
    }

    private void desenharPainelFimDeJogo() {
    if (!gameOver) return;

    float largura = Math.min(viewport.getWorldWidth() - 40f, 900f); // painel mais largo
    float cx = viewport.getWorldWidth() / 2f;
    float cy = viewport.getWorldHeight() / 2f;

    shapeRender.setColor(0.95f, 0.75f, 0.15f, 1f); // borda amarela
    shapeRender.rect(cx - largura / 2f - 3f, cy - 183f, largura + 6f, 376f);

    shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);  // fundo escuro
    shapeRender.rect(cx - largura / 2f, cy - 180f, largura, 370f);
}

    private void desenharTextoFimDeJogo() {
        Main m = Main.getInstance();
        float cy = viewport.getWorldHeight() / 2f;
        float larguraTexto = Math.min(viewport.getWorldWidth() - 40f, 900f) - 60f;

        // título
        m.fonteGrande.setColor(1f, 0.3f, 0.3f, 1f);
        desenharTextoCentralizado(m.fonteGrande, "FIM DE JOGO", cy + 175f);

        // pontos e fase
        m.fonteMedia.getData().setScale(1f);
        m.fonteMedia.setColor(Color.WHITE);
        desenharTextoCentralizado(m.fonteMedia, "Pontos: " + pontos + "   Fase: " + fase, cy + 110f);

        // frase conscientizadora, com quebra de linha automática
        m.fonteMedia.getData().setScale(0.7f);
        GlyphLayout layout = new GlyphLayout(m.fonteMedia, MSG_FIM_DE_JOGO, Color.WHITE, larguraTexto, Align.center, true);
        m.fonteMedia.draw(m.batch, layout, (viewport.getWorldWidth() - larguraTexto) / 2f, cy + 60f);
        m.fonteMedia.getData().setScale(1f);

        // instruções
        m.font.setColor(Color.YELLOW);
        desenharTextoCentralizado(m.font, "ENTER: jogar de novo   ESC: menu", cy - 140f);
        m.font.setColor(Color.WHITE);
    }

    private void desenharTextoCentralizado(BitmapFont fonte, String texto, float y) {
        GlyphLayout layout = new GlyphLayout(fonte, texto);

        fonte.draw(Main.getInstance().batch, layout, (viewport.getWorldWidth() - layout.width) / 2f, y);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void hide() {
        if (musica != null) {
            musica.stop();
            musica.dispose();
            musica = null;
        }
    }

    @Override
    public void dispose() {
        shapeRender.dispose();
        batch.dispose();
        player.dispose();
        Decoration.dispose();
    }
}
