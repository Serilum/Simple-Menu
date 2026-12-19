package com.serilum.simplemenu.util;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.NativeImage;
import com.serilum.collective.functions.DataFunctions;
import com.serilum.simplemenu.config.ConfigHandler;
import com.serilum.simplemenu.data.Constants;
import com.serilum.simplemenu.data.Variables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.IoSupplier;
import org.lwjgl.sdl.SDLSurface;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Surface;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Util {
	private static final String rootConfigPath = DataFunctions.getConfigDirectory() + File.separator + Reference.MOD_ID;
	private static final String backgroundPath = rootConfigPath + File.separator + "background";
	private static final String iconPath = rootConfigPath + File.separator + "icon";
	private static final String logoPath = rootConfigPath + File.separator + "logo";

	private static final File rootConfigDir = new File(rootConfigPath);
	private static final File backgroundDir = new File(backgroundPath);
	private static final File iconDir = new File(iconPath);
	private static final File logoDir = new File(logoPath);

	public static final int fullLogoHeight = 64;

	public static void init() {
		Constants.logger.info(Constants.logPrefix + "Initiating.");

		if (!rootConfigDir.isDirectory()) { rootConfigDir.mkdirs(); }
		if (!backgroundDir.isDirectory()) { backgroundDir.mkdirs(); }
		if (!iconDir.isDirectory()) { iconDir.mkdirs(); }
		if (!logoDir.isDirectory()) { logoDir.mkdirs(); }
	}

	public static void initTextureData() throws IOException {
		Constants.logger.info(Constants.logPrefix + "Loading texture data.");

		String logoFilePath = logoPath + File.separator + "logo.png";
		File logoFile = new File(logoFilePath);
		if (!logoFile.exists()) {
			InputStream defaultLogoInputStream = Minecraft.getInstance().getResourceManager().open(Identifier.fromNamespaceAndPath("minecraft", "textures/gui/title/minecraft.png"));

			BufferedImage defaultLogoBufferedImage = ImageIO.read(defaultLogoInputStream);
			ImageIO.write(defaultLogoBufferedImage, "png", logoFile);

			Constants.logger.warn(Constants.logPrefix + "Copied the default Minecraft logo to: " + logoFilePath);
		}
		if (ConfigHandler.replaceMainMenuLogo) {
			Identifier logoIdentifier = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "logo");

			InputStream logoInputStream = new FileInputStream(logoFile);
			NativeImage logoNativeImage = NativeImage.read(logoInputStream);
			TextureResources logoTexture = TextureResources.from2dImage(logoIdentifier::toString, logoNativeImage);

			Minecraft.getInstance().getTextureManager().registerProvider(logoIdentifier, new ExternalTextureProvider(logoTexture));

			logoNativeImage.close();

			Variables.loadedLogoImage = true;
		}


		String logoEditionFilePath = logoPath + File.separator + "edition.png";
		File logoEditionFile = new File(logoEditionFilePath);
		if (!logoEditionFile.exists()) {
			InputStream defaultEditionInputStream = Minecraft.getInstance().getResourceManager().open(Identifier.fromNamespaceAndPath("minecraft", "textures/gui/title/edition.png"));

			BufferedImage defaultEditionBufferedImage = ImageIO.read(defaultEditionInputStream);
			ImageIO.write(defaultEditionBufferedImage, "png", logoEditionFile);

			Constants.logger.warn(Constants.logPrefix + "Copied default Edition logo to: " + logoEditionFilePath);
		}
		if (ConfigHandler.replaceMainMenuEditionLogo) {
			Identifier editionIdentifier = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "edition");

			InputStream logoEditionInputStream = new FileInputStream(logoEditionFile);
			NativeImage logoEditionNativeImage = NativeImage.read(logoEditionInputStream);
			TextureResources logoEditionTexture = TextureResources.from2dImage(editionIdentifier::toString, logoEditionNativeImage);

			Minecraft.getInstance().getTextureManager().registerProvider(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "edition"), new ExternalTextureProvider(logoEditionTexture));

			logoEditionNativeImage.close();

			Variables.loadedLogoEditionImage = true;
		}


		String backgroundFilePath = backgroundPath + File.separator + "background.png";
		File backgroundFile = new File(backgroundFilePath);
		if (!backgroundFile.exists()) {
			BufferedImage emptyBackgroundImage = new BufferedImage(1920, 1080, BufferedImage.TYPE_INT_ARGB);

			Graphics2D g2d = emptyBackgroundImage.createGraphics();
			g2d.setComposite(AlphaComposite.Clear);
			g2d.fillRect(0, 0, 1920, 1080);

			ImageIO.write(emptyBackgroundImage, "png", backgroundFile);

			Constants.logger.warn(Constants.logPrefix + "Generated a default background in: " + backgroundFilePath);
		}

		if (ConfigHandler.setCustomBackground) {
			Identifier backgroundIdentifier = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "background");

			File customBackgroundFile = getCustomBackgroundFile(backgroundFile);
			BufferedImage backgroundBufferedImage = ImageIO.read(customBackgroundFile);
			if (backgroundBufferedImage == null) {
				Constants.logger.warn(Constants.logPrefix + "Unable to read the custom background, it should be a PNG or JPG image: " + customBackgroundFile.getPath());
				return;
			}

			NativeImage backgroundNativeImage = toNativeImage(backgroundBufferedImage);
			TextureResources backgroundTexture = TextureResources.from2dImage(backgroundIdentifier::toString, backgroundNativeImage);

			Minecraft.getInstance().getTextureManager().registerProvider(backgroundIdentifier, new ExternalTextureProvider(backgroundTexture));

			backgroundNativeImage.close();

			Variables.loadedBackgroundImage = true;
		}
	}

	public static File getCustomBackgroundFile(File pngBackgroundFile) {
		File jpgBackgroundFile = new File(backgroundPath + File.separator + "background.jpg");
		if (jpgBackgroundFile.exists()) {
			return jpgBackgroundFile;
		}

		File jpegBackgroundFile = new File(backgroundPath + File.separator + "background.jpeg");
		if (jpegBackgroundFile.exists()) {
			return jpegBackgroundFile;
		}

		return pngBackgroundFile;
	}

	public static NativeImage toNativeImage(BufferedImage bufferedImage) throws IOException {
		ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
		ImageIO.write(bufferedImage, "png", pngOutputStream);

		return NativeImage.read(new ByteArrayInputStream(pngOutputStream.toByteArray()));
	}

	public static boolean shouldShowFullCustomLogo() {
		return ConfigHandler.showFullCustomLogo && ConfigHandler.replaceMainMenuLogo && Variables.loadedLogoImage;
	}

	public static int getEditionYBelowFullLogo(int vanillaEditionY) {
		int vanillaLogoHeight = 44;
		int vanillaEditionOverlap = 7;
		return vanillaEditionY - vanillaLogoHeight + vanillaEditionOverlap + fullLogoHeight;
	}

	public static void openUrl(String url) {
		try {
			Blaze3D.openUri(new URI(url));
		} catch (URISyntaxException ex) {
			Constants.logger.warn(Constants.logPrefix + "Unable to open custom URL: " + url);
		}
	}

	public static void processCustomWindowIcon() {
		try {
			File icon16x16 = new File(iconPath + File.separator + "/icon_16x16.png");
			File icon32x32 = new File(iconPath + File.separator + "/icon_32x32.png");

			if (!icon16x16.exists() || !icon32x32.exists()) {
				List<IoSupplier<InputStream>> defaultIconList = IconSet.RELEASE.getStandardIcons(Minecraft.getInstance().getVanillaPackResources().fullResources());
				for (IoSupplier<InputStream> defaultIcon : defaultIconList) {
					InputStream iconInputStream = defaultIcon.get();

					BufferedImage defaultIconBufferedImage = ImageIO.read(iconInputStream);

					int iconWidth = defaultIconBufferedImage.getWidth();
					if (iconWidth == 16) {
						ImageIO.write(defaultIconBufferedImage, "png", icon16x16);
					}
					else if (iconWidth == 32) {
						ImageIO.write(defaultIconBufferedImage, "png", icon32x32);
					}
				}

				Constants.logger.info(Constants.logPrefix + "No custom icons found. Copied default to: " + iconPath);
				return;
			}

			if (!ConfigHandler.setCustomWindowIcon) {
				return;
			}


			BufferedImage bi16x16 = ImageIO.read(icon16x16);
			BufferedImage bi32x32 = ImageIO.read(icon32x32);

			if ((bi16x16.getHeight() != 16) || (bi16x16.getWidth() != 16) || (bi32x32.getHeight() != 32) || (bi32x32.getWidth() != 32)) {
				Constants.logger.warn(Constants.logPrefix + "Custom window icon enabled, but icon images have incorrect dimensions.");
				return;
			}

			List<IoSupplier<InputStream>> iconList = Arrays.asList(IoSupplier.create(icon16x16.toPath()), IoSupplier.create(icon32x32.toPath()));
			List<NativeImage> nativeImages = new ArrayList<NativeImage>(iconList.size());

			try {
				SDL_Surface primarySurface = createIconSurface(iconList.get(0), nativeImages);
				if (primarySurface == null) {
					Constants.logger.warn(Constants.logPrefix + "Unable to create the surface for the custom window icon.");
					return;
				}

				for (IoSupplier<InputStream> icon : iconList.subList(1, iconList.size())) {
					SDL_Surface surface = createIconSurface(icon, nativeImages);
					if (surface == null) {
						continue;
					}

					SDLSurface.SDL_AddSurfaceAlternateImage(primarySurface, surface);
					SDLSurface.SDL_DestroySurface(surface);
				}

				SDLVideo.SDL_SetWindowIcon(Minecraft.getInstance().getWindow().handle(), primarySurface);
				SDLSurface.SDL_DestroySurface(primarySurface);
			}
			finally {
				nativeImages.forEach(NativeImage::close);
			}

			Variables.loadedIconImage = true;
		}
		catch (IOException ex) {
			Constants.logger.warn(Constants.logPrefix + "IOException when setting the custom window icon.");
		}
	}

	private static SDL_Surface createIconSurface(IoSupplier<InputStream> iconSupplier, List<NativeImage> nativeImages) throws IOException {
		NativeImage nativeImage = NativeImage.read(iconSupplier.get());
		nativeImages.add(nativeImage);

		return SDLSurface.SDL_CreateSurfaceFrom(nativeImage.getWidth(), nativeImage.getHeight(), 376840196, nativeImage.getPixelBytes(), nativeImage.getWidth() * 4);
	}
}
