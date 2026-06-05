package cy.jdkdigital.productivelib.event;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class AddEntityToFilterEvent extends Event implements ICancellableEvent
{
    private final Level level;
    private final LivingEntity entity;
    private Identifier key;

    public AddEntityToFilterEvent(Level level, LivingEntity entity, Identifier key) {
        this.level = level;
        this.entity = entity;
        this.key = key;
    }

    public Level getLevel() {
        return level;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public Identifier getKey() {
        return key;
    }

    public void setKey(Identifier key) {
        this.key = key;
    }
}