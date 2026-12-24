package net.mcreator.uranium.item;

import net.mcreator.uranium.UraniumGuns.Effect;
import net.mcreator.uranium.item.GunContent.Attachment;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Reglages de chaque arme. Durees en ticks (20 = 1 s) ; un coeur = 2 points de degats, comptes par projectile. */
public enum Gun {
	// Degats : volontairement proches d'une epee vanilla. Une arme automatique ne doit pas depasser 30 a 40 points par seconde.
	//      sons       munition     balles degats projectiles portee | dispersion : hanche, visee, point rouge | cadence, rafale, recul | insertion, reload, reload_empty, une par une
	GLOCK17("glock", "ammo_9mm", 17, 4, 1, 80, 0.03, 0.003, 0.0015, 3, false, 1.5f, 28, 40, 46, false), //
	AK47("ak47", "ammo_762", 30, 3, 1, 110, 0.05, 0.006, 0.003, 2, true, 0.9f, 33, 46, 60, false), //
	SHOTGUN("shotgun", "ammo_12g", 6, 2, 8, 35, 0.11, 0.07, 0.07, 16, false, 5, 14, 14, 14, true), //
	NEUTRON_SMG("neutron_smg", "ammo_9mm", 32, 2.2f, 1, 60, 0.06, 0.014, 0.008, 2, true, 0.6f, 30, 42, 54, false), //
	HALF_LIFE_REVOLVER("half_life_revolver", "ammo_762", 6, 9, 1, 90, 0.03, 0.003, 0.0015, 10, false, 4, 33, 44, 44, false), //
	TWIN_ROD("twin_rod", "ammo_12g", 2, 3, 10, 26, 0.15, 0.11, 0.11, 5, false, 7, 26, 38, 38, false), //
	FALLOUT_CARBINE("fallout_carbine", "ammo_762", 30, 3.5f, 1, 120, 0.04, 0.004, 0.002, 11, false, 0.9f, 33, 46, 60, false), //
	CHERENKOV_RIFLE("cherenkov_rifle", "ammo_762", 5, 18, 1, 200, 0.09, 0, 0, 32, false, 5, 36, 51, 66, false), //
	CENTRIFUGE_MINIGUN("centrifuge_minigun", "ammo_762", 150, 1.8f, 1, 70, 0.08, 0.05, 0.05, 1, true, 0.25f, 49, 69, 90, false), //
	THORIUM_COIL_GUN("thorium_coil_gun", "energy_cell", 16, 5, 1, 40, 0.03, 0.005, 0.005, 9, false, 1.6f, 33, 46, 60, false), //
	CORIUM_LAUNCHER("corium_launcher", "corium_shell", 4, 12, 1, 70, 0.03, 0.006, 0.003, 22, false, 7, 16, 16, 16, true), //
	RADIUM_PLASMA_PISTOL("radium_plasma_pistol", "energy_cell", 20, 5, 1, 50, 0.03, 0.004, 0.002, 6, false, 1.8f, 27, 36, 36, false), //
	POLONIUM_RAILGUN("polonium_railgun", "energy_cell", 3, 24, 1, 160, 0.05, 0, 0, 50, false, 8, 39, 55, 72, false);

	public final String id, ammoId;
	public final float damage;
	public final int magazine, pellets, cooldown, loadAt, reloadTicks, reloadEmptyTicks;
	public final double range, spreadHip, spreadAim, spreadSight;
	/** « automatic » : tire tant que le clic est maintenu. « shells » : rechargement cartouche par cartouche, qu'un tir interrompt. */
	public final boolean automatic, shells;
	public final float recoil;
	/** Remplis a l'enregistrement, par GunContent. */
	public SoundEvent fire, reload, reloadEmpty;

	Gun(String id, String ammoId, int magazine, float damage, int pellets, double range, double spreadHip, double spreadAim, double spreadSight, int cooldown, boolean automatic, float recoil, int loadAt, int reloadTicks, int reloadEmptyTicks,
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

	/** Balles tirees par pression : trois pour la carabine. */
	public int burst() {
		return this == FALLOUT_CARBINE ? 3 : 1;
	}

	/** Lunette : la visee remplit l'ecran. */
	public boolean scope() {
		return this == CHERENKOV_RIFLE;
	}

	public Effect effect() {
		return switch (this) {
			case CHERENKOV_RIFLE -> Effect.PIERCE;
			case THORIUM_COIL_GUN -> Effect.CHAIN;
			case CORIUM_LAUNCHER -> Effect.BLAST;
			case RADIUM_PLASMA_PISTOL -> Effect.PLASMA;
			case POLONIUM_RAILGUN -> Effect.RAIL;
			default -> Effect.NONE;
		};
	}

	/** Couleur des effets speciaux. */
	public int color() {
		return switch (this) {
			case THORIUM_COIL_GUN, CHERENKOV_RIFLE -> 0x5AC8FF;
			case CORIUM_LAUNCHER -> 0xFF7A18;
			case RADIUM_PLASMA_PISTOL -> 0x8DFF3C;
			default -> 0xB45CFF;
		};
	}

	public Item ammo() {
		return GunContent.item(ammoId);
	}

	/** Le silencieux et le chargeur etendu sont faits pour le Glock ; le point rouge demande un rail libre. */
	public boolean fits(Attachment attachment) {
		return this == GLOCK17 || attachment == Attachment.SIGHT && switch (this) {
			case CHERENKOV_RIFLE, CENTRIFUGE_MINIGUN, THORIUM_COIL_GUN, POLONIUM_RAILGUN -> false;
			default -> true;
		};
	}

	public static Gun of(ItemStack stack) {
		return stack.getItem() instanceof Glock17Item item ? item.gun : GLOCK17;
	}
}
