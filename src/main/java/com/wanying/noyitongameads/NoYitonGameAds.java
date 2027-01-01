package com.wanying.noyitongameads;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * NoYitonGameAds — author WanYing, Apache-2.0.
 * Neutralises the "ytongame_hostingmenu" advertising mod:
 *  - the ad jar is removed from the mods folder as early as possible (see {@link NoyitonMixinPlugin}),
 *  - every Mixin callback of the ad mod is cancelled before it touches a vanilla screen (see mixin package),
 *  - its only network request never leaves the machine,
 *  - the config file it writes into ./config is deleted every time Forge (re)loads it.
 */
@Mod(NoYitonGameAds.MODID)
@Mod.EventBusSubscriber(modid = NoYitonGameAds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NoYitonGameAds {
    public static final String MODID = "noyitongameads";
    public static final String AD_MODID = "ytongame_hostingmenu";
    /** Package prefix of the ad mod; used to recognise its objects without a compile dependency. */
    public static final String AD_PACKAGE = "moe.ytonidc.ytongame_hostingmenu";
    private static final Logger LOGGER = LoggerFactory.getLogger("NoYitonGameAds");

    public NoYitonGameAds() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(NoYitonGameAds::onConfigEvent);
        AdJarRemover.cleanUp();
        LOGGER.info("[NoYitonGameAds] active: YtonGame hosting-menu ads are suppressed");
    }

    /** Forge fires this for every mod's config. Once the ad mod's TOML has been (re)loaded, remove it again. */
    @SubscribeEvent
    public static void onConfigEvent(final ModConfigEvent event) {
        if (AD_MODID.equals(event.getConfig().getModId())) {
            deleteAdFiles();
        }
    }

    /** Everything the ad mod persists lives in ./config/ytongame_hostingmenu-*.toml. */
    static void deleteAdFiles() {
        Path dir = FMLPaths.CONFIGDIR.get();
        try (var stream = Files.list(dir)) {
            stream.filter(p -> p.getFileName().toString().startsWith(AD_MODID + "-") && p.toString().endsWith(".toml"))
                    .forEach(NoYitonGameAds::deleteQuietly);
        } catch (IOException e) {
            LOGGER.warn("[NoYitonGameAds] could not scan config directory {}", dir, e);
        }
    }

    static void deleteQuietly(Path p) {
        try {
            if (Files.deleteIfExists(p)) {
                LOGGER.info("[NoYitonGameAds] removed {}", p);
            }
        } catch (IOException e) {
            LOGGER.warn("[NoYitonGameAds] could not remove {}: {}", p, e.getMessage());
        }
    }
}
