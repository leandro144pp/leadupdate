package com.example.leadupdate;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryModifiable;

/**
 * Nueva receta de la rienda (como en 1.21.6): 5 hilos -> 2 riendas.
 * Misma forma que la receta antigua, pero el slimeball del centro es otro hilo:
 *
 *   S S .
 *   S S .
 *   . . S
 */
@Mod.EventBusSubscriber(modid = LeadUpdate.MODID)
public class RecipeHandler {

    private static final ResourceLocation VANILLA_LEAD = new ResourceLocation("minecraft", "lead");

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRegisterRecipes(RegistryEvent.Register<IRecipe> event) {
        IForgeRegistry<IRecipe> registry = event.getRegistry();

        // Quitar la receta vieja (4 hilos + slimeball)
        if (registry instanceof IForgeRegistryModifiable) {
            try {
                ((IForgeRegistryModifiable<IRecipe>) registry).remove(VANILLA_LEAD);
            } catch (Exception e) {
                LeadUpdate.LOGGER.warn("No se pudo quitar la receta vanilla de la rienda todavia: {}", e.toString());
            }
        }

        // Registrar la nueva
        Ingredient string = Ingredient.fromItems(Items.STRING);
        NonNullList<Ingredient> ingredients = NonNullList.withSize(9, Ingredient.EMPTY);
        ingredients.set(0, string);
        ingredients.set(1, string);
        ingredients.set(3, string);
        ingredients.set(4, string);
        ingredients.set(8, string);

        ShapedRecipes recipe = new ShapedRecipes("", 3, 3, ingredients, new ItemStack(Items.LEAD, 2));
        recipe.setRegistryName(new ResourceLocation(LeadUpdate.MODID, "lead"));
        registry.register(recipe);
    }

    /** Intenta eliminar la receta vanilla del registro (puede fallar si ya esta bloqueado). */
    public static void removeVanillaLeadRecipe() {
        try {
            IForgeRegistry<IRecipe> registry = net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES;
            if (registry instanceof IForgeRegistryModifiable && registry.containsKey(VANILLA_LEAD)) {
                ((IForgeRegistryModifiable<IRecipe>) registry).remove(VANILLA_LEAD);
                LeadUpdate.LOGGER.info("Receta vanilla de la rienda eliminada.");
            }
        } catch (Exception e) {
            LeadUpdate.LOGGER.warn("No se pudo eliminar la receta vanilla de la rienda: {}", e.toString());
        }
    }
}
