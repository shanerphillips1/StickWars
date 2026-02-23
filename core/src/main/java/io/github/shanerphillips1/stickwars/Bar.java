package io.github.shanerphillips1.stickwars;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Bar {
    private float x; //x pos of bar
    private float y; //y pos of bar
    private float width;
    private float height;
    private float maxValue; //max value bar can hold
    private float currentValue;

    //constructor
    public Bar(float x, float y, float width, float height, float maxValue) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.maxValue = maxValue;
        this.currentValue = maxValue;
    }

    //draw the bar
    public void draw(ShapeRenderer shapeRenderer, float r, float g, float b) {
        //draw background (dark gray)
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(x, y, width, height);

        //draw filled portions (color based on parameters)
        float filledWidth = (currentValue / maxValue) * width;
        shapeRenderer.setColor(r, g, b, 1f);
        shapeRenderer.rect(x, y, filledWidth, height);
    }

    //setters
    public void setCurrentValue(float value) {
        this.currentValue = Math.max(0 ,Math.min(value, maxValue)); //between 0 and maxvalue
    }

    public void damage(float amount) {
        setCurrentValue(currentValue - amount);
    }

    public void heal (float amount) {
        setCurrentValue(currentValue + amount);
    }

    public void manaDecrease(float percentage) {
        setCurrentValue(currentValue - (maxValue * percentage / 100));
    }

    public void manaRegen(float amount) {
        heal(amount);
    }

    //getters
    public float getCurrentValue() {
        return currentValue;
    }

    public float getMaxValue() {
        return maxValue;
    }

    public float getPercentage() {
        return (currentValue / maxValue) * 100;
    }


    // Add this method to the Bar class:
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
}
