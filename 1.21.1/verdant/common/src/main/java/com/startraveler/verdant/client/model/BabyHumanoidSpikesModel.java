package com.startraveler.verdant.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;

import java.util.Set;

public class BabyHumanoidSpikesModel {
    public static ArmorModelSet<MeshDefinition> createArmorMeshSet(CubeDeformation innerDeformation, CubeDeformation outerDeformation) {
        MeshDefinition head = createMesh(outerDeformation);
        head.getRoot().retainPartsAndChildren(Set.of("head"));
        MeshDefinition chest = createMesh(outerDeformation);
        chest.getRoot().retainPartsAndChildren(Set.of("left_arm", "right_arm"));
        MeshDefinition legs = createMesh(innerDeformation);
        legs.getRoot().retainExactParts(Set.of("left_leg_spikes", "right_leg_spikes"));
        MeshDefinition feet = createMesh(outerDeformation);
        feet.getRoot().retainExactParts(Set.of("left_foot", "right_foot"));
        return new ArmorModelSet<>(head, chest, legs, feet);
    }

    private static MeshDefinition createMesh(CubeDeformation deformation) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 15, 0));
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild(
                "crest",
                CubeListBuilder.create().texOffs(0, 0).addBox(
                        0, -13 - 2 * deformation.growY, -4.5F, 0, 6, 8,
                        deformation.extend(-deformation.growX, 0, 0)
                ),
                PartPose.ZERO
        );

        PartDefinition halo = head.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offset(0, -6 - deformation.growY, 0));
        addHaloPair(halo, "front", 0, -4.5F - deformation.growZ, (float) Math.PI, deformation, 9, 0);
        addHaloPair(halo, "back", 0, 3.5F + deformation.growZ, 0, deformation, 9, 0);
        CubeDeformation sideDeformation = new CubeDeformation(deformation.growZ, deformation.growY, deformation.growX);
        addHaloPair(halo, "right", -4.5F - deformation.growX, -0.5F, -(float) Math.PI / 2, sideDeformation, 8, 40);
        addHaloPair(halo, "left", 4.5F + deformation.growX, -0.5F, (float) Math.PI / 2, sideDeformation, 8, 40);

        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 18, 0));

        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-3.5F, 15.5F, 0));
        rightArm.addOrReplaceChild(
                "right_arm_spikes",
                CubeListBuilder.create().mirror().texOffs(36, 0).addBox(
                        -4 - 2 * deformation.growX, 0, 0, 3, 5, 0,
                        deformation.extend(0, 0, -deformation.growZ)
                ),
                PartPose.ZERO
        );
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(3.5F, 15.5F, 0));
        leftArm.addOrReplaceChild(
                "left_arm_spikes",
                CubeListBuilder.create().texOffs(36, 0).addBox(
                        1 + 2 * deformation.growX, 0, 0, 3, 5, 0,
                        deformation.extend(0, 0, -deformation.growZ)
                ),
                PartPose.ZERO
        );

        float legGrowX = deformation.growX - 0.1F;
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.5F, 20, 0.5F));
        rightLeg.addOrReplaceChild(
                "right_leg_spikes",
                CubeListBuilder.create().mirror().texOffs(44, 0).addBox(
                        -4 - 2 * legGrowX, -0.2F, 0, 3, 4, 0,
                        deformation.extend(-0.1F, -0.1F, -deformation.growZ)
                ),
                PartPose.ZERO
        );
        rightLeg.addOrReplaceChild(
                "left_foot",
                CubeListBuilder.create().mirror().texOffs(52, 0).addBox(
                        -3 - 2 * deformation.growX, 2.9F, 0, 2, 1, 0,
                        deformation.extend(0, 0, -deformation.growZ)
                ),
                PartPose.ZERO
        );
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.5F, 20, 0.5F));
        leftLeg.addOrReplaceChild(
                "left_leg_spikes",
                CubeListBuilder.create().texOffs(44, 0).addBox(
                        1 + 2 * legGrowX, -0.2F, 0, 3, 4, 0,
                        deformation.extend(-0.1F, -0.1F, -deformation.growZ)
                ),
                PartPose.ZERO
        );
        leftLeg.addOrReplaceChild(
                "right_foot",
                CubeListBuilder.create().texOffs(52, 0).addBox(
                        1 + 2 * deformation.growX, 2.9F, 0, 2, 1, 0,
                        deformation.extend(0, 0, -deformation.growZ)
                ),
                PartPose.ZERO
        );
        return mesh;
    }

    private static void addHaloPair(PartDefinition halo, String name, float x, float z, float rotation, CubeDeformation deformation, int width, int textureX) {
        PartDefinition side = halo.addOrReplaceChild(
                name,
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(x, 0, z, 0, rotation, 0)
        );
        side.addOrReplaceChild(
                name + "_up",
                CubeListBuilder.create().texOffs(textureX, 16).addBox(
                        -width / 2F, 0, deformation.growZ / 2, width, 0, 3,
                        deformation.extend(0, -deformation.growY, -deformation.growZ / 2)
                ),
                PartPose.offsetAndRotation(0, 0, 0, (float) Math.PI / 8, 0, 0)
        );
        side.addOrReplaceChild(
                name + "_down",
                CubeListBuilder.create().texOffs(textureX, 24).addBox(
                        -width / 2F, 0, deformation.growZ / 2, width, 0, 3,
                        deformation.extend(0, -deformation.growY, -deformation.growZ / 2)
                ),
                PartPose.offsetAndRotation(0, 0, 0, -(float) Math.PI / 8, 0, 0)
        );
    }
}
