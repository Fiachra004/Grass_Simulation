package Objects;

public class SCube extends SObject {
    private float size;

    public SCube() {
        super();
        this.size = 1.0f;
        update();
    }

    public SCube(float size) {
        super();
        this.size = size;
        update();
    }

    @Override
    protected void genData() {
        float h = size / 2.0f;

        numVertices = 24;
        numIndices = 36;

        vertices = new float[numVertices * 3];
        normals = new float[numVertices * 3];
        textures = new float[numVertices * 2];
        indices = new int[numIndices];

        int vIdx = 0, nIdx = 0, tIdx = 0, iIdx = 0;

        // Front face (Z+) - Flag upright
        // Bottom-left, bottom-right, top-right, top-left
        vertices[vIdx++] = -h; vertices[vIdx++] = -h; vertices[vIdx++] =  h;
        vertices[vIdx++] =  h; vertices[vIdx++] = -h; vertices[vIdx++] =  h;
        vertices[vIdx++] =  h; vertices[vIdx++] =  h; vertices[vIdx++] =  h;
        vertices[vIdx++] = -h; vertices[vIdx++] =  h; vertices[vIdx++] =  h;

        for (int i = 0; i < 4; i++) {
            normals[nIdx++] = 0; normals[nIdx++] = 0; normals[nIdx++] = 1;
        }

        textures[tIdx++] = 0.0f; textures[tIdx++] = 0.0f;  // bottom-left
        textures[tIdx++] = 1.0f; textures[tIdx++] = 0.0f;  // bottom-right
        textures[tIdx++] = 1.0f; textures[tIdx++] = 1.0f;  // top-right
        textures[tIdx++] = 0.0f; textures[tIdx++] = 1.0f;  // top-left

        indices[iIdx++] = 0; indices[iIdx++] = 1; indices[iIdx++] = 2;
        indices[iIdx++] = 0; indices[iIdx++] = 2; indices[iIdx++] = 3;

        // Back face (Z-) - Flag upright from back
        vertices[vIdx++] =  h; vertices[vIdx++] = -h; vertices[vIdx++] = -h;
        vertices[vIdx++] = -h; vertices[vIdx++] = -h; vertices[vIdx++] = -h;
        vertices[vIdx++] = -h; vertices[vIdx++] =  h; vertices[vIdx++] = -h;
        vertices[vIdx++] =  h; vertices[vIdx++] =  h; vertices[vIdx++] = -h;

        for (int i = 0; i < 4; i++) {
            normals[nIdx++] = 0; normals[nIdx++] = 0; normals[nIdx++] = -1;
        }

        textures[tIdx++] = 0.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 1.0f;
        textures[tIdx++] = 0.0f; textures[tIdx++] = 1.0f;

        indices[iIdx++] = 4; indices[iIdx++] = 5; indices[iIdx++] = 6;
        indices[iIdx++] = 4; indices[iIdx++] = 6; indices[iIdx++] = 7;

        // Right face (X+) - Flag upright
        vertices[vIdx++] =  h; vertices[vIdx++] = -h; vertices[vIdx++] =  h;
        vertices[vIdx++] =  h; vertices[vIdx++] = -h; vertices[vIdx++] = -h;
        vertices[vIdx++] =  h; vertices[vIdx++] =  h; vertices[vIdx++] = -h;
        vertices[vIdx++] =  h; vertices[vIdx++] =  h; vertices[vIdx++] =  h;

        for (int i = 0; i < 4; i++) {
            normals[nIdx++] = 1; normals[nIdx++] = 0; normals[nIdx++] = 0;
        }

        textures[tIdx++] = 0.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 1.0f;
        textures[tIdx++] = 0.0f; textures[tIdx++] = 1.0f;

        indices[iIdx++] = 8;  indices[iIdx++] = 9;  indices[iIdx++] = 10;
        indices[iIdx++] = 8;  indices[iIdx++] = 10; indices[iIdx++] = 11;

        // Left face (X-) - Flag upright
        vertices[vIdx++] = -h; vertices[vIdx++] = -h; vertices[vIdx++] = -h;
        vertices[vIdx++] = -h; vertices[vIdx++] = -h; vertices[vIdx++] =  h;
        vertices[vIdx++] = -h; vertices[vIdx++] =  h; vertices[vIdx++] =  h;
        vertices[vIdx++] = -h; vertices[vIdx++] =  h; vertices[vIdx++] = -h;

        for (int i = 0; i < 4; i++) {
            normals[nIdx++] = -1; normals[nIdx++] = 0; normals[nIdx++] = 0;
        }

        textures[tIdx++] = 0.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 1.0f;
        textures[tIdx++] = 0.0f; textures[tIdx++] = 1.0f;

        indices[iIdx++] = 12; indices[iIdx++] = 13; indices[iIdx++] = 14;
        indices[iIdx++] = 12; indices[iIdx++] = 14; indices[iIdx++] = 15;

        // Top face (Y+)
        vertices[vIdx++] = -h; vertices[vIdx++] =  h; vertices[vIdx++] =  h;
        vertices[vIdx++] =  h; vertices[vIdx++] =  h; vertices[vIdx++] =  h;
        vertices[vIdx++] =  h; vertices[vIdx++] =  h; vertices[vIdx++] = -h;
        vertices[vIdx++] = -h; vertices[vIdx++] =  h; vertices[vIdx++] = -h;

        for (int i = 0; i < 4; i++) {
            normals[nIdx++] = 0; normals[nIdx++] = 1; normals[nIdx++] = 0;
        }

        textures[tIdx++] = 0.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 1.0f;
        textures[tIdx++] = 0.0f; textures[tIdx++] = 1.0f;

        indices[iIdx++] = 16; indices[iIdx++] = 17; indices[iIdx++] = 18;
        indices[iIdx++] = 16; indices[iIdx++] = 18; indices[iIdx++] = 19;

        // Bottom face (Y-)
        vertices[vIdx++] = -h; vertices[vIdx++] = -h; vertices[vIdx++] = -h;
        vertices[vIdx++] =  h; vertices[vIdx++] = -h; vertices[vIdx++] = -h;
        vertices[vIdx++] =  h; vertices[vIdx++] = -h; vertices[vIdx++] =  h;
        vertices[vIdx++] = -h; vertices[vIdx++] = -h; vertices[vIdx++] =  h;

        for (int i = 0; i < 4; i++) {
            normals[nIdx++] = 0; normals[nIdx++] = -1; normals[nIdx++] = 0;
        }

        textures[tIdx++] = 0.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 0.0f;
        textures[tIdx++] = 1.0f; textures[tIdx++] = 1.0f;
        textures[tIdx++] = 0.0f; textures[tIdx++] = 1.0f;

        indices[iIdx++] = 20; indices[iIdx++] = 21; indices[iIdx++] = 22;
        indices[iIdx++] = 20; indices[iIdx++] = 22; indices[iIdx++] = 23;
    }

    public void setSize(float size) {
        this.size = size;
        updated = false;
    }

    public float getSize() {
        return size;
    }
}