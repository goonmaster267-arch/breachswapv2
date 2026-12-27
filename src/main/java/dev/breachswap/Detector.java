package dev.breachswap;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

/** All calls happen on the client thread. */
public final class Detector {
    private static ItemStack lastItem = ItemStack.EMPTY;
    private static int lastSlot = -1;
    private static Object lastPlayer;
    /** Target entity id -> expiry time in ms. */
    private static final Map<Integer, Long> pending = new HashMap<>();

    static void endTick(Minecraft client) {
        if (client.player != lastPlayer) {
            pending.clear();
            lastPlayer = client.player;
        }
        if (client.player == null) {
            lastSlot = -1;
            lastItem = ItemStack.EMPTY;
            return;
        }
        lastSlot = client.player.getInventory().getSelectedSlot();
        lastItem = client.player.getMainHandItem().copy();
    }

    public static void onAttack(Player attacker, Entity target) {
        Minecraft client = Minecraft.getInstance();
        if (attacker != client.player || !(target instanceof Player)) return;
        boolean swapped = lastSlot >= 0 && attacker.getInventory().getSelectedSlot() != lastSlot;
        boolean fromWeapon = lastItem.is(ItemTags.SWORDS) || lastItem.is(ItemTags.AXES);
        ItemStack held = attacker.getMainHandItem();
        boolean breachMace = held.is(Items.MACE) && held.getEnchantments().keySet().stream()
                .anyMatch(e -> e.is(Enchantments.BREACH));
        // Read before the next tick, so this is still the old weapon's cooldown.
        boolean charged = attacker.getAttackStrengthScale(0.5f) >= Config.get().requiredCharge / 100f;
        if (!swapped || !fromWeapon || !breachMace || !charged) return;

        if (Config.get().instant) {
            Hud.show();
            return;
        }

        PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
        long ping = info == null ? 0 : info.getLatency();
        pending.put(target.getId(), System.currentTimeMillis() + Math.min(3000, 500 + 2 * ping));
    }

    public static void onDamage(ClientboundDamageEventPacket packet) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        int me = client.player.getId();
        if (packet.sourceCauseId() != me || packet.sourceDirectId() != me) return;
        if (!packet.sourceType().is(DamageTypes.PLAYER_ATTACK) && !packet.sourceType().is(DamageTypes.MACE_SMASH)) return;
        Long expiry = pending.remove(packet.entityId());
        if (expiry != null && System.currentTimeMillis() <= expiry) Hud.show();
    }
}
