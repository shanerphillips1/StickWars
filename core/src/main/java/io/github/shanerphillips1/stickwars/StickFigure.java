package io.github.shanerphillips1.stickwars;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.Random;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class StickFigure {
    private float x; //horizontal position of the head center
    private float y; //vertical position of the head center
    private float scale; //scale of the stick figure
    private int direction; //1 for right, -1 for left
    private boolean isMoving; // track if figure is moving
    private float stopDistance; //random stop distance
    private float combatDistance; //random distance to stop from enemy in combat
    private TextureRegion[] animationFrames; //array of animation frames
    private float width = 64;  // Adjust based on your image
    private float height = 64;

    // Health and damage
    private int health;
    private int maxHealth;
    private int damage;
    private Bar healthBar; // Health bar above figure
    private float attackSpeed;
    private float attackTimer;

    // Animation variables
    private float animationTimer = 0f;
    private int currentFrame = 0;
    private static final float FRAME_DURATION = 0.15f; // 150ms per frame
    private static final int FRAME_COUNT = 3; // 3 walking frames


    //constructor class
    //constructors define the intial state that an object needs to behave correctly

    //when a stickfigure is created, we can set where it appears and how big it is
    //ex: StickFigure unit = new StickFigure(200, 300, 1.0f);
    public StickFigure(float x, float y, float scale, int direction, TextureRegion[] frames) {
        this.x = x;
        this.y = y;
        this.scale = scale;
        this.direction = direction;
        this.isMoving = true;
        this.animationFrames = frames;

        Random random = new Random();
        this.stopDistance = 150 + random.nextFloat() * 150; //150-300
        this.combatDistance = 100 + random.nextFloat() * 50; //100-150

        // Default friendly stats
        this.maxHealth = 30;
        this.health = maxHealth;
        this.damage = 10;
        this.attackSpeed = 1f;
        //this.attackSpeed = 0.8f + random.nextFloat() * 0.4f; //0.8-1.2 attacks per second
        this.attackTimer = 0f;

        // Create health bar (small, above figure)
        this.healthBar = new Bar(x - 20, y + 40, 40, 5, maxHealth);

    }

    public void update(float deltaTime) {
        if (isMoving) {
            animationTimer += deltaTime;
            if (animationTimer >= FRAME_DURATION) {
                currentFrame = (currentFrame + 1) % FRAME_COUNT;
                animationTimer = 0;
            }
        }

        //update attack timer
        if (attackTimer > 0) {
            attackTimer -= deltaTime;
        }


        // Update health bar position to follow figure
        healthBar.setPosition(x - 20, y + 40);
    }




    public void draw(SpriteBatch batch) {
        if (animationFrames == null || animationFrames.length == 0) {
            return;  // Skip drawing if no frames available
        }
        // Draw texture at position, mirrored if moving left
        float drawX = x - (width * scale) / 2; // Center the image
        float drawY = y - (height * scale) / 2;

        TextureRegion currentTexture = animationFrames[currentFrame];

        if (direction == -1) {
            // Flip horizontally for left-moving figures
            batch.draw(currentTexture, drawX + width * scale, drawY, -width * scale, height * scale);
        } else {
            batch.draw(currentTexture, drawX, drawY, width * scale, height * scale);
        }
    }
    public void drawHealthBar(com.badlogic.gdx.graphics.glutils.ShapeRenderer shapeRenderer) {
        if (health > 0) {
            healthBar.draw(shapeRenderer, 0, 1, 0); // Green health bar
        }
    }

    public void takeDamage(int amount) {
        health -= amount;
        healthBar.setCurrentValue((float)health);
        if (health <= 0) {
            health = 0;
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    public int getHealth() {
        return health;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public boolean canAttack() {
        return attackTimer <= 0;
    }

    public void attack() {
        // Reset attack timer based on attack speed
        attackTimer = 1f / attackSpeed;
    }

    public float getAttackSpeed() {
        return attackSpeed;
    }

    public void setAttackSpeed(float attackSpeed) {
        this.attackSpeed = attackSpeed;
    }

    public float getAttackTimer() {
        return attackTimer;
    }

    //Position mutator, allows for movement, reposition, animation later
    //setters
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    //Getters
    //method is called, it returns the current value of the field, caller recieves a copy of that value
    //getters give read access without giving up control
    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public int getDirection() {
        return direction;
    }

    public boolean isMoving() {
        return isMoving;
    }

    public void stop() {
        this.isMoving = false;
    }

    public void resume() {
        this.isMoving = true;
    }

    public float getStopDistance() {
        return stopDistance;
    }

    public float getCombatDistance() {
        return combatDistance;
    }




}
