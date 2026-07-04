package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

public class JuiceSplatter {
    public float x, y;
    public Color color;
    public float radius;
    public float alpha = 1.0f;
    private final float fadeSpeed;

    public JuiceSplatter(float x, float y, Ingredient.Type type) {
        this.x = x + MathUtils.random(-15, 15);
        this.y = y + MathUtils.random(-15, 15);
        this.radius = MathUtils.random(25, 45);
        this.fadeSpeed = MathUtils.random(0.4f, 0.7f);

        switch (type) {
            case TOMATO:
            case CHILI:
                this.color = new Color(0.9f, 0.1f, 0.1f, 1f);
                break;
            case CARROT:
                this.color = new Color(1.0f, 0.5f, 0.0f, 1f);
                break;
            case CUCUMBER:
            case CABBAGE:
                this.color = new Color(0.2f, 0.7f, 0.2f, 1f);
                break;
            case EGGPLANT:
                this.color = new Color(0.4f, 0.1f, 0.6f, 1f);
                break;
            case PEPPER:
                this.color = new Color(0.9f, 0.8f, 0.1f, 1f);
                break;
            case POTATO:
                this.color = new Color(0.8f, 0.7f, 0.5f, 1f);
                break;
            default:
                this.color = new Color(1f, 1f, 1f, 0.5f);
                break;
        }
    }

    public void update(float deltaTime) {
        alpha -= fadeSpeed * deltaTime;
    }

    public void draw(ShapeRenderer shapeRenderer) {
        if (alpha <= 0) return;

        shapeRenderer.setColor(color.r, color.g, color.b, alpha);
        shapeRenderer.circle(x, y, radius);

        shapeRenderer.circle(x - radius * 0.6f, y + radius * 0.5f, radius * 0.3f);
        shapeRenderer.circle(x + radius * 0.7f, y - radius * 0.3f, radius * 0.2f);
    }
}
