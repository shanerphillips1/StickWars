package io.github.shanerphillips1.stickwars;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class StickWarsGame extends ApplicationAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private StickFigure stickFigure;
    private BitmapFont font;

    //button properties
    private Rectangle buttonBounds;
    private boolean buttonHovered = false;

    //animation variables
    private boolean isWalking = false;
    private float walkTimer = 0;
    private float walkDuration = 5f; //n seconds to walk across screen

    //tower properties
    private Rectangle towerBounds;


    @Override //initialization phase
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        stickFigure = new StickFigure(120, 200, 1f); //starts off-screen... for now
        font = new BitmapFont(); //default font

        //create tower bounds
        float towerHeight = 250;
        towerBounds = new Rectangle(
            Gdx.graphics.getWidth() / 2 - 500, //x position (centered, offset by 50)
            Gdx.graphics.getHeight() - 500, //Y position (from top)
            80, //width
            towerHeight //height
        );

        //create button bounds (bottom center)
        float buttonWidth = 150;
        float buttonHeight = 40;
        buttonBounds = new Rectangle(
            Gdx.graphics.getWidth() / 2 - buttonWidth / 2,
            20,
            buttonWidth,
            buttonHeight
        );
    }

    @Override
    public void render() { //this is the game loop, runs 60 times per second
        ScreenUtils.clear(0.3f, 0.6f, 1f, 1f); //clears previous frame

        // Check button hover and click
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY(); // LibGDX flips Y axis
        buttonHovered = buttonBounds.contains(mouseX, mouseY);

        if (buttonHovered && Gdx.input.justTouched()) {
            isWalking = true;
            walkTimer = 0;
            stickFigure.setPosition(-50, 100); // Reset position
        }

        // Update walking animation
        if (isWalking) {
            walkTimer += Gdx.graphics.getDeltaTime();

            // Move stick figure from left to right
            float screenWidth = Gdx.graphics.getWidth();
            float newX = towerBounds.x + 20 + (screenWidth + 100) * (walkTimer / walkDuration);
            float newY = towerBounds.y + 50;
            stickFigure.setPosition(newX, newY);

            // Stop walking when animation is done
            if (walkTimer >= walkDuration) {
                isWalking = false;
            }
        }

        // Draw stick figure
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        stickFigure.draw(shapeRenderer);
        shapeRenderer.end();

        //draw tower
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1,1,1,1);
        shapeRenderer.rect(towerBounds.x, towerBounds.y, towerBounds.width, towerBounds.height);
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
        font.draw(batch, "Make Stick Walk", buttonBounds.x + 15, buttonBounds.y + 28);

        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
    }
}
