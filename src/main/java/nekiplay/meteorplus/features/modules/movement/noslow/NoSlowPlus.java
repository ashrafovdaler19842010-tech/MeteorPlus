package nekiplay.meteorplus.features.modules.movement.noslow;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import nekiplay.main.events.PlayerUseMultiplierEvent;
import nekiplay.meteorplus.features.modules.movement.noslow.modes.*;

public class NoSlowPlus extends Module {
    public NoSlowPlus() {
        super(Categories.Movement, "no-slow+", "Remove or increase slowness.");
    }

    public SettingGroup defaultGroup = settings.getDefaultGroup();
    private NoSlowMode currentMode;

    public final Setting<NoSlowModes> mode = defaultGroup.add(new EnumSetting.Builder<NoSlowModes>()
            .name("mode")
            .description("The method of applying no slow.")
            .defaultValue(NoSlowModes.Vanilla)
            .onModuleActivated(modeSetting -> onModeChanged(modeSetting.get()))
            .onChanged(this::onModeChanged)
            .build());

    public SettingGroup usingItemGroup = settings.createGroup("Using item");
    public SettingGroup sneakGroup = settings.createGroup("Sneak");
    public SettingGroup otherGroup = settings.createGroup("Other");
    public SettingGroup grimNewGroup = settings.createGroup("Grim New");

    public final Setting<Double> usingForward = usingItemGroup.add(new DoubleSetting.Builder()
            .name("forward-multiplier").defaultValue(1).min(0.2).sliderRange(0.2, 1).visible(() -> mode.get() != NoSlowModes.Matrix).build());
    public final Setting<Double> usingSideways = usingItemGroup.add(new DoubleSetting.Builder()
            .name("sideways-multiplier").defaultValue(1).min(0.2).sliderRange(0.2, 1).visible(() -> mode.get() != NoSlowModes.Matrix).build());
    public final Setting<Double> sneakForward = sneakGroup.add(new DoubleSetting.Builder()
            .name("forward-multiplier").defaultValue(1).min(0.2).sliderRange(0.2, 1).visible(() -> mode.get() != NoSlowModes.Matrix).build());
    public final Setting<Double> sneakSideways = sneakGroup.add(new DoubleSetting.Builder()
            .name("sideways-multiplier").defaultValue(1).min(0.2).sliderRange(0.2, 1).visible(() -> mode.get() != NoSlowModes.Matrix).build());
    public final Setting<Double> otherForward = otherGroup.add(new DoubleSetting.Builder()
            .name("forward-multiplier").defaultValue(1).min(0.2).sliderRange(0.2, 1).visible(() -> mode.get() != NoSlowModes.Matrix).build());
    public final Setting<Double> otherSideways = otherGroup.add(new DoubleSetting.Builder()
            .name("sideways-multiplier").defaultValue(1).min(0.2).sliderRange(0.2, 1).visible(() -> mode.get() != NoSlowModes.Matrix).build());

    // ДОБАВЛЕНЫ НУЖНЫЕ НАСТРОЙКИ ДЛЯ GRIM NEW
    public final Setting<Boolean> grimNewPackets = grimNewGroup.add(new BoolSetting.Builder()
            .name("grim-new-packets").description("Отправлять пакеты для обхода Grim.").defaultValue(true).visible(() -> mode.get() == NoSlowModes.Grim_New).build());
    public final Setting<Integer> grimNewDelay = grimNewGroup.add(new IntSetting.Builder()
            .name("packet-delay").description("Задержка между пакетами (в тиках). 1 = безопасно.").defaultValue(1).min(1).sliderMax(3).visible(() -> mode.get() == NoSlowModes.Grim_New).build());
    public final Setting<Boolean> grimNewResetOnDisable = grimNewGroup.add(new BoolSetting.Builder()
            .name("reset-on-disable").description("Сброс слота при выключении модуля.").defaultValue(true).visible(() -> mode.get() == NoSlowModes.Grim_New).build());

    private void onModeChanged(NoSlowModes mode) {
        if (currentMode != null) currentMode.onDeactivate();
        switch (mode) {
            case Vanilla -> currentMode = new Vanilla();
            case NCP_Strict -> currentMode = new NCPStrict();
            case Grim_1dot8 -> currentMode = new Grim();
            case Grim_New -> currentMode = new GrimNew();
            case Matrix -> currentMode = new Matrix();
        }
    }

    @EventHandler
    private void onUse(PlayerUseMultiplierEvent event) {
        if (currentMode != null) currentMode.onUse(event);
    }

    @EventHandler
    private void onTickEventPre(TickEvent.Pre event) {
        if (currentMode != null) currentMode.onTickEventPre(event);
    }

    @Override
    public void onActivate() {
        if (currentMode != null) currentMode.onActivate();
    }

    @Override
    public void onDeactivate() {
        if (currentMode != null) currentMode.onDeactivate();
    }
}
