import static com.jogamp.opengl.GL3.*;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import javax.swing.JFrame;

import Basic.ShaderProg;
import Basic.Transform;
import Basic.Vec4;
import Objects.SCone;
import Objects.SObject;
import Objects.SSphere;

import com.jogamp.nativewindow.WindowClosingProtocol;
import com.jogamp.newt.opengl.GLWindow;
import com.jogamp.opengl.GL3;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.GLProfile;
import com.jogamp.opengl.util.FPSAnimator;

public class CGCW02{

	final GLWindow window; //Define a window
	final FPSAnimator animator=new FPSAnimator(60, true);
	final Renderer renderer = new Renderer();

	public CGCW02() {
        GLProfile glp = GLProfile.get(GLProfile.GL3);
        GLCapabilities caps = new GLCapabilities(glp);
        window = GLWindow.create(caps);

		window.addGLEventListener(renderer); //Set the canvas to listen GLEvents
		
		animator.add(window);

		window.setTitle("Coursework 2");
		window.setSize(500,500);
		window.setDefaultCloseOperation(WindowClosingProtocol.WindowClosingMode.DISPOSE_ON_CLOSE);
		window.setVisible(true);

		animator.start();
		}

	public static void main(String[] args) {
		new CGCW02();

	}

	class Renderer implements GLEventListener {

		private Transform T = new Transform(); //model_view transform

		//VAOs and VBOs parameters
		private int idPoint=0, numVAOs = 2;
		private int idBuffer=0, numVBOs = 2;
		private int idElement=0, numEBOs = 2;
		private int[] VAOs = new int[numVAOs];
		private int[] VBOs = new int[numVBOs];
		private int[] EBOs = new int[numEBOs];

		//Model parameters
		private int[] numElements = new int[numEBOs];
		private long vertexSize; 
		private long normalSize; 
		private int vPosition;
		private int vNormal;

		//Transformation parameters
		private int ModelView;
		private int NormalTransform;
		private int Projection; 

		//Lighting parameter
		private int AmbientProduct;
		private int DiffuseProduct;
		private int SpecularProduct;			
		private int Shininess;

		private float[] ambient1; 
	    private float[] diffuse1;
	    private float[] specular1;
	    private float  materialShininess1;
	    
		private float[] ambient2; 
	    private float[] diffuse2;
	    private float[] specular2;
	    private float  materialShininess2;

		@Override
		public void display(GLAutoDrawable drawable) {
            GL3 gl = drawable.getGL().getGL3();

            gl.glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);

            // Draw the SPHERE (positioned above center)
            T.initialize();
            float sphereScale = 0.3f;
            T.scale(sphereScale, sphereScale, sphereScale);

            // Position sphere above center
            float sphereY = 0.3f;  // Above center vertically
            T.translate(0.0f, sphereY, 0.0f);

            gl.glUniformMatrix4fv(ModelView, 1, true, T.getTransformv(), 0);
            gl.glUniformMatrix4fv(NormalTransform, 1, true, T.getInvTransformTv(), 0);

            gl.glUniform4fv(AmbientProduct, 1, ambient1, 0);
            gl.glUniform4fv(DiffuseProduct, 1, diffuse1, 0);
            gl.glUniform4fv(SpecularProduct, 1, specular1, 0);
            gl.glUniform1f(Shininess, materialShininess1);

            idPoint = 0;
            idBuffer = 0;
            idElement = 0;
            bindObject(gl);
            gl.glDrawElements(GL_TRIANGLES, numElements[idElement], GL_UNSIGNED_INT, 0);

            // Draw the CONE (pointing UP at the sphere from below)
            T.initialize();

            float coneScale = 0.3f;
            T.scale(coneScale, coneScale, coneScale);

            // Rotate cone to point up along Y-axis (cone is built along Z-axis)
            T.rotateX(-90.0f);  // Rotate to point along +Y

            // Calculate cone position so apex touches bottom of sphere
            // Sphere: center at (0, sphereY, 0) with radius sphereScale
            // Sphere bottom surface: y = sphereY - sphereScale = 0.3 - 0.3 = 0.0
            // Cone: height 2.0, scaled to 0.4, apex at +0.4 from base after rotation
            // Cone base must be at: y = 0.0 - 0.4 = -0.4
            float coneY = (sphereY - sphereScale) - (2.0f * coneScale);
            T.translate(0.0f, coneY, 0.0f);

            gl.glUniformMatrix4fv(ModelView, 1, true, T.getTransformv(), 0);
            gl.glUniformMatrix4fv(NormalTransform, 1, true, T.getInvTransformTv(), 0);

            gl.glUniform4fv(AmbientProduct, 1, ambient2, 0);
            gl.glUniform4fv(DiffuseProduct, 1, diffuse2, 0);
            gl.glUniform4fv(SpecularProduct, 1, specular2, 0);
            gl.glUniform1f(Shininess, materialShininess2);

            idPoint = 1;
            idBuffer = 1;
            idElement = 1;
            bindObject(gl);
            gl.glDrawElements(GL_TRIANGLES, numElements[idElement], GL_UNSIGNED_INT, 0);


        }

		
		@Override
		public void init(GLAutoDrawable drawable) {
			GL3 gl = drawable.getGL().getGL3(); // Get the GL pipeline object this 

			System.out.print("GL_Version: " + gl.glGetString(GL_VERSION));
			
			gl.glEnable(GL_CULL_FACE); 

			//compile and use the shader program
			ShaderProg shaderproc = new ShaderProg(gl, "Gouraud.vert", "Gouraud.frag");
			int program = shaderproc.getProgram();
			gl.glUseProgram(program);

			// Initialize the vertex position and normal attribute in the vertex shader    
		    vPosition = gl.glGetAttribLocation( program, "vPosition" );
		    vNormal = gl.glGetAttribLocation( program, "vNormal" );

		    // Get connected with the ModelView, NormalTransform, and Projection matrices
		    // in the vertex shader
		    ModelView = gl.glGetUniformLocation(program, "ModelView");
		    NormalTransform = gl.glGetUniformLocation(program, "NormalTransform");
		    Projection = gl.glGetUniformLocation(program, "Projection");

		    // Get connected with uniform variables AmbientProduct, DiffuseProduct, 
		    // SpecularProduct, and Shininess in the vertex shader		    
		    AmbientProduct = gl.glGetUniformLocation(program, "AmbientProduct");
		    DiffuseProduct = gl.glGetUniformLocation(program, "DiffuseProduct");
		    SpecularProduct = gl.glGetUniformLocation(program, "SpecularProduct");			
		    Shininess = gl.glGetUniformLocation(program, "Shininess");
			
		    // Generate VAOs, VBOs, and EBOs
		    gl.glGenVertexArrays(numVAOs,VAOs,0);
			gl.glGenBuffers(numVBOs, VBOs,0);
			gl.glGenBuffers(numEBOs, EBOs,0);

		    // Initialize shader lighting parameters
		    float[] lightPosition = {10.0f, 15.0f, 20.0f, 1.0f};
		    Vec4 lightAmbient = new Vec4(0.7f, 0.7f, 0.7f, 1.0f);
		    Vec4 lightDiffuse = new Vec4(1.0f, 1.0f, 1.0f, 1.0f);
		    Vec4 lightSpecular = new Vec4(1.0f, 1.0f, 1.0f, 1.0f);

		    gl.glUniform4fv( gl.glGetUniformLocation(program, "LightPosition"),
				  1, lightPosition, 0 );

			//create the first object: a sphere
		    SObject sphere = new SSphere(1,40,40);
			idPoint=0;
			idBuffer=0;
			idElement=0;
			createObject(gl, sphere);


			// Set Sphere material
		    Vec4 materialAmbient1 = new Vec4(0.5f, 0.0f, 0.0f, 1.0f);
		    Vec4 materialDiffuse1 = new Vec4(0.7f, 0.0f, 0.0f, 1.0f);
		    Vec4 materialSpecular1 = new Vec4(1.0f, 1.0f, 1.0f, 1.0f);
		    materialShininess1 = 64.0f;

		    Vec4 ambientProduct = lightAmbient.times(materialAmbient1);
		    ambient1 = ambientProduct.getVector();
		    Vec4 diffuseProduct = lightDiffuse.times(materialDiffuse1);
		    diffuse1 = diffuseProduct.getVector();
		    Vec4 specularProduct = lightSpecular.times(materialSpecular1);
		    specular1 = specularProduct.getVector();

			//Create the second object (a cone) here, and set the  
		    //cone material different to the sphere
            SCone cone = new SCone(30);
            idPoint = 1;
            idBuffer = 1;
            idElement = 1;
            createObject(gl, cone);

            // Set Cone material (Blue)
            Vec4 materialAmbient2 = new Vec4(0.1f, 0.18725f, 0.1745f, 0.8f);
            Vec4 materialDiffuse2 = new Vec4(0.396f, 0.74151f, 0.69102f, 0.8f);
            Vec4 materialSpecular2 = new Vec4(0.297254f, 0.30829f, 0.306678f, 0.8f);
            materialShininess2 = 12.8f;

            ambientProduct = lightAmbient.times(materialAmbient2);
            ambient2 = ambientProduct.getVector();
            diffuseProduct = lightDiffuse.times(materialDiffuse2);
            diffuse2 = diffuseProduct.getVector();
            specularProduct = lightSpecular.times(materialSpecular2);
            specular2 = specularProduct.getVector();
		    				 
		    // This is necessary. Otherwise, the The color on back face may display 
//		    gl.glDepthFunc(GL_LESS);
		    gl.glEnable(GL_DEPTH_TEST);		    
		}
		
		@Override
		public void reshape(GLAutoDrawable drawable, int x, int y, int w,
				int h) {

			GL3 gl = drawable.getGL().getGL3(); // Get the GL pipeline object this 
			
			gl.glViewport(x, y, w, h);

			T.initialize();

			//projection
			if(h<1){h=1;}
			if(w<1){w=1;}			
			float a = (float) w/ h;   //aspect 
			if (w < h) {
				T.ortho(-1, 1, -1/a, 1/a, -1, 1);
			}
			else{
				T.ortho(-1*a, 1*a, -1, 1, -1, 1);
			}
			
			// Convert right-hand to left-hand coordinate system
			T.reverseZ();
		    gl.glUniformMatrix4fv( Projection, 1, true, T.getTransformv(), 0 );			

		}
		
		@Override
		public void dispose(GLAutoDrawable drawable) {
			System.exit(0);
			
		}
		
		public void createObject(GL3 gl, SObject obj) {
			float [] vertexArray = obj.getVertices();
			float [] normalArray = obj.getNormals();
			int [] vertexIndexs =obj.getIndices();
			numElements[idElement] = obj.getNumIndices();

			bindObject(gl);
			
			FloatBuffer vertices = FloatBuffer.wrap(vertexArray);
			FloatBuffer normals = FloatBuffer.wrap(normalArray);
			
		    // Create an empty buffer with the size we need 
			// and a null pointer for the data values
			vertexSize = vertexArray.length*(Float.SIZE/8);
			normalSize = normalArray.length*(Float.SIZE/8);
			gl.glBufferData(GL_ARRAY_BUFFER, vertexSize +normalSize, 
					null, GL_STATIC_DRAW); // pay attention to *Float.SIZE/8
		    
			// Load the real data separately.  We put the colors right after the vertex coordinates,
		    // so, the offset for colors is the size of vertices in bytes
		    gl.glBufferSubData( GL_ARRAY_BUFFER, 0, vertexSize, vertices );
		    gl.glBufferSubData( GL_ARRAY_BUFFER, vertexSize, normalSize, normals );

			IntBuffer elements = IntBuffer.wrap(vertexIndexs);			

			long indexSize = vertexIndexs.length*(Integer.SIZE/8);
			gl.glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexSize, 
					elements, GL_STATIC_DRAW); // pay attention to *Float.SIZE/8						
			gl.glEnableVertexAttribArray(vPosition);
			gl.glVertexAttribPointer(vPosition, 3, GL_FLOAT, false, 0, 0L);
			gl.glEnableVertexAttribArray(vNormal);
		    gl.glVertexAttribPointer(vNormal, 3, GL_FLOAT, false, 0, vertexSize);
		}

		public void bindObject(GL3 gl){
			gl.glBindVertexArray(VAOs[idPoint]);
			gl.glBindBuffer(GL_ARRAY_BUFFER, VBOs[idBuffer]);
			gl.glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, EBOs[idElement]);			
		};
	}
}
