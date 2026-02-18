package io.github.shanerphillips1.stickwars;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class StickFigure {
    private float x; //horizontal position of the head center
    private float y; //vertical position of the head center
    private float scale; //scale of the stick figure


    //constructor class
    //constructors define the intial state that an object needs to behave correctly

    //when a stickfigure is created, we can set where it appears and how big it is
    //ex: StickFigure unit = new StickFigure(200, 300, 1.0f);
    public StickFigure(float x, float y, float scale) {
        this.x = x;
        this.y = y;
        this.scale = scale;
    }


    public void draw(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(1, 1, 1, 1); //white

        //head
        shapeRenderer.circle(x, y, 10 * scale);

        //body (line)
        shapeRenderer.line(x, y - 10, x, y - 30 * scale);

        //left arm
        shapeRenderer.line(x, y - 20 * scale, x - 15 * scale, y - 5 * scale);

        //right arm
        shapeRenderer.line(x, y - 20 * scale, x + 15 * scale, y - 5 * scale);

        // Left leg
        shapeRenderer.line(x, y - 30 * scale, x - 10 * scale, y - 50 * scale);

        // Right leg
        shapeRenderer.line(x, y - 30 * scale, x + 10 * scale, y - 50 * scale);


    }


    //Position mutator, alllows for movement, reposition, animation later???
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

}
