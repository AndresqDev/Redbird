package me.qiooip.lazarus.modules.basecommands.support;

import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Monster;

import java.util.function.Consumer;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class FakeBaseCommandsEntity {

    private FakeBaseCommandsEntity() {
    }

    public static Entity mob(EntityType type, Consumer<Entity> onRemove) {
        return create(Monster.class, type, onRemove);
    }

    public static Entity animal(EntityType type, Consumer<Entity> onRemove) {
        return create(Animals.class, type, onRemove);
    }

    public static Entity item(EntityType type, Consumer<Entity> onRemove) {
        return create(Item.class, type, onRemove);
    }

    public static Entity entity(EntityType type, Consumer<Entity> onRemove) {
        return create(Entity.class, type, onRemove);
    }

    private static <T extends Entity> Entity create(Class<T> mainType, EntityType type,
        Consumer<Entity> onRemove) {
        T entity = mock(mainType);
        when(entity.getType()).thenReturn(type);
        when(entity.isDead()).thenReturn(false);
        when(entity.toString()).thenReturn("FakeEntity:" + type);
        doAnswer(invocation -> {
            onRemove.accept(entity);
            return null;
        }).when(entity).remove();
        return entity;
    }
}
