package net.mcreator.radiocraft.fluid;

import org.apache.logging.log4j.core.util.Source;

import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;

import net.mcreator.radiocraft.init.RadiocraftModItems;
import net.mcreator.radiocraft.init.RadiocraftModFluids;
import net.mcreator.radiocraft.init.RadiocraftModFluidTypes;
import net.mcreator.radiocraft.init.RadiocraftModBlocks;

public abstract class SulfuricacidFluid extends BaseFlowingFluid {
	public static final BaseFlowingFluid.Properties PROPERTIES = new BaseFlowingFluid.Properties(() -> RadiocraftModFluidTypes.SULFURICACID_TYPE.get(), () -> RadiocraftModFluids.SULFURICACID.get(),
			() -> RadiocraftModFluids.FLOWING_SULFURICACID.get()).explosionResistance(100f).slopeFindDistance(5).bucket(() -> RadiocraftModItems.SULFURICACID_BUCKET.get()).block(() -> (LiquidBlock) RadiocraftModBlocks.SULFURICACID.get());

	private SulfuricacidFluid() {
		super(PROPERTIES);
	}

	@Override
	public ParticleOptions getDripParticle() {
		return ParticleTypes.ASH;
	}

	public static class Source extends SulfuricacidFluid {
		public int getAmount(FluidState state) {
			return 8;
		}

		public boolean isSource(FluidState state) {
			return true;
		}
	}

	public static class Flowing extends SulfuricacidFluid {
		protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}

		public int getAmount(FluidState state) {
			return state.getValue(LEVEL);
		}

		public boolean isSource(FluidState state) {
			return false;
		}
	}
}