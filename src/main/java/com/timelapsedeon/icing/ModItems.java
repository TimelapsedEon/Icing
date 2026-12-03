package com.timelapsedeon.icing;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {}
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, Icing.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Icing.MOD_ID);
    private static final Holder<ArmorMaterial> MATERIAL = MATERIALS.register("skates", () -> new ArmorMaterial(
        Map.of(ArmorItem.Type.BOOTS, 2, ArmorItem.Type.LEGGINGS, 0, ArmorItem.Type.CHESTPLATE, 0,
               ArmorItem.Type.HELMET, 0, ArmorItem.Type.BODY, 0),
        9, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(Items.IRON_INGOT),
        List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("iron"))), 0f, 0f));
    public static final DeferredItem<ArmorItem> SKATES = ITEMS.register("ice_skates",
        () -> new ArmorItem(MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(195)));

    public static void register(IEventBus bus) {
        MATERIALS.register(bus);
        ITEMS.register(bus);
    }
}

