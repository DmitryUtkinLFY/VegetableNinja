package io.github.some_example_name;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class Ingredient {
    public enum Type {
        CABBAGE, CARROT, CHILI, CUCUMBER, EGGPLANT, PEPPER, POTATO, TOMATO, BOMB
    }

    public Type type;
    public Vector2 position;
    public Vector2 velocity;
    public float radius;
    public boolean isCut = false;
    public float rotation;
    public float rotationSpeed;
    public float cutTimer = 0f;

    public Ingredient(float screenWidth, float screenHeight) {
        if (MathUtils.random() < 0.15f) {
            this.type = Type.BOMB;
        } else {
            Type[] vegetables = {Type.CABBAGE, Type.CARROT, Type.CHILI, Type.CUCUMBER,
                Type.EGGPLANT, Type.PEPPER, Type.POTATO, Type.TOMATO};
            this.type = vegetables[MathUtils.random(vegetables.length - 1)];
        }

        // Спавн чуть ниже нижней границы виртуального экрана (720p)
        this.position = new Vector2(MathUtils.random(150, screenWidth - 150), -50);

        // Точка прицеливания в верхней части экрана
        float targetX = screenWidth / 2f + MathUtils.random(-200, 200);
        float targetY = screenHeight * 0.85f;

        float angle = MathUtils.atan2(targetY - this.position.y, targetX - this.position.x);
        // Мощный импульс вылета вверх дугой
        float speed = MathUtils.random(850, 1100);

        this.velocity = new Vector2(MathUtils.cos(angle) * speed, MathUtils.sin(angle) * speed);
        this.radius = 45f;
        this.rotation = MathUtils.random(0, 360);
        this.rotationSpeed = MathUtils.random(-180, 180);
    }

    public void update(float deltaTime, float gravity) {
        if (!isCut) {
            velocity.y += gravity * deltaTime;
            position.add(velocity.x * deltaTime, velocity.y * deltaTime);
            rotation += rotationSpeed * deltaTime;
        } else {
            cutTimer += deltaTime;
            // Половинки продолжают падать после разреза
            velocity.y += gravity * deltaTime;
            position.add(velocity.x * deltaTime, velocity.y * deltaTime);
            rotation += (rotationSpeed * 0.5f) * deltaTime;
        }
    }
}
