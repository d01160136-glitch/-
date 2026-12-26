package ee.c90.mixin;

import ee.c90.Data;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.component.ComponentType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Swaps the item model on the client only. The server never sees it. */
@Mixin(ItemModelManager.class)
public class ItemModelMixin {
    @Redirect(method = "update(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;"
            + "Lnet/minecraft/item/ModelTransformationMode;Lnet/minecraft/world/World;"
            + "Lnet/minecraft/entity/LivingEntity;I)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"))
    private Object c90$model(ItemStack stack, ComponentType<?> type) {
        String category = null;
        if (stack.isOf(Items.WOODEN_SWORD) || stack.isOf(Items.STONE_SWORD) || stack.isOf(Items.IRON_SWORD)
                || stack.isOf(Items.GOLDEN_SWORD) || stack.isOf(Items.DIAMOND_SWORD)
                || stack.isOf(Items.NETHERITE_SWORD)) category = "sword";
        else if (stack.isOf(Items.MACE)) category = "mace";
        else if (stack.isOf(Items.ENDER_PEARL)) category = "pearl";
        else if (stack.isOf(Items.GOLDEN_APPLE)) category = "apple";
        else if (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) category = "gapple";
        else if (stack.isOf(Items.GOLDEN_CARROT)) category = "carrot";
        else if (stack.isOf(Items.CHORUS_FRUIT)) category = "chorus";
        else if (stack.isOf(Items.TOTEM_OF_UNDYING)) category = "totem";
        else if (stack.isOf(Items.EXPERIENCE_BOTTLE)) category = "xp";
        if (category != null && Data.get(category) > 0)
            return Identifier.of("c90", category + "_" + Data.get(category));
        return stack.get(type);
    }
}
