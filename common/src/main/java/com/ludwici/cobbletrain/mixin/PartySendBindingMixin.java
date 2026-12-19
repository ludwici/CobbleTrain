package com.ludwici.cobbletrain.mixin;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.CobblemonNetwork;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.keybind.keybinds.PartySendBinding;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.net.messages.server.BattleChallengePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PartySendBinding.class, remap = false)
public abstract class PartySendBindingMixin {
    @Inject(method = "onRelease", at = @At("HEAD"), cancellable = true)
    private void cobbletrain$targetOwnPokemon(CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        PartySendBinding binding = (PartySendBinding) (Object) this;
        if (player == null || player.isSpectator() || minecraft.screen != null || CobblemonClient.INSTANCE.getBattle() != null || !binding.canAction()) {
            return;
        }
        var storage = CobblemonClient.INSTANCE.getStorage();
        int slot = storage.getSelectedSlot();
        if (slot < 0) {
            return;
        }
        var selected = storage.getMyParty().get(slot);
        if (selected == null || selected.getCurrentHealth() <= 0) {
            return;
        }

        double range = Cobblemon.config.getBattleWildMaxDistance();
        Vec3 start = player.getEyePosition();
        Vec3 delta = player.getLookAngle().scale(range);
        Vec3 end = start.add(delta);
        double blockDistance = player.pick(range, 1.0F, false).getLocation().distanceToSqr(start);
        var hit = ProjectileUtil.getEntityHitResult(player, start, end, player.getBoundingBox().expandTowards(delta).inflate(1.0), entity -> entity instanceof LivingEntity && entity.isPickable() && !entity.isSpectator(), Math.min(range * range, blockDistance));
        if (hit == null || !(hit.getEntity() instanceof PokemonEntity target) || !player.getUUID().equals(target.getOwnerUUID()) || selected.getUuid().equals(target.getPokemon().getUuid()) || target.getBattleId() != null || target.isBusy() || !target.isAlive()) {
            return;
        }

        CobblemonNetwork.INSTANCE.sendToServer(new BattleChallengePacket(target.getId(), selected.getUuid(), BattleFormat.Companion.getGEN_9_SINGLES()));
        binding.setWasDown(false);
        ci.cancel();
    }
}
