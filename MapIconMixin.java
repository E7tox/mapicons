package fr.mapicons.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class MapIconMixin {
    @Inject(
        method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
        at = @At("HEAD"),
        cancellable = true)
    private void mapicons$drawMap(LivingEntity owner, Level level, ItemStack stack,
                                  int x, int y, int seed, CallbackInfo ci) {
        if (level == null || !stack.is(Items.FILLED_MAP)) return;

        MapId id = stack.get(DataComponents.MAP_ID);
        if (id == null) return;
        MapItemSavedData data = MapItem.getSavedData(id, level);
        if (data == null) return; // image pas encore envoyee par le serveur

        MapRenderState state = new MapRenderState();
        Minecraft.getInstance().getMapRenderer().extractRenderState(id, data, state);

        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) (Object) this;
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) x, (float) y);
        graphics.pose().scale(16f / 128f, 16f / 128f);
        graphics.map(state);
        graphics.pose().popMatrix();
        ci.cancel();
    }
}
