package io.github.some_example_name;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class BladeSlasher {
    private final Array<Vector2> points = new Array<>();
    private final Array<Float> ages = new Array<>();
    private final float MAX_AGE = 0.15f; // След исчезает через 0.15 сек.

    public void addPoint(float x, float y) {
        points.add(new Vector2(x, y));
        ages.add(0f);
    }

    public void update(float deltaTime) {
        for (int i = 0; i < ages.size; i++) {
            ages.set(i, ages.get(i) + deltaTime);
            if (ages.get(i) > MAX_AGE) {
                points.removeIndex(i);
                ages.removeIndex(i);
                i--;
            }
        }
    }

    public void draw(ShapeRenderer shapeRenderer) {
        if (points.size < 2) return;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.9f, 0.9f, 1f, 1f); // Светло-голубой/белый след

        for (int i = 0; i < points.size - 1; i++) {
            Vector2 p1 = points.get(i);
            Vector2 p2 = points.get(i + 1);
            shapeRenderer.rectLine(p1.x, p1.y, p2.x, p2.y, 8); // Ширина линии 8 пикселей
        }
        shapeRenderer.end();
    }

    public void clear() {
        points.clear();
        ages.clear();
    }
}
