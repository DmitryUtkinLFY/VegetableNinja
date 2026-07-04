package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.math.Vector3;

public class GameScreen implements Screen {
    private final VegetableNinjaGame game;

    private enum GameState {
        MENU, PLAYING, PAUSED, GAME_OVER
    }
    private GameState currentState = GameState.MENU;

    // СИСТЕМА КООРДИНАТ 1280х720
    private OrthographicCamera camera;
    private Viewport viewport;
    private final float VIRTUAL_WIDTH = 1280f;
    private final float VIRTUAL_HEIGHT = 720f;
    private final Vector3 tmpTouchVector = new Vector3();

    // Текстуры
    private Texture background;
    private Texture menuBackground;
    private Texture heartTex;
    private Texture pauseBtnTex;
    private ObjectMap<Ingredient.Type, Texture> textures;

    // Игровые списки и баланс
    private Array<Ingredient> ingredients;
    private Array<JuiceSplatter> splatters;
    private float spawnTimer = 0f;
    private float spawnInterval = 1.2f;
    private final float GRAVITY = -750f;

    private int score = 0;
    private int highScore = 0;
    private int lives = 3;

    // Переменные для системы комбо
    private int currentComboCount = 0;
    private float comboTextTimer = 0f;
    private int displayComboValue = 0;
    private float comboTextX, comboTextY;

    // Таймеры задержек
    private float bombTimer = -1f;
    private float swooshTimer = 0f;

    private BladeSlasher slasher;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private BitmapFont titleFont;
    private SoundManager soundManager;

    public GameScreen(VegetableNinjaGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, camera);
        viewport.apply(true);

        background = new Texture(Gdx.files.internal("background.png"));
        menuBackground = new Texture(Gdx.files.internal("menu_background.png"));
        heartTex = new Texture(Gdx.files.internal("heart.png"));
        pauseBtnTex = new Texture(Gdx.files.internal("pause_btn.png"));

        textures = new ObjectMap<>();
        textures.put(Ingredient.Type.CABBAGE, new Texture(Gdx.files.internal("cabbage.png")));
        textures.put(Ingredient.Type.CARROT, new Texture(Gdx.files.internal("carrot.png")));
        textures.put(Ingredient.Type.CHILI, new Texture(Gdx.files.internal("chili.png")));
        textures.put(Ingredient.Type.CUCUMBER, new Texture(Gdx.files.internal("cucumber.png")));
        textures.put(Ingredient.Type.EGGPLANT, new Texture(Gdx.files.internal("eggplant.png")));
        textures.put(Ingredient.Type.PEPPER, new Texture(Gdx.files.internal("pepper.png")));
        textures.put(Ingredient.Type.POTATO, new Texture(Gdx.files.internal("potato.png")));
        textures.put(Ingredient.Type.TOMATO, new Texture(Gdx.files.internal("tomato.png")));
        textures.put(Ingredient.Type.BOMB, new Texture(Gdx.files.internal("bomb.png")));

        ingredients = new Array<>();
        splatters = new Array<>();
        slasher = new BladeSlasher();
        shapeRenderer = new ShapeRenderer();

        soundManager = new SoundManager();
        soundManager.playMusic();

        font = new BitmapFont();
        font.getData().setScale(2.5f);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(5.0f);

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                if (currentState == GameState.PLAYING) {
                    tmpTouchVector.set(screenX, screenY, 0);
                    viewport.unproject(tmpTouchVector);

                    float gameX = tmpTouchVector.x;
                    float gameY = tmpTouchVector.y;

                    slasher.addPoint(gameX, gameY);
                    checkSlices(gameX, gameY);

                    if (swooshTimer <= 0) {
                        soundManager.playSwoosh();
                        swooshTimer = 0.25f;
                    }
                }
                return true;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (currentState == GameState.MENU) {
                    currentState = GameState.PLAYING;
                    restartGame();
                } else if (currentState == GameState.GAME_OVER) {
                    currentState = GameState.MENU;
                } else if (currentState == GameState.PLAYING) {
                    tmpTouchVector.set(screenX, screenY, 0);
                    viewport.unproject(tmpTouchVector);

                    // Проверка клика по кнопке паузы (в верхнем правом углу)
                    if (tmpTouchVector.x > 1170 && tmpTouchVector.y > 620) {
                        currentState = GameState.PAUSED;
                        soundManager.pauseMusic();
                        slasher.clear();
                        return true;
                    }

                    currentComboCount = 0;
                } else if (currentState == GameState.PAUSED) {
                    // Снятие с паузы при любом клике на экран
                    currentState = GameState.PLAYING;
                    soundManager.playMusic();
                }
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (currentState == GameState.PLAYING) {
                    if (currentComboCount >= 3) {
                        displayComboValue = currentComboCount;
                        comboTextTimer = 1.3f;
                        comboTextX = tmpTouchVector.x - 120f;
                        comboTextY = tmpTouchVector.y + 60f;
                        score += displayComboValue * 5;
                    }
                }
                slasher.clear();
                return true;
            }
        });
    }

    private void checkSlices(float touchX, float touchY) {
        for (Ingredient ing : ingredients) {
            if (!ing.isCut) {
                if (ing.position.dst(touchX, touchY) < ing.radius + 30) {
                    ing.isCut = true;
                    if (ing.type == Ingredient.Type.BOMB) {
                        soundManager.playExplosion();
                        lives = 0;
                        bombTimer = 0.5f; // Задержка для звука взрыва
                    } else {
                        score += 10;
                        soundManager.playSplat();
                        splatters.add(new JuiceSplatter(ing.position.x, ing.position.y, ing.type));
                        currentComboCount++;
                    }
                }
            }
        }
    }

    private void endGame() {
        currentState = GameState.GAME_OVER;
        if (score > highScore) highScore = score;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        // --- ЛОГИКА ОБНОВЛЕНИЯ ИГРЫ ---
        if (currentState == GameState.PLAYING) {
            if (bombTimer > 0) {
                bombTimer -= delta;
                if (bombTimer <= 0) endGame();
                return; // Замораживаем кадр при взрыве
            }

            spawnTimer += delta;
            if (spawnTimer >= spawnInterval) {
                ingredients.add(new Ingredient(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));
                spawnTimer = 0;
                if (spawnInterval > 0.45f) spawnInterval -= 0.015f;
            }

            slasher.update(delta);

            if (comboTextTimer > 0) comboTextTimer -= delta;
            if (swooshTimer > 0) swooshTimer -= delta;

            for (int i = 0; i < splatters.size; i++) {
                JuiceSplatter splash = splatters.get(i);
                splash.update(delta);
                if (splash.alpha <= 0) { splatters.removeIndex(i); i--; }
            }

            for (int i = 0; i < ingredients.size; i++) {
                Ingredient ing = ingredients.get(i);
                ing.update(delta, GRAVITY);

                if (ing.position.y < -100 && ing.velocity.y < 0) {
                    if (!ing.isCut && ing.type != Ingredient.Type.BOMB) {
                        lives--;
                        if (lives <= 0) endGame();
                    }
                    ingredients.removeIndex(i);
                    i--;
                } else if (ing.isCut && ing.cutTimer > 0.4f) {
                    ingredients.removeIndex(i);
                    i--;
                }
            }
        }

        // --- ОТРИСОВКА (RENDER) ---
        game.batch.begin();

        if (currentState == GameState.MENU) {
            game.batch.draw(menuBackground, 0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

            if (highScore >= 0) {
                float oldScaleX = font.getScaleX();
                float oldScaleY = font.getScaleY();
                font.getData().setScale(3.5f);
                font.setColor(Color.valueOf("#fdf3b8"));
                font.draw(game.batch, "" + highScore, (VIRTUAL_WIDTH / 2f) + 65f, VIRTUAL_HEIGHT * 0.26f);
                font.getData().setScale(oldScaleX, oldScaleY);
            }

        } else if (currentState == GameState.PLAYING) {
            game.batch.draw(background, 0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

            game.batch.end();
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            for (JuiceSplatter splash : splatters) splash.draw(shapeRenderer);
            shapeRenderer.end();
            game.batch.begin();

            for (Ingredient ing : ingredients) {
                Texture tex = textures.get(ing.type);
                float originX = tex.getWidth() / 2f;
                float originY = tex.getHeight() / 2f;

                if (!ing.isCut) {
                    game.batch.draw(tex, ing.position.x - originX, ing.position.y - originY,
                        originX, originY, tex.getWidth(), tex.getHeight(),
                        1, 1, ing.rotation, 0, 0, tex.getWidth(), tex.getHeight(), false, false);
                } else {
                    game.batch.draw(tex, ing.position.x - originX - (ing.cutTimer * 85), ing.position.y - originY,
                        originX, originY, tex.getWidth() / 2, tex.getHeight(),
                        1, 1, ing.rotation, 0, 0, tex.getWidth() / 2, tex.getHeight(), false, false);
                    game.batch.draw(tex, ing.position.x - (ing.cutTimer * -85), ing.position.y - originY,
                        0, originY, tex.getWidth() / 2, tex.getHeight(),
                        1, 1, ing.rotation, tex.getWidth() / 2, 0, tex.getWidth() / 2, tex.getHeight(), false, false);
                }
            }

            for (int i = 0; i < lives; i++) {
                game.batch.draw(heartTex, 30 + (i * 85), VIRTUAL_HEIGHT - 90, 65, 65);
            }

            game.batch.draw(pauseBtnTex, VIRTUAL_WIDTH - 110, VIRTUAL_HEIGHT - 100, 80, 80);

            font.setColor(Color.WHITE);
            font.draw(game.batch, "Score: " + score, VIRTUAL_WIDTH - 250, VIRTUAL_HEIGHT - 120);

            if (comboTextTimer > 0) {
                float oldScaleX = font.getScaleX();
                float oldScaleY = font.getScaleY();
                font.getData().setScale(3.8f);
                font.setColor(Color.ORANGE);
                font.draw(game.batch, displayComboValue + "x COMBO!", comboTextX, comboTextY);
                font.getData().setScale(oldScaleX, oldScaleY);
            }

        } else if (currentState == GameState.PAUSED) {
            game.batch.draw(background, 0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

            for (Ingredient ing : ingredients) {
                Texture tex = textures.get(ing.type);
                float originX = tex.getWidth() / 2f;
                float originY = tex.getHeight() / 2f;
                game.batch.draw(tex, ing.position.x - originX, ing.position.y - originY,
                    originX, originY, tex.getWidth(), tex.getHeight(),
                    1, 1, ing.rotation, 0, 0, tex.getWidth(), tex.getHeight(), false, false);
            }

            game.batch.end();
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.5f);
            shapeRenderer.rect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            shapeRenderer.end();
            game.batch.begin();

            float oldScaleX = titleFont.getScaleX();
            float oldScaleY = titleFont.getScaleY();
            titleFont.getData().setScale(4.5f);
            titleFont.setColor(Color.WHITE);
            titleFont.draw(game.batch, "PAUSE", VIRTUAL_WIDTH / 2f - 130f, VIRTUAL_HEIGHT / 2f + 50f);

            font.setColor(Color.YELLOW);
            font.draw(game.batch, "Tap anywhere to Resume", VIRTUAL_WIDTH / 2f - 210f, VIRTUAL_HEIGHT / 2f - 40f);
            titleFont.getData().setScale(oldScaleX, oldScaleY);

        } else if (currentState == GameState.GAME_OVER) {
            game.batch.draw(background, 0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            game.batch.end();

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.65f);
            shapeRenderer.rect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            shapeRenderer.end();

            game.batch.begin();

            titleFont.setColor(Color.RED);
            titleFont.draw(game.batch, "GAME OVER", VIRTUAL_WIDTH / 2f - 220f, VIRTUAL_HEIGHT * 0.75f);

            float oldScaleX = font.getScaleX();
            float oldScaleY = font.getScaleY();

            font.getData().setScale(3.5f);
            font.setColor(Color.WHITE);
            font.draw(game.batch, "Your Score: " + score, VIRTUAL_WIDTH / 2f - 160f, VIRTUAL_HEIGHT * 0.53f);

            if (score >= highScore && score > 0) {
                font.setColor(Color.GOLD);
                font.draw(game.batch, "NEW RECORD!", VIRTUAL_WIDTH / 2f - 150f, VIRTUAL_HEIGHT * 0.43f);
            } else {
                font.setColor(Color.LIGHT_GRAY);
                font.draw(game.batch, "Best Score: " + highScore, VIRTUAL_WIDTH / 2f - 140f, VIRTUAL_HEIGHT * 0.43f);
            }

            font.getData().setScale(2.5f);
            font.setColor(Color.YELLOW);
            font.draw(game.batch, "Tap to return to Menu", VIRTUAL_WIDTH / 2f - 200f, VIRTUAL_HEIGHT * 0.23f);

            font.getData().setScale(oldScaleX, oldScaleY);
        }

        game.batch.end();

        if (currentState == GameState.PLAYING) {
            slasher.draw(shapeRenderer);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    private void restartGame() {
        score = 0;
        lives = 3;
        spawnInterval = 1.2f;
        currentComboCount = 0;
        comboTextTimer = 0f;
        swooshTimer = 0f;
        bombTimer = -1f;
        ingredients.clear();
        splatters.clear();
        slasher.clear();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
        menuBackground.dispose();
        heartTex.dispose();
        pauseBtnTex.dispose();
        for (Texture tex : textures.values()) tex.dispose();
        shapeRenderer.dispose();
        font.dispose();
        titleFont.dispose();
        soundManager.dispose();
    }
}
