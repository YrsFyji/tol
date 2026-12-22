package com.tolerantcraft;

import com.tolerantcraft.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<EcoActivistEntity> ECO_ACTIVIST = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(TolerantCraftMod.MOD_ID, "eco_activist"),
        FabricEntityTypeBuilder.create(SpawnGroup.MISC, EcoActivistEntity::new)
            .dimensions(EntityDimensions.fixed(0.6f, 1.95f))
            .build()
    );

    public static final EntityType<HrInspectorEntity> HR_INSPECTOR = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(TolerantCraftMod.MOD_ID, "hr_inspector"),
        FabricEntityTypeBuilder.create(SpawnGroup.MISC, HrInspectorEntity::new)
            .dimensions(EntityDimensions.fixed(0.6f, 2.05f))
            .build()
    );

    public static final EntityType<TwitterMobEntity> CANCEL_MOB = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(TolerantCraftMod.MOD_ID, "cancel_mob"),
        FabricEntityTypeBuilder.create(SpawnGroup.MISC, TwitterMobEntity::new)
            .dimensions(EntityDimensions.fixed(0.8f, 0.7f))
            .build()
    );

    public static final EntityType<PrideFloatEntity> PRIDE_FLOAT = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(TolerantCraftMod.MOD_ID, "pride_float"),
        FabricEntityTypeBuilder.create(SpawnGroup.MISC, PrideFloatEntity::new)
            .dimensions(EntityDimensions.fixed(1.7f, 2.1f))
            .build()
    );

    public static final EntityType<SoyGolemEntity> SOY_GOLEM = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(TolerantCraftMod.MOD_ID, "soy_golem"),
        FabricEntityTypeBuilder.create(SpawnGroup.MISC, SoyGolemEntity::new)
            .dimensions(EntityDimensions.fixed(1.1f, 2.0f))
            .build()
    );

    public static void register() {
        FabricDefaultAttributeRegistry.register(ECO_ACTIVIST, EcoActivistEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HR_INSPECTOR, HrInspectorEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CANCEL_MOB, TwitterMobEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PRIDE_FLOAT, PrideFloatEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SOY_GOLEM, SoyGolemEntity.createAttributes());
    }
}
