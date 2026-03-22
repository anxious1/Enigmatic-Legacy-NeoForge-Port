package com.aizistral.enigmaticlegacy.client;

import com.aizistral.enigmaticlegacy.gui.GUIUtils;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;

import net.client.intro.subtitles.IntroSubtitleSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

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
		if (event.player == Minecraft.getInstance().player) {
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
	public void onOverlayRender(RenderGuiEvent.Post event) {
		if (Minecraft.getInstance().screen != null || this.currentQuote == null || this.delayTicks > 0)
			return;

		this.drawQuote(event.getGuiGraphics(), event.getWindow());
	}

	@SubscribeEvent
	public void onScreenRender(ScreenEvent.Render.Post event) {
		if (this.currentQuote != null && this.delayTicks <= 0) {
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


}
