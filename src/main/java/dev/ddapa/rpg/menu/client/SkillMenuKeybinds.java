package dev.ddapa.rpg.menu.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;
import dev.ddapa.rpg.menu.RpgMenuMod;

@Mod.EventBusSubscriber(modid = RpgMenuMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class SkillMenuKeybinds {
    private static KeyMapping openMenu;

    @SubscribeEvent
    public static void register(FMLClientSetupEvent event) {
        event.enqueueWork(() -> openMenu = new KeyMapping(
            "key.rpg_menu.skills", GLFW.GLFW_KEY_K, "key.categories.rpg_menu"
        ));
        event.enqueueWork(() -> ClientRegistry.registerKeyBinding(openMenu));
    }

    @Mod.EventBusSubscriber(modid = RpgMenuMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class InputHandler {
        @SubscribeEvent
        public static void onKeyInput(InputEvent.KeyInputEvent event) {
            if (openMenu != null && openMenu.consumeClick()) {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.screen == null) minecraft.setScreen(new SkillMenuScreen());
            }
        }
    }

    private SkillMenuKeybinds() {}
}
