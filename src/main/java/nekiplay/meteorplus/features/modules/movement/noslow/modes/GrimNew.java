package nekiplay.meteorplus.features.modules.movement.noslow.modes;

import nekiplay.main.events.PlayerUseMultiplierEvent;
import nekiplay.meteorplus.features.modules.movement.noslow.NoSlowMode;
import nekiplay.meteorplus.features.modules.movement.noslow.NoSlowModes;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;

public class GrimNew extends NoSlowMode {
    public GrimNew() {
        super(NoSlowModes.Grim_New);
    }

    @Override
    public void onUse(PlayerUseMultiplierEvent event) {
        boolean using = mc.player.isUsingItem()
                && mc.player.getUsedItemHand() != null;

        if (using) {
            event.setForward(settings.usingForward.get().floatValue());
            event.setSideways(settings.usingSideways.get().floatValue());

            if (settings.grimNewPackets.get()) {
                sendGrimPackets();
            }
        } else if (mc.player.isShiftKeyDown()) {
            event.setForward(settings.sneakForward.get().floatValue());
            event.setSideways(settings.sneakSideways.get().floatValue());
        } else {
            event.setForward(settings.otherForward.get().floatValue());
            event.setSideways(settings.otherSideways.get().floatValue());
        }
    }

    private void sendGrimPackets() {
        ClientPacketListener network = mc.getConnection();
        if (network == null) return;

        InteractionHand hand = mc.player.getUsedItemHand();
        if (hand == null) return;

        if (hand == InteractionHand.MAIN_HAND) {
            network.send(new ServerboundUseItemPacket(InteractionHand.OFF_HAND, 0, 0, 0));
        } else {
            flipSlot(network);
        }
    }

    private void flipSlot(ClientPacketListener network) {
        int slot = mc.player.getInventory().getSelectedSlot();
        int next = (slot + 1) % 9;
        network.send(new ServerboundSetCarriedItemPacket(next));
        network.send(new ServerboundSetCarriedItemPacket(slot));
    }

    @Override
    public void onDeactivate() {
        if (!settings.grimNewResetOnDisable.get()) return;
        if (mc.player == null) return;

        ClientPacketListener network = mc.getConnection();
        if (network == null) return;

        if (mc.player.isUsingItem() || mc.player.getUsedItemHand() != null) {
            flipSlot(network);
        }
    }
}
