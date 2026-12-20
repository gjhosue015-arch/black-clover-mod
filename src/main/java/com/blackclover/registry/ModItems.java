package com.blackclover.registry;

import com.blackclover.BlackCloverMod;
import com.blackclover.DarkElfArmorItem;
import com.blackclover.GrimoireItem;
import com.blackclover.GrimoireType;
import com.blackclover.RaceBookItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BlackCloverMod.MODID);

    // Grimorios
    public static final RegistryObject<Item> GRIMOIRE_1_LEAF = grimoire(GrimoireType.ONE_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_2_LEAF = grimoire(GrimoireType.TWO_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_3_LEAF = grimoire(GrimoireType.THREE_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_4_LEAF = grimoire(GrimoireType.FOUR_LEAF);
    public static final RegistryObject<Item> GRIMOIRE_5_LEAF = grimoire(GrimoireType.FIVE_LEAF);

    // Libro para elegir raza
    public static final RegistryObject<Item> RACE_BOOK = ITEMS.register("race_book", RaceBookItem::new);

    // Armadura del elfo oscuro (sin casco)
    public static final RegistryObject<Item> DARK_ELF_CHESTPLATE = ITEMS.register("dark_elf_chestplate",
            () -> new DarkElfArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final RegistryObject<Item> DARK_ELF_LEGGINGS = ITEMS.register("dark_elf_leggings",
            () -> new DarkElfArmorItem(ArmorItem.Type.LEGGINGS));
    public static final RegistryObject<Item> DARK_ELF_BOOTS = ITEMS.register("dark_elf_boots",
            () -> new DarkElfArmorItem(ArmorItem.Type.BOOTS));

    private static RegistryObject<Item> grimoire(GrimoireType type) {
        return ITEMS.register(type.id, () -> new GrimoireItem(type));
    }
}
