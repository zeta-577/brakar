package com.brakar;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;

public class LanzaItem extends SwordItem {
    public LanzaItem(Properties properties) {
        super(Tiers.NETHERITE, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            LanzaEntity lanza = new LanzaEntity(BrakarMod.LANZA_LANZADA, player, level);
            lanza.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, 2f, 0.5f);
            level.addFreshEntity(lanza);
        }
        player.getCooldowns().addCooldown(this, 30);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
