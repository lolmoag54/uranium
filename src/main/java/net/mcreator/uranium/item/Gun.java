package net.mcreator.uranium.item;

import net.mcreator.uranium.item.GunContent.Attachment;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Reglages de chaque arme. Durees en ticks (20 = 1 s) ; un coeur = 2 points de degats, comptes par projectile. */
public enum Gun {
	//      sons       munition     balles degats projectiles portee | dispersion : hanche, visee, point rouge | cadence, rafale, recul | insertion, reload, reload_empty, une par une
	GLOCK17("glock", "ammo_9mm", 17, 7, 1, 80, 0.03, 0.003, 0.0015, 3, false, 1.5f, 28, 40, 46, false), //
	AK47("ak47", "ammo_762", 30, 9, 1, 110, 0.05, 0.006, 0.003, 2, true, 0.9f, 33, 46, 60, false), //
	SHOTGUN("shotgun", "ammo_12g", 6, 4, 8, 35, 0.11, 0.07, 0.07, 16, false, 5, 14, 14, 14, true);

	public final String id, ammoId;
	public final int magazine, damage, pellets, cooldown, loadAt, reloadTicks, reloadEmptyTicks;
	public final double range, spreadHip, spreadAim, spreadSight;
	/** « automatic » : tire tant que le clic est maintenu. « shells » : rechargement cartouche par cartouche, qu'un tir interrompt. */
	public final boolean automatic, shells;
	public final float recoil;
	/** Remplis a l'enregistrement, par GunContent. */
	public SoundEvent fire, reload, reloadEmpty;

	Gun(String id, String ammoId, int magazine, int damage, int pellets, double range, double spreadHip, double spreadAim, double spreadSight, int cooldown, boolean automatic, float recoil, int loadAt, int reloadTicks, int reloadEmptyTicks,
			boolean shells) {
		this.id = id;
		this.ammoId = ammoId;
		this.magazine = magazine;
		this.damage = damage;
		this.pellets = pellets;
		this.range = range;
		this.spreadHip = spreadHip;
		this.spreadAim = spreadAim;
		this.spreadSight = spreadSight;
		this.cooldown = cooldown;
		this.automatic = automatic;
		this.recoil = recoil;
		this.loadAt = loadAt;
		this.reloadTicks = reloadTicks;
		this.reloadEmptyTicks = reloadEmptyTicks;
		this.shells = shells;
	}

	public Item ammo() {
		return GunContent.item(ammoId);
	}

	/** Le silencieux et le chargeur etendu sont en 9 mm : Glock seulement. */
	public boolean fits(Attachment attachment) {
		return this == GLOCK17 || attachment == Attachment.SIGHT;
	}

	public static Gun of(ItemStack stack) {
		return stack.getItem() instanceof Glock17Item item ? item.gun : GLOCK17;
	}
}
