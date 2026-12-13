package com.szczerbal;

import java.util.Comparator;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.storage.LevelSummary;

public final class WorldPreloader {
    /** Ustaw false, żeby wyłączyć ładowanie świata przy starcie gry. */
    public static final boolean ENABLED = true;
    private static final int TIMEOUT_TICKS = 20 * 180; // 3 minuty

    private enum Phase { IDLE, LOADING, DONE }

    private static volatile Phase phase = Phase.IDLE;
    private static boolean started = false;
    private static int ticks = 0;
    private static boolean holdCover = false;
    private static float coverAlpha = 0.0F;
    private static long coverLastNs = 0L;

    private WorldPreloader() {}

    public static boolean isLoading() {
        return phase == Phase.LOADING;
    }

    /** Wołane raz, przy pierwszym ekranie tytułowym. */
    public static void onFirstTitleScreen() {
        if (!ENABLED || started) return;
        started = true;
        holdCover = true;
        coverAlpha = 1.0F;
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            System.out.println("[MEOW ] Preload start");
            phase = Phase.LOADING;
            ticks = 0;
            openLastWorld(mc, WorldPreloader::cancel, () -> {
                cancel();
                mc.setScreen(new TitleScreen());
            });
        });
    }

    public static void cancel() {
        phase = Phase.IDLE;
        holdCover = false;
    }

    /** Wołane co tick klienta. Gdy świat jest wczytany i ekran ładowania zniknął, zamraża świat. */
    public static void tick() {
        if (phase != Phase.LOADING) return;
        holdCover = false;
        Minecraft mc = Minecraft.getInstance();

        if (++ticks > TIMEOUT_TICKS) {
            System.err.println("[MEOW ] Preload timeout");
            cancel(); // świat dokończy ładowanie normalnie, gracz po prostu w nim wyląduje
            return;
        }

        if (mc.level != null && mc.player != null && mc.screen == null) {
            phase = Phase.DONE;
            PanoramaTracker.capturedYaw = mc.player.getYRot();
            BackgroundWorld.freeze();
            mc.setScreen(new TitleScreen());
            System.out.println("[MEOW ] Preload done, world frozen");
        }
    }

    /** Wspólne otwieranie ostatnio granego świata (używa tego też Quick Play). */
    public static void openLastWorld(Minecraft mc, Runnable onNothingToOpen, Runnable onFail) {
        try {
            mc.getLevelSource()
                    .loadLevelSummaries(mc.getLevelSource().findLevelCandidates())
                    .thenAccept(levels -> mc.execute(() -> {
                        Optional<LevelSummary> last = levels.stream()
                                .filter(s -> !s.isDisabled())
                                .max(Comparator.comparingLong(LevelSummary::getLastPlayed));
                        if (last.isEmpty()) {
                            onNothingToOpen.run();
                            return;
                        }
                        mc.createWorldOpenFlows().openWorld(last.get().getLevelId(), onFail);
                    }))
                    .exceptionally(e -> {
                        System.err.println("[MEOW ] OpenLastWorldError: " + e.getMessage());
                        mc.execute(onNothingToOpen);
                        return null;
                    });
        } catch (Exception e) {
            System.err.println("[MEOW ] OpenLastWorldError: " + e.getMessage());
            onNothingToOpen.run();
        }
    }

    public static float updateCover() {
        long now = System.nanoTime();
        if (holdCover) {
            coverAlpha = 1.0F;
        } else if (coverAlpha > 0.0F) {
            float dt = Math.min((now - coverLastNs) / 1.0e9F, 0.1F);
            coverAlpha = Math.max(0.0F, coverAlpha - dt * 0.8F); // zanika około 1,2 s
        }
        coverLastNs = now;
        return coverAlpha;
    }
}