package net.mcreator.uranium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.Gun;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Vie de l'arme en premiere personne : retard sur le regard, pas, course, saut, respiration et recul a ressort. Code personnalise verrouille.
 * Tout est calcule a chaque image, sur le client seul ; rien ne change la visee ni les degats. Les gestes (rechargement, culasse, inspection) sont dans gun_meshes/<arme>.json.
 */
public final class GunMotion {
	/** Taille de l'arme dans la main (bloc « display ») : les deplacements ci-dessous sont en blocs devant la camera. */
	private static final float SCALE = 0.55f;
	private static long last, shotAt, drawAt;
	private static Gun held;
	private static float yaw, pitch, swayX, swayY, phase, walk, run, cross, air, dip, dipSpeed, time;
	private static boolean grounded = true;
	/** Recul : recul, lacet, tangage, roulis, et leurs vitesses. */
	private static final float[] KICK = new float[4], SPEED = new float[4];
	/** Tirs montres au clic et que le serveur n'a pas encore confirmes ; derniere heure de tir lue sur l'arme. */
	private static int pending;
	private static long seen, reloadShot;

	/** Appele au clic : l'arme reagit tout de suite. up : recul en degres. */
	static void shot(ItemStack gun, float up) {
		shotAt = System.nanoTime();
		pending = Math.min(4, pending + 1);
		reloadShot = Glock17Item.data(gun).getLongOr("gunStart", 0);
		push(up);
	}

	/** Ouverture du reticule due aux tirs depuis la derniere image (GunHud). */
	private static float bloom;

	static float takeBloom() {
		float b = bloom;
		bloom = 0;
		return b;
	}

	/** Secousse de la camera, en degres : un peu de roulis, comme si l'epaule encaissait. */
	static float roll() {
		return KICK[3] * 0.16f;
	}

	private static void push(float up) {
		bloom += Math.min(3, 0.7f + up * 0.35f);
		float k = Math.min(2.2f, 0.45f + up * 0.16f), side = (float) (Math.random() - 0.5);
		SPEED[0] += 0.62f * k;
		SPEED[1] += side * 34 * k;
		SPEED[2] += 46 * k;
		SPEED[3] += (float) (Math.random() - 0.5) * 95 * k;
	}

	/** Millisecondes depuis le tir a montrer, -1 s'il n'y en a pas. Les tirs suivants d'une rafale, faits par le serveur, se reconnaissent a l'heure ecrite sur l'arme. */
	public static long sinceShot(int animation, long start) {
		long now = System.nanoTime(), age = now - shotAt;
		if (age > 1_000_000_000L)
			pending = 0;
		if (animation == Glock17Item.FIRE && start != seen) {
			if (seen != -1 && pending == 0) {
				shotAt = now;
				age = 0;
				push(1);
			} else if (pending > 0)
				pending--;
		}
		seen = start;
		boolean reloading = animation == Glock17Item.RELOAD || animation == Glock17Item.RELOAD_EMPTY;
		return age > 2_000_000_000L || reloading && start != reloadShot ? -1 : age / 1_000_000;
	}

	/** Millisecondes depuis la sortie de l'arme, -1 une fois en main. */
	public static long sinceDraw() {
		long age = System.nanoTime() - drawAt;
		return age > 900_000_000L ? -1 : age / 1_000_000;
	}

	/** Une fois par image, meme l'oeil dans la lunette. */
	public static void frame(LocalPlayer player, Gun gun, float partial) {
		long now = System.nanoTime();
		float gap = (now - last) / 1e9f, dt = Mth.clamp(gap, 0, 0.05f), look = player.getViewYRot(partial), tilt = player.getViewXRot(partial);
		last = now;
		if (gun != held || gap > 1) { // autre arme, ou retour a la premiere personne : elle monte du bas de l'ecran
			held = gun;
			drawAt = now;
			shotAt = now - 10_000_000_000L;
			seen = -1;
			pending = 0;
			yaw = look;
			pitch = tilt;
			java.util.Arrays.fill(KICK, 0);
			java.util.Arrays.fill(SPEED, 0);
		}
		if (dt <= 0)
			return;
		time += dt;
		float ease = 1 - (float) Math.exp(-dt * 11);
		swayX += (Mth.clamp(Mth.wrapDegrees(look - yaw) / dt * 0.018f, -7, 7) - swayX) * ease;
		swayY += (Mth.clamp((tilt - pitch) / dt * 0.018f, -6, 6) - swayY) * ease;
		yaw = look;
		pitch = tilt;
		Vec3 v = player.getDeltaMovement();
		float speed = (float) Math.sqrt(v.x * v.x + v.z * v.z);
		boolean ground = player.onGround() || player.isPassenger() || player.getAbilities().flying;
		walk += ((ground && !player.isPassenger() ? Math.min(1, speed / 0.13f) : 0) - walk) * (1 - (float) Math.exp(-dt * 8));
		boolean busy = now - shotAt < 450_000_000L || player.isUsingItem() || Glock17Item.isReloading(player.getMainHandItem(), player.level()) || Glock17Client.inspectHold(partial) > 0;
		run += ((player.isSprinting() && !busy && walk > 0.3f ? 1 : 0) - run) * (1 - (float) Math.exp(-dt * (busy ? 16 : 8)));
		boolean gesture = Glock17Client.inspectHold(partial) > 0 || Glock17Item.isReloading(player.getMainHandItem(), player.level());
		cross += ((gesture ? 1 : 0) - cross) * (1 - (float) Math.exp(-dt * 7));
		phase = (phase + dt * (player.isSprinting() ? 9.5f : 7) * Math.max(0.3f, walk)) % (Mth.TWO_PI * 4);
		air += ((ground ? 0 : Mth.clamp((float) v.y, -0.7f, 0.5f)) - air) * (1 - (float) Math.exp(-dt * 9));
		if (ground && !grounded)
			dipSpeed -= 0.35f + Math.min(1.1f, Math.abs(air) * 2);
		grounded = ground;
		for (float left = dt; left > 0; left -= 0.008f) { // ressorts : petits pas, stables quel que soit le nombre d'images
			float h = Math.min(left, 0.008f);
			dipSpeed += (-190 * dip - 19 * dipSpeed) * h;
			dip += dipSpeed * h;
			for (int i = 0; i < 4; i++) {
				SPEED[i] += (-260 * KICK[i] - 23 * SPEED[i]) * h;
				KICK[i] += SPEED[i] * h;
			}
		}
	}

	/** Gaucher : pendant un rechargement ou une inspection, l'arme passe de l'autre cote pour que les mains restent a l'ecran (0 a 1). */
	public static float cross() {
		return cross;
	}

	/** Deplace l'arme autour de sa poignee. side : -1 pour un gaucher. */
	public static void apply(PoseStack poses, float aim, float menu, float side, boolean pistol) {
		float free = (1 - menu) * (1 - 0.86f * aim), hip = (1 - menu) * (1 - aim), r = run * hip, w = walk * (1 + 0.7f * run) * free;
		float step = (float) Math.sin(phase), beat = (float) Math.cos(phase * 2), breath = (float) Math.sin(time * 1.7f), drift = (float) Math.sin(time * 0.83f);
		float x = side * (step * 0.0085f * w + drift * 0.0012f * free) - swayX * 0.0022f * free, y = beat * 0.0055f * w + breath * 0.0016f * free - air * 0.055f * free + dip * 0.05f * free + swayY * 0.0016f * free, z = KICK[0] * (1 - menu) * (1 - 0.45f * aim);
		x += side * r * (pistol ? -0.02f : -0.045f);
		y += r * (pistol ? -0.045f : -0.03f);
		z += r * 0.05f;
		poses.translate(x / SCALE, y / SCALE, z / SCALE);
		float kick = (1 - menu) * (1 - 0.72f * aim);
		poses.mulPose(Axis.YP.rotationDegrees(-swayX * 0.75f * free + side * (r * (pistol ? 14 : 33) + step * 0.9f * w) + KICK[1] * kick));
		poses.mulPose(Axis.XP.rotationDegrees(-swayY * 0.7f * free + r * (pistol ? 24 : -9) + breath * 0.3f * free + air * 9 * free - dip * 14 * free + beat * 0.5f * w + KICK[2] * kick));
		poses.mulPose(Axis.ZP.rotationDegrees(-swayX * 0.55f * free + side * (r * (pistol ? 4 : 11) - step * 1.3f * w + drift * 0.35f * free) + KICK[3] * kick));
	}

	private GunMotion() {
	}
}
