package net.replaceitem.dynamicappicon.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import net.replaceitem.dynamicappicon.DynamicAppIcon;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Mixin(WorldSelectionList.WorldListEntry.class)
public class WorldListWidgetWorldEntryMixin {
    @Shadow private @Nullable Path iconFile;
    @Shadow @Final private LevelSummary summary;

    @Inject(method = "joinWorld", at = @At("HEAD"))
    private void onSingleplayerStart(CallbackInfo ci) {
        boolean shouldHaveIcon = this.iconFile != null && Files.isRegularFile(this.iconFile);
        if (!shouldHaveIcon) return;
        try (InputStream stream = Files.newInputStream(this.iconFile)) {
            try(var image = NativeImage.read(stream)) {
                DynamicAppIcon.setIcon(image);
            }
        } catch (Throwable t) {
            DynamicAppIcon.LOGGER.error("Invalid icon for world {}", this.summary.getLevelId(), t);
        }
    }
}
