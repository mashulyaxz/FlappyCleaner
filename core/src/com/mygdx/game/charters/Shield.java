package com.mygdx.game.charters;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.Gdx;

public class Shield {

    private Texture shieldTexture;
    private float x, y;
    private float width, height;
    private boolean isActive;
    private float activeTimer;
    private float maxActiveTime = 20.0f;
    private int speed = 5;

    public Shield() {
        try {
            shieldTexture = new Texture("shield/shield.png");
        } catch (Exception e) {
            Gdx.app.log("Shield", "Ошибка загрузки текстуры: " + e.getMessage());
        }
        width = 100;
        height = 100;
        isActive = false;
        x = -width;
        y = 0;
    }

    public void update(float delta) {
        if (isActive) {
            activeTimer -= delta;
            if (activeTimer <= 0) {
                isActive = false;
                Gdx.app.log("Shield", "Щит исчез по таймеру");
            }
        }
    }

    public void move() {
        if (isActive) {
            x -= speed;
            if (x + width < 0) {
                isActive = false;
                Gdx.app.log("Shield", "Щит улетел за экран");
            }
        }
    }

    public void draw(Batch batch) {
        if (isActive && shieldTexture != null) {
            batch.draw(shieldTexture, x, y, width, height);
        }
    }

    public boolean isHit(Bird bird) {
        if (!isActive) return false;

        boolean hit = bird.x + bird.width > x &&
                bird.x < x + width &&
                bird.y + bird.height > y &&
                bird.y < y + height;

        if (hit) {
            Gdx.app.log("Shield", "ЩИТ ПОДОБРАН!");
            isActive = false;
        }

        return hit;
    }

    public void activate(float posX, float posY) {
        if (!isActive) {
            this.x = posX;
            this.y = posY;
            isActive = true;
            activeTimer = maxActiveTime;
            Gdx.app.log("Shield", "Щит активирован на " + maxActiveTime + " секунд");
        }
    }

    public void reset() {
        isActive = false;
        x = -width;
    }

    public void dispose() {
        if (shieldTexture != null) {
            shieldTexture.dispose();
        }
    }

    public boolean isActive() {
        return isActive;
    }
}