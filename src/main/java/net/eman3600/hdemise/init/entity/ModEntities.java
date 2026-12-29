package net.eman3600.hdemise.init.entity;

import net.eman3600.hdemise.entity.FlyingSpiritEntity;
import net.fabricmc.fabric.mixin.object.builder.EntityTypeBuilderMixin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import static net.eman3600.hdemise.HDemise.MODID;

public class ModEntities {

    public static final RegistryKey<EntityType<?>> FLYING_SPIRIT_KEY = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MODID, "flying_spirit"));

    public static final EntityType<FlyingSpiritEntity> FLYING_SPIRIT = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(MODID, "flying_spirit"),
            EntityType.Builder.<FlyingSpiritEntity>create(FlyingSpiritEntity::new, SpawnGroup.MISC)
                    .dimensions(.75f, .75f)
                    .build(FLYING_SPIRIT_KEY));

    public static void registerTypes() {
        System.out.println("Registering entity types for " + MODID);
    }
}
