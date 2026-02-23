package io.github.shanerphillips1.stickwars;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;  // ADD THIS IMPORT
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.graphics.g2d.TextureRegion;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class StickWarsGame extends ApplicationAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private List<StickFigure> stickFigures;
    private BitmapFont font;

    // Texture sheets
    private Texture friendlySheet;
    private Texture enemySheet;
    private TextureRegion[] friendlyFrames;
    private TextureRegion[] enemyFrames;
    private Texture towerSheet;
    private TextureRegion friendlyTowerTexture;
    private TextureRegion enemyTowerTexture;
    private Texture backgroundTexture;


    // POSITIONING CONSTANTS - Easy to adjust!
    private static final float TOWER_X = 10;           // Distance from left edge
    private static final float TOWER_Y = 550;           // Distance from bottom edge
    private static final float TOWER_HEIGHT_PERCENT = 0.3f;  // 25% of screen height
    private static final float TOWER_WIDTH = 250;
    private static final float PADDING = 100;           // General padding for UI elements


    //button properties
    private Rectangle buttonBounds;
    private boolean buttonHovered = false;

    //animation variables
    private float walkDuration = 3f;
    private float enemySpawnTimer = 0f;
    private static final float ENEMY_SPAWN_INTERVAL = 3f;
    private float animationTimer = 0f;
    private int currentFrame = 0;
    private static final float FRAME_DURATION = 0.15f;
    private static final int FRAME_COUNT = 3;

    //tower properties
    private Rectangle towerBounds1; //left
    private Rectangle towerBounds2; //right

    //bar properties
    private Bar healthBar1;
    private Bar healthBar2;
    private Bar manaBar;


    @Override //initialization phase
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        stickFigures = new ArrayList<>();
        font = new BitmapFont(); //default font

        // Load sprite sheets
        friendlySheet = new Texture("avatars.png");
        enemySheet = new Texture("avatars.png");
        towerSheet = new Texture("towers.png");
        backgroundTexture = new Texture("background.png");

        // Create texture regions from sheets
        friendlyFrames = new TextureRegion[3];
        friendlyFrames[0] = new TextureRegion(friendlySheet, 64, 64, 64, 64);   // Middle right
        friendlyFrames[1] = new TextureRegion(friendlySheet, 0, 128, 64, 64);   // Bottom left
        friendlyFrames[2] = new TextureRegion(friendlySheet, 64, 128, 64, 64);  // Bottom right

        enemyFrames = new TextureRegion[3];
        enemyFrames[0] = new TextureRegion(enemySheet, 0, 0, 64, 64);        // Top left
        enemyFrames[1] = new TextureRegion(enemySheet, 64, 0, 64, 64);       // Top right
        enemyFrames[2] = new TextureRegion(enemySheet, 0, 64, 64, 64);       // Middle left

        // Flip enemy frames horizontally
        enemyFrames[0].flip(true, false);
        enemyFrames[1].flip(true, false);
        enemyFrames[2].flip(true, false);

        // Create tower textures
        friendlyTowerTexture = new TextureRegion(towerSheet, 0, 0, 64, 64);    // Top
        enemyTowerTexture = new TextureRegion(towerSheet, 0, 64, 64, 64);      // Bottom

        // Get screen dimensions once
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        //create left tower bounds
        float towerHeight = screenHeight * TOWER_HEIGHT_PERCENT;
        towerBounds1 = new Rectangle(
            TOWER_X,
            screenHeight - towerHeight - TOWER_Y,
            TOWER_WIDTH,
            towerHeight
        );

        //create right tower bounds (mirror of left)
        towerBounds2 = new Rectangle(
            screenWidth - TOWER_X - TOWER_WIDTH,
            screenHeight - towerHeight - TOWER_Y,
            TOWER_WIDTH,
            towerHeight
        );

        // Create health bars for both towers
        healthBar1 = new Bar(
            10,
            towerBounds1.y - 30,
            screenWidth * 0.15f,
            20,
            100
        );

        healthBar2 = new Bar(
            screenWidth - screenWidth * 0.15f - 10,
            towerBounds2.y - 30,
            screenWidth * 0.15f,
            20,
            100
        );

        // Create mana bar (top center, relative to screen)
        manaBar = new Bar(
            screenWidth / 2 - screenWidth * 0.075f,  // Center it
            screenHeight - 30,
            screenWidth * 0.15f,  // 15% of screen width
            20,
            100
        );


        //create button (bottom center)
        float buttonWidth = screenWidth * 0.12f;
        float buttonHeight = 40;
        buttonBounds = new Rectangle(
            screenWidth / 2 - buttonWidth / 2,
            20,
            buttonWidth,
            buttonHeight
        );
    }

    @Override
    public void render() { //this is the game loop, runs 60 times per second
        ScreenUtils.clear(0.3f, 0.6f, 1f, 1f); //clears previous frame

        // Get screen dimensions
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        // Draw background
        batch.begin();
        batch.draw(backgroundTexture, 0, 0, screenWidth, screenHeight);
        batch.end();

        // permanent mana regeneration
        manaBar.manaRegen(5f * Gdx.graphics.getDeltaTime()); //updates every frame type shit

        //enemy spawning timer
        enemySpawnTimer += Gdx.graphics.getDeltaTime();
        if (enemySpawnTimer >= ENEMY_SPAWN_INTERVAL) {
            // Spawn enemy from right tower, moving left
            float randomY = towerBounds2.y + 50 + (float)(Math.random() * 50); //random y between +50 and +100
            StickFigure enemyFigure = new EnemyStickFigure(
                towerBounds2.x + 100,
                randomY,
                2f,
                -1,  // Direction: -1 for left
                enemyFrames
            );
            stickFigures.add(enemyFigure);
            enemySpawnTimer = 0; // Reset timer
        }

        // Check button hover and click
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        buttonHovered = buttonBounds.contains(mouseX, mouseY);

        if (buttonHovered && Gdx.input.justTouched()) {
            if (manaBar.getCurrentValue() >= 10) {
                // Spawn player unit from left tower, moving right
                float randomY = towerBounds1.y + 50 + (float)(Math.random() * 50); //random y between +50 and +100
                StickFigure newFigure = new StickFigure(
                    towerBounds1.x + 100,
                    randomY,
                    2f,
                    1,  // Direction: 1 for right
                    friendlyFrames
                );
                stickFigures.add(newFigure);
                manaBar.manaDecrease(10);
            }
        }

        // Update all stick figures
        for (int i = stickFigures.size() - 1; i >= 0; i--) {
            StickFigure figure = stickFigures.get(i);
            figure.update(Gdx.graphics.getDeltaTime()); // Update animation

            // Only move if the figure is still moving
            if (figure.isMoving()) {
                // Check if enemy reached left tower
                if (figure.getDirection() == -1 && figure.getX() <= towerBounds1.x + figure.getStopDistance()) {
                    figure.stop();
                }
                // Check if friendly reached right tower
                else if (figure.getDirection() == 1 && figure.getX() >= towerBounds2.x - figure.getStopDistance()) {
                    figure.stop();
                }
                // Check for collision with other figures
                else {
                    boolean collided = false;
                    for (int j = 0; j < stickFigures.size(); j++) {
                        if (i != j) {
                            StickFigure other = stickFigures.get(j);
                            float distance = Math.abs(figure.getX() - other.getX());

                            // If figures are close and moving in opposite directions
                            if (distance < figure.getCombatDistance() && figure.getDirection() != other.getDirection()) {
                                figure.stop();
                                other.stop();
                                collided = true;
                                break;
                            }
                        }
                    }

                    // If no collision, continue moving
                    if (!collided) {
                        float newX = figure.getX() + (screenWidth / walkDuration) * Gdx.graphics.getDeltaTime() * figure.getDirection();
                        figure.setPosition(newX, figure.getY());
                    }
                }
            }

            // Attack while stopped (in collision or at tower)
            if (!figure.isMoving()) {
                boolean hasEnemy = false;

                // Check for collision with other figures first (priority over tower)
                for (int j = 0; j < stickFigures.size(); j++) {
                    if (i != j) {
                        StickFigure other = stickFigures.get(j);
                        float distance = Math.abs(figure.getX() - other.getX());
                        float maxCombatDistance = Math.max(figure.getCombatDistance(), other.getCombatDistance());

                        if (distance < maxCombatDistance && figure.getDirection() != other.getDirection()) {
                            // Both figures attack continuously
                            if (figure.canAttack()) {
                                other.takeDamage(figure.getDamage());
                                figure.attack();
                            }
                            if (other.canAttack()) {
                                figure.takeDamage(other.getDamage());
                                other.attack();
                            }
                            hasEnemy = true; // Still fighting, keep stopped
                            break;
                        }
                    }
                }

                // If no enemy unit found, check if attacking tower
                if (!hasEnemy) {
                    if (figure.getDirection() == -1 && figure.getX() <= towerBounds1.x + figure.getStopDistance()) {
                        if (figure.canAttack()) {
                            healthBar1.damage(figure.getDamage());
                            figure.attack();
                        }
                        hasEnemy = true; // Still at tower, keep stopped
                    } else if (figure.getDirection() == 1 && figure.getX() >= towerBounds2.x - figure.getStopDistance()) {
                        if (figure.canAttack()) {
                            healthBar2.damage(figure.getDamage());
                            figure.attack();
                        }
                        hasEnemy = true; // Still at tower, keep stopped
                    }
                }

                // If no enemy nearby and not at tower, resume walking
                if (!hasEnemy) {
                    figure.resume();
                }
            }

            // Remove if dead or off-screen
            if (!figure.isAlive() || figure.getX() > screenWidth || figure.getX() < 0) {
                stickFigures.remove(i);
            }
        }

        // Draw stick figures with textures
        batch.begin();
        for (StickFigure figure : stickFigures) {
            figure.draw(batch);
        }
        batch.end();

        // Draw towers with textures
        batch.begin();
        batch.draw(friendlyTowerTexture, towerBounds1.x, towerBounds1.y, towerBounds1.width, towerBounds1.height);
        batch.draw(enemyTowerTexture, towerBounds2.x, towerBounds2.y, towerBounds2.width, towerBounds2.height);
        batch.end();

        // Draw health bars above stick figures
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (StickFigure figure : stickFigures) {
            figure.drawHealthBar(shapeRenderer);
        }
        shapeRenderer.end();

        //draw bars
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        manaBar.draw(shapeRenderer, 1, 1, 1);    // Cyan for mana
        healthBar1.draw(shapeRenderer, 1, 1, 1);
        healthBar2.draw(shapeRenderer, 1, 1, 1);  // Red for health
        shapeRenderer.end();

        // Button background
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (buttonHovered) {
            shapeRenderer.setColor(0.3f, 0.3f, 0.5f, 1f); // Lighter blue when hovered
        } else {
            shapeRenderer.setColor(0.2f, 0.2f, 0.4f, 1f); // Dark blue
        }
        shapeRenderer.rect(buttonBounds.x, buttonBounds.y, buttonBounds.width, buttonBounds.height);
        shapeRenderer.end();

        //draw button text

        batch.begin();
        font.draw(batch, "Spawn Crook", buttonBounds.x + 15, buttonBounds.y + 28);

        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        friendlySheet.dispose();
        enemySheet.dispose();
        towerSheet.dispose();
        backgroundTexture.dispose();
    }
}
