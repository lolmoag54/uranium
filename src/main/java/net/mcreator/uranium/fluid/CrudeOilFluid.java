package net.mcreator.uranium.fluid;

import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;

import net.mcreator.uranium.init.UraniumModItems;
import net.mcreator.uranium.init.UraniumModFluids;
import net.mcreator.uranium.init.UraniumModFluidTypes;
import net.mcreator.uranium.init.UraniumModBlocks;

public abstract class CrudeOilFluid extends BaseFlowingFluid {
	public static final BaseFlowingFluid.Properties PROPERTIES = new BaseFlowingFluid.Properties(() -> UraniumModFluidTypes.CRUDE_OIL_TYPE.get(), () -> UraniumModFluids.CRUDE_OIL.get(), () -> UraniumModFluids.FLOWING_CRUDE_OIL.get())
			.explosionResistance(100f).tickRate(20).levelDecreasePerBlock(2).slopeFindDistance(3).bucket(() -> UraniumModItems.CRUDE_OIL_BUCKET.get()).block(() -> (LiquidBlock) UraniumModBlocks.CRUDE_OIL.get());

	private CrudeOilFluid() {
		super(PROPERTIES);
	}

	@Override
	public ParticleOptions getDripParticle() {
		return ParticleTypes.ASH;
	}

	public static class Source extends CrudeOilFluid {
		public int getAmount(FluidState state) {
			return 8;
		}

		public boolean isSource(FluidState state) {
			return true;
		}
	}

	public static class Flowing extends CrudeOilFluid {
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