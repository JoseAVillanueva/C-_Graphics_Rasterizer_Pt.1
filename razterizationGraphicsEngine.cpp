#include "olcConsoleGameEngine.h"

struct vec3D {
	float x_coordinate, 
		y_coordinate, 
		z_coordinate;
};

struct triangle {
	vec3D points[3];
};

struct mesh {
	std::vector<triangle> meshObject;
};

struct matrixStructure {
	const int ROWS = 4,
		COLUMNS = 4;
	float matrix[4][4] = { 0 };
};

class olcEngine3D : public olcConsoleGameEngine {
public: 
	olcEngine3D() {
		m_sAppName = L"3D Demo";
	}

private: 
	mesh meshCube;
	matrixStructure matrixProjection;

	float matrixThetaRotation = 0.0f;

	void multiplyMatrixVector(vec3D& input, vec3D& output, matrixStructure &object) {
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

public:
	bool OnUserCreate() override {
		meshCube.meshObject = {
			
			//meshObeject SOUTH FACES
			{0.0f, 0.0f, 0.0f,		0.0f, 1.0f, 0.0f,		1.0f, 1.0f, 0.0f},
			{0.0f, 0.0f, 0.0f,		1.0f, 1.0f, 0.0f,		1.0f, 0.0f, 0.0f},

			//meshObject EAST FACES
			{1.0f, 0.0f, 0.0f,		1.0f, 1.0f, 0.0f,		1.0f, 1.0f, 1.0f},
			{1.0f, 0.0f, 0.0f,		1.0f, 1.0f, 1.0f,		1.0f, 0.0f, 1.0f},

			//meshObject NORTH FACES
			{1.0f, 0.0f, 1.0f,		1.0f, 1.0f, 1.0f,		0.0f, 1.0f, 1.0f},
			{1.0f, 0.0f, 1.0f,		0.0f, 1.0f, 1.0f,		0.0f, 0.0f, 1.0f},

			//meshObject WEST FACES
			{0.0f, 0.0f, 1.0f,		0.0f, 1.0f, 1.0f,		0.0f, 1.0f, 0.0f},
			{0.0f, 0.0f, 1.0f,		0.0f, 1.0f, 0.0f,		0.0f, 0.0f, 0.0f},

			//meshObject TOP FACES
			{0.0f, 1.0f, 0.0f,		0.0f, 1.0f, 1.0f,		1.0f, 1.0f, 1.0f},
			{0.0f, 1.0f, 0.0f,		1.0f, 1.0f, 1.0f,		1.0f, 1.0f, 0.0f},
			
			//meshObject BOTTOM FACES
			{1.0f, 0.0f, 1.0f,		0.0f, 0.0f, 1.0f,		0.0f, 0.0f, 0.0f},
			{1.0f, 0.0f, 1.0f,		0.0f, 0.0f, 0.0f,		1.0f, 0.0f, 0.0f}
		};


		const float PIE = 3.14159f,
			FIELD_OF_VIEW_SPHERE = 180.0f;

		//Generating projection for meshObject utilzing matrix from matrixStructre
		float viewSpaceNear = 0.1f,
			viewSpaceFar = 1'000.0f,
			fieldOfView = 90.0f,
			aspectRatio = (float)ScreenHeight() / (float)ScreenWidth(),
			fieldOfViewRadians = 1.0f / tanf(fieldOfView * 0.5f / FIELD_OF_VIEW_SPHERE * PIE);

		matrixProjection.matrix[0][0] = aspectRatio * fieldOfViewRadians;
		matrixProjection.matrix[1][1] = fieldOfViewRadians;
		matrixProjection.matrix[2][2] = viewSpaceFar / (viewSpaceFar - viewSpaceNear);
		matrixProjection.matrix[3][2] = (-viewSpaceFar * viewSpaceNear) / (viewSpaceFar - viewSpaceNear);
		matrixProjection.matrix[2][3] = 1.0f;
		matrixProjection.matrix[3][3] = 0.0f;

		return true;
	}

	bool OnUserUpdate(float elapsedTime) override {

		//populate the screen utilizing the given paraeters
		//carrying over from the ConcstructConsole function.
		//PIXEL_SOLID: Display a pixel
		//FG_{color}: Change foreground to specified color
		Fill(0, 0, ScreenWidth(), ScreenHeight(), PIXEL_SOLID, FG_BLACK);

		matrixStructure matrixZCoordinateRotation, matrixXCoordinateRotation;
		matrixThetaRotation += 1.0f * elapsedTime;

		//Rotating the objects Z axis
		matrixZCoordinateRotation.matrix[0][0] = cosf(matrixThetaRotation);
		matrixZCoordinateRotation.matrix[0][1] = sinf(matrixThetaRotation);
		matrixZCoordinateRotation.matrix[1][0] = -sinf(matrixThetaRotation);
		matrixZCoordinateRotation.matrix[1][1] = cosf(matrixThetaRotation);
		matrixZCoordinateRotation.matrix[2][2] = 1;
		matrixZCoordinateRotation.matrix[3][3] = 1;

		//Rotating the objects X axis
		matrixXCoordinateRotation.matrix[0][0] = 1;
		matrixXCoordinateRotation.matrix[1][1] = cosf(matrixThetaRotation * 0.5f);
		matrixXCoordinateRotation.matrix[1][2] = sinf(matrixThetaRotation * 0.5f);
		matrixXCoordinateRotation.matrix[2][1] = -sinf(matrixThetaRotation * 0.5f);
		matrixXCoordinateRotation.matrix[2][2] = cosf(matrixThetaRotation * 0.5f);
		matrixXCoordinateRotation.matrix[3][3] = 1;



		//draw triangle
		for (auto drawnTriangle : meshCube.meshObject) {
			triangle triangleProjection, triangleTranslation, triangleZCoordinateRotation, triangleZXCoordinateRotation;
			

			multiplyMatrixVector(drawnTriangle.points[0], triangleZCoordinateRotation.points[0], matrixZCoordinateRotation);
			multiplyMatrixVector(drawnTriangle.points[1], triangleZCoordinateRotation.points[1], matrixZCoordinateRotation);
			multiplyMatrixVector(drawnTriangle.points[2], triangleZCoordinateRotation.points[2], matrixZCoordinateRotation);

			multiplyMatrixVector(triangleZCoordinateRotation.points[0], triangleZXCoordinateRotation.points[0], matrixXCoordinateRotation);
			multiplyMatrixVector(triangleZCoordinateRotation.points[1], triangleZXCoordinateRotation.points[1], matrixXCoordinateRotation);
			multiplyMatrixVector(triangleZCoordinateRotation.points[2], triangleZXCoordinateRotation.points[2], matrixXCoordinateRotation);

			triangleTranslation = triangleZXCoordinateRotation;
			triangleTranslation.points[0].z_coordinate = triangleZXCoordinateRotation.points[0].z_coordinate + 3.0f;
			triangleTranslation.points[1].z_coordinate = triangleZXCoordinateRotation.points[1].z_coordinate + 3.0f;
			triangleTranslation.points[2].z_coordinate = triangleZXCoordinateRotation.points[2].z_coordinate + 3.0f;

			//points must be called directly as the default object is of type mesh, and mesh references triangle, and triangle references points 
			multiplyMatrixVector(triangleTranslation.points[0], triangleProjection.points[0], matrixProjection);
			multiplyMatrixVector(triangleTranslation.points[1], triangleProjection.points[1], matrixProjection);
			multiplyMatrixVector(triangleTranslation.points[2], triangleProjection.points[2], matrixProjection);
		
			
			//Scaling the triangles into view
			triangleProjection.points[0].x_coordinate += 1.0f;
			triangleProjection.points[0].y_coordinate += 1.0f;
			triangleProjection.points[1].x_coordinate += 1.0f;
			triangleProjection.points[1].y_coordinate += 1.0f;
			triangleProjection.points[2].x_coordinate += 1.0f;
			triangleProjection.points[2].y_coordinate += 1.0f;
			triangleProjection.points[0].x_coordinate *= 0.5f * (float)ScreenWidth();
			triangleProjection.points[0].y_coordinate *= 0.5f * (float)ScreenHeight();
			triangleProjection.points[1].x_coordinate *= 0.5f * (float)ScreenWidth();
			triangleProjection.points[1].y_coordinate *= 0.5f * (float)ScreenHeight();
			triangleProjection.points[2].x_coordinate *= 0.5f * (float)ScreenWidth();
			triangleProjection.points[2].y_coordinate *= 0.5f * (float)ScreenHeight();


			DrawTriangle(
				triangleProjection.points[0].x_coordinate, triangleProjection.points[0].y_coordinate,
				triangleProjection.points[1].x_coordinate, triangleProjection.points[1].y_coordinate,
				triangleProjection.points[2].x_coordinate, triangleProjection.points[2].y_coordinate,
				PIXEL_SOLID, FG_WHITE);
		}

		return true; 
	}


};

int main() {
	olcEngine3D demo;


	//There are issues where the window doesnt load properly due to the parameters that are fed to the ConstructConsole method
	//for easier access and editting, below are the parameters for each field within the ConstructConsole method
	
	//ConstructConsole(screenWidth, screenHeight, fontW, fontH)
	//screenWidth: The amount of character columns the console can have
	//screenHeight: The amount of character rows the console can have 
	//fontW: How wide each character cell is, in screen pixels
	//fontH: How tall each character cell is, in screen pixels

	//======= NOTICE =======
	//By reducing the values of fontW and fontH, you can increase the sizes of screenWidth and screenHeight
	//as each cell takes less space on the screen. 
	//If the fontW and fontH sizes are increase, screenWidth and screenHeight shrink as each cell takes more space
	//resulting in a smaller usable space.

	if (demo.ConstructConsole(256, 256, 2, 2)) {
		demo.Start();
	}
	else {
		std::cout << "Issue Occured Whilist Starting Program, Now Terminating\n";
		exit(0);
	}


	return 0;
}