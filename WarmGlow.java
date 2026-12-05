package com.example.warmglow;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Warm Glow: light sources look brighter with a soft warm halo.
 * This is a visual effect only. Light levels stay the same, so it does not
 * light up the ground the way a real torch does.
 *
 * Client-only: the server does not need this mod.
 */
@Mod(
        modid = WarmGlow.MODID,
        name = WarmGlow.NAME,
        version = WarmGlow.VERSION,
        acceptedMinecraftVersions = "[1.12.2]",
        clientSideOnly = true
)
public class WarmGlow {

    public static final String MODID = "warmglow";
    public static final String NAME = "Warm Glow";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(Halo.class);
    }

    public static class Halo {

        private static final Random RAND = new Random();
        private static final int RANGE = 10;
        private static int ticks;

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getMinecraft();
            World world = mc.world;
            EntityPlayer player = mc.player;
            if (world == null || player == null || mc.isGamePaused()) {
                return;
            }
            ticks++;
            if (ticks % 2 != 0) {
                return;
            }

            BlockPos here = player.getPosition();
            // Check a handful of random spots near the player each tick.
            for (int i = 0; i < 8; i++) {
                BlockPos p = here.add(
                        RAND.nextInt(RANGE * 2 + 1) - RANGE,
                        RAND.nextInt(RANGE + 1) - RANGE / 2,
                        RAND.nextInt(RANGE * 2 + 1) - RANGE);
                Block b = world.getBlockState(p).getBlock();
                if (!isLightSource(b)) {
                    continue;
                }
                // Soft warm halo: a few warm-coloured motes drifting around the source.
                for (int k = 0; k < 2; k++) {
                    double x = p.getX() + 0.5 + (RAND.nextDouble() - 0.5) * 0.9;
                    double y = p.getY() + 0.5 + (RAND.nextDouble() - 0.5) * 0.9;
                    double z = p.getZ() + 0.5 + (RAND.nextDouble() - 0.5) * 0.9;
                    // With no particle count, SPELL_MOB uses the speed values as an RGB colour.
                    world.spawnParticle(EnumParticleTypes.SPELL_MOB, x, y, z,
                            1.0, 0.75 + RAND.nextDouble() * 0.1, 0.4);
                }
            }
        }

        private static boolean isLightSource(Block b) {
            return b == Blocks.TORCH
                    || b == Blocks.LIT_FURNACE
                    || b == Blocks.LAVA
                    || b == Blocks.FLOWING_LAVA
                    || b == Blocks.GLOWSTONE
                    || b == Blocks.LIT_REDSTONE_LAMP
                    || b == Blocks.JACK_O_LANTERN
                    || b == Blocks.SEA_LANTERN;
        }
    }
}
