// Reacteur a fission en 5 x 5 x 5 (2026-12-28, demande de Frivolus : « retire le reacteur existant et remplace-le par une structure entiere »).
// node tools/atelier/fission.js [planche.png]   (MCreator FERME, puis structures.js). Le grand modele est dans structures.js, la logique dans UraniumReactor.java.
// Le bloc « reactor » garde son nom de registre : les reacteurs deja poses deviennent le pupitre de la nouvelle structure, avec leur combustible.
const mc = require('./mc.js'), { cube: c, block, model, blockModel, sheet, BOARD, M, FACES } = require('./blocks.js'), { hex, mul, h2, fbm } = require('./art.js'), { A, J } = mc;
const P = '~/energy/reactor', TAB = 'Energycreativetab', paint = M.paint, T = { thin: true };
const FONT = { R: '110101110101101', E: '111100110100111', A: '010101111101101', C: '011100100100011', T: '111010010010010', O: '010101101101010' };
const label = txt => (x, y, w, h) => { const L = txt.length * 4 - 1, k = Math.max(1, Math.floor(Math.min((w - 2) / L, (h - 2) / 5))), i = Math.floor((x - Math.floor((w - L * k) / 2)) / k), j = Math.floor((y - Math.floor((h - 5 * k) / 2)) / k); return i >= 0 && j >= 0 && j < 5 && i < L && i % 4 < 3 && FONT[txt[i >> 2]][j * 3 + i % 4] === '1' ? [...hex('#d8d4c0'), 0] : [...hex(x === 0 || y === 0 || x === w - 1 || y === h - 1 ? '#4b525a' : '#15181c'), 0]; };
const graph = col => (x, y, w, h, s) => { if (x === 0 || y === 0 || x === w - 1 || y === h - 1) return [...hex('#59626c'), 0]; const v = Math.round(h * (.5 + .28 * Math.sin(x * .5 + s) * Math.cos(x * .19))); return y === v || y === v + 1 ? [...hex(col), 1] : [...hex((x % 5 === 0 || y % 5 === 0) ? '#0f2a20' : '#081410'), .4]; };
/** Carter : tole peinte, cadre et boulons ; le trefle du mod reste dans les panneaux. */
const casing = (x, y, w, h, s) => { const e = Math.min(x, y, w - 1 - x, h - 1 - y), b = paint('#8f9799', .3)(x, y, 999, 999, s); if (e < 7) { const q = (Math.min(x, w - 1 - x) - 3) ** 2 + (Math.min(y, h - 1 - y) - 3) ** 2; return q <= 2 ? [...hex('#c8ced4'), 0] : [...mul(paint('#4a5462', .4)(x, y, 999, 999, s), e === 6 ? .5 : 1), 0]; } return y % 12 === 5 ? [...mul(b, .62), 0] : b; };
const BLUE = '#4fb4ff';

block('ReactorCasing', 'Reactor Casing', [c(0, 0, 0, 16, 16, 16, casing)], { rot: false, p: P, tab: TAB, seed: 71, hard: 4, resist: 30, tip: ['Walls and roof of the fission reactor.', 'Turbine glass works in its place.'] });
block('FuelChannel', 'Fuel Channel', [c(0, 0, 0, 16, 1.5, 16, M.dark), c(0, 14.5, 0, 16, 1.5, 16, M.dark), c(3, 1.5, 3, 10, 13, 10, M.glow(BLUE), { light: 12 }), ...[[1, 1], [12.4, 1], [1, 12.4], [12.4, 12.4]].map(([x, z]) => c(x, 1.5, z, 2.6, 13, 2.6, paint('#8f9799', .2))),
  ...[5, 7.4, 9.8].flatMap(x => [c(x, 1.5, 2.2, 1.2, 13, .8, M.steel, T), c(x, 1.5, 13, 1.2, 13, .8, M.steel, T), c(2.2, 1.5, x, .8, 13, 1.2, M.steel, T), c(13, 1.5, x, .8, 13, 1.2, M.steel, T)]), c(1.6, 7, 1.6, 12.8, 1.4, 12.8, M.lead, T)], { rot: false, p: P, tab: TAB, light: 7, seed: 72, hard: 4, resist: 30, tip: ['Three of them, one on another, in the center of the fission reactor.', 'The eight columns of air around them stay empty.'] });
block('ControlRodDrive', 'Control Rod Drive', [c(0, 0, 0, 16, 5, 16, casing), c(2, 5, 2, 12, 2, 12, paint('#3a4250', .4)), c(4, 7, 4, 8, 1.4, 8, paint('#566070', .3)), ...[[4.5, 4.5], [9.5, 4.5], [4.5, 9.5], [9.5, 9.5], [7, 7]].flatMap(([x, z]) => [c(x + .4, 8.4, z + .4, 1.2, 4, 1.2, M.steel), c(x, 12.4, z, 2, 3.2, 2, paint('#b5281e', .1))])], { rot: false, p: P, tab: TAB, seed: 73, hard: 4, resist: 30, tip: ['Middle of the roof of the fission reactor.', 'The rods rise with the power.'] });

// ------------------------------------------------------------------ le pupitre : l'ancien bloc « reactor »
const navy = paint('#3a4250', .4), slate = paint('#566070', .34);
const desk = [c(0, 0, 0, 16, 2, 16, paint('#6d6e6a', .3), { faces: { up: M.hazard } }), c(1, 2, 2, 14, 8, 13, navy), c(1, 10, 6, 14, 5, 9, navy), c(.5, 15, 5.5, 15, 1, 10, slate), c(1, 10, 2.4, 14, 1, 3.6, slate),
  c(2, 10.8, 5.4, 5.4, 3.8, .6, graph('#5ad8ff'), { ...T, light: 10 }), c(8.6, 10.8, 5.4, 5.4, 3.8, .6, graph('#5aff9a'), { ...T, light: 10 }), c(2.4, 5.6, 1.4, 11.2, 3, .6, M.gun, { ...T, faces: { north: label('REACTOR') } }), c(3, 3, 1.6, 10, 1.8, .4, M.lamps(['#ff4a3a', '#ffb03a', '#4fe06a', '#4f9cff']), { ...T, light: 8 }),
  c(6.4, 11, 3, 3.2, .6, 2.4, M.hazard, T), c(7, 11.6, 3.5, 2, 1.2, 1.4, paint('#b5281e', 0), T), c(2, 3, 14.9, 5, 6, .5, M.vent, T), c(9, 3, 14.9, 5, 9, .5, M.vent, T), c(.6, 4, 6, .5, 5, 6, M.vent, T), c(14.9, 4, 6, .5, 5, 6, M.vent, T)];
model('fission_console', desk, 74); blockModel('reactor', 'fission_console'); mc.json(`${A}models/item/reactor.json`, { parent: 'uranium:block/reactor', display: { thirdperson: { rotation: [10, -45, 170], translation: [0, 1.5, -2.75], scale: [.375, .375, .375] } } });
const NAME = 'Fission Reactor Controller', TIP = ['Fission reactor, 5 wide x 5 high x 5 deep: on the floor, middle of the front face.', 'Right-click: control room. It shows what is missing.'];
{
  const f = 'elements/Reactor.mod.json', o = JSON.parse(mc.read(f)), d = o.definition;
  Object.assign(d, { texture: 'fission_console', customModelName: 'fission_console:default', name: NAME, specialInformation: { fixedValue: TIP }, hasGravity: false });
  if (!d.customProperties.some(q => q.name === 'CUSTOM:formed')) d.customProperties.push({ name: 'CUSTOM:formed', type: 'logic', value: false });
  mc.json(f, o);
  mc.lang('block.uranium.reactor', NAME); mc.lang('item.uranium.reactor', NAME);
  TIP.forEach((s, i) => mc.lang(`block.uranium.reactor.description_${i}`, s));
  // la classe que MCreator ecrira : plus de gravite, une propriete de plus, un texte d'objet
  const j = `${J}block/ReactorBlock.java`; let t = mc.read(j).replace(/\r\n/g, '\n');
  if (!t.includes('FORMED')) {
    const cut = (a, b) => { const i = t.indexOf(a), k = t.indexOf(b, i); if (i < 0 || k < 0) throw new Error('repere absent : ' + a); t = t.slice(0, i) + t.slice(k); }, rep = (a, b) => { if (!t.includes(a)) throw new Error('repere absent : ' + a); t = t.replace(a, b); };
    rep('public class ReactorBlock extends FallingBlock implements EntityBlock', 'public class ReactorBlock extends Block implements EntityBlock');
    cut('\tpublic static final MapCodec<ReactorBlock> CODEC', '\tpublic ReactorBlock('); rep('import com.mojang.serialization.MapCodec;\n\n', '');
    rep('BURN = IntegerProperty.create("burn", 0, 100);\n', 'BURN = IntegerProperty.create("burn", 0, 100);\n\tpublic static final BooleanProperty FORMED = BooleanProperty.create("formed");\n\n');
    t = t.split('.setValue(BURN, 0)').join('.setValue(BURN, 0).setValue(FORMED, false)'); rep('builder.add(FACING, ON, BURN);', 'builder.add(FACING, ON, BURN, FORMED);');
    rep('import net.minecraft.world.item.context.BlockPlaceContext;\n', 'import net.minecraft.world.item.context.BlockPlaceContext;\nimport net.minecraft.world.item.component.TooltipDisplay;\nimport net.minecraft.world.item.TooltipFlag;\nimport net.minecraft.world.item.ItemStack;\nimport net.minecraft.world.item.Item;\nimport net.minecraft.world.item.BlockItem;\n');
    rep('import net.mcreator.uranium.block.entity.ReactorBlockEntity;\n', 'import net.mcreator.uranium.init.UraniumModBlocks;\nimport net.mcreator.uranium.block.entity.ReactorBlockEntity;\n\nimport java.util.function.Consumer;\n');
    t = t.trimEnd().replace(/\}$/, `
	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.REACTOR.get(), properties.stacksTo(16));
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.reactor.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.reactor.description_1"));
		}
	}
}
`).replace('import net.minecraft.world.item.Item;\n', ''); mc.write(j, t);
  }
  const i = `${J}init/UraniumModItems.java`; mc.write(i, mc.read(i).replace(/REACTOR = block\(UraniumModBlocks\.REACTOR, new Item\.Properties\(\)\.stacksTo\(16\)\);/, 'REACTOR = register("reactor", ReactorBlock.Item::new);'));
  const e = `${J}block/entity/ReactorBlockEntity.java`; mc.write(e, mc.read(e).replace('Component.literal("Fission reactor")', `Component.literal("${NAME}")`)); mc.write(j, mc.read(j).replace('Component.literal("Fission reactor")', `Component.literal("${NAME}")`));
}
// ------------------------------------------------------------------ recettes de la Faconneuse, canal d'irradiation
{
  const f = `${J}ShaperLogic.java`; mc.line(f, '        // 2026-12-28 : la coque du reacteur a fission', /"uranium:reactor", 1, 160/); let after = /la coque du reacteur a fission/;
  for (const r of ['"uranium:reactor_casing", 12, 64, 2, ".aaa.", "aPBPa", "aAfAa", "aPBPa", ".aaa."', '"uranium:fuel_channel", 1, 96, 1, "aaaaa", "aZ.Za", "aZ.Za", "aZ.Za", "aaaaa"', '"uranium:control_rod_drive", 1, 96, 1, ".C.C.", "aCiCa", "aAzAa", "aA.Aa", "aA.Aa"']) { mc.line(f, `        add(list, ${r});`, after); after = new RegExp(r.slice(0, 26)); }
  const p = 'procedures/IrradiationchanneltickProcedure.java'; let t = mc.read(J + p);
  if (!t.includes('UraniumReactor.flux')) {
    const n = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(/\r?\n/), a = ls.findIndex(l => /if \(\(getPropertyByName\(\(world\.getBlockState\(BlockPos\.containing\(x \+ 1, y, z\)/.test(l)); let b = a; while (!ls[b].trimEnd().endsWith('{')) b++;
    if (a < 0) throw new Error('canal d\'irradiation : repere absent'); ls.splice(a, b - a + 1, '\t\t\t\tif (UraniumReactor.flux(world, x, y, z)) { // code verrouille : le reacteur a fission est une structure, n\'importe laquelle de ses faces compte'); t = ls.join(n);
    for (const fn of ['private static double getBlockNBTNumber', 'private static boolean getBlockNBTLogic']) { const i = t.indexOf('\t' + fn), k = t.indexOf(`${n}\t}${n}`, i) + n.length * 2 + 2; if (i > 0) t = t.slice(0, i).trimEnd() + n + (t.slice(k).trim() === '}' ? '' : n) + t.slice(k); }
    t = t.replace('import net.mcreator.uranium.init.UraniumModItems;', `import net.mcreator.uranium.init.UraniumModItems;${n}import net.mcreator.uranium.UraniumReactor;`); mc.write(J + p, t);
  }
  mc.R.mod_elements.find(e => e.name === 'Irradiationchanneltick').locked_code = true;
}
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 4, cell: 300 });
