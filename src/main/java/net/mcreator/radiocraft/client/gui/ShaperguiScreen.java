package net.mcreator.radiocraft.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.mcreator.radiocraft.world.inventory.ShaperguiMenu;
import net.mcreator.radiocraft.procedures.RcshaperprogressProcedure;
import net.mcreator.radiocraft.procedures.RcreppowerProcedure;
import net.mcreator.radiocraft.init.RadiocraftModScreens;

import com.mojang.blaze3d.platform.InputConstants;

public class ShaperguiScreen extends AbstractContainerScreen<ShaperguiMenu> implements RadiocraftModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	private static final Identifier BACKGROUND = Identifier.parse("radiocraft:textures/screens/shapergui.png");
	private static final Identifier SPRITE_0 = Identifier.parse("radiocraft:textures/screens/rc_arrow.png");
	private static final Identifier SPRITE_1 = Identifier.parse("radiocraft:textures/screens/rc_bar_energy.png");

	public ShaperguiScreen(ShaperguiMenu container, Inventory inventory, Component text) {
		super(container, inventory, text, 280, 240);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		menuStateUpdateActive = false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, SPRITE_0, this.leftPos + 116, this.topPos + 54, 0, Mth.clamp((int) RcshaperprogressProcedure.execute(world, x, y, z) * 38, 0, 304), 38, 38, 38, 342);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, SPRITE_1, this.leftPos + 200, this.topPos + 42, 0, Mth.clamp((int) RcreppowerProcedure.execute(world, x, y, z) * 50, 0, 1000), 50, 50, 50, 1050);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = InputConstants.getKey(event).getValue();
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
		guiGraphics.text(this.font, Component.translatable("gui.radiocraft.shapergui.label_title"), 14, 10, -3550246, false);
		guiGraphics.text(this.font, Component.translatable("gui.radiocraft.shapergui.label_fe"), 219, 93, -3550246, false);
	}

	@Override
	public void init() {
		super.init();
	}
}