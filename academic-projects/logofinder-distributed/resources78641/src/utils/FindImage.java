package utils;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class FindImage {
	
	private static final String NORMAL_TYPE = "simple";
	private static final String ROTATION = "rotation";

	/*
	 * Search Algorithm: Analyses pixel by pixel until find one that matches the
	 * first pixel of subimage. If match exists, tests the match between the last
	 * pixels of both images. If true, analyzes this part of the bigger image in
	 * detail, through a cutted subimage.
	 */
	public List<List<Point>> searchMatchPoints(String searchType, byte[] subimg, byte[] biggerimg) throws IOException {

		List<List<Point>> matchPointsList = new ArrayList<>(); // save all matches in one image
		List<Point> temp; // save one match in one image

		BufferedImage subImg = ImageConversion.convertByteToBuffered(subimg);
		BufferedImage biggerImg = ImageConversion.convertByteToBuffered(biggerimg);

		if (!searchType.equals(NORMAL_TYPE)) 
			subImg = searchConfiguration(searchType, subImg);

		int subImgWidth = subImg.getWidth();
		int subImgHeight = subImg.getHeight();
		int firstPixelSubImg = subImg.getRGB(0, 0);
		int lastPixelSubImg = subImg.getRGB(subImgWidth - 1, subImgHeight - 1);

		for (int x = 0; x != biggerImg.getWidth(); x++) { // Analyses each image in the given folder
			for (int y = 0; y != biggerImg.getHeight(); y++) {

				temp = new ArrayList<Point>();
				if ((x + subImgWidth - 1) < biggerImg.getWidth() && (y + subImgHeight - 1) < biggerImg.getHeight()) { 

					if (biggerImg.getRGB(x, y) == firstPixelSubImg) {
						if (biggerImg.getRGB((x + subImgWidth - 1), (y + subImgHeight - 1)) == lastPixelSubImg) {

							BufferedImage cuttedimage = biggerImg.getSubimage(x, y, subImgWidth, subImgHeight);

							if (areImagesEquals(subImg, cuttedimage)) { // if matched, compare original subimg & cutted
																		// subImage
								temp.add(new Point(x, y)); // first coordinate
								temp.add(new Point((x + subImgWidth - 1), (y + subImgHeight - 1))); // last coordinate
								matchPointsList.add(temp);
							}
						}
					}
				}
			}
		}
		return matchPointsList;
	}

	/*
	 * Returns true if the whole pixels of both images matched;
	 */
	private boolean areImagesEquals(BufferedImage img1, BufferedImage img2) {

		if (img1.getWidth() == img2.getWidth() && img1.getHeight() == img2.getHeight()) {
			for (int x = 0; x < img2.getWidth(); x++) {
				for (int y = 0; y < img2.getHeight(); y++) {
					if (img2.getRGB(x, y) != img1.getRGB(x, y)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/*
	 * Customizes search configuration according to the worker type
	 */
	private BufferedImage searchConfiguration(String searchType, BufferedImage subImg) {

		BufferedImage rotatedImage = null;
		
		if (searchType.startsWith(ROTATION)) {
			int grade = Integer.parseInt(searchType.substring(8)); // rotation grade, according to the number after word
																	// rotation
			final double rads = Math.toRadians(grade);
			final double sin = Math.abs(Math.sin(rads));
			final double cos = Math.abs(Math.cos(rads));
			final int w = (int) Math.floor(subImg.getWidth() * cos + subImg.getHeight() * sin);
			final int h = (int) Math.floor(subImg.getHeight() * cos + subImg.getWidth() * sin);

			rotatedImage = new BufferedImage(w, h, subImg.getType());

			final AffineTransform at = new AffineTransform();
			at.translate(w / 2, h / 2);
			at.rotate(rads, 0, 0);
			at.translate(-subImg.getWidth() / 2, -subImg.getHeight() / 2);

			final AffineTransformOp rotateOp = new AffineTransformOp(at, AffineTransformOp.TYPE_BILINEAR);
			rotateOp.filter(subImg, rotatedImage);

//		if (searchType.startsWith(OTHER)) 
			// TODO
		}
		return rotatedImage;

	}

	/*
	 * Draws a rectangle over the image at the given coordinates
	 */
	public static void drawRectangle(BufferedImage image, List<List<Point>> points) {

		for (List<Point> p : points) {

			int width = (int) ((p.get(1).getX()) - (p.get(0).getX()));
			int height = (int) ((p.get(1).getY()) - (p.get(0).getY()));

			Graphics2D g2d = image.createGraphics();
			g2d.setColor(Color.RED);
			g2d.drawRect((int) p.get(0).getX(), (int) p.get(0).getY(), width, height);
			g2d.dispose();
		}
	}
}
