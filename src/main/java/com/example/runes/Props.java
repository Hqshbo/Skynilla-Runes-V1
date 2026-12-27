package com.example.runes;

import com.example.runes.mixin.DisplayInvoker;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Short-lived 3D pieces (flakes, leaves, crops, hills) shown with item displays. */
public final class Props {
    private static final int LIMIT = 300; // so crowded servers can't pile up entities
    private static final List<Prop> LIVE = new ArrayList<>();

    private static final class Prop {
        Entity entity;
        Vec3 velocity;
        double gravity;
        int life;
        float spin;
    }

    public static void add(ServerLevel level, String model, Vec3 at, Vec3 velocity, double gravity, int life,
                           float spin) {
        if (LIVE.size() >= LIMIT) return;
        Entity display = BuiltInRegistries.ENTITY_TYPE
                .getValue(Identifier.fromNamespaceAndPath("minecraft", "item_display"))
                .create(level, EntitySpawnReason.TRIGGERED);
        if (display == null) return;
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(RunesMod.MOD_ID, "fx/" + model));
        var slot = display.getSlot(0);
        if (slot != null) slot.set(stack);
        ((DisplayInvoker) display).skynillarunes$smooth(2);
        display.setPos(at.x, at.y, at.z);
        display.setYRot(level.getRandom().nextFloat() * 360);
        level.addFreshEntity(display);
        Prop prop = new Prop();
        prop.entity = display;
        prop.velocity = velocity;
        prop.gravity = gravity;
        prop.life = life;
        prop.spin = spin;
        LIVE.add(prop);
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> LIVE.removeIf(prop -> {
            if (--prop.life <= 0 || prop.entity.isRemoved()) {
                prop.entity.discard();
                return true;
            }
            prop.velocity = prop.velocity.add(0, -prop.gravity, 0);
            Vec3 next = prop.entity.position().add(prop.velocity);
            prop.entity.setPos(next.x, next.y, next.z);
            prop.entity.setYRot(prop.entity.getYRot() + prop.spin);
            return false;
        }));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            LIVE.forEach(prop -> prop.entity.discard());
            LIVE.clear();
        });
    }
}
