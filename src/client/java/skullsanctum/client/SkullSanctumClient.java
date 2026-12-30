package skullsanctum.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.particle.BubblePopParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import skullsanctum.Config;
import skullsanctum.SkullSanctum;
import skullsanctum.client.render.HeadAtlasRenderer;
import skullsanctum.client.render.PortableAtlasRenderer;
import skullsanctum.client.screen.AltarScreen;
import skullsanctum.client.screen.HeadBrowserScreen;
import skullsanctum.client.screen.TankScreen;
import skullsanctum.shop.ShopNetwork;

public final class SkullSanctumClient implements ClientModInitializer {
    private static final WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> SCREENS =
            (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
    private static final WritableRegistry<BlockEntityRendererProvider<?, ?>> RENDERERS =
            (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;

    @Override
    public void onInitializeClient() {
        MenuScreens.register(SCREENS, SkullSanctum.ALTAR_MENU, AltarScreen::new);
        MenuScreens.register(SCREENS, SkullSanctum.TANK_MENU, TankScreen::new);
        BlockEntityRenderers.register(RENDERERS, SkullSanctum.ATLAS_BLOCK_ENTITY, HeadAtlasRenderer::new);
        BlockEntityRenderers.register(RENDERERS, SkullSanctum.PORTABLE_BLOCK_ENTITY, PortableAtlasRenderer::new);
        ParticleProviderRegistry.getInstance().register(SkullSanctum.SOUL_FLAME, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(SkullSanctum.SOUL_BUBBLE, BubblePopParticle.Provider::new);
        ClientPlayNetworking.registerGlobalReceiver(ShopNetwork.Settings.TYPE,
                (payload, context) -> Config.setShown(payload.tankCapacity(), payload.playerHeadPrice()));
        ClientPlayNetworking.registerGlobalReceiver(ShopNetwork.Open.TYPE,
                (payload, context) -> context.client().gui.setScreen(new HeadBrowserScreen(payload)));
        ClientPlayNetworking.registerGlobalReceiver(ShopNetwork.Page.TYPE, (payload, context) -> {
            if (context.client().gui.screen() instanceof HeadBrowserScreen browser) browser.accept(payload);
        });
        ClientPlayNetworking.registerGlobalReceiver(ShopNetwork.Result.TYPE, (payload, context) -> {
            if (context.client().gui.screen() instanceof HeadBrowserScreen browser) browser.result(payload);
        });
        DevClientHooks.init();
    }
}
