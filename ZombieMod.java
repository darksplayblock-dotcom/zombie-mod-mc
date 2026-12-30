package com.example.zombieapoc;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

@Mod(ZombieMod.ID)
public class ZombieMod {
    public static final String ID = "zombieapoc";

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final Map<Kind, RegistryObject<EntityType<ApocZombie>>> TYPES = new EnumMap<>(Kind.class);
    private static final Map<Kind, RegistryObject<Item>> EGGS = new EnumMap<>(Kind.class);

    static {
        for (Kind k : Kind.values()) {
            RegistryObject<EntityType<ApocZombie>> type = ENTITIES.register(k.id, () -> EntityType.Builder
                    .<ApocZombie>of((t, level) -> new ApocZombie(t, level, k), MobCategory.MONSTER)
                    .sized(0.6f * k.scale, 1.95f * k.scale)
                    .clientTrackingRange(8)
                    .build(k.id));
            TYPES.put(k, type);
            EGGS.put(k, ITEMS.register(k.id + "_spawn_egg",
                    () -> new ForgeSpawnEggItem(type, k.color, 0x223322, new Item.Properties())));
        }
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.zombieapoc"))
                .icon(() -> new ItemStack(EGGS.get(Kind.BRUTE).get()))
                .displayItems((params, out) -> EGGS.values().forEach(e -> out.accept(e.get())))
                .build());
    }

    public ZombieMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        TYPES.forEach((k, type) -> e.put(type.get(), Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, k.hp)
                .add(Attributes.ATTACK_DAMAGE, k.damage)
                .add(Attributes.MOVEMENT_SPEED, k.speed)
                .add(Attributes.ARMOR, k.armor)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, k.scale > 1.2f ? 0.9 : 0)
                .add(Attributes.ATTACK_KNOCKBACK, k.scale > 1.2f ? 1.5 : 0)
                .build()));
    }
}
