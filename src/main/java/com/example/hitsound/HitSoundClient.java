package com.example.hitsound;

import javazoom.jl.player.Player;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.InteractionResult;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class HitSoundClient implements ClientModInitializer {

    private static final Path SOUND_DIR = FabricLoader.getInstance().getConfigDir().resolve("hitsound");
    private static final File MP3_FILE = SOUND_DIR.resolve("hit.mp3").toFile();

    @Override
    public void onInitializeClient() {
        try {
            Files.createDirectories(SOUND_DIR);
        } catch (Exception e) {
            e.printStackTrace();
        }

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide()) {
                playMp3();
            }
            return InteractionResult.PASS;
        });
    }

    private void playMp3() {
        if (!MP3_FILE.exists()) {
            return;
        }

        new Thread(() -> {
            try (FileInputStream fis = new FileInputStream(MP3_FILE);
                 BufferedInputStream bis = new BufferedInputStream(fis)) {
                Player player = new Player(bis);
                player.play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}

