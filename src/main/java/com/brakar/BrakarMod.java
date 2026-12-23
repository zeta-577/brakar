package com.brakar;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public class BrakarMod implements ModInitializer {
    public static final EntityType<Brakar> BRAKAR = EntityType.Builder
            .<Brakar>of(Brakar::new, MobCategory.MONSTER)
            .sized(0.6f, 1.95f).fireImmune().clientTrackingRange(10)
            .build("brakar");
    public static final EntityType<LeonArena> LEON = EntityType.Builder
            .<LeonArena>of(LeonArena::new, MobCategory.MONSTER)
            .sized(0.9f, 1.0f).fireImmune().clientTrackingRange(8)
            .build("leon_arena");
    public static final EntityType<LanzaEntity> LANZA_LANZADA = EntityType.Builder
            .<LanzaEntity>of(LanzaEntity::new, MobCategory.MISC)
            .sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(2)
            .build("lanza_lanzada");

    public static final Item LANZA = new LanzaItem(new Item.Properties()
            .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 3, -2.6f))
            .fireResistant());
    public static final Item CUERNO = new CuernoItem(new Item.Properties().stacksTo(1));

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id("brakar"), BRAKAR);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id("leon_arena"), LEON);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id("lanza_lanzada"), LANZA_LANZADA);
        Registry.register(BuiltInRegistries.ITEM, id("lanza_solar"), LANZA);
        Registry.register(BuiltInRegistries.ITEM, id("cuerno_sabana"), CUERNO);
        FabricDefaultAttributeRegistry.register(BRAKAR, Brakar.atributos());
        FabricDefaultAttributeRegistry.register(LEON, LeonArena.atributos());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> {
            e.accept(CUERNO);
            e.accept(LANZA);
        });
    }

    public static ResourceLocation id(String nombre) {
        return ResourceLocation.fromNamespaceAndPath("brakar", nombre);
    }
}
