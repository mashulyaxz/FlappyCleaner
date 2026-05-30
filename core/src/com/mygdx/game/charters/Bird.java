package com.mygdx.game.charters;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.Gdx;
import static com.mygdx.game.MyGdxGame.SCR_HEIGHT;

public class Bird {

    public int x;
    public int y;
    public int width;
    public int height;

    int speed;
    int jumpHeight;
    final int maxHeightOfJump = 200;
    boolean jump;

    int frameCounter;
    Texture[] framesArray;

    private boolean isInvincible;
    private float invincibleTimer;
    private boolean blink;

    public Bird(int x, int y, int speed, int width, int height) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.width = width;
        this.height = height;
        frameCounter = 0;

        isInvincible = false;
        invincibleTimer = 0;

        framesArray = new Texture[]{
                new Texture("bird/bird0.png"),
                new Texture("bird/bird1.png"),
                new Texture("bird/bird2.png"),
                new Texture("bird/bird1.png"),
        };
    }

    public void onClick() {
        jump = true;
        jumpHeight = maxHeightOfJump + y;
    }

    public void fly() {
        if (y >= jumpHeight) {
            jump = false;
        }

        if (jump) {
            y += (speed + 1);
        } else {
            y -= (speed + 2);
        }

        if (y + height > SCR_HEIGHT) {
            y = SCR_HEIGHT - height;
            jump = false;
        }

        if (y < 0) {
            y = 0;
        }

        if (isInvincible) {
            invincibleTimer -= 0.016f;
            if (invincibleTimer <= 0) {
                isInvincible = false;
            }
        }
    }

    public void setInvincible(boolean invincible, float duration) {
        this.isInvincible = invincible;
        if (invincible) {
            this.invincibleTimer = duration;
        } else {
            this.invincibleTimer = 0;
        }
        Gdx.app.log("Bird", "Неуязвимость: " + invincible + ", таймер: " + invincibleTimer);
    }

    public boolean isInvincible() {
        return isInvincible;
    }

    public float getInvincibleTimer() {
        return invincibleTimer;
    }

    public void draw(Batch batch) {
        int frameMultiplier = 10;

        Color originalColor = batch.getColor();

        if (isInvincible) {
            if (invincibleTimer < 1.0f && invincibleTimer > 0) {
                blink = !blink;
                if (blink) {
                    batch.setColor(1, 1, 1, 1);
                } else {
                    batch.setColor(0.3f, 0.6f, 1f, 0.7f);
                }
            } else {
                batch.setColor(0.3f, 0.6f, 1f, 0.7f);
            }
        } else {
            batch.setColor(Color.WHITE);
        }

        batch.draw(framesArray[frameCounter / frameMultiplier], x, y, width, height);
        batch.setColor(originalColor);

        frameCounter++;
        if (frameCounter == framesArray.length * frameMultiplier) {
            frameCounter = 0;
        }
    }

    public void dispose() {
        for (Texture texture : framesArray) {
            texture.dispose();
        }
    }

    public boolean isInField() {
        if (y + height < 0) {
            return false;
        }
        if (y > SCR_HEIGHT) {
            return false;
        }
        return true;
    }

    public void setY(int y){
        this.y = y;
    }

    public void setStart(){
        jump = false;
        jumpHeight = maxHeightOfJump;
        isInvincible = false;
        invincibleTimer = 0;
    }
}