package com.startraveler.verdant.data.definitions;

import com.startraveler.verdant.block.custom.BombFlowerCropBlock;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureSlot;

public class VerdantModelTemplates {

    public static final ModelTemplate OVERLAID_CROSS = ModelTemplates.create(
            "verdant:overlaid_cross",
            TextureSlot.CROSS,
            VerdantTextureSlot.OVERLAY
    );
    public static final ModelTemplate OVERLAID_TINTED_CROSS = ModelTemplates.create(
            "verdant:overlaid_tinted_cross",
            TextureSlot.CROSS,
            VerdantTextureSlot.OVERLAY
    );
    public static final ModelTemplate OVERLAID_CROSS_EMISSIVE = ModelTemplates.create(
            "verdant:overlaid_cross_emissive",
            TextureSlot.CROSS,
            TextureSlot.CROSS_EMISSIVE,
            VerdantTextureSlot.OVERLAY
    );
    public static final ModelTemplate OVERLAID_FLOWER_POT_CROSS = ModelTemplates.create(
            "verdant:flower_pot_overlaid_cross",
            TextureSlot.PLANT,
            VerdantTextureSlot.OVERLAY
    );
    public static final ModelTemplate OVERLAID_TINTED_FLOWER_POT_CROSS = ModelTemplates.create(
            "verdant:tinted_flower_pot_overlaid_cross",
            TextureSlot.PLANT,
            VerdantTextureSlot.OVERLAY
    );
    public static final ModelTemplate OVERLAID_FLOWER_POT_CROSS_EMISSIVE = ModelTemplates.create(
            "verdant:flower_pot_overlaid_cross_emissive",
            TextureSlot.PLANT,
            TextureSlot.CROSS_EMISSIVE,
            VerdantTextureSlot.OVERLAY
    );

    public static final ModelTemplate WALL_SKULL = ModelTemplates.create(
            "verdant:wall_skull",
            TextureSlot.NORTH,
            TextureSlot.SOUTH,
            TextureSlot.EAST,
            TextureSlot.WEST,
            TextureSlot.UP,
            TextureSlot.DOWN
    );

    public static final ModelTemplate SKULL_ROT0 = ModelTemplates.create(
            "verdant:skull_rot0",
            TextureSlot.NORTH,
            TextureSlot.SOUTH,
            TextureSlot.EAST,
            TextureSlot.WEST,
            TextureSlot.UP,
            TextureSlot.DOWN
    );

    public static final ModelTemplate SKULL_ROT1 = ModelTemplates.create(
            "verdant:skull_rot1",
            TextureSlot.NORTH,
            TextureSlot.SOUTH,
            TextureSlot.EAST,
            TextureSlot.WEST,
            TextureSlot.UP,
            TextureSlot.DOWN
    );

    public static final ModelTemplate SKULL_ROT2 = ModelTemplates.create(
            "verdant:skull_rot2",
            TextureSlot.NORTH,
            TextureSlot.SOUTH,
            TextureSlot.EAST,
            TextureSlot.WEST,
            TextureSlot.UP,
            TextureSlot.DOWN
    );

    public static final ModelTemplate SKULL_ROT3 = ModelTemplates.create(
            "verdant:skull_rot3",
            TextureSlot.NORTH,
            TextureSlot.SOUTH,
            TextureSlot.EAST,
            TextureSlot.WEST,
            TextureSlot.UP,
            TextureSlot.DOWN
    );

    public static final ModelTemplate FISH_TRAP = ModelTemplates.create(
            "verdant:fish_trap_base",
            TextureSlot.PARTICLE,
            TextureSlot.SIDE,
            TextureSlot.FRONT,
            TextureSlot.TOP,
            VerdantTextureSlot.INSET_HIGH,
            VerdantTextureSlot.INSET_LOW
    );

    public static final ModelTemplate ASTERISK = ModelTemplates.create(
            "verdant:asterisk",
            TextureSlot.CROSS,
            VerdantTextureSlot.PLUS
    );

    public static final ModelTemplate HUGE_ASTERISK = ModelTemplates.create(
            "verdant:huge_asterisk",
            TextureSlot.CROSS,
            VerdantTextureSlot.PLUS
    );

    public static final ModelTemplate DOUBLE_SIDED_CUBE_COLUMN = ModelTemplates.create(
            "verdant:double_sided_cube_column",
            TextureSlot.END,
            TextureSlot.SIDE
    );

    public static final ModelTemplate TRAP_STAGE0 = ModelTemplates.create(
            "verdant:trap_stage0",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES
    );
    public static final ModelTemplate TRAP_HIDDEN_STAGE0 = ModelTemplates.create(
            "verdant:trap_hidden_stage0",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES
    );
    public static final ModelTemplate TRAP_STAGE1 = ModelTemplates.create(
            "verdant:trap_stage1",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES
    );
    public static final ModelTemplate TRAP_STAGE2 = ModelTemplates.create(
            "verdant:trap_stage2",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES
    );
    public static final ModelTemplate TRAP_STAGE3 = ModelTemplates.create(
            "verdant:trap_stage3",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES
    );

    public static final ModelTemplate TINTED_TRAP_STAGE0 = ModelTemplates.create(
            "verdant:trap_tinted_stage0",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES,
            VerdantTextureSlot.TINTED_BASE,
            VerdantTextureSlot.TINTED_BAR,
            VerdantTextureSlot.TINTED_SPIKES
    );
    public static final ModelTemplate TINTED_TRAP_HIDDEN_STAGE0 = ModelTemplates.create(
            "verdant:trap_tinted_hidden_stage0",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES,
            VerdantTextureSlot.TINTED_BASE,
            VerdantTextureSlot.TINTED_BAR,
            VerdantTextureSlot.TINTED_SPIKES
    );
    public static final ModelTemplate TINTED_TRAP_STAGE1 = ModelTemplates.create(
            "verdant:trap_tinted_stage1",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES,
            VerdantTextureSlot.TINTED_BASE,
            VerdantTextureSlot.TINTED_BAR,
            VerdantTextureSlot.TINTED_SPIKES
    );
    public static final ModelTemplate TINTED_TRAP_STAGE2 = ModelTemplates.create(
            "verdant:trap_tinted_stage2",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES,
            VerdantTextureSlot.TINTED_BASE,
            VerdantTextureSlot.TINTED_BAR,
            VerdantTextureSlot.TINTED_SPIKES
    );
    public static final ModelTemplate TINTED_TRAP_STAGE3 = ModelTemplates.create(
            "verdant:trap_tinted_stage3",
            VerdantTextureSlot.PARTICLE_BASE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.BAR,
            VerdantTextureSlot.SPIKES,
            VerdantTextureSlot.TINTED_BASE,
            VerdantTextureSlot.TINTED_BAR,
            VerdantTextureSlot.TINTED_SPIKES
    );

    public static final ModelTemplate OVERLAID_CUBE = ModelTemplates.create(
            "verdant:overlaid_cube",
            TextureSlot.PARTICLE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.OVERLAY
    );


    public static final ModelTemplate GRASS_BLOCK = ModelTemplates.create(
            "verdant:grass_block",
            TextureSlot.PARTICLE,
            VerdantTextureSlot.BASE,
            TextureSlot.TOP,
            TextureSlot.SIDE
    );

    public static final ModelTemplate TOP_OVERLAID_CUBE = ModelTemplates.create(
            "verdant:top_overlaid_cube",
            TextureSlot.PARTICLE,
            VerdantTextureSlot.BASE,
            VerdantTextureSlot.OVERLAY,
            TextureSlot.TOP,
            TextureSlot.SIDE
    );
    public static final ModelTemplate FRUITING_LEAVES = ModelTemplates.create(
            "verdant:fruiting_leaves",
            TextureSlot.PARTICLE,
            TextureSlot.ALL,
            VerdantTextureSlot.OVERLAY
    );

    public static ModelTemplate bombFlower(Integer age) {
        return age < BombFlowerCropBlock.MAX_AGE ? ModelTemplates.create(
                "verdant:bomb_flower_stage" + age,
                TextureSlot.PARTICLE,
                VerdantTextureSlot.BASE,
                VerdantTextureSlot.FLOWER
        ) : ModelTemplates.create(
                "verdant:bomb_flower_stage" + age,
                TextureSlot.PARTICLE,
                VerdantTextureSlot.BASE,
                VerdantTextureSlot.FLOWER,
                TextureSlot.SIDE
        );
    }

    public static ModelTemplate bombPile(Integer bombs) {
        return ModelTemplates.create(
                "verdant:bomb_pile_stack" + bombs,
                TextureSlot.PARTICLE,
                VerdantTextureSlot.FLOWER,
                TextureSlot.SIDE
        );
    }
}
