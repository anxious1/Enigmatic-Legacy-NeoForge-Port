package com.aizistral.enigmaticlegacy.client;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.gui.GUIUtils;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.client.intro.subtitles.IntroSubtitleSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class QuoteHandler {
	public static final QuoteHandler INSTANCE = new QuoteHandler();
	private static final RandomSource RANDOM = RandomSource.create();
	private static final int TEXT_COLOR = 0xFFFFFF;
	private static final int BACKGROUND_COLOR = 0x000000;
	private static final int PAD_X = 8;
	private static final int PAD_Y = 6;
	private static final int TEXT_MIN_ALPHA = 5;
	private static final int BACKGROUND_MIN_ALPHA = 5;
	private static final long TEXT_FADE_IN_MILLIS = 300L;
	private static final long TEXT_FADE_OUT_MILLIS = 500L;
	private static final long BACKGROUND_FADE_IN_MILLIS = 150L;
	private static final long BACKGROUND_FADE_OUT_MILLIS = 250L;
	private static final long CHAINED_TEXT_FADE_OUT_MILLIS = 200L;
	private static final long CHAINED_BACKGROUND_FADE_OUT_MILLIS = 100L;
	private static final long MIN_REMAINING_MILLIS = 16L;
	private static final ResourceLocation[] EYE_ANIMATION_IN = makeEyeAnimationFrames("in", "in", 12);
	private static final ResourceLocation[] EYE_ANIMATION_LOOP = makeEyeAnimationFrames("loop", "loop", 20);
	private static final ResourceLocation[] EYE_ANIMATION_OUT = makeEyeAnimationFrames("out", "out", 11);
	private static final AnimatedScreenEffect SLUMBERING_EYE_EFFECT = new AnimatedScreenEffect(EYE_ANIMATION_IN,
			EYE_ANIMATION_LOOP, EYE_ANIMATION_OUT);
	private Quote currentQuote = null;
	private long startedPlaying = -1;
	private int delayTicks = -1;
	private boolean shownExperimentalInfo = false;

	private QuoteHandler() {
		// NO-OP
	}

	private double getPlayTime() {
		long millis = System.currentTimeMillis() - this.startedPlaying;
		return ((double)millis) / 1000;
	}

	public void playQuote(Quote quote, int delayTicks) {
		if (this.currentQuote == null) {
			this.currentQuote = quote;
			this.delayTicks = delayTicks;
		}
	}

	@SubscribeEvent
	public void onPlayerTick(PlayerTickEvent event) {
		if (event.getEntity() == Minecraft.getInstance().player) {
			if (this.delayTicks > 0 && !(Minecraft.getInstance().screen instanceof LevelLoadingScreen)
					&& !(Minecraft.getInstance().screen instanceof ReceivingLevelScreen)) {
				this.delayTicks--;

				if (this.delayTicks == 0) {
					SimpleSoundInstance instance = new SimpleSoundInstance(this.currentQuote.getSound().getLocation(),
							SoundSource.VOICE, 0.7F, 1, RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);

					Minecraft.getInstance().getSoundManager().play(instance);

					this.startedPlaying = System.currentTimeMillis();
				}
			}
		}
	}

	@SubscribeEvent
	public void onOverlayRenderPre(RenderGuiEvent.Pre event) {
		this.renderSlumberingEyeAnimation(event.getGuiGraphics(), Minecraft.getInstance().getWindow(),
				this.currentQuote != null && this.delayTicks <= 0 && Minecraft.getInstance().screen == null);
	}

	@SubscribeEvent
	public void onOverlayRender(RenderGuiEvent.Post event) {
		if (this.shouldClearForContext()) {
			this.clearQuote();
			return;
		}

		if (Minecraft.getInstance().screen != null || this.currentQuote == null || this.delayTicks > 0)
			return;

		this.drawQuote(event.getGuiGraphics(), Minecraft.getInstance().getWindow());
	}

	@SubscribeEvent
	public void onScreenRenderPre(ScreenEvent.Render.Pre event) {
		this.renderSlumberingEyeAnimation(event.getGuiGraphics(), Minecraft.getInstance().getWindow(),
				this.currentQuote != null && this.delayTicks <= 0
						&& this.shouldRenderOnScreen(Minecraft.getInstance().screen));
	}

	@SubscribeEvent
	public void onScreenRender(ScreenEvent.Render.Post event) {
		if (this.shouldClearForContext()) {
			this.clearQuote();
			return;
		}

		if (this.currentQuote != null && this.delayTicks <= 0
				&& this.shouldRenderOnScreen(Minecraft.getInstance().screen)) {
			this.drawQuote(event.getGuiGraphics(), Minecraft.getInstance().getWindow());
			Minecraft.getInstance().getSoundManager().resume();
		}
	}

	private void sendExperimentalInfo(Player player) {
		//		if (!this.shownExperimentalInfo) {
		//			player.sendMessage(Component.translatable("message.enigmaticlegacy.voiceover_experimental")
		//					.setStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent(
		//							Action.OPEN_URL, "https://discord.gg/fuWK8ns"))), Util.NIL_UUID);
		//
		//			this.shownExperimentalInfo = true;
		//		}
	}

	private void drawQuote(GuiGraphics graphics, Window window) {
		long elapsedMillis = System.currentTimeMillis() - this.startedPlaying;
		long durationMillis = Math.round(this.currentQuote.getSubtitles().getDuration() * 1000.0);
		long remainingMillis = durationMillis - elapsedMillis;

		if (remainingMillis <= MIN_REMAINING_MILLIS) {
			if (Quote.NARRATOR_INTROS.contains(this.currentQuote) && Minecraft.getInstance().player != null) {
				this.sendExperimentalInfo(Minecraft.getInstance().player);
			}

			this.currentQuote = null;
			this.startedPlaying = this.delayTicks = -1;
			return;
		}

		if (this.getPlayTime() < 0.05)
			return;

		if (!IntroSubtitleSettings.areSubtitlesEnabled())
			return;

		Subtitles subtitles = this.currentQuote.getSubtitles();
		Font font = Minecraft.getInstance().font;
		float scale = this.getEffectiveSubtitleScale(window.getGuiScaledWidth(), window.getGuiScaledHeight());
		int wrapWidth = Math.max(80, Math.round(260.0F / scale));
		String currentLine = subtitles.getLine(this.getPlayTime());
		String[] text = SuperpositionHandler.wrapString(currentLine, font, wrapWidth);
		double nextLineTime = this.getNextLineTime(subtitles, this.getPlayTime());
		boolean hasQueuedLine = nextLineTime >= 0.0D;
		long effectiveRemainingMillis = remainingMillis;

		if (hasQueuedLine) {
			long nextLineMillis = Math.max(0L, Math.round((nextLineTime - this.getPlayTime()) * 1000.0D));
			effectiveRemainingMillis = Math.min(effectiveRemainingMillis, nextLineMillis);
		}

		int textAlpha = this.computeAlpha(elapsedMillis, effectiveRemainingMillis, TEXT_FADE_IN_MILLIS,
				hasQueuedLine ? CHAINED_TEXT_FADE_OUT_MILLIS : TEXT_FADE_OUT_MILLIS);
		int backgroundAlpha = this.computeAlpha(elapsedMillis, effectiveRemainingMillis, BACKGROUND_FADE_IN_MILLIS,
				hasQueuedLine ? CHAINED_BACKGROUND_FADE_OUT_MILLIS : BACKGROUND_FADE_OUT_MILLIS);

		if (textAlpha < TEXT_MIN_ALPHA && backgroundAlpha < BACKGROUND_MIN_ALPHA)
			return;

		PoseStack stack = graphics.pose();
		int lineSpacing = font.lineHeight + 2;
		int textWidth = SuperpositionHandler.greatestWidth(font, text);
		int textHeight = lineSpacing * text.length;
		int anchorBottomY = this.getSubtitleAnchorBottomY(window.getGuiScaledHeight());
		float centerX = window.getGuiScaledWidth() / (2.0F * scale);
		float baselineY = anchorBottomY / scale;
		int textLeft = Math.round(centerX - textWidth / 2.0F);
		int textTop = Math.round(baselineY - textHeight);
		int fromX = textLeft - PAD_X;
		int fromY = textTop - PAD_Y;
		int toX = textLeft + textWidth + PAD_X;
		int toY = Math.round(baselineY + PAD_Y);

		stack.pushPose();
		stack.scale(scale, scale, 1F);

		int backgroundLayer1 = this.withAlpha(BACKGROUND_COLOR, backgroundAlpha * 0.06F);
		int backgroundLayer2 = this.withAlpha(BACKGROUND_COLOR, backgroundAlpha * 0.08F);
		int backgroundLayer3 = this.withAlpha(BACKGROUND_COLOR, backgroundAlpha * 0.10F);
		int textColor = this.withAlpha(TEXT_COLOR, textAlpha);

		GUIUtils.drawGradientRect(stack.last().pose(), 0, fromX - 8, fromY - 8, toX + 8, toY + 8, backgroundLayer1, backgroundLayer1);
		GUIUtils.drawGradientRect(stack.last().pose(), 0, fromX - 6, fromY - 6, toX + 6, toY + 6, backgroundLayer2, backgroundLayer2);
		GUIUtils.drawGradientRect(stack.last().pose(), 0, fromX - 4, fromY - 4, toX + 4, toY + 4, backgroundLayer3, backgroundLayer3);

		int counter = 0;
		for (String line : text) {
			graphics.drawString(font, line, Math.round(centerX - font.width(line) / 2.0F), textTop +
					(counter * lineSpacing), textColor, true);
			counter++;
		}

		stack.popPose();
	}

	private void renderSlumberingEyeAnimation(GuiGraphics graphics, Window window, boolean active) {
		Minecraft mc = Minecraft.getInstance();

		if (mc.player == null || mc.level == null)
			return;

		SLUMBERING_EYE_EFFECT.update(active, mc.player.tickCount);
		ResourceLocation frame = SLUMBERING_EYE_EFFECT.getCurrentFrameTexture();

		if (frame == null)
			return;

		int screenWidth = window.getGuiScaledWidth();
		int screenHeight = window.getGuiScaledHeight();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		graphics.blit(frame, 0, 0, 0.0F, 0.0F, screenWidth, screenHeight, screenWidth, screenHeight);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.disableBlend();
	}

	private boolean shouldClearForContext() {
		Minecraft mc = Minecraft.getInstance();
		return this.currentQuote != null && (mc.level == null || mc.player == null);
	}

	private boolean shouldRenderOnScreen(Screen screen) {
		return !(screen instanceof AbstractContainerScreen<?>) && !(screen instanceof PauseScreen)
				&& !(screen instanceof TitleScreen);
	}

	private void clearQuote() {
		this.currentQuote = null;
		this.startedPlaying = this.delayTicks = -1;
	}

	private int computeAlpha(long elapsedMillis, long remainingMillis, long fadeInMillis, long fadeOutMillis) {
		float fadeIn = Math.min(1.0F, elapsedMillis / (float) fadeInMillis);
		float fadeOut = Math.min(1.0F, remainingMillis / (float) fadeOutMillis);
		return Math.max(0, Math.min(255, Math.round(255.0F * Math.min(fadeIn, fadeOut))));
	}

	private double getNextLineTime(Subtitles subtitles, double currentTime) {
		double bestTime = Double.MAX_VALUE;

		for (double time : subtitles.getTimestamps()) {
			if (time > currentTime && time < bestTime) {
				bestTime = time;
			}
		}

		return bestTime == Double.MAX_VALUE ? -1.0D : bestTime;
	}

	private float getEffectiveSubtitleScale(int width, int height) {
		float adaptiveWindowFactor = this.getAdaptiveWindowFactor(width, height);
		return Math.max(0.75F, IntroSubtitleSettings.getSubtitleScale() * adaptiveWindowFactor);
	}

	private float getAdaptiveWindowFactor(int width, int height) {
		float widthFactor = width / 480.0F;
		float heightFactor = height / 270.0F;
		return Mth.clamp(Math.min(widthFactor, heightFactor), 0.72F, 1.0F);
	}

	private int getSubtitleAnchorBottomY(int screenHeight) {
		float progress = Mth.clamp(screenHeight / 360.0F, 0.0F, 1.0F);
		int offset = Math.round(Mth.lerp(progress, 58.0F, 90.0F));
		return screenHeight - offset - 5;
	}

	private int withAlpha(int color, float alpha) {
		int alphaInt = Math.max(0, Math.min(255, Math.round(alpha)));
		return color | (alphaInt << 24);
	}

	private static ResourceLocation[] makeEyeAnimationFrames(String phase, String prefix, int count) {
		ResourceLocation[] frames = new ResourceLocation[count];

		for (int i = 0; i < count; i++) {
			frames[i] = new ResourceLocation(EnigmaticLegacy.MODID,
					String.format("textures/gui/slumbering_eye_quote/%s/%s_%05d.png", phase, prefix, i));
		}

		return frames;
	}

	private static class AnimatedScreenEffect {
		private final ResourceLocation[] inFrames;
		private final ResourceLocation[] loopFrames;
		private final ResourceLocation[] outFrames;
		private EffectPhase phase = EffectPhase.IDLE;
		private int frame = 0;
		private int lastTick = -1;

		private AnimatedScreenEffect(ResourceLocation[] inFrames, ResourceLocation[] loopFrames,
				ResourceLocation[] outFrames) {
			this.inFrames = inFrames;
			this.loopFrames = loopFrames;
			this.outFrames = outFrames;
		}

		private void update(boolean active, int gameTick) {
			if (this.lastTick == gameTick)
				return;

			this.lastTick = gameTick;

			if (active) {
				this.updateActive();
			} else {
				this.updateInactive();
			}
		}

		private ResourceLocation getCurrentFrameTexture() {
			return switch (this.phase) {
				case IN -> this.inFrames[this.frame];
				case LOOP -> this.loopFrames[this.frame];
				case OUT -> this.outFrames[this.frame];
				case IDLE -> null;
			};
		}

		private void updateActive() {
			switch (this.phase) {
				case IDLE, OUT -> {
					this.phase = EffectPhase.IN;
					this.frame = 0;
				}
				case IN -> this.advanceIn();
				case LOOP -> this.frame = (this.frame + 1) % this.loopFrames.length;
			}
		}

		private void updateInactive() {
			switch (this.phase) {
				case IDLE -> {
					// NO-OP
				}
				case OUT -> this.advanceOut();
				case IN, LOOP -> {
					this.phase = EffectPhase.OUT;
					this.frame = 0;
				}
			}
		}

		private void advanceIn() {
			this.frame++;

			if (this.frame >= this.inFrames.length) {
				this.phase = EffectPhase.LOOP;
				this.frame = 0;
			}
		}

		private void advanceOut() {
			this.frame++;

			if (this.frame >= this.outFrames.length) {
				this.phase = EffectPhase.IDLE;
				this.frame = 0;
			}
		}
	}

	private enum EffectPhase {
		IDLE,
		IN,
		LOOP,
		OUT
	}

}
