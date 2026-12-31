package utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

/**
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class ImageConversion { 

	/*
	 * Convert images in a folder from File[] to byte[]
	 */
	public static List<byte[]> convertFileFolderToByteArray(File[] biggerimgList) throws IOException {

		List<byte[]> folderConverted = new ArrayList<byte[]>();
		for (File f : biggerimgList) {
			if (f.getName().endsWith(".png") && f != null) {
				byte[] imageinByte = convertFileToByteArray(f);
				folderConverted.add(imageinByte);
			}
		}
		return folderConverted;
	}

	/*
	 * Convert from File to byte array
	 */
	public static byte[] convertFileToByteArray(File img) throws IOException {
		byte[] imageinByte = null;
		if (img.getName().endsWith(".png") && img != null) {

			BufferedImage originalImage = ImageIO.read(img);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(originalImage, "png", baos);
			baos.flush();
			imageinByte = baos.toByteArray();
			baos.close();
		} else
			System.out.println("Image must be .png type.");

		return imageinByte;
	}

	/*
	 * Convert byte array to BufferedImage
	 */
	public static BufferedImage convertByteToBuffered(byte[] img) { // Correcto

		InputStream in = new ByteArrayInputStream(img);
		BufferedImage bImageFromConvert = null;
		try {
			bImageFromConvert = ImageIO.read(in);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return bImageFromConvert;

	}



	/*
	 * Convert from byte [] to File
	 */
	public static File convertByteToFile(byte[] img) {
		InputStream in = new ByteArrayInputStream(img);
		BufferedImage bImageFromConvert;
		File outputfile = new File("image.png");
		try {
			bImageFromConvert = ImageIO.read(in);
			ImageIO.write(bImageFromConvert, "png", outputfile);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return outputfile;
	}

	
	/*
	 * Convert from BufferedImage to File
	 */
	public static File convertBufferedToFile(BufferedImage img, String name) {
		File file = new File(name);
		try {
			ImageIO.write(img, "png", file);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return file;
	}

}
