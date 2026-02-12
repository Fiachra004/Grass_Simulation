import static com.jogamp.opengl.GL3.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import javax.imageio.ImageIO;

import Basic.ShaderProg;
import Basic.Transform;
import Basic.Vec4;
import Objects.SCube;

import com.jogamp.nativewindow.WindowClosingProtocol;
import com.jogamp.newt.opengl.GLWindow;
import com.jogamp.opengl.GL3;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.GLProfile;
import com.jogamp.opengl.util.FPSAnimator;
import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.awt.AWTTextureIO;

public class CGCW03 {

    final GLWindow window;
    final FPSAnimator animator = new FPSAnimator(60, true);
    final Renderer renderer = new Renderer();

    public CGCW03() {
        GLProfile glp = GLProfile.get(GLProfile.GL3);
        GLCapabilities caps = new GLCapabilities(glp);
        window = GLWindow.create(caps);

        window.addGLEventListener(renderer);

        animator.add(window);

        window.setTitle("Coursework 3 - Textured Cube");
        window.setSize(500, 500);
        window.setDefaultCloseOperation(WindowClosingProtocol.WindowClosingMode.DISPOSE_ON_CLOSE);
        window.setVisible(true);

        animator.start();
    }

    public static void main(String[] args) {
        new CGCW03();
    }

    class Renderer implements GLEventListener {

        private Transform T = new Transform();

        private int numVAOs = 1;
        private int numVBOs = 1;
        private int numEBOs = 1;
        private int[] VAOs = new int[numVAOs];
        private int[] VBOs = new int[numVBOs];
        private int[] EBOs = new int[numEBOs];

        private int numElements;
        private int vPosition;
        private int vNormal;
        private int vTexCoord;

        private int ModelView;
        private int Projection;
        private int NormalTransform;

        private int AmbientProduct;
        private int DiffuseProduct;
        private int SpecularProduct;
        private int Shininess;
        private int LightPosition;

        private Texture texture;
        private int textureID;

        @Override
        public void display(GLAutoDrawable drawable) {
            GL3 gl = drawable.getGL().getGL3();

            gl.glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            T.initialize();

            // Rotate cube to show three faces
            T.scale(0.5f, 0.5f, 0.5f);
            T.rotateX(20.0f);   // Tilt to see top
            T.rotateY(-30.0f);  // Rotate to see three faces

            // Camera
            T.lookAt(0, 0, 0, 0, 0, -1, 0, 1, 0);

            // Send transformations
            gl.glUniformMatrix4fv(ModelView, 1, true, T.getTransformv(), 0);
            gl.glUniformMatrix4fv(NormalTransform, 1, true, T.getInvTransformTv(), 0);

            // Bind texture
            gl.glActiveTexture(GL_TEXTURE0);
            texture.bind(gl);
            gl.glUniform1i(textureID, 0);

            // Draw
            gl.glDrawElements(GL_TRIANGLES, numElements, GL_UNSIGNED_INT, 0);
        }

        @Override
        public void dispose(GLAutoDrawable drawable) {
            System.exit(0);
        }

        @Override
        public void init(GLAutoDrawable drawable) {
            GL3 gl = drawable.getGL().getGL3();

            System.out.println("GL Version: " + gl.glGetString(GL_VERSION));

            gl.glEnable(GL_CULL_FACE);
            gl.glEnable(GL_DEPTH_TEST);

            // Create cube
            SCube cube = new SCube(2.0f);
            float[] vertexArray = cube.getVertices();
            float[] normalArray = cube.getNormals();
            float[] textureArray = cube.getTextures();
            int[] vertexIndexs = cube.getIndices();
            numElements = cube.getNumIndices();

            // Load texture
            try {
                BufferedImage img = ImageIO.read(new File("WelshDragon.jpg"));
                texture = AWTTextureIO.newTexture(GLProfile.getDefault(), img, true);

                texture.setTexParameteri(gl, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
                texture.setTexParameteri(gl, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
                texture.setTexParameteri(gl, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
                texture.setTexParameteri(gl, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("Error loading texture!");
            }

            // Shader
            ShaderProg shaderproc = new ShaderProg(gl, "Texture.vert", "Texture.frag");
            int program = shaderproc.getProgram();
            gl.glUseProgram(program);

            // VAO
            gl.glGenVertexArrays(numVAOs, VAOs, 0);
            gl.glBindVertexArray(VAOs[0]);

            // VBO
            gl.glGenBuffers(numVBOs, VBOs, 0);
            gl.glBindBuffer(GL_ARRAY_BUFFER, VBOs[0]);

            long vertexSize = vertexArray.length * (Float.SIZE / 8);
            long normalSize = normalArray.length * (Float.SIZE / 8);
            long textureSize = textureArray.length * (Float.SIZE / 8);

            gl.glBufferData(GL_ARRAY_BUFFER, vertexSize + normalSize + textureSize,
                    null, GL_STATIC_DRAW);

            FloatBuffer vertices = FloatBuffer.wrap(vertexArray);
            FloatBuffer normals = FloatBuffer.wrap(normalArray);
            FloatBuffer textures = FloatBuffer.wrap(textureArray);

            gl.glBufferSubData(GL_ARRAY_BUFFER, 0, vertexSize, vertices);
            gl.glBufferSubData(GL_ARRAY_BUFFER, vertexSize, normalSize, normals);
            gl.glBufferSubData(GL_ARRAY_BUFFER, vertexSize + normalSize, textureSize, textures);

            // EBO
            gl.glGenBuffers(numEBOs, EBOs, 0);
            gl.glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, EBOs[0]);
            IntBuffer elements = IntBuffer.wrap(vertexIndexs);
            long indexSize = vertexIndexs.length * (Integer.SIZE / 8);
            gl.glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexSize, elements, GL_STATIC_DRAW);

            // Attributes
            vPosition = gl.glGetAttribLocation(program, "vPosition");
            vNormal = gl.glGetAttribLocation(program, "vNormal");
            vTexCoord = gl.glGetAttribLocation(program, "vTexCoord");

            gl.glEnableVertexAttribArray(vPosition);
            gl.glVertexAttribPointer(vPosition, 3, GL_FLOAT, false, 0, 0L);

            gl.glEnableVertexAttribArray(vNormal);
            gl.glVertexAttribPointer(vNormal, 3, GL_FLOAT, false, 0, vertexSize);

            gl.glEnableVertexAttribArray(vTexCoord);
            gl.glVertexAttribPointer(vTexCoord, 2, GL_FLOAT, false, 0, vertexSize + normalSize);

            // Uniforms
            ModelView = gl.glGetUniformLocation(program, "ModelView");
            NormalTransform = gl.glGetUniformLocation(program, "NormalTransform");
            Projection = gl.glGetUniformLocation(program, "Projection");
            AmbientProduct = gl.glGetUniformLocation(program, "AmbientProduct");
            DiffuseProduct = gl.glGetUniformLocation(program, "DiffuseProduct");
            SpecularProduct = gl.glGetUniformLocation(program, "SpecularProduct");
            Shininess = gl.glGetUniformLocation(program, "Shininess");
            LightPosition = gl.glGetUniformLocation(program, "LightPosition");
            textureID = gl.glGetUniformLocation(program, "texture");

            // CRITICAL: Light position directly toward viewer (straight out of screen)
            // In eye space after lookAt, camera looks down -Z
            // So light at large POSITIVE Z = behind camera = at viewer
            float[] lightPosition = {0.0f, 0.0f, 3.0f, 1.0f};
            gl.glUniform4fv(LightPosition, 1, lightPosition, 0);

            // VERY low ambient, VERY high diffuse for maximum contrast
            Vec4 lightAmbient = new Vec4(0.01f, 0.01f, 0.01f, 1.0f);   // Very low
            Vec4 lightDiffuse = new Vec4(1.0f, 1.0f, 1.0f, 1.0f);   // Boosted
            Vec4 lightSpecular = new Vec4(0.2f, 0.2f, 0.2f, 1.0f);

            Vec4 materialAmbient = new Vec4(1.0f, 1.0f, 1.0f, 1.0f);
            Vec4 materialDiffuse = new Vec4(1.0f, 1.0f, 1.0f, 1.0f);
            Vec4 materialSpecular = new Vec4(0.4f, 0.4f, 0.4f, 1.0f);
            float materialShininess = 50.0f;

            Vec4 ambientProduct = lightAmbient.times(materialAmbient);
            Vec4 diffuseProduct = lightDiffuse.times(materialDiffuse);
            Vec4 specularProduct = lightSpecular.times(materialSpecular);

            gl.glUniform4fv(AmbientProduct, 1, ambientProduct.getVector(), 0);
            gl.glUniform4fv(DiffuseProduct, 1, diffuseProduct.getVector(), 0);
            gl.glUniform4fv(SpecularProduct, 1, specularProduct.getVector(), 0);
            gl.glUniform1f(Shininess, materialShininess);
        }

        @Override
        public void reshape(GLAutoDrawable drawable, int x, int y, int w, int h) {
            GL3 gl = drawable.getGL().getGL3();

            gl.glViewport(x, y, w, h);

            T.initialize();

            if (h < 1) h = 1;
            if (w < 1) w = 1;
            float a = (float) w / h;

            if (w < h) {
                T.ortho(-1, 1, -1 / a, 1 / a, -10, 10);
            } else {
                T.ortho(-1 * a, 1 * a, -1, 1, -10, 10);
            }

            T.reverseZ();
            gl.glUniformMatrix4fv(Projection, 1, true, T.getTransformv(), 0);
        }
    }
}