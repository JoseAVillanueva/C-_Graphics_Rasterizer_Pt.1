import javax.swing.*;
import javax.swing.JFrame;
import java.awt.Color.*;
import java.awt.Canvas;
import java.awt.image.BufferStrategy;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Collections;

//this is where things begin to get wonderfully complicated in the world of Java
public class graphicsRasterizer{
	
	//this is the c++ equivalent to the struct that was presented within the graphics rasterizer
	public static class vec3D{
		public float x_coordinate;
		public float y_coordinate;
		public float z_coordinate;
		
		public vec3D() {
			
		}
		
		public vec3D(float x_coordinate, float y_coordinate, float z_coordinate) {
			this.x_coordinate = x_coordinate;
			this.y_coordinate = y_coordinate;
			this.z_coordinate = z_coordinate;
		}
	};
	
	public static class triangle{
		public vec3D[] points = new vec3D[3];
		
		public triangle() {
			points[0] = new vec3D();
			points[1] = new vec3D();
			points[2] = new vec3D();
		}
		
		public triangle(float x_coordinate1, float y_coordinate1, float z_coordinate1,
                float x_coordinate2, float y_coordinate2, float z_coordinate2,
                float x_coordinate3, float y_coordinate3, float z_coordinate3) {
			points[0] = new vec3D(x_coordinate1, y_coordinate1, z_coordinate1);
			points[1] = new vec3D(x_coordinate2, y_coordinate2, z_coordinate2);
			points[2] = new vec3D(x_coordinate3, y_coordinate3, z_coordinate3);
		}
	};
	
	public static class mesh{
		ArrayList<triangle> meshObject = new ArrayList<triangle>();
	};
	
	public static class MatrixStructure{
		final int ROWS = 4;
		final int COLUMNS = 4;
		float matrix[][] = new float[ROWS][COLUMNS];
	};
	
	public static class graphicsEngine extends Canvas {
		private static final int SCREEN_WIDTH = 800;
		private static final int SCREEN_HEIGHT = 800;
		
		private mesh meshCube = new mesh();
		private MatrixStructure projectionMatrix = new MatrixStructure();
		
		private float matrixThetaRotation = 0.0f;
		
		private void multiplyMatrixStructure(vec3D input, vec3D output, MatrixStructure object) {
			output.x_coordinate = input.x_coordinate * object.matrix[0][0] + input.y_coordinate * object.matrix[1][0] + input.z_coordinate * object.matrix[2][0] + object.matrix[3][0];
			output.y_coordinate = input.x_coordinate * object.matrix[0][1] + input.y_coordinate * object.matrix[1][1] + input.z_coordinate * object.matrix[2][1] + object.matrix[3][1];
			output.z_coordinate = input.x_coordinate * object.matrix[0][2] + input.y_coordinate * object.matrix[1][2] + input.z_coordinate * object.matrix[2][2] + object.matrix[3][2];
			float w = input.x_coordinate * object.matrix[0][3] + input.y_coordinate * object.matrix[1][3] + input.z_coordinate * object.matrix[2][3] + object.matrix[3][3];

			//converting the 4D vector into a 3D vector for proper projection (make into 3D object)
			if (w != 0.0f) {
				output.x_coordinate /= w;
				output.y_coordinate /= w;
				output.z_coordinate /= w;
			}
		}
		
		
		public boolean OnUserCreate(){
			Collections.addAll(meshCube.meshObject,    
					// SOUTH
				    new triangle(0.0f, 0.0f, 0.0f,    0.0f, 1.0f, 0.0f,    1.0f, 1.0f, 0.0f),
				    new triangle(0.0f, 0.0f, 0.0f,    1.0f, 1.0f, 0.0f,    1.0f, 0.0f, 0.0f),

				    // EAST
				    new triangle(1.0f, 0.0f, 0.0f,    1.0f, 1.0f, 0.0f,    1.0f, 1.0f, 1.0f),
				    new triangle(1.0f, 0.0f, 0.0f,    1.0f, 1.0f, 1.0f,    1.0f, 0.0f, 1.0f),

				    // NORTH
				    new triangle(1.0f, 0.0f, 1.0f,    1.0f, 1.0f, 1.0f,    0.0f, 1.0f, 1.0f),
				    new triangle(1.0f, 0.0f, 1.0f,    0.0f, 1.0f, 1.0f,    0.0f, 0.0f, 1.0f),

				    // WEST
				    new triangle(0.0f, 0.0f, 1.0f,    0.0f, 1.0f, 1.0f,    0.0f, 1.0f, 0.0f),
				    new triangle(0.0f, 0.0f, 1.0f,    0.0f, 1.0f, 0.0f,    0.0f, 0.0f, 0.0f),

				    // TOP
				    new triangle(0.0f, 1.0f, 0.0f,    0.0f, 1.0f, 1.0f,    1.0f, 1.0f, 1.0f),
				    new triangle(0.0f, 1.0f, 0.0f,    1.0f, 1.0f, 1.0f,    1.0f, 1.0f, 0.0f),

				    // BOTTOM
				    new triangle(1.0f, 0.0f, 1.0f,    0.0f, 0.0f, 1.0f,    0.0f, 0.0f, 0.0f),
				    new triangle(1.0f, 0.0f, 1.0f,    0.0f, 0.0f, 0.0f,    1.0f, 0.0f, 0.0f)
				);
		
			final float PIE = 3.14159f;
			final float FIELD_OF_VIEW_SPHERE = 180.0f;
			
			float viewSpaceNear = 0.1f;
			float viewSpaceFar = 1000.0f;
			float fieldOfView = 90.0f;
			float aspectRatio = (float)SCREEN_HEIGHT / (float)SCREEN_WIDTH;
			float fieldOfViewRadians = 1.0f / (float)Math.tan(fieldOfView * 0.5f / FIELD_OF_VIEW_SPHERE * PIE);		
		
			projectionMatrix.matrix[0][0] = aspectRatio * fieldOfViewRadians;
			projectionMatrix.matrix[1][1] = fieldOfViewRadians;
			projectionMatrix.matrix[2][2] = viewSpaceFar / (viewSpaceFar - viewSpaceNear);
			projectionMatrix.matrix[3][2] = (-viewSpaceFar * viewSpaceNear) / (viewSpaceFar - viewSpaceNear);
			projectionMatrix.matrix[2][3] = 1.0f;
			projectionMatrix.matrix[3][3] = 0.0f;
			
			return true;
		}
		
		private void drawTriangle(Graphics graphicPane, float x1, float y1, float x2, float y2, float x3, float y3) {
			int[] xCoordinates = {(int) x1, (int) x2, (int) x3};
			int[] yCoordinates = {(int) y1, (int) y2, (int) y3};
			graphicPane.drawPolygon(xCoordinates, yCoordinates, 3);
		}
		
		public boolean onUserUpdate(float elapsedTime, Graphics graphicPane) {
			//populate the screen utilizing the given paraeters
			//carrying over from the ConcstructConsole function.
			//PIXEL_SOLID: Display a pixel
			//FG_{color}: Change foreground to specified color
			//Fill(0, 0, ScreenWidth(), ScreenHeight(), PIXEL_SOLID, FG_BLACK);
			
			//A java graphics window must be utilized for this application
			//below is the implementation of how it would be done
			graphicPane.setColor(Color.BLACK);
			graphicPane.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

			MatrixStructure matrixZCoordinateRotation = new MatrixStructure();
			MatrixStructure matrixXCoordinateRotation = new MatrixStructure();
			matrixThetaRotation += 1.0f * elapsedTime;

			//Rotating the objects Z axis
			matrixZCoordinateRotation.matrix[0][0] = (float)Math.cos(matrixThetaRotation);
			matrixZCoordinateRotation.matrix[0][1] = (float)Math.sin(matrixThetaRotation);
			matrixZCoordinateRotation.matrix[1][0] = -(float)Math.sin(matrixThetaRotation);
			matrixZCoordinateRotation.matrix[1][1] = (float)Math.cos(matrixThetaRotation);
			matrixZCoordinateRotation.matrix[2][2] = 1;
			matrixZCoordinateRotation.matrix[3][3] = 1;

			//Rotating the objects X axis
			matrixXCoordinateRotation.matrix[0][0] = 1;
			matrixXCoordinateRotation.matrix[1][1] = (float)Math.cos(matrixThetaRotation * 0.5f);
			matrixXCoordinateRotation.matrix[1][2] = (float)Math.sin(matrixThetaRotation * 0.5f);
			matrixXCoordinateRotation.matrix[2][1] = -(float)Math.sin(matrixThetaRotation * 0.5f);
			matrixXCoordinateRotation.matrix[2][2] = (float)Math.cos(matrixThetaRotation * 0.5f);
			matrixXCoordinateRotation.matrix[3][3] = 1;

			//draw triangle
			for (triangle drawnTriangle : meshCube.meshObject) {
				triangle triangleProjection = new triangle(); 
				triangle triangleTranslation = new triangle();
				triangle triangleZCoordinateRotation = new triangle(); 
				triangle triangleZXCoordinateRotation = new triangle();
				
				//add rotation to the z coordinate of the triangle 
				multiplyMatrixStructure(drawnTriangle.points[0], triangleZCoordinateRotation.points[0], matrixZCoordinateRotation);
				multiplyMatrixStructure(drawnTriangle.points[1], triangleZCoordinateRotation.points[1], matrixZCoordinateRotation);
				multiplyMatrixStructure(drawnTriangle.points[2], triangleZCoordinateRotation.points[2], matrixZCoordinateRotation);

				//add rotation to the x coordinates of the triangle
				multiplyMatrixStructure(triangleZCoordinateRotation.points[0], triangleZXCoordinateRotation.points[0], matrixXCoordinateRotation);
				multiplyMatrixStructure(triangleZCoordinateRotation.points[1], triangleZXCoordinateRotation.points[1], matrixXCoordinateRotation);
				multiplyMatrixStructure(triangleZCoordinateRotation.points[2], triangleZXCoordinateRotation.points[2], matrixXCoordinateRotation);

				//off set the triangles onto the screen
				triangleTranslation = triangleZXCoordinateRotation;
				triangleTranslation.points[0].z_coordinate = triangleZXCoordinateRotation.points[0].z_coordinate + 3.0f;
				triangleTranslation.points[1].z_coordinate = triangleZXCoordinateRotation.points[1].z_coordinate + 3.0f;
				triangleTranslation.points[2].z_coordinate = triangleZXCoordinateRotation.points[2].z_coordinate + 3.0f;

				//points must be called directly as the default object is of type mesh, and mesh references triangle, and triangle references points 
				multiplyMatrixStructure(triangleTranslation.points[0], triangleProjection.points[0], projectionMatrix);
				multiplyMatrixStructure(triangleTranslation.points[1], triangleProjection.points[1], projectionMatrix);
				multiplyMatrixStructure(triangleTranslation.points[2], triangleProjection.points[2], projectionMatrix);
				
				//Scaling the triangles into view
				triangleProjection.points[0].x_coordinate += 1.0f;
				triangleProjection.points[0].y_coordinate += 1.0f;
				triangleProjection.points[1].x_coordinate += 1.0f;
				triangleProjection.points[1].y_coordinate += 1.0f;
				triangleProjection.points[2].x_coordinate += 1.0f;
				triangleProjection.points[2].y_coordinate += 1.0f;
				triangleProjection.points[0].x_coordinate *= 0.5f * (float)SCREEN_WIDTH;
				triangleProjection.points[0].y_coordinate *= 0.5f * (float)SCREEN_HEIGHT;
				triangleProjection.points[1].x_coordinate *= 0.5f * (float)SCREEN_WIDTH;
				triangleProjection.points[1].y_coordinate *= 0.5f * (float)SCREEN_HEIGHT;
				triangleProjection.points[2].x_coordinate *= 0.5f * (float)SCREEN_WIDTH;
				triangleProjection.points[2].y_coordinate *= 0.5f * (float)SCREEN_HEIGHT;

				graphicPane.setColor(Color.WHITE);
				drawTriangle(graphicPane,
					triangleProjection.points[0].x_coordinate, triangleProjection.points[0].y_coordinate,
					triangleProjection.points[1].x_coordinate, triangleProjection.points[1].y_coordinate,
					triangleProjection.points[2].x_coordinate, triangleProjection.points[2].y_coordinate);
			}

			
			return true;
		}
		
		public graphicsEngine() {
			setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
		    OnUserCreate();
		}

		public void start() {
		    createBufferStrategy(2);
		    BufferStrategy bs = getBufferStrategy();
		    long lastTime = System.nanoTime();

		    while (true) {
		        long now = System.nanoTime();
		        float elapsedTime = (now - lastTime) / 1_000_000_000.0f;
		        lastTime = now;

		        Graphics graphicPane = bs.getDrawGraphics();
		        onUserUpdate(elapsedTime, graphicPane);
		        graphicPane.dispose();
		        bs.show();
		    }
		}
	};
	
	public static void main(String[] args) {
	    JFrame frame = new JFrame("3D Cube Rasterizer");
	    graphicsEngine engine = new graphicsEngine();
	    frame.add(engine);
	    frame.pack();
	    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	    frame.setLocationRelativeTo(null);
	    frame.setVisible(true);
	    engine.start();
	}
}