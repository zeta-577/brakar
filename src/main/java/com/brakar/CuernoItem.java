package com.brakar;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CuernoItem extends Item {
    public CuernoItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);

        if (!level.getBiome(player.blockPosition()).is(BiomeTags.IS_SAVANNA)) {
            return fallo(player, stack, "El cuerno solo suena en la sabana");
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return fallo(player, stack, "Brakar no aparece en modo pacífico");
        }
        if (!level.getEntitiesOfClass(Brakar.class, player.getBoundingBox().inflate(64)).isEmpty()) {
            return fallo(player, stack, "Brakar ya está aquí");
        }

        Brakar jefe = BrakarMod.BRAKAR.create(level);
        if (jefe == null) return InteractionResultHolder.fail(stack);
        // Aparece a unos bloques delante del jugador, sobre el suelo
        var mira = player.getLookAngle().multiply(1, 0, 1).normalize().scale(6);
        var pos = player.blockPosition().offset((int) mira.x, 0, (int) mira.z);
        var suelo = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
        jefe.moveTo(suelo.getX() + 0.5, suelo.getY(), suelo.getZ() + 0.5, player.getYRot() + 180, 0);
        level.addFreshEntity(jefe);
        level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2f, 0.6f);
        stack.consume(1, player);
        return InteractionResultHolder.success(stack);
    }

    private InteractionResultHolder<ItemStack> fallo(Player player, ItemStack stack, String texto) {
        player.displayClientMessage(Component.literal(texto), true);
        return InteractionResultHolder.fail(stack);
    }
}
