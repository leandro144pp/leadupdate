package com.example.leadupdate.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.minecraft.entity.EntityCreature;

/**
 * Sube la distancia a la que se rompe la rienda de 10 a 12 bloques (como en 1.21.6).
 *
 * EntityCreature.updateLeashedState() contiene dos comparaciones "f > 10.0F":
 *  - una para mobs sentados (mascotas),
 *  - otra para el resto de mobs.
 * Las reemplazamos las dos por 12.0F. El tirón de la rienda (a partir de 6 bloques) no se toca.
 *
 * remap = false: no hay refmap, asi que damos los dos nombres del metodo:
 *  - "updateLeashedState"  -> entorno de desarrollo (nombres MCP)
 *  - "func_110159_bB"      -> Minecraft normal (nombres SRG)
 * Mixin aplica el que exista en cada entorno.
 *
 * expect = 2: si no se encuentran las dos constantes, Mixin avisa en el log
 * (solo da error con -Dmixin.debug.countInjections=true).
 */
@Mixin(EntityCreature.class)
public abstract class MixinEntityCreature {

    private static final float LEADUPDATE_BREAK_DISTANCE = 12.0F;

    @ModifyConstant(
            method = {"updateLeashedState", "func_110159_bB"},
            constant = @Constant(floatValue = 10.0F),
            remap = false,
            expect = 2)
    private float leadupdate$extendLeashBreakDistance(float original) {
        return LEADUPDATE_BREAK_DISTANCE;
    }
}
