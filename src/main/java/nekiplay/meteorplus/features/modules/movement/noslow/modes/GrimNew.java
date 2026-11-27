package nekiplay.meteorplus.features.modules.movement.noslow.modes;

import nekiplay.main.events.PlayerUseMultiplierEvent;
import nekiplay.meteorplus.features.modules.movement.noslow.NoSlowMode;
import nekiplay.meteorplus.features.modules.movement.noslow.NoSlowModes;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;

public class GrimNew extends NoSlowMode {
    private long lastPacketTime = 0;
    private boolean isSwitching = false;
    private int originalSlot = -1;

    public GrimNew() {
        super(NoSlowModes.Grim_New);
    }

    @Override
    public void onUse(PlayerUseMultiplierEvent event) {
        boolean using = mc.player.isUsingItem() && mc.player.getUsedItemHand() != null;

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

        long now = System.currentTimeMillis();
        // Используем задержку, чтобы Grim не флагал BadPackets за два пакета в одном тике
        if (now - lastPacketTime < (settings.grimNewDelay.get() * 50L)) return;

        InteractionHand hand = mc.player.getUsedItemHand();
        if (hand == null) return;

        if (hand == InteractionHand.MAIN_HAND) {
            // Фейковое использование оффхенда сбивает проверку использования главной руки
            network.send(new ServerboundUseItemPacket(InteractionHand.OFF_HAND, 0, 0, 0));
            lastPacketTime = now;
        } else {
            // Для оффхенда делаем свич слота туда-обратно
            if (!isSwitching) {
                isSwitching = true;
                originalSlot = mc.player.getInventory().getSelectedSlot();
                int next = (originalSlot + 1) % 9;
                network.send(new ServerboundSetCarriedItemPacket(next));
                mc.player.getInventory().selectedSlot = next; // ИСПРАВЛЕНО: selectedSlot вместо selected
                lastPacketTime = now;
            } else {
                if (originalSlot != -1) {
                    network.send(new ServerboundSetCarriedItemPacket(originalSlot));
                    mc.player.getInventory().selectedSlot = originalSlot; // ИСПРАВЛЕНО
                    isSwitching = false;
                    originalSlot = -1;
                }
            }
        }
    }

    @Override
    public void onDeactivate() {
        if (!settings.grimNewResetOnDisable.get()) return;

        // Принудительный сброс слота при выключении
        if (mc.player != null && mc.getConnection() != null) {
            if (isSwitching && originalSlot != -1) {
                mc.player.getInventory().selectedSlot = originalSlot; // ИСПРАВЛЕНО
                mc.getConnection().send(new ServerboundSetCarriedItemPacket(originalSlot));
            } else if (mc.player.isUsingItem()) {
                int slot = mc.player.getInventory().getSelectedSlot();
                mc.getConnection().send(new ServerboundSetCarriedItemPacket((slot + 1) % 9));
                mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
            }
        }
        isSwitching = false;
        originalSlot = -1;
    }
}
