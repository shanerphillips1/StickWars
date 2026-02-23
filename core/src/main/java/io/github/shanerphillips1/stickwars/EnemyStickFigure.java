
package io.github.shanerphillips1.stickwars;


import com.badlogic.gdx.graphics.g2d.TextureRegion;



import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class EnemyStickFigure extends StickFigure {

    public EnemyStickFigure(float x, float y, float scale, int direction, TextureRegion[] frames) {
        super(x, y, scale, direction, frames);
        setDamage(15);
        setAttackSpeed(1f); //1 attack per second
    }

}
