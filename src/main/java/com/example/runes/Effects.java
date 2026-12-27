package com.example.runes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What each rune looks like. Everything here is cosmetic. */
public final class Effects {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET};
    private static final int[] ORE_COLORS = {0x333338, 0xD8AF93, 0xE0734D, 0xFFD73C, 0xEB231E, 0x2850C8,
            0x5AEBE1, 0x32D773, 0xEBE6DC, 0x644641, 0xA565E6};

    private static final Map<UUID, Vec3> LAST = new HashMap<>();
    private static final Map<UUID, Integer> HOOKS_IN_WATER = new HashMap<>();
    private static final List<Projectile> ARROWS = new ArrayList<>();
    private static int age;

    private static void dust(ServerLevel level, int color, float size, double x, double y, double z) {
        level.sendParticles(new DustParticleOptions(color, size), x, y, z, 1, 0, 0, 0, 0);
    }

    private static void burst(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double spread,
                              double speed) {
        level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread, spread, speed);
    }

    private static Vec3 random(ServerLevel level, double width) {
        var random = level.getRandom();
        return new Vec3((random.nextDouble() - 0.5) * width, (random.nextDouble() - 0.5) * width,
                (random.nextDouble() - 0.5) * width);
    }

    public static void initialize() {
        Props.initialize();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            age++;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isSpectator() || player.isInvisible()) continue;
                if (player.level() instanceof ServerLevel level) wear(level, player);
            }
            ARROWS.removeIf(Effects::wind);
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof Projectile arrow && arrow.tickCount == 0
                    && arrow.getOwner() instanceof ServerPlayer player
                    && BuiltInRegistries.ENTITY_TYPE.getKey(arrow.getType()).getPath().endsWith("arrow")
                    && RunesMod.on(player.getMainHandItem()) == Rune.WINDSHOT) {
                ARROWS.add(arrow);
            }
        });
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level instanceof ServerLevel server) {
                broke(server, RunesMod.on(player.getMainHandItem()), Vec3.atCenterOf(pos), state);
            }
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (!blocked) hit(entity, source, false);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> hit(entity, source, true));
    }

    // ---------- worn runes ----------

    private static void wear(ServerLevel level, ServerPlayer player) {
        var random = level.getRandom();
        Vec3 feet = player.position();
        Vec3 before = LAST.put(player.getUUID(), feet);
        boolean moving = before != null && before.distanceToSqr(feet) > 0.002;

        boolean blossom = false;
        boolean sparkle = false;
        double blossomHeight = 0;
        for (EquipmentSlot slot : ARMOR) {
            Rune rune = RunesMod.on(player.getItemBySlot(slot));
            if (rune == null) continue;
            double height = slot == EquipmentSlot.HEAD ? 1.7 : slot == EquipmentSlot.CHEST ? 1.2
                    : slot == EquipmentSlot.LEGS ? 0.7 : 0.2;
            // Several pieces share one effect, so it flows instead of stacking up
            if (rune == Rune.BLOSSOM && (!blossom || random.nextBoolean())) {
                blossom = true;
                blossomHeight = height;
            }
            sparkle |= rune == Rune.SPARKLE;
            if (rune == Rune.GLACIAL && age % 3 == 0) {
                Vec3 start = feet.add(random.nextDouble() * 1.4 - 0.7, 1.2, random.nextDouble() * 1.4 - 0.7);
                Props.add(level, "snowflake", start, new Vec3(0, -0.045, 0), 0, 26, 9);
            }
            if (rune == Rune.WAKE && moving && player.onGround() && age % 5 == 0) {
                for (int ring = 0; ring < 2; ring++) {
                    double radius = 0.45 + ring * 0.35;
                    for (int k = 0; k < 14; k++) {
                        double angle = k * Math.PI / 7;
                        dust(level, ring == 0 ? 0x2060E0 : 0x102A90, 0.8f, feet.x + Math.cos(angle) * radius,
                                feet.y + 0.05, feet.z + Math.sin(angle) * radius);
                    }
                }
            }
            if (rune == Rune.BOILING) {
                if (age % 2 == 0) burst(level, ParticleTypes.SMALL_FLAME, feet.add(0, 2.15, 0), 1, 0.07, 0.002);
                if (age % 6 == 0) burst(level, ParticleTypes.SMOKE, feet.add(0, 2.25, 0), 2, 0.15, 0.01);
                if (age % 25 == 0) burst(level, ParticleTypes.LAVA, feet.add(0, 1.9, 0), 1, 0.1, 0);
            }
            if (rune == Rune.VOIDHUNTER) continue; // only on elytra, handled below
        }
        if (blossom) {
            if (age % 3 == 0) {
                Vec3 spot = feet.add(random(level, 0.8)).add(0, blossomHeight, 0);
                dust(level, 0xFFC0D8, 0.6f, spot.x, spot.y, spot.z);
            }
            if (age % 9 == 0) {
                Props.add(level, "petal", feet.add(random(level, 0.6)).add(0, blossomHeight, 0),
                        new Vec3(0.035, -0.012, 0.015), 0, 30, 14);
            }
        }
        if (sparkle && age % 3 == 0) {
            Vec3 spot = feet.add(random(level, 1.0)).add(0, 0.3 + random.nextDouble() * 1.5, 0);
            dust(level, ORE_COLORS[random.nextInt(ORE_COLORS.length)], 0.7f, spot.x, spot.y, spot.z);
        }
        if (player.isFallFlying() && RunesMod.on(player.getItemBySlot(EquipmentSlot.CHEST)) == Rune.VOIDHUNTER) {
            Vec3 look = player.getLookAngle();
            Vec3 side = new Vec3(-look.z, 0, look.x).normalize().scale(0.7);
            int color = Math.sin(age * 0.5) > 0 ? 0xB946FF : 0x46F08C;
            for (int wing = -1; wing <= 1; wing += 2) {
                Vec3 spot = feet.add(side.scale(wing)).subtract(look.scale(0.8));
                dust(level, color, (float) (1.2 + Math.sin(age * 0.4) * 0.5), spot.x, spot.y + 0.3, spot.z);
            }
        }
        ItemStack held = player.getUseItem();
        if (player.isUsingItem() && RunesMod.on(held) == Rune.VENOMPIERCE) { // circle at the spear tip
            Vec3 look = player.getLookAngle();
            Vec3 tip = player.getEyePosition().add(look.scale(2.6)).add(0, -0.3, 0);
            Vec3 across = new Vec3(-look.z, 0, look.x).normalize();
            Vec3 up = across.cross(look).normalize();
            for (int k = 0; k < 10; k++) {
                double angle = k * Math.PI / 5 + age * 0.2;
                Vec3 spot = tip.add(across.scale(Math.cos(angle) * 0.45)).add(up.scale(Math.sin(angle) * 0.45));
                dust(level, k % 3 == 0 ? 0x78DC50 : 0xA046E6, 0.6f, spot.x, spot.y, spot.z);
            }
        }
        FishingHook hook = player.fishing;
        boolean tidal = RunesMod.on(player.getMainHandItem()) == Rune.TIDAL_LORD
                || RunesMod.on(player.getOffhandItem()) == Rune.TIDAL_LORD;
        if (hook != null && tidal && hook.isInWater()
                && !Integer.valueOf(hook.getId()).equals(HOOKS_IN_WATER.put(player.getUUID(), hook.getId()))) {
            splash(level, hook.position(), 1.0);
        }
    }

    private static void splash(ServerLevel level, Vec3 at, double size) {
        burst(level, ParticleTypes.SPLASH, at.add(0, 0.2, 0), (int) (50 * size), 0.3 * size, 0.2);
        burst(level, ParticleTypes.END_ROD, at.add(0, 0.3, 0), (int) (12 * size), 0.25 * size, 0.03);
        for (int k = 0; k < 24; k++) {
            double angle = k * Math.PI / 12;
            dust(level, 0x78EBFF, 0.9f, at.x + Math.cos(angle) * size, at.y + 0.1, at.z + Math.sin(angle) * size);
        }
    }

    public static void fished(FishingHook hook, ItemStack rod) {
        if (RunesMod.on(rod) != Rune.TIDAL_LORD || !(hook.level() instanceof ServerLevel level)) return;
        Vec3 at = hook.position();
        splash(level, at, 1.8);
        for (int k = 0; k < 40; k++) { // a rising, twisting wave
            double angle = k * 0.45;
            double radius = 1.0 - k * 0.015;
            dust(level, k % 2 == 0 ? 0x50D2FF : 0xDCFAFF, 1.3f, at.x + Math.cos(angle) * radius,
                    at.y + k * 0.06, at.z + Math.sin(angle) * radius);
        }
    }

    private static boolean wind(Projectile arrow) {
        Vec3 motion = arrow.getDeltaMovement();
        if (arrow.isRemoved() || arrow.tickCount > 100 || motion.lengthSqr() < 0.05) return true;
        if (!(arrow.level() instanceof ServerLevel level)) return true;
        Vec3 forward = motion.normalize();
        Vec3 across = forward.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = across.cross(forward).normalize();
        double turn = arrow.tickCount * 0.9;
        for (int k = 0; k < 3; k++) {
            double angle = turn + k * Math.PI * 2 / 3;
            Vec3 spot = arrow.position().add(across.scale(Math.cos(angle) * 0.35))
                    .add(up.scale(Math.sin(angle) * 0.35));
            burst(level, ParticleTypes.CLOUD, spot, 1, 0, 0);
        }
        return false;
    }

    // ---------- tools and weapons ----------

    private static void broke(ServerLevel level, Rune rune, Vec3 at, BlockState state) {
        if (rune == null) return;
        String block = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        boolean crop = List.of("wheat", "carrots", "potatoes", "beetroots", "nether_wart", "cocoa", "melon",
                "pumpkin").contains(block);
        if (rune == Rune.HARVEST && crop) {
            String[] models = {"mini_wheat", "mini_carrot", "mini_beet", "mini_melon"};
            for (int k = 0; k < 6; k++) {
                var random = level.getRandom();
                Vec3 velocity = new Vec3(random.nextDouble() * 0.16 - 0.08, 0.2 + random.nextDouble() * 0.08,
                        random.nextDouble() * 0.16 - 0.08);
                Props.add(level, models[random.nextInt(models.length)], at, velocity, 0.03, 16, 25);
            }
        }
        if (rune == Rune.KINDLEBREAK) {
            burst(level, ParticleTypes.FLAME, at, 18, 0.3, 0.04);
            burst(level, ParticleTypes.LAVA, at, 5, 0.2, 0);
            burst(level, blockParticle("magma_block"), at, 20, 0.3, 0.1);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.3f, 1.6f);
        }
    }

    private static BlockParticleOption blockParticle(String block) {
        return new BlockParticleOption(ParticleTypes.BLOCK, BuiltInRegistries.BLOCK
                .getValue(Identifier.fromNamespaceAndPath("minecraft", block)).defaultBlockState());
    }

    private static void slash(ServerLevel level, ServerPlayer player, Vec3 centre, int first, int second) {
        Vec3 look = player.getLookAngle();
        Vec3 across = new Vec3(-look.z, 0, look.x).normalize();
        for (int k = -8; k <= 8; k++) {
            double t = k / 8.0;
            Vec3 spot = centre.add(across.scale(t * 0.9)).add(0, t * 0.55 - (1 - t * t) * 0.15, 0);
            dust(level, k % 3 == 0 ? second : first, 1.0f, spot.x, spot.y, spot.z);
        }
    }

    private static void hit(LivingEntity target, DamageSource source, boolean killed) {
        if (!(source.getEntity() instanceof ServerPlayer player) || source.getDirectEntity() != player) return;
        if (!(target.level() instanceof ServerLevel level)) return;
        Rune rune = RunesMod.on(player.getMainHandItem());
        if (rune == null) return;
        Vec3 centre = target.position().add(0, target.getBbHeight() * 0.6, 0);
        var random = level.getRandom();

        if (rune == Rune.DUNE) {
            slash(level, player, centre, 0xFAE196, 0xC39655);
            burst(level, blockParticle("sand"), centre, 12, 0.3, 0.05);
            if (killed) {
                burst(level, blockParticle("sand"), centre, 90, 0.4, 0.3);
                boolean rubies = random.nextInt(100) == 0;
                for (int k = 0; k < 10; k++) {
                    Vec3 velocity = new Vec3(random.nextDouble() * 0.3 - 0.15, 0.2 + random.nextDouble() * 0.15,
                            random.nextDouble() * 0.3 - 0.15);
                    Props.add(level, rubies && k % 2 == 0 ? "ruby" : "sand_rock", centre, velocity, 0.035, 20, 30);
                }
            }
        }
        if (rune == Rune.HORRIFIC) {
            for (int k = -1; k <= 1; k++) slash(level, player, centre.add(0, k * 0.28, 0), 0x236E37, 0x081408);
        }
        if (rune == Rune.VENOMPIERCE) {
            burst(level, ParticleTypes.WITCH, centre, 25, 0.25, 0.1);
            if (player.isUsingItem()) { // the charge: fangs bite in from both sides
                Vec3 look = player.getLookAngle();
                Vec3 across = new Vec3(-look.z, 0, look.x).normalize();
                for (int side = -1; side <= 1; side += 2) {
                    for (int k = -1; k <= 1; k++) {
                        Vec3 from = centre.add(across.scale(side * 1.3)).add(0, k * 0.35, 0);
                        Props.add(level, "fang", from, across.scale(-side * 0.2), 0, 7, 0);
                    }
                }
            }
        }
        if (rune == Rune.EARTHEN && source.is(DamageTypes.MACE_SMASH)) {
            Vec3 ground = target.position();
            for (int k = 0; k < 9; k++) {
                double angle = k * Math.PI * 2 / 9;
                double radius = k % 3 == 0 ? 2.6 : 1.8;
                Vec3 spot = ground.add(Math.cos(angle) * radius, -0.3, Math.sin(angle) * radius);
                // Rise for a moment, then stay for the rest of the 1.5 seconds
                Props.add(level, k % 3 == 0 ? "tree" : "hill", spot, new Vec3(0, 0.02, 0), 0, 30, 0);
            }
            burst(level, blockParticle("grass_block"), ground, 50, 1.2, 0.1);
        }
    }
}
