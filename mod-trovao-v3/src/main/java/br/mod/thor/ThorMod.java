package br.mod.thor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ThorMod implements ModInitializer {
    public static Item AXE;
    public static EntityType<ThrownAxe> THROWN;

    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("thor", "mjolnir"));
        Item mjolnir = Registry.register(BuiltInRegistries.ITEM, key,
                new MjolnirItem(new Item.Properties()
                        .sword(ToolMaterial.NETHERITE, 5.0F, -3.0F)
                        .fireResistant()
                        .setId(key)));
        ResourceKey<Item> axeKey = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("thor", "racha_trovao"));
        AXE = Registry.register(BuiltInRegistries.ITEM, axeKey,
                new RachaTrovaoItem(new Item.Properties().fireResistant().setId(axeKey)));

        ResourceKey<EntityType<?>> entityKey = ResourceKey.create(Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath("thor", "machado_arremessado"));
        THROWN = Registry.register(BuiltInRegistries.ENTITY_TYPE, entityKey,
                EntityType.Builder.<ThrownAxe>of(ThrownAxe::new, MobCategory.MISC)
                        .sized(0.6F, 0.6F).clientTrackingRange(8).updateInterval(1)
                        .build(entityKey));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register(entries -> entries.accept(AXE));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register(entries -> entries.accept(mjolnir));
    }
}
