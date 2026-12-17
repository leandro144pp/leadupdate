package com.example.leadupdate;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * - Cortar riendas con tijeras (clic derecho sobre el mob atado).
 *   Para no bloquear el esquilado de ovejas, en mobs "esquilables" hay que ir agachado.
 * - Atar un mob a otro: agachado + rienda en la mano + clic derecho sobre un mob
 *   mientras llevas otro mob atado a ti. El mob atado pasa a estar atado al nuevo mob.
 */
@Mod.EventBusSubscriber(modid = LeadUpdate.MODID)
public class LeadEvents {

    private static final double SEARCH_RADIUS = 16.0D;

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Entity target = event.getTarget();
        EntityPlayer player = event.getEntityPlayer();
        ItemStack stack = event.getItemStack();

        if (!(target instanceof EntityLiving) || stack.isEmpty()) {
            return;
        }
        EntityLiving mob = (EntityLiving) target;

        // 1) Cortar con tijeras
        if (stack.getItem() instanceof ItemShears
                && mob.getLeashed()
                && (player.isSneaking() || !(mob instanceof IShearable))) {
            cutLeash(event, player, mob, stack);
            return;
        }

        // 2) Atar un mob a otro
        if (stack.getItem() == Items.LEAD && player.isSneaking()) {
            tieToMob(event, player, mob);
        }
    }

    private static void cutLeash(PlayerInteractEvent.EntityInteract event, EntityPlayer player,
                                 EntityLiving mob, ItemStack shears) {
        if (!player.world.isRemote) {
            mob.clearLeashed(true, !player.capabilities.isCreativeMode);
            shears.damageItem(1, player);
            player.world.playSound(null, mob.posX, mob.posY, mob.posZ,
                    SoundEvents.ENTITY_SHEEP_SHEAR, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
    }

    private static void tieToMob(PlayerInteractEvent.EntityInteract event, EntityPlayer player,
                                 EntityLiving newHolder) {
        // Si el clic es sobre un mob que ya llevas atado, dejamos que vanilla lo suelte.
        if (newHolder.getLeashed() && newHolder.getLeashHolder() == player) {
            return;
        }

        List<EntityLiving> held = player.world.getEntitiesWithinAABB(
                EntityLiving.class,
                player.getEntityBoundingBox().grow(SEARCH_RADIUS),
                e -> e != null && e != newHolder && e.getLeashed() && e.getLeashHolder() == player);

        // Elegir el mob atado mas cercano al mob objetivo
        EntityLiving chosen = null;
        double best = Double.MAX_VALUE;
        for (EntityLiving candidate : held) {
            if (createsLoop(candidate, newHolder)) {
                continue;
            }
            double d = candidate.getDistanceSq(newHolder);
            if (d < best) {
                best = d;
                chosen = candidate;
            }
        }

        if (chosen == null) {
            return; // nada que atar: comportamiento vanilla
        }

        if (!player.world.isRemote) {
            chosen.setLeashHolder(newHolder, true);
            player.world.playSound(null, newHolder.posX, newHolder.posY, newHolder.posZ,
                    SoundEvents.ENTITY_LEASHKNOT_PLACE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
    }

    /** Evita ciclos: A atado a B, B atado a A (o cadenas que vuelven a A). */
    private static boolean createsLoop(EntityLiving tied, EntityLiving newHolder) {
        Entity current = newHolder;
        int guard = 0;
        while (current instanceof EntityLiving && ((EntityLiving) current).getLeashed() && guard++ < 64) {
            Entity next = ((EntityLiving) current).getLeashHolder();
            if (next == tied) {
                return true;
            }
            current = next;
        }
        return false;
    }
}
