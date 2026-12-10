import javax.swing.*;
import java.util.ArrayList;
import java.util.Collections;

//this is where things begin to get wonderfully complicated in the world of Java
public class graphicsRasterizer {
	
	//this is the c++ equivalent to the struct that was presented within the graphics rasterizer
	public class vec3D{
		public float x_coordinate;
		public float y_coordinate;
		public float z_coordinate;
		
		public vec3D(float x_coordinate, float y_coordinate, float z_coordinate) {
			this.x_coordinate = x_coordinate;
			this.y_coordinate = y_coordinate;
			this.z_coordinate = z_coordinate;
		}
	};
	
	public class triangle{
		public vec3D[] points = new vec3D[3];
		
		public triangle(float x_coordinate1, float x_coordinate2, float x_coordinate3,
						float y_coordinate1, float y_coordinate2, float y_coordinate3,
						float z_coordinate1, float z_coordinate2, float z_coordinate3){
			points[0] = new vec3D(x_coordinate1, y_coordinate1, z_coordinate1);
			points[1] = new vec3D(x_coordinate2, y_coordinate2, z_coordinate2);
			points[2] = new vec3D(x_coordinate3, y_coordinate3, z_coordinate3);
		}
	};
	
	public class mesh{
		ArrayList<triangle> meshObject = new ArrayList<triangle>();
	};
	
	public class MatrixStructure{
		final int ROWS = 4;
		final int COLUMNS = 4;
		float matrix[][] = new float[ROWS][COLUMNS];
	};
	
	public class graphicsEngine{
		private mesh meshCube;
		private MatrixStructure projectionMatrix;
		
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
			
			return true;
		}
				
	};
	
	
	public static void main(String []args) {
		System.out.println("you managed to print something to the console");
	
		return;
	}
}
