package com.example.leadupdate;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;

@Mod(modid = LeadUpdate.MODID,
     name = LeadUpdate.NAME,
     version = LeadUpdate.VERSION,
     acceptedMinecraftVersions = "[1.12.2]",
     dependencies = "required-after:mixinbooter@[8.0,)")
public class LeadUpdate {

    public static final String MODID = "leadupdate";
    public static final String NAME = "Lead Update Backport";
    public static final String VERSION = "1.1.0";

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Segundo intento de quitar la receta vieja por si en el evento de registro
        // todavia no estaba cargada. Si el registro ya esta bloqueado, solo avisa.
        RecipeHandler.removeVanillaLeadRecipe();
    }
}
