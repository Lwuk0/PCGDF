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

    private static final Color[] CORES_BANDEIRINHA = {
        new Color(0.90f, 0.15f, 0.15f, 1f),
        new Color(0.98f, 0.82f, 0.15f, 1f),
        new Color(0.25f, 0.55f, 0.90f, 1f),
        new Color(1f, 1f, 1f, 1f)
    };

    private static final float[] POSTES_X = {80f, 450f, 850f, 1180f};

    private Music musica;
    private boolean musicaMutada = false;
    private int vidasMaximas;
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
    private static final float CHANCE_DECORACAO = 0.25f;
    private static final float HUD_MARGEM = 16f;
    private static final float HUD_ALTURA = 54f;
    private static final float HUD_TITULO_ALTURA = 20f;
    private static final float HUD_VIDAS_X = HUD_MARGEM;
    private static final float HUD_VIDAS_LARGURA = 170f;
    private static final float HUD_PONTOS_X = HUD_VIDAS_X + HUD_VIDAS_LARGURA + 8f;
    private static final float HUD_PONTOS_LARGURA = 150f;
    private static final float HUD_FASE_X = HUD_PONTOS_X + HUD_PONTOS_LARGURA + 8f;
    private static final float HUD_FASE_LARGURA = 200f;
    private static final float HUD_MUSICA_LARGURA = 260f;
    private static final float HUD_MUSICA_ALTURA = 34f;
    private static final float VOLUME_MUSICA = 0.4f;
    private static final float TEMPO_SINAL_VERDE = 5f;
    private static final float TEMPO_BLOQUEIO_TELA = 0.6f;
    private static final float VELOCIDADE_MIN = 120f;
    private static final float VELOCIDADE_MAX = 260f;

    private static final int MAX_FASES = 5;
    private static final int MAX_RUAS = 3;
    private static final int PISTAS_MAX = 4;

    private static final float AUMENTO_VELOCIDADE_POR_FASE = 0.25f;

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

    private boolean[] entrouPelaFaixaNaRua = new boolean[0];
    private boolean[] saiuPelaFaixaNaRua = new boolean[0];
    private boolean[] jogadorNaRuaAntes = new boolean[0];

    private int pontos = 0;
    private int fase = 1;
    private boolean gameOver = false;
    private boolean venceuJogo = false;
    private boolean ultimaTravessiaCerta = true;

    private String mensagem = "";
    private float mensagemTimer = 0f;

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

    private static final String MSG_FIM_DE_JOGO = "Você perdeu suas 4 vidas nesta partida, mas lembre-se: na vida real, você só tem uma. Cuide dela! Respeite as sinalizações, tenha atenção ao atravessar e faça escolhas seguras. Sua vida vale mais que qualquer pressa!";

    private static final String MSG_VITORIA_FINAL = "Parabéns! Você concluiu as 5 fases! Na vida real, atravesse sempre na faixa de pedestres, respeite o semáforo e tenha atenção. Pequenas atitudes salvam vidas!";

    private static final String MSG_VITORIA_FINAL_INCOMPLETA = "Você concluiu as 5 fases, mas na última travessia não usou a faixa de pedestres em todas as ruas. Na vida real, atravesse sempre na faixa, respeite o semáforo e tenha atenção. Sua vida vale mais que qualquer pressa!";

    private boolean mostrandoTelaMensagem = false;
    private String telaTitulo = "";
    private String telaTexto = "";
    private Color telaCor = Color.WHITE;
    private float telaTempoBloqueio = 0f;

    public Game() {
        shapeRender = new ShapeRenderer();
        batch = new SpriteBatch();
        viewport = new FitViewport(WORLD_LARGURA, WORLD_ALTURA);
        lanes = new FloatArray();
        lanesSentido = new FloatArray();

        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        player = new Player(worldW / 2f, 0f, GRID_SIZE, worldW, worldH);
        vidasMaximas = player.getVidas();
        entidades = new Array<>();

        entidades.add(player);

        setupLanes();
        setupDecorations();

        FileHandle arquivoMusica = Gdx.files.internal("musica.mp3");

        if (arquivoMusica.exists()) {
            musica = Gdx.audio.newMusic(arquivoMusica);
            musica.setLooping(true);
            musica.setVolume(VOLUME_MUSICA);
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
        shapeRender.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        for (Decoration decoration : decorations) decoration.render(batch);
        batch.end();

        shapeRender.begin(ShapeRenderer.ShapeType.Filled);
        desenharCalcadas();
        desenharPostes();
        desenharFaixasDePedestre();
        desenharSombrasDosCarros();
        for (int i = 0; i < entidades.size; i++) entidades.get(i).render(shapeRender);
        shapeRender.end();

        batch.begin();
        for (int i = 0; i < entidades.size; i++) if (entidades.get(i) instanceof Car car) car.render(batch);
        player.render(batch);
        batch.end();

        shapeRender.begin(ShapeRenderer.ShapeType.Filled);
        desenharSinais();
        desenharPainelDoHud();
        desenharPainelDaMusica();
        desenharBarraDeAviso();
        desenharPainelFimDeJogo();
        desenharPainelMensagem();
        shapeRender.end();

        Main.getInstance().batch.setProjectionMatrix(viewport.getCamera().combined);
        Main.getInstance().batch.begin();
        desenharTextoDoHud();

        desenharTextoDaMusica();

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

    private void alternarMusica() {
        if (musica == null) return;

        musicaMutada = !musicaMutada;
        musica.setVolume(musicaMutada ? 0f : VOLUME_MUSICA);
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) alternarMusica();

        if (mostrandoTelaMensagem) {
            if (telaTempoBloqueio <= 0f && Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
                mostrandoTelaMensagem = false;
            }
            return;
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
        if (dx != 0 || dy != 0) {
            player.move(dx, dy);
            conferirTravessiaDasRuas();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Main.getInstance().setScreen(new TitleScreen());
    }

    private void update(float delta) {
        if (gameOver) return;
        if (mostrandoTelaMensagem) {
            if (telaTempoBloqueio > 0f) telaTempoBloqueio -= delta;
            return;
        }

        if (mensagemTimer > 0f) mensagemTimer -= delta;

        conferirTravessiaDasRuas();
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

            boolean atravessouCerto = atravessouCertoEmTodasAsRuas();
            String ruasErradas = getRuasErradas();

            if (!atravessouCerto) Gdx.app.log("TRAVESSIA", "errou " + ruasErradas + " | jogador x=" + player.getX() + " y=" + player.getY());

            int ganho = atravessouCerto ? 15 : 10;
            pontos += ganho;

            if (fase >= MAX_FASES) {
                ultimaTravessiaCerta = atravessouCerto;
                venceuJogo = true;
                gameOver = true;
                return;
            }

            fase++;

            String extra;

            if (!atravessouCerto) extra = "Faltou usar a faixa " + ruasErradas + "!";
            else if (fase <= MAX_RUAS) extra = "Nova rua e carros mais rapidos!";
            else extra = "Usou a faixa, muito bem!";

            mostrarMensagem("+" + ganho + " pontos - " + extra);

            respawn();

            if (atravessouCerto) {
                abrirTelaMensagem("PARABÉNS!",
                    MSG_VITORIA_COMPLETA[MathUtils.random(MSG_VITORIA_COMPLETA.length - 1)],
                    Color.GREEN);
            } else {
                abrirTelaMensagem("VOCÊ NÃO USOU A FAIXA!",
                    "Você atravessou fora da faixa de pedestres " + ruasErradas + ". "
                        + MSG_VITORIA_INCOMPLETA[MathUtils.random(MSG_VITORIA_INCOMPLETA.length - 1)],
                    Color.RED);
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
        entrouPelaFaixaNaRua = new boolean[getTotalRuas()];
        saiuPelaFaixaNaRua = new boolean[getTotalRuas()];
        jogadorNaRuaAntes = new boolean[getTotalRuas()];

        for (int i = 0; i < lanes.size; i++) {
            int ongoing = MathUtils.random(1, 3);

            laneSpeeds[i] = lanesSentido.get(i) * MathUtils.random(VELOCIDADE_MIN, VELOCIDADE_MAX) * getMultiplicadorDeVelocidade();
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
        Arrays.fill(entrouPelaFaixaNaRua, false);
        Arrays.fill(saiuPelaFaixaNaRua, false);
        Arrays.fill(jogadorNaRuaAntes, false);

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

        int colunas = (int) (viewport.getWorldWidth() / GRID_SIZE);
        int linhas = (int) (viewport.getWorldHeight() / GRID_SIZE);

        for (int row = 0; row < linhas; row++) {
            float y = row * GRID_SIZE;

            if (ehLinhaDeRua(y)) continue;
            if (ehLinhaDeRua(y + GRID_SIZE) || ehLinhaDeRua(y - GRID_SIZE)) continue;
            if (y >= goalY - GRID_SIZE && y < goalY + GRID_SIZE) continue;

            for (int col = 0; col < colunas; col++) {
                if (MathUtils.randomBoolean(CHANCE_DECORACAO)) {
                    decorations.add(new Decoration(col * GRID_SIZE, y, GRID_SIZE, GRID_SIZE));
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

        shapeRender.setColor(0.40f, 0.74f, 0.35f, 1f);

        for (int row = 0; row < linhas; row++) {
            for (int col = 0; col < colunas; col++) {
                if ((row * 7 + col * 13) % 9 == 0) {
                    shapeRender.ellipse(col * GRID_SIZE + 8f, row * GRID_SIZE + 14f, 32f, 14f);
                }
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

    private void desenharMoldura(float x, float y, float largura, float altura) {
        shapeRender.setColor(0.95f, 0.75f, 0.15f, 1f);
        shapeRender.rect(x - 2f, y - 2f, largura + 4f, altura + 4f);

        shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);
        shapeRender.rect(x, y, largura, altura);
    }

    private void desenharCartaoDoHud(float x, float largura) {
        desenharMoldura(x, HUD_MARGEM, largura, HUD_ALTURA);

        shapeRender.setColor(0.14f, 0.14f, 0.24f, 1f);
        shapeRender.rect(x, HUD_MARGEM + HUD_ALTURA - HUD_TITULO_ALTURA, largura, HUD_TITULO_ALTURA);
    }

    private void desenharCoracao(float cx, float cy, float escala, boolean cheio) {
        if (cheio) shapeRender.setColor(0.90f, 0.15f, 0.20f, 1f);
        else shapeRender.setColor(0.25f, 0.25f, 0.30f, 1f);

        shapeRender.circle(cx - 3.5f * escala, cy + 2f * escala, 4.5f * escala);
        shapeRender.circle(cx + 3.5f * escala, cy + 2f * escala, 4.5f * escala);
        shapeRender.triangle(cx - 7.6f * escala, cy + 0.5f * escala, cx + 7.6f * escala, cy + 0.5f * escala, cx, cy - 8f * escala);

        if (cheio) {
            shapeRender.setColor(1f, 0.65f, 0.70f, 1f);
            shapeRender.circle(cx - 4.5f * escala, cy + 4f * escala, 1.5f * escala);
        }
    }

    private void desenharPainelDoHud() {
        float yValor = HUD_MARGEM + (HUD_ALTURA - HUD_TITULO_ALTURA) / 2f;

        desenharCartaoDoHud(HUD_VIDAS_X, HUD_VIDAS_LARGURA);
        desenharCartaoDoHud(HUD_PONTOS_X, HUD_PONTOS_LARGURA);
        desenharCartaoDoHud(HUD_FASE_X, HUD_FASE_LARGURA);

        float padding = 12f;
        float slot = (HUD_VIDAS_LARGURA - padding * 2f) / vidasMaximas;
        float escalaCoracao = Math.min(1.2f, slot / 17f);

        for (int i = 0; i < vidasMaximas; i++) {
            float cx = HUD_VIDAS_X + padding + slot * (i + 0.5f);
            desenharCoracao(cx, yValor + 1f, escalaCoracao, i < player.getVidas());
        }

        for (int i = 0; i < MAX_FASES; i++) {
            boolean concluida = i < fase - 1 || (venceuJogo && i == fase - 1);

            if (concluida) shapeRender.setColor(0.30f, 0.85f, 0.35f, 1f);
            else if (i == fase - 1) shapeRender.setColor(0.95f, 0.75f, 0.15f, 1f);
            else shapeRender.setColor(0.25f, 0.25f, 0.30f, 1f);

            shapeRender.circle(HUD_FASE_X + 92f + i * 20f, yValor, 6f);
        }
    }

    private void desenharTextoNoCentro(BitmapFont fonte, String texto, float xCentro, float yCentro) {
        GlyphLayout layout = new GlyphLayout(fonte, texto);

        fonte.draw(Main.getInstance().batch, layout, xCentro - layout.width / 2f, yCentro + layout.height / 2f);
    }

    private void desenharTextoDoHud() {
        BitmapFont titulo = Main.getInstance().font;
        BitmapFont valor = Main.getInstance().fonteMedia;

        float yTitulo = HUD_MARGEM + HUD_ALTURA - HUD_TITULO_ALTURA / 2f;
        float yValor = HUD_MARGEM + (HUD_ALTURA - HUD_TITULO_ALTURA) / 2f;

        titulo.getData().setScale(1f);
        titulo.setColor(0.75f, 0.80f, 0.90f, 1f);
        desenharTextoNoCentro(titulo, "VIDAS", HUD_VIDAS_X + HUD_VIDAS_LARGURA / 2f, yTitulo);
        desenharTextoNoCentro(titulo, "PONTOS", HUD_PONTOS_X + HUD_PONTOS_LARGURA / 2f, yTitulo);
        desenharTextoNoCentro(titulo, "FASE", HUD_FASE_X + HUD_FASE_LARGURA / 2f, yTitulo);
        titulo.setColor(Color.WHITE);

        valor.getData().setScale(0.8f);
        valor.setColor(Color.YELLOW);
        desenharTextoNoCentro(valor, String.valueOf(pontos), HUD_PONTOS_X + HUD_PONTOS_LARGURA / 2f, yValor);
        valor.setColor(Color.WHITE);
        desenharTextoNoCentro(valor, fase + "/" + MAX_FASES, HUD_FASE_X + 44f, yValor);
        valor.getData().setScale(1f);
    }

    private void desenharPainelDaMusica() {
        if (musica == null) return;

        float x = viewport.getWorldWidth() - HUD_MARGEM - HUD_MUSICA_LARGURA;
        float y = HUD_MARGEM;
        float iconeX = x + 14f;
        float iconeY = y + HUD_MUSICA_ALTURA / 2f;

        desenharMoldura(x, y, HUD_MUSICA_LARGURA, HUD_MUSICA_ALTURA);

        shapeRender.setColor(Color.WHITE);
        shapeRender.rect(iconeX, iconeY - 4f, 6f, 8f);
        shapeRender.triangle(iconeX + 6f, iconeY - 4f, iconeX + 6f, iconeY + 4f, iconeX + 14f, iconeY + 10f);
        shapeRender.triangle(iconeX + 6f, iconeY - 4f, iconeX + 14f, iconeY + 10f, iconeX + 14f, iconeY - 10f);

        if (musicaMutada) {
            shapeRender.setColor(0.95f, 0.25f, 0.25f, 1f);
            shapeRender.rectLine(iconeX + 18f, iconeY - 7f, iconeX + 30f, iconeY + 7f, 3f);
            shapeRender.rectLine(iconeX + 18f, iconeY + 7f, iconeX + 30f, iconeY - 7f, 3f);
        } else {
            shapeRender.setColor(0.30f, 0.85f, 0.35f, 1f);
            shapeRender.arc(iconeX + 14f, iconeY, 14f, -45f, 90f);
            shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);
            shapeRender.arc(iconeX + 14f, iconeY, 10f, -45f, 90f);
        }
    }

    private void desenharTextoDaMusica() {
        if (musica == null) return;

        BitmapFont fonte = Main.getInstance().font;
        String texto = musicaMutada ? "MUSICA DESLIGADA [M]" : "MUSICA LIGADA [M]";
        float x = viewport.getWorldWidth() - HUD_MARGEM - HUD_MUSICA_LARGURA + 52f;
        float y = HUD_MARGEM + HUD_MUSICA_ALTURA / 2f;
        GlyphLayout layout = new GlyphLayout(fonte, texto);

        fonte.setColor(musicaMutada ? Color.RED : Color.GREEN);
        fonte.draw(Main.getInstance().batch, layout, x, y + layout.height / 2f);
        fonte.setColor(Color.WHITE);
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

    private void desenharPostes() {
        for (int rua = 0; rua < getTotalRuas(); rua++) {
            float yChao = getRuaTopoY(rua) + 3f;

            for (int i = 0; i < POSTES_X.length; i++) {
                desenharPoste(POSTES_X[i], yChao);
            }
        }
    }

    private void desenharPoste(float x, float y) {
        shapeRender.setColor(0.25f, 0.25f, 0.28f, 1f);
        shapeRender.rect(x - 4f, y, 12f, 3f);
        shapeRender.rect(x, y, 4f, 28f);

        shapeRender.setColor(1f, 0.95f, 0.60f, 1f);
        shapeRender.circle(x + 2f, y + 32f, 6f);

        shapeRender.setColor(1f, 1f, 0.85f, 1f);
        shapeRender.circle(x + 2f, y + 32f, 3f);
    }

    private float getMultiplicadorDeVelocidade() {
        return 1f + (fase - 1) * AUMENTO_VELOCIDADE_POR_FASE;
    }

    private void abrirTelaMensagem(String titulo, String texto, Color cor) {
        mostrandoTelaMensagem = true;
        telaTitulo = titulo;
        telaTexto = texto;
        telaCor = cor;
        telaTempoBloqueio = TEMPO_BLOQUEIO_TELA;
    }

    private void desenharPainelMensagem() {
        if (!mostrandoTelaMensagem) return;

        float cx = viewport.getWorldWidth() / 2f;
        float cy = viewport.getWorldHeight() / 2f;

        shapeRender.setColor(telaCor);
        shapeRender.rect(cx - LARGURA_TELA_MSG / 2f - 4f, cy - 144f, LARGURA_TELA_MSG + 8f, 318f);

        shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);
        shapeRender.rect(cx - LARGURA_TELA_MSG / 2f, cy - 140f, LARGURA_TELA_MSG, 310f);
    }

    private void desenharTextoTelaMensagem() {
        Main m = Main.getInstance();
        float cy = viewport.getWorldHeight() / 2f;
        float larguraTexto = LARGURA_TELA_MSG - 60f;

        m.fonteGrande.getData().setScale(0.7f);
        m.fonteGrande.setColor(telaCor);
        desenharTextoCentralizado(m.fonteGrande, telaTitulo, cy + 150f);
        m.fonteGrande.getData().setScale(1f);

        m.fonteMedia.getData().setScale(0.8f);
        GlyphLayout layout = new GlyphLayout(m.fonteMedia, telaTexto, Color.WHITE, larguraTexto, Align.center, true);
        m.fonteMedia.draw(m.batch, layout, (viewport.getWorldWidth() - larguraTexto) / 2f, cy + 75f);
        m.fonteMedia.getData().setScale(1f);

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

        float tempoDoSinal = sinalVermelho ? TEMPO_SINAL_VERMELHO : TEMPO_SINAL_VERDE;

        if (sinalTimer >= tempoDoSinal) {
            sinalTimer = 0f;
            sinalVermelho = !sinalVermelho;
        }
    }

    private void atualizarFaixas(float delta) {
        for (int rua = 0; rua < getTotalRuas(); rua++) {
            if (temSinal(rua)) continue;

            boolean naFaixa = jogadorNaFaixa(rua);

            if (naFaixa && !jogadorNaFaixaAntes[rua]) faixaTimers[rua] = TEMPO_FAIXA;

            jogadorNaFaixaAntes[rua] = naFaixa;

            if (faixaTimers[rua] > 0f) faixaTimers[rua] -= delta;
        }
    }

    private void conferirTravessiaDasRuas() {
        for (int rua = 0; rua < getTotalRuas(); rua++) {
            boolean naRua = jogadorNaRua(rua);
            boolean naColuna = jogadorNaColunaDaFaixa(rua);

            if (naRua && !jogadorNaRuaAntes[rua]) entrouPelaFaixaNaRua[rua] = naColuna;
            if (!naRua && jogadorNaRuaAntes[rua]) saiuPelaFaixaNaRua[rua] = naColuna;

            jogadorNaRuaAntes[rua] = naRua;
        }
    }

    private boolean atravessouCertoNaRua(int rua) {
        return entrouPelaFaixaNaRua[rua] && saiuPelaFaixaNaRua[rua];
    }

    private String getRuasErradas() {
        String ruas = "";
        int quantidade = 0;

        for (int rua = 0; rua < entrouPelaFaixaNaRua.length; rua++) {
            if (atravessouCertoNaRua(rua)) continue;

            if (quantidade > 0) ruas += ", ";
            ruas += (rua + 1);
            quantidade++;
        }

        if (quantidade == 1) return "na rua " + ruas;

        return "nas ruas " + ruas;
    }

    private boolean atravessouCertoEmTodasAsRuas() {
        for (int rua = 0; rua < entrouPelaFaixaNaRua.length; rua++) {
            if (!atravessouCertoNaRua(rua)) return false;
        }

        return true;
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

    private boolean jogadorNaRua(int rua) {
        float base = getRuaBaseY(rua);
        float topo = getRuaTopoY(rua);

        float centroDoJogadorY = player.getY() + GRID_SIZE / 2f;

        return centroDoJogadorY > base && centroDoJogadorY < topo;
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

        float largura = Math.min(viewport.getWorldWidth() - 40f, 900f);
        float cx = viewport.getWorldWidth() / 2f;
        float cy = viewport.getWorldHeight() / 2f;

        if (venceuJogo) shapeRender.setColor(0.30f, 0.85f, 0.35f, 1f);
        else shapeRender.setColor(0.95f, 0.75f, 0.15f, 1f);

        shapeRender.rect(cx - largura / 2f - 3f, cy - 183f, largura + 6f, 376f);

        shapeRender.setColor(0.05f, 0.05f, 0.1f, 1f);
        shapeRender.rect(cx - largura / 2f, cy - 180f, largura, 370f);
    }

    private void desenharTextoFimDeJogo() {
        Main m = Main.getInstance();
        float cy = viewport.getWorldHeight() / 2f;
        float larguraTexto = Math.min(viewport.getWorldWidth() - 40f, 900f) - 60f;

        String titulo;
        String frase;

        if (venceuJogo) {
            titulo = "VOCÊ VENCEU!";
            frase = ultimaTravessiaCerta ? MSG_VITORIA_FINAL : MSG_VITORIA_FINAL_INCOMPLETA;
            m.fonteGrande.setColor(0.4f, 1f, 0.5f, 1f);
        } else {
            titulo = "FIM DE JOGO";
            frase = MSG_FIM_DE_JOGO;
            m.fonteGrande.setColor(1f, 0.3f, 0.3f, 1f);
        }

        desenharTextoCentralizado(m.fonteGrande, titulo, cy + 175f);

        m.fonteMedia.getData().setScale(1f);
        m.fonteMedia.setColor(Color.WHITE);
        desenharTextoCentralizado(m.fonteMedia, "Pontos: " + pontos + "   Fase: " + fase, cy + 110f);

        m.fonteMedia.getData().setScale(0.7f);
        GlyphLayout layout = new GlyphLayout(m.fonteMedia, frase, Color.WHITE, larguraTexto, Align.center, true);
        m.fonteMedia.draw(m.batch, layout, (viewport.getWorldWidth() - larguraTexto) / 2f, cy + 60f);
        m.fonteMedia.getData().setScale(1f);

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
