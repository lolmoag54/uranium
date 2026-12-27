// Fabrique une creature complete : modele, animations, textures (corps + lueurs), oeuf, element MCreator et code genere, butin, apparition.
// Unites : comme Blockbench « Modded Entity » (y vers le bas, sol a 24, l'avant est -z). Textures : 2 pixels par unite.
const { Img, M, face, icon, h2, mul, hex } = require('./art.js'), mc = require('./mc.js'), { J, A, D, UP } = mc;
const F = v => { const s = String(Math.round(v * 10000) / 10000); return (s.includes('.') ? s : s + '.0') + 'F'; };

/** Range les faces de tous les cubes dans l'atlas et les peint. */
function unwrap(parts, W) {
  for (const p of parts) for (const b of p.boxes) if (b.s.some(v => !Number.isInteger(v))) throw new Error(`taille non entiere : ${p.name} ${b.s}`); // sinon la texture a des trous
  const all = []; for (const p of parts) for (const b of p.boxes) all.push(b);
  let x = 0, y = 0, row = 0;
  for (const b of [...all].sort((a, c) => (c.s[1] + c.s[2]) - (a.s[1] + a.s[2]))) { const w = 2 * (b.s[0] + b.s[2]), h = b.s[1] + b.s[2]; if (x + w > W) { x = 0; y += row; row = 0; } b.uv = [x, y]; x += w; row = Math.max(row, h); }
  let H = 32; while (H < y + row) H += 32;
  const im = new Img(W * 2, H * 2), gl = new Img(W * 2, H * 2);
  all.forEach((b, i) => {
    const [w, h, d] = b.s, [u, v] = b.uv, m = b.m, put = (X, Y, a, c, dir) => face(im, gl, X * 2, Y * 2, a * 2, c * 2, (b.faces && b.faces[dir]) || m, dir, i * 31 + 7);
    put(u + d, v, w, d, 'up'); put(u + d + w, v, w, d, 'down'); put(u, v + d, d, h, 'west'); put(u + d, v + d, w, h, 'north'); put(u + d + w, v + d, d, h, 'east'); put(u + 2 * d + w, v + d, w, h, 'south');
  });
  return { H, im, gl };
}

const box = (x, y, z, w, h, d, m, o = {}) => ({ p: [x, y, z], s: [w, h, d], m, ...o });
const part = (name, parent, off, boxes = [], rot = [0, 0, 0]) => ({ name, parent, off, boxes, rot });
/** Gonfle chaque cube d'un rien, jamais pareil : deux faces ne sont plus dans le meme plan, donc rien ne scintille. */
const settle = (parts, k = .09) => { let i = 0; for (const p of parts) for (const b of p.boxes) b.g = Math.round(((b.g || 0) + (i++ * .618 % 1) * k) * 1000) / 1000; };

function modelJava(s, parts, W, H, mojmap) {
  const cls = 'Model' + s.name, L = [];
  const head = `// Made with the mod's workshop script (tools/atelier)\n// Exported for Minecraft version 1.17 or later with Mojang mappings\n// Paste this class into your mod and generate all required imports\n`;
  if (!mojmap) L.push('package net.mcreator.uranium.client.model;\n', 'import net.minecraft.resources.Identifier;', 'import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;', ...['PartDefinition', 'MeshDefinition', 'LayerDefinition', 'CubeListBuilder', 'CubeDeformation'].map(c => `import net.minecraft.client.model.geom.builders.${c};`), ...['PartPose', 'ModelPart', 'ModelLayerLocation'].map(c => `import net.minecraft.client.model.geom.${c};`), 'import net.minecraft.client.model.EntityModel;\n');
  L.push(head + (mojmap ? '\n' : '') + `public class ${cls}${mojmap ? '<T extends Entity> extends EntityModel<T>' : ' extends EntityModel<LivingEntityRenderState>'} {`);
  L.push('\t// This layer location should be baked with EntityRendererProvider.Context in\n\t// the entity renderer and passed into this model\'s constructor');
  L.push(mojmap ? `\tpublic static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(\n\t\t\tnew ResourceLocation("modid", "${s.name.toLowerCase()}"), "main");` : `\tpublic static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_${s.reg}"), "main");`);
  for (const p of parts) L.push(`\t${mojmap ? 'private' : 'public'} final ModelPart ${p.name};`);
  L.push('', `\tpublic ${cls}(ModelPart root) {`); if (!mojmap) L.push('\t\tsuper(root);');
  for (const p of parts) L.push(`\t\tthis.${p.name} = ${p.parent ? 'this.' + p.parent : 'root'}.getChild("${p.name}");`);
  L.push('\t}', '', '\tpublic static LayerDefinition createBodyLayer() {', '\t\tMeshDefinition meshdefinition = new MeshDefinition();', '\t\tPartDefinition partdefinition = meshdefinition.getRoot();');
  for (const p of parts) {
    const c = p.boxes.map(b => `.texOffs(${b.uv[0]}, ${b.uv[1]}).addBox(${b.p.map(F).join(', ')}, ${b.s.map(F).join(', ')}, new CubeDeformation(${F(b.g || 0)}))`).join(''), r = p.rot.map(d => d * Math.PI / 180);
    L.push(`\t\tPartDefinition ${p.name} = ${p.parent || 'partdefinition'}.addOrReplaceChild("${p.name}", CubeListBuilder.create()${c}, ${r.some(v => v) ? `PartPose.offsetAndRotation(${[...p.off, ...r].map(F).join(', ')})` : `PartPose.offset(${p.off.map(F).join(', ')})`});`);
  }
  L.push(`\t\treturn LayerDefinition.create(meshdefinition, ${W}, ${H});`, '\t}', '');
  const look = (s.look || []).map(n => [n, 'yRot', 'netHeadYaw'], 0);
  if (mojmap) {
    L.push('\t@Override\n\tpublic void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,\n\t\t\tfloat headPitch) {');
    for (const [n] of look) L.push(`\t\tthis.${n}.yRot += netHeadYaw * 0.0122F;`, `\t\tthis.${n}.xRot += headPitch * 0.0122F;`);
    L.push('\t}', '', '\t@Override\n\tpublic void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,\n\t\t\tfloat red, float green, float blue, float alpha) {', ...parts.filter(p => !p.parent).map(p => `\t\t${p.name}.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);`), '\t}', '}');
  } else {
    L.push('\tpublic void setupAnim(LivingEntityRenderState state) {', '\t\tfloat limbSwing = state.walkAnimationPos;', '\t\tfloat limbSwingAmount = state.walkAnimationSpeed;', '\t\tfloat ageInTicks = state.ageInTicks;', '\t\tfloat netHeadYaw = state.yRot;', '\t\tfloat headPitch = state.xRot;', '');
    for (const [n] of look) L.push(`\t\tthis.${n}.yRot += netHeadYaw * 0.0122F;`, `\t\tthis.${n}.xRot += headPitch * 0.0122F;`);
    L.push('\t}', '', '}');
  }
  return L.join('\n') + '\n';
}

/** anims : { nom: { len, loop, tracks: { piece: { rot|pos|scale: [[t, x, y, z], ...] } } } } */
function animJava(s, mojmap) {
  const kind = { rot: ['ROTATION', 'degreeVec'], pos: ['POSITION', 'posVec'], scale: ['SCALE', 'scaleVec'] };
  const defs = Object.entries(s.anims).map(([n, a]) => `\tpublic static final AnimationDefinition ${n} = AnimationDefinition.Builder.withLength(${F(a.len)})${a.loop ? '.looping()' : ''}` + Object.entries(a.tracks).flatMap(([p, t]) => Object.entries(t).map(([k, keys]) => `\n\t\t\t.addAnimation("${p}", new AnimationChannel(AnimationChannel.Targets.${kind[k][0]}, ${keys.map(q => `new Keyframe(${F(q[0])}, KeyframeAnimations.${kind[k][1]}(${q.slice(1).map(F).join(', ')}), AnimationChannel.Interpolations.${a.sharp || k === 'scale' ? 'LINEAR' : 'CATMULLROM'})`).join(', ')}))`)).join('') + '.build();');
  const head = mojmap ? '// Save this class in your mod and generate all required imports\n\n' : 'package net.mcreator.uranium.client.model.animations;\n\nimport net.minecraft.client.animation.KeyframeAnimations;\nimport net.minecraft.client.animation.Keyframe;\nimport net.minecraft.client.animation.AnimationDefinition;\nimport net.minecraft.client.animation.AnimationChannel;\n\n// Save this class in your mod and generate all required imports\n';
  return `${head}/**\n * Made with the mod's workshop script (tools/atelier) for Minecraft version 1.19\n * or later with Mojang mappings\n * \n * @author Author\n */\npublic class ${s.name}Animation {\n${defs.join('\n\n')}\n}`;
}

const xmlEq = (name, data, n) => `<xml xmlns="https://developers.google.com/blockly/xml"><block type="event_trigger" deletable="false" x="40" y="40"><field name="trigger">no_ext_trigger</field><next><block type="return_logic"><value name="return"><block type="math_binary_ops"><field name="OP">EQ</field><value name="A"><block type="entity_data_integer_get"><field name="customEntity">CUSTOM:${name}</field><field name="accessor">${data}</field><value name="entity"><block type="entity_from_deps"></block></value></block></value><value name="B"><block type="math_number"><field name="NUM">${n}</field></block></value></block></value></block></next></block></xml>`;

function mob(s) {
  // still : gros boss dirige par le code (aucune IA MCreator, jamais d'apparition naturelle) ; data : donnees synchronisees
  settle(s.parts);
  const W = s.atlas || 128, { H, im, gl } = unwrap(s.parts, W), DATA = s.data || ['attack', 'phase'], wild = !s.still, dir = s.dir || `~/mob/wasteland/${s.reg}`, E = s.name + 'Entity', tex = `${A}textures/entities/${s.reg}`;
  im.save(mc.abs(`${tex}.png`)); gl.save(mc.abs(`${tex}_glow.png`));
  if (s.egg) icon(...s.egg).save(mc.abs(`${A}textures/item/${s.reg}_spawn_egg.png`));
  mc.write(`models/mojmap-26.1.x/Model${s.name}.java`, modelJava(s, s.parts, W, H, true)); mc.write(`${J}client/model/Model${s.name}.java`, modelJava(s, s.parts, W, H, false));
  mc.write(`models/animations/${s.name}Animation.java`, animJava(s, true)); mc.write(`${J}client/model/animations/${s.name}Animation.java`, animJava(s, false));
  if (s.skin) { // garde l'entite, son cerveau et son rendu : seuls le corps, les textures et les gestes changent (memes noms d'animations, dans le meme ordre)
    resize(s); const f = `elements/${s.name}.mod.json`, o = JSON.parse(mc.read(f)); [o.definition.modelWidth, o.definition.modelHeight] = s.size; mc.json(f, o); preview(s, im); console.log(`${s.name} : ${s.parts.reduce((n, p) => n + p.boxes.length, 0)} cubes (corps seulement)`); return [s.reg, im];
  }
  // conditions des animations : idle (toujours), walk (marche), les autres = [donnee, valeur]
  const proc = (suffix, data, n) => { const N = s.name + suffix; mc.procedure(N, xmlEq(s.name, data, n), dir, `package net.mcreator.uranium.procedures;\n\nimport net.minecraft.world.entity.Entity;\n\nimport net.mcreator.uranium.entity.${E};\n\npublic class ${N}Procedure {\n\tpublic static boolean execute(Entity entity) {\n\t\tif (entity == null)\n\t\t\treturn false;\n\t\treturn (entity instanceof ${E} _datEntI ? _datEntI.getEntityData().get(${E}.DATA_${data}) : 0) == ${n};\n\t}\n}\n`); return N; };
  const camel = n => n.split('_').map(w => w[0].toUpperCase() + w.slice(1)).join('');
  const anims = Object.entries(s.anims).map(([n, a]) => ({ n, a, walk: n === 'walk', cond: a.when ? proc(camel(n), a.when[0], a.when[1]) : null }));
  const glowCond = s.glowWhen ? proc('Lit', ...s.glowWhen) : null, states = anims.map((x, i) => ({ ...x, i })), run = states.filter(x => !x.walk);
  // --- element
  const t = JSON.parse(mc.read('elements/AshBear.mod.json')).definition, [hw, hh] = s.size;
  Object.assign(t, { mobName: s.title, mobModelName: 'Model' + s.name, mobModelTexture: `${s.reg}.png`, modelLayers: [{ model: 'Default', texture: `${s.reg}_glow.png`, disableHurtOverlay: true, glow: true, ...(glowCond ? { condition: glowCond } : {}) }],
    animations: anims.map(x => ({ animation: `CUSTOM:${s.name}Animation.${x.n}`, speed: x.walk ? s.gait[0] : 1, ...(x.cond ? { condition: x.cond } : {}), walking: x.walk, amplitude: x.walk ? s.gait[1] : 1 })),
    modelWidth: hw, modelHeight: hh, modelShadowSize: s.shadow, spawnEggTexture: `${s.reg}_spawn_egg`, isBoss: true, bossBarColor: s.bar, attackStrength: s.dmg, knockbackResistance: 1, movementSpeed: s.speed, stepHeight: 1.25, armorBaseValue: s.armor, trackingRange: 80, followRange: s.sight, health: s.hp, xpAmount: s.xp, immuneToFire: !!s.fireproof, immuneToFallDamage: true, immuneToDrowning: true,
    livingSound: s.snd[0], hurtSound: s.snd[1], deathSound: s.snd[2], stepSound: s.snd[3], entityDataEntries: DATA.map(name => ({ min: -2147483648, max: 2147483647, name, type: 'integer', value: 0 })), spawningProbability: s.weight, minNumberOfMobsPerGroup: 1, maxNumberOfMobsPerGroup: 1, restrictionBiomes: s.biomes.map(b => 'CUSTOM:' + b[0]) });
  if (s.still) Object.assign(t, { spawnThisMob: false, doesDespawnWhenIdle: false, aixml: '<xml xmlns="https://developers.google.com/blockly/xml"><block type="aitasks_container" deletable="false" x="40" y="40"></block></xml>' });
  if (s.blind) { // il ne voit pas : pas de bloc « attack_entity », sa cible vient du code
    const c = '<field name="condition">null,null</field>', b = (type, f = '') => [type, f + c], ai = [b('swim_in_water'), b('attack_on_collide', '<field name="speed">1.15</field><field name="longmemory">TRUE</field>'), b('attack_action', '<field name="callhelp">TRUE</field>'), b('wander', '<field name="speed">0.8</field>'), b('look_around')];
    t.aixml = `<xml xmlns="https://developers.google.com/blockly/xml"><block type="aitasks_container" deletable="false" x="40" y="40">${ai.reduceRight((n, [type, f]) => `<next><block type="${type}">${f}${n}</block></next>`, '')}</block></xml>`;
  }
  // --- entite
  const S = q => `BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("${q}"))`, P = run.filter(x => x.cond);
  mc.write(`${J}entity/${E}.java`, `package net.mcreator.uranium.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
${s.blind ? '' : 'import net.minecraft.world.entity.player.Player;\n'}import net.minecraft.world.entity.monster.Monster;
${s.blind ? '' : 'import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;\n'}import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.Difficulty;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

${P.map(x => `import net.mcreator.uranium.procedures.${x.cond}Procedure;`).join('\n')}
import net.mcreator.uranium.init.UraniumModEntities;

public class ${E} extends Monster {
${DATA.map(d => `	public static final EntityDataAccessor<Integer> DATA_${d} = SynchedEntityData.defineId(${E}.class, EntityDataSerializers.INT);\n`).join('')}${run.map(x => `	public final AnimationState animationState${x.i} = new AnimationState();`).join('\n')}
	private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), ServerBossEvent.BossBarColor.${s.bar}, ServerBossEvent.BossBarOverlay.PROGRESS);

	public ${E}(EntityType<${E}> type, Level world) {
		super(type, world);
		xpReward = ${s.xp};
		setNoAi(false);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
${DATA.map(d => `		builder.define(DATA_${d}, 0);\n`).join('')}	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
${s.still ? '	}\n\n	@Override\n	public boolean removeWhenFarAway(double distanceToClosestPlayer) {\n		return false;\n	}\n' : `		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
			@Override
			protected boolean canPerformAttack(LivingEntity entity) {
				return this.isTimeToAttack() && this.mob.distanceToSqr(entity) < (this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth()) && this.mob.getSensing().hasLineOfSight(entity);
			}
		});
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
${s.blind ? '		this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.8));\n		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));' : '		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, Player.class, true, false));\n		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));\n		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));'}
	}
`}
	@Override
	public SoundEvent getAmbientSound() {
		return ${S(s.snd[0])};
	}

	@Override
	public void playStepSound(BlockPos pos, BlockState blockIn) {
		this.playSound(${S(s.snd[3])}, 0.15f, 1);
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ${S(s.snd[1])};
	}

	@Override
	public SoundEvent getDeathSound() {
		return ${S(s.snd[2])};
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {
${s.fireproof ? '		if (damagesource.is(DamageTypes.IN_FIRE))\n			return false;\n' : ''}		if (damagesource.is(DamageTypes.FALL))
			return false;
		if (damagesource.is(DamageTypes.CACTUS))
			return false;
		if (damagesource.is(DamageTypes.DROWN))
			return false;
		return super.hurtServer(level, damagesource, amount);
	}

	@Override
	public void addAdditionalSaveData(ValueOutput valueOutput) {
		super.addAdditionalSaveData(valueOutput);
${DATA.map(d => `		valueOutput.putInt("Data${d}", this.entityData.get(DATA_${d}));\n`).join('')}	}

	@Override
	public void readAdditionalSaveData(ValueInput valueInput) {
		super.readAdditionalSaveData(valueInput);
${DATA.map(d => `		this.entityData.set(DATA_${d}, valueInput.getIntOr("Data${d}", 0));\n`).join('')}	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
${run.map(x => `			this.animationState${x.i}.animateWhen(${x.cond ? x.cond + 'Procedure.execute(this)' : 'true'}, this.tickCount);`).join('\n')}
		}
	}

	@Override
	public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
		return this.level().dimension() == Level.OVERWORLD ? super.checkSpawnRules(level, reason) : true;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossInfo.removePlayer(player);
	}

	@Override
	public void customServerAiStep(ServerLevel serverLevel) {
		super.customServerAiStep(serverLevel);
		this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
	}

	public static void init(RegisterSpawnPlacementsEvent event) {
		event.register(UraniumModEntities.${UP(s.reg)}.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (entityType, world, reason, pos, random) -> world.getDifficulty() != Difficulty.PEACEFUL
				&& (EntitySpawnReason.ignoresLightRequirements(reason) || Monster.isDarkEnoughToSpawn(world, pos, random)) && Mob.checkMobSpawnRules(entityType, world, reason, pos, random), RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, ${s.speed});
		builder = builder.add(Attributes.MAX_HEALTH, ${s.hp});
		builder = builder.add(Attributes.ARMOR, ${s.armor});
		builder = builder.add(Attributes.ATTACK_DAMAGE, ${s.dmg});
		builder = builder.add(Attributes.FOLLOW_RANGE, ${s.sight});
		builder = builder.add(Attributes.STEP_HEIGHT, 1.25);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}
}
`);
  // --- rendu : celui de l'ours, avec nos noms, nos animations et la condition de la lueur
  let r = mc.read(`${J}client/renderer/AshBearRenderer.java`).replace(/\r\n/g, '\n').replace(/AshBear/g, s.name).replace(/ash_bear/g, s.reg).replace('0.96f', s.shadow + 'f');
  r = r.replace(/(\t\tprivate final KeyframeAnimation keyframeAnimation\d;\n)+/, anims.map((x, i) => `\t\tprivate final KeyframeAnimation keyframeAnimation${i};\n`).join(''))
    .replace(/(\t\t\tthis\.keyframeAnimation\d = .*\n)+/, anims.map((x, i) => `\t\t\tthis.keyframeAnimation${i} = safeBake(${s.name}Animation.${x.n});\n`).join(''))
    .replace(/(\t\t\tthis\.keyframeAnimation\d\.apply.*\n)+/, anims.map((x, i) => x.walk ? `\t\t\tthis.keyframeAnimation${i}.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, ${s.gait[0]}f, ${s.gait[1]}f);\n` : `\t\t\tthis.keyframeAnimation${i}.apply(entity.animationState${i}, state.ageInTicks, 1f);\n`).join(''));
  if (glowCond) r = r.replace(/(\t+)(submitNodeCollector\.submitModel\(.*\n)/, `$1Entity entity = state.getRenderData(ENTITY_KEY);\n$1if (${glowCond}Procedure.execute(entity)) {\n$1\t$2$1}\n`).replace('import net.mcreator.uranium.entity.', `import net.minecraft.world.entity.Entity;\n\nimport net.mcreator.uranium.procedures.${glowCond}Procedure;\nimport net.mcreator.uranium.entity.`);
  mc.write(`${J}client/renderer/${s.name}Renderer.java`, r);
  // --- fichiers communs
  const I = `${J}init/`, U = UP(s.reg), ent = mc.read(I + 'UraniumModEntities.java');
  if (!ent.includes(` ${U} = register(`)) {
    const nl = ent.includes('\r\n') ? '\r\n' : '\n', k = ent.indexOf('\tpublic static final DeferredHolder<EntityType<?>, EntityType<AshBearEntity>>');
    mc.write(I + 'UraniumModEntities.java', ent.slice(0, k) + [`\tpublic static final DeferredHolder<EntityType<?>, EntityType<${E}>> ${U} = register("${s.reg}",`, `\t\t\tEntityType.Builder.<${E}>of(${E}::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3)${s.fireproof ? '.fireImmune()' : ''}`, '', `\t\t\t\t\t.notInPeaceful().sized(${hw}f, ${hh}f));`, ''].join(nl) + ent.slice(k));
  }
  resize(s);
  mc.line(I + 'UraniumModEntities.java', `\t\t${E}.init(event);`, /^\t\t\w+Entity\.init\(event\);/);
  mc.line(I + 'UraniumModEntities.java', `\t\tevent.put(${U}.get(), ${E}.createAttributes().build());`, /^\t\tevent\.put\(/);
  mc.line(I + 'UraniumModEntityRenderers.java', `\t\tevent.registerEntityRenderer(UraniumModEntities.${U}.get(), ${s.name}Renderer::new);`, /^\t\tevent\.registerEntityRenderer\(/);
  mc.line(I + 'UraniumModModels.java', `\t\tevent.registerLayerDefinition(Model${s.name}.LAYER_LOCATION, Model${s.name}::createBodyLayer);`, /^\t\tevent\.registerLayerDefinition\(/);
  mc.initItem(`${s.reg}_spawn_egg`, `register("${s.reg}_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(UraniumModEntities.${U}.get())))`);
  mc.tabbed(`${s.reg}_spawn_egg`, 'Uraniumcreativetab');
  mc.json(`${A}items/${s.reg}_spawn_egg.json`, { model: { type: 'minecraft:model', model: `uranium:item/${s.reg}_spawn_egg` } });
  mc.json(`${A}models/item/${s.reg}_spawn_egg.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${s.reg}_spawn_egg` } });
  if (wild) mc.json(`${D}neoforge/biome_modifier/${s.reg}_biome_modifier.json`, { type: 'neoforge:add_spawns', biomes: s.biomes.length > 1 ? s.biomes.map(b => 'uranium:' + b[1]) : 'uranium:' + s.biomes[0][1], spawners: { type: `uranium:${s.reg}`, weight: s.weight, minCount: 1, maxCount: 1 } });
  mc.json(`${D}loot_table/entities/${s.reg}.json`, { type: 'minecraft:entity', random_sequence: `uranium:entities/${s.reg}`, pools: s.drops.map(([id, min, max, chance]) => ({ rolls: 1, ...(chance < 100 ? { conditions: [{ condition: 'minecraft:random_chance', chance: chance / 100 }] } : {}), entries: [{ type: 'minecraft:item', name: id.includes(':') ? id : 'uranium:' + id, functions: [{ function: 'minecraft:set_count', count: { type: 'minecraft:uniform', min, max } }] }] })) });
  mc.lang(`entity.uranium.${s.reg}`, s.title); mc.lang(`item.uranium.${s.reg}_spawn_egg`, s.title + ' Spawn Egg');
  mc.element(s.name, 'livingentity', { reg: s.reg, path: dir, def: t, files: [`${J}client/renderer/${s.name}Renderer.java`, `${A}items/${s.reg}_spawn_egg.json`, `${J}entity/${E}.java`, `${A}models/item/${s.reg}_spawn_egg.json`, ...(wild ? [`${D}neoforge/biome_modifier/${s.reg}_biome_modifier.json`] : [])] });
  console.log(`${s.name} : ${s.parts.reduce((n, p) => n + p.boxes.length, 0)} cubes, ${s.parts.length} pieces, ${anims.length} animations, texture ${W * 2}x${H * 2}`);
  preview(s, im);
  return [s.reg, im];
}
/** Boite de collision dans UraniumModEntities, si l'entite existait deja. */
function resize(s) { const f = `${J}init/UraniumModEntities.java`, t = mc.read(f), k = t.indexOf(`register("${s.reg}"`), j = t.indexOf('.sized(', k); if (k < 0 || j < 0) return; const e = t.indexOf(')', j); mc.write(f, t.slice(0, j) + `.sized(${s.size[0]}f, ${s.size[1]}f` + t.slice(e)); }
function preview(s, im) { if (!process.env.APERCU) return; const { render, mobQuads, poseAt } = require('./view.js'), o = { w: 420, h: 420, yaw: 28, pitch: 10 }; PREVIEW.push([s.reg, render(mobQuads(s.parts, im), o)], ...Object.entries(s.anims).filter(([, a]) => a.when && !a.loop).slice(0, 4).map(([n, a]) => [n, render(mobQuads(s.parts, im, poseAt(a, a.len * .45)), o)])); while (PREVIEW.length % 5) PREVIEW.push(['', new Img(8, 8)]); }
const PREVIEW = [];
module.exports = { mob, box, part, settle, unwrap, modelJava, animJava, xmlEq, M, PREVIEW };
