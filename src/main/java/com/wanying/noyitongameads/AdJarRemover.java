package com.wanying.noyitongameads;

import net.minecraftforge.fml.loading.FMLPaths;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;

/** Locates the ad mod's jar(s) in the mods folder and tries to get rid of them. */
final class AdJarRemover {
    private AdJarRemover() {}

    /** @return every regular file in the mods folder that is an ad-mod jar */
    static List<Path> findAdJars(Path modsDir) {
        List<Path> found = new ArrayList<>();
        if (!Files.isDirectory(modsDir)) {
            return found;
        }
        try (var stream = Files.list(modsDir)) {
            stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".jar")).forEach(jar -> {
                if (isAdJar(jar)) {
                    found.add(jar);
                }
            });
        } catch (IOException ignored) {
        }
        return found;
    }

    private static boolean isAdJar(Path jar) {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            return zip.getEntry(NoYitonGameAds.AD_MODID + ".mixins.json") != null
                    || zip.getEntry("moe/ytonidc/ytongame_hostingmenu/Ytongame_hostingmenu.class") != null;
        } catch (IOException e) {
            return false;
        }
    }

    /** Try to delete each ad jar; Windows may hold the file open, in which case it is retried on JVM exit. */
    static void remove(List<Path> jars) {
        for (Path jar : jars) {
            if (tryDelete(jar)) {
                continue;
            }
            Path quarantined = jar.resolveSibling(jar.getFileName() + ".noyitongameads-disabled");
            try {
                Files.move(jar, quarantined, StandardCopyOption.REPLACE_EXISTING);
                AdJarRemover.log("quarantined " + jar + " -> " + quarantined);
            } catch (IOException e) {
                AdJarRemover.log("ad jar is locked by the running game, will delete on exit: " + jar);
            }
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                for (int i = 0; i < 10 && Files.exists(jar) && !tryDelete(jar); i++) {
                    try { Thread.sleep(200); } catch (InterruptedException ignored) { return; }
                }
                try { Files.deleteIfExists(quarantined); } catch (IOException ignored) {}
            }));
        }
    }

    private static boolean tryDelete(Path jar) {
        try {
            return Files.deleteIfExists(jar);
        } catch (IOException e) {
            return false;
        }
    }

    static void cleanUp() {
        remove(findAdJars(FMLPaths.MODSDIR.get()));
    }

    static void log(String msg) {
        org.slf4j.LoggerFactory.getLogger("NoYitonGameAds").info("[NoYitonGameAds] {}", msg);
    }
}
