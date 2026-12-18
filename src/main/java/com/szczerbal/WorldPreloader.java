package com.szczerbal;

import java.util.Comparator;
import java.util.Optional;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;

public final class WorldPreloader {
    /** Czekaj na chunki zgodnie z ustawieniem zasięgu renderowania przed zamrożeniem. */
    public static final boolean CHUNK_WARMUP = true;

    private static final int LOAD_TIMEOUT_TICKS = 20 * 180;
    private static final int WARMUP_MIN_TICKS = 20 * 2;
    private static final int WARMUP_MAX_TICKS = 20 * 12;
    private static final int WARMUP_STABLE_TICKS = 20 * 2;
    private static final double CHUNK_FRACTION = 0.85;

    private enum Phase { IDLE, LOADING, WARMING, DONE }

    private static volatile Phase phase = Phase.IDLE;
    private static boolean started = false;
    private static int ticks = 0;

    private static int warmTicks = 0;
    private static int stableTicks = 0;
    private static int lastLoaded = -1;
    private static float startHealth = 0.0F;

    private static boolean holdCover = false;
    private static float coverAlpha = 0.0F;
    private static long coverLastNs = 0L;

    private WorldPreloader() {}

    public static boolean isLoading() {
        return phase == Phase.LOADING || phase == Phase.WARMING;
    }

    public static boolean isWarmingUp() {
        return phase == Phase.WARMING;
    }

    public static void onFirstTitleScreen() {
        if (started) return;
        started = true;
        Minecraft mc = Minecraft.getInstance();
        if (!ModConfig.hasAnsweredConsent) {
            showConsentScreen(mc);
        } else if (ModConfig.backgroundWorldEnabled) {
            startPreload();
        }
    }

    public static void startPreload() {
        if (!ModConfig.backgroundWorldEnabled || isLoading() || BackgroundWorld.isFrozen()) return;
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

    private static void showConsentScreen(Minecraft mc) {
        BooleanConsumer callback = accepted -> {
            ModConfig.setBackgroundWorldEnabled(accepted);
            mc.setScreen(new TitleScreen());
            if (accepted) {
                startPreload();
            }
        };
        mc.setScreen(new ConfirmScreen(
                callback,
                Component.translatable("panorama-resume.consent.title"),
                Component.translatable("panorama-resume.consent.message"),
                Component.translatable("panorama-resume.consent.accept"),
                Component.translatable("panorama-resume.consent.decline")
        ));
    }

    public static void cancel() {
        phase = Phase.IDLE;
        holdCover = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.screen instanceof WarmupScreen) {
            mc.setScreen(null);
        }
    }

    public static void tick() {
        if (phase == Phase.IDLE || phase == Phase.DONE) return;
        Minecraft mc = Minecraft.getInstance();

        if (phase == Phase.LOADING) {
            if (++ticks > LOAD_TIMEOUT_TICKS) {
                System.err.println("[PanRes] Preload timeout");
                cancel();
                return;
            }
            if (mc.level != null && mc.player != null && mc.screen == null) {
                if (CHUNK_WARMUP) {
                    beginWarmup(mc);
                } else {
                    finish(mc);
                }
            }
            return;
        }

        // WARMING
        if (mc.level == null || mc.player == null || !(mc.screen instanceof WarmupScreen)) {
            System.err.println("[PanRes] Warmup interrupted");
            cancel();
            return;
        }

        warmTicks++;
        boolean ready = false;

        // Zabezpieczenie: jeśli gracz dostanie obrażenia, zamroź od razu
        if (mc.player.getHealth() < startHealth - 0.01F) {
            System.out.println("[PanRes] Warmup: player hurt, freezing now");
            ready = true;
        }

        int renderDistance = invokeInt(mc.options, "getEffectiveRenderDistance");
        int loaded = invokeInt(mc.level.getChunkSource(), "getLoadedChunksCount");

        if (!ready) {
            if (warmTicks >= WARMUP_MAX_TICKS) {
                ready = true;
            } else if (warmTicks >= WARMUP_MIN_TICKS) {
                if (loaded >= 0 && renderDistance > 0) {
                    int side = 2 * renderDistance + 1;
                    int expected = side * side;
                    if (loaded >= expected * CHUNK_FRACTION) {
                        ready = true;
                    } else {
                        if (loaded == lastLoaded) {
                            stableTicks++;
                        } else {
                            stableTicks = 0;
                        }
                        if (stableTicks >= WARMUP_STABLE_TICKS && loaded > 0) {
                            ready = true;
                        }
                    }
                    if (warmTicks % 20 == 0) {
                        System.out.println("[PanRes] Warmup chunks " + loaded + "/" + expected);
                    }
                } else if (warmTicks >= WARMUP_MIN_TICKS * 2) {
                    ready = true; // brak API do sprawdzenia chunków: stały czas
                }
            }
        }
        lastLoaded = loaded;

        if (ready) {
            finish(mc);
        }
    }

    private static void beginWarmup(Minecraft mc) {
        phase = Phase.WARMING;
        warmTicks = 0;
        stableTicks = 0;
        lastLoaded = -1;
        startHealth = mc.player.getHealth();
        mc.setScreen(new WarmupScreen());
        System.out.println("[PanRes] Warmup start");
    }

    private static void finish(Minecraft mc) {
        holdCover = false;
        phase = Phase.DONE;
        BackgroundWorld.freeze();
        mc.setScreen(new TitleScreen());
        System.out.println("[MEOW ] Preload done, world frozen");
    }

    private static int invokeInt(Object target, String name) {
        if (target == null) return -1;
        try {
            Object r = target.getClass().getMethod(name).invoke(target);
            if (r instanceof Number n) return n.intValue();
        } catch (Throwable ignored) {
        }
        return -1;
    }

    public static float updateCover() {
        long now = System.nanoTime();
        if (holdCover) {
            coverAlpha = 1.0F;
        } else if (coverAlpha > 0.0F) {
            float dt = Math.min((now - coverLastNs) / 1.0e9F, 0.1F);
            coverAlpha = Math.max(0.0F, coverAlpha - dt * 0.8F);
        }
        coverLastNs = now;
        return coverAlpha;
    }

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
                        System.err.println("[PanRes] OpenLastWorldError: " + e.getMessage());
                        mc.execute(onNothingToOpen);
                        return null;
                    });
        } catch (Exception e) {
            System.err.println("[PanRes] OpenLastWorldError: " + e.getMessage());
            onNothingToOpen.run();
        }
    }
}