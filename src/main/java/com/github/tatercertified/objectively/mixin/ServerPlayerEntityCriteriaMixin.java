package com.github.tatercertified.objectively.mixin;

import com.github.tatercertified.objectively.Objectively;
import com.github.tatercertified.objectively.Objectives;
import com.mojang.authlib.GameProfile;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityCriteriaMixin extends Player {
    @Shadow protected abstract void updateScoreForCriteria(ObjectiveCriteria criteria, int value);

    @Shadow private float lastRecordedHealthAndAbsorption;

    @Shadow private int lastRecordedFoodLevel;

    @Shadow private int lastRecordedAirLevel;

    @Shadow private int lastRecordedArmor;

    @Shadow private int lastRecordedExperience;

    @Shadow private int lastRecordedLevel;

    @Shadow private int lastSentExp;

    @Shadow public ServerGamePacketListenerImpl connection;

    @Shadow
    public abstract ServerLevel level();

    public ServerPlayerEntityCriteriaMixin(Level world, GameProfile gameProfile) {
        super(world, gameProfile);
    }

    @Inject(method = "doTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getHealth()F", ordinal = 3), cancellable = true)
    private void objectively$reduceScoreboardUpdateFrequency(CallbackInfo ci) {
        // This one shouldn't be reduced
        if (this.totalExperience != this.lastSentExp) {
            this.lastSentExp = this.totalExperience;
            this.connection.send(new ClientboundSetExperiencePacket(this.experienceProgress, this.totalExperience, this.experienceLevel));
        }
        if (this.tickCount % this.level().getGameRules().get(Objectively.SCOREBOARD_QUERY_FREQ) == 0) {
            // These are the vanilla ones
            if (this.getHealth() + this.getAbsorptionAmount() != this.lastRecordedHealthAndAbsorption) {
                this.lastRecordedHealthAndAbsorption = this.getHealth() + this.getAbsorptionAmount();
                this.updateScoreForCriteria(ObjectiveCriteria.HEALTH, Mth.ceil(this.lastRecordedHealthAndAbsorption));
            }

            if (this.foodData.getFoodLevel() != this.lastRecordedFoodLevel) {
                this.lastRecordedFoodLevel = this.foodData.getFoodLevel();
                this.updateScoreForCriteria(ObjectiveCriteria.FOOD, Mth.ceil((float)this.lastRecordedFoodLevel));
            }

            if (this.getAirSupply() != this.lastRecordedAirLevel) {
                this.lastRecordedAirLevel = this.getAirSupply();
                this.updateScoreForCriteria(ObjectiveCriteria.AIR, Mth.ceil((float)this.lastRecordedAirLevel));
            }

            if (this.getArmorValue() != this.lastRecordedArmor) {
                this.lastRecordedArmor = this.getArmorValue();
                this.updateScoreForCriteria(ObjectiveCriteria.ARMOR, Mth.ceil((float)this.lastRecordedArmor));
            }

            if (this.totalExperience != this.lastRecordedExperience) {
                this.lastRecordedExperience = this.totalExperience;
                this.updateScoreForCriteria(ObjectiveCriteria.EXPERIENCE, Mth.ceil((float)this.lastRecordedExperience));
            }

            if (this.experienceLevel != this.lastRecordedLevel) {
                this.lastRecordedLevel = this.experienceLevel;
                this.updateScoreForCriteria(ObjectiveCriteria.LEVEL, Mth.ceil((float)this.lastRecordedLevel));
            }

            CriteriaTriggers.LOCATION.trigger((ServerPlayer)(Object)this);

            // Objectively Objectives
            this.updateScoreForCriteria(Objectives.MAX_HEALTH, Mth.ceil(this.getAttributeBaseValue(Attributes.MAX_HEALTH)));
            ci.cancel();
        }
    }
}
