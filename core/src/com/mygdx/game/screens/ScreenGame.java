package com.mygdx.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.game.MyGdxGame;
import com.mygdx.game.charters.Bird;
import com.mygdx.game.charters.Shield;
import com.mygdx.game.charters.Tube;
import com.mygdx.game.components.PointCounter;
import com.mygdx.game.components.MovingBackground;

import static com.mygdx.game.MyGdxGame.SCR_HEIGHT;
import static com.mygdx.game.MyGdxGame.SCR_WIDTH;

public class ScreenGame implements Screen {

    MyGdxGame myGdxGame;

    Bird bird;
    Shield shield;

    int tubeCount = 3;
    Tube[] tubes;
    int gamePoints;
    boolean isGameOver;
    PointCounter pointCounter;
    MovingBackground background;
    final int pointCounterMarginTop = 60;
    final int pointCounterMarginRight = 400;

    private float shieldSpawnTimer;
    private final float SHIELD_SPAWN_DELAY = 12.0f;
    private float invincibleTimer = 0;
    private final float INVINCIBLE_DURATION = 12.0f;
    private BitmapFont timerFont;
    private Texture whiteTexture;

    public ScreenGame(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        initTubes();
        bird = new Bird(50, SCR_HEIGHT / 2, 5, 150, 100);
        shield = new Shield();
        background = new MovingBackground("background/game_bg.png");
        pointCounter = new PointCounter(SCR_WIDTH - pointCounterMarginRight, SCR_HEIGHT - pointCounterMarginTop);
        shieldSpawnTimer = 0;

        timerFont = new BitmapFont();
        timerFont.getData().setScale(2f);
        timerFont.setColor(Color.YELLOW);

        whiteTexture = new Texture("badlogic.jpg");
    }

    @Override
    public void show() {
        isGameOver = false;
        gamePoints = 0;
        bird.setStart();
        bird.setY(SCR_HEIGHT / 2);
        bird.x = 50;
        bird.setInvincible(false, 0);
        initTubes();
        shield.reset();
        shieldSpawnTimer = 3.0f;
        invincibleTimer = 0;
    }

    @Override
    public void render(float delta) {
        if (isGameOver) {
            myGdxGame.screenRestart.gamePoints = gamePoints;
            myGdxGame.setScreen(myGdxGame.screenRestart);
            return;
        }

        if (Gdx.input.justTouched()) {
            bird.onClick();
        }

        if (invincibleTimer > 0) {
            invincibleTimer -= delta;
            if (invincibleTimer <= 0) {
                bird.setInvincible(false, 0);
            }
        }

        shield.update(delta);
        shield.move();

        if (!shield.isActive()) {
            shieldSpawnTimer -= delta;
            if (shieldSpawnTimer <= 0) {
                float shieldX = SCR_WIDTH;
                float shieldY = (float)(Math.random() * (SCR_HEIGHT - 100));
                shield.activate(shieldX, shieldY);
                shieldSpawnTimer = SHIELD_SPAWN_DELAY;
            }
        }

        if (shield.isHit(bird) && invincibleTimer <= 0) {
            bird.setInvincible(true, INVINCIBLE_DURATION);
            invincibleTimer = INVINCIBLE_DURATION;
        }

        for (Tube tube : tubes) {
            tube.move();
            if (tube.isHit(bird)) {
                if (!bird.isInvincible()) {
                    isGameOver = true;
                }
            }
            else if (tube.needAddPoint(bird)) {
                gamePoints += 1;
                tube.setPointReceived();
            }
        }

        background.move();
        bird.fly();

        if (!bird.isInField()) {
            isGameOver = true;
        }

        ScreenUtils.clear(1, 0, 0, 1);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        myGdxGame.batch.begin();

        background.draw(myGdxGame.batch);
        bird.draw(myGdxGame.batch);

        for (Tube tube : tubes) {
            tube.draw(myGdxGame.batch);
        }

        shield.draw(myGdxGame.batch);
        pointCounter.draw(myGdxGame.batch, gamePoints);

        if (invincibleTimer > 0) {
            String timeText = String.format("%.1f", invincibleTimer);
            timerFont.draw(myGdxGame.batch, "ЩИТ: " + timeText, SCR_WIDTH - 200, SCR_HEIGHT - 50);

            float barWidth = bird.width;
            float barHeight = 8;
            float barX = bird.x;
            float barY = bird.y + bird.height + 5;
            float percent = invincibleTimer / INVINCIBLE_DURATION;

            myGdxGame.batch.setColor(0, 0, 1, 0.8f);
            myGdxGame.batch.draw(whiteTexture, barX, barY, barWidth * percent, barHeight);
            myGdxGame.batch.setColor(1, 1, 1, 0.3f);
            myGdxGame.batch.draw(whiteTexture, barX, barY, barWidth, barHeight);
            myGdxGame.batch.setColor(1, 1, 1, 1);
        }

        myGdxGame.batch.end();
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        bird.dispose();
        pointCounter.dispose();
        background.dispose();
        shield.dispose();
        timerFont.dispose();
        whiteTexture.dispose();
        for (int i = 0; i < tubeCount; i++) {
            tubes[i].dispose();
        }
    }

    void initTubes() {
        tubes = new Tube[tubeCount];
        for (int i = 0; i < tubeCount; i++) {
            tubes[i] = new Tube(tubeCount, i);
        }
    }
}