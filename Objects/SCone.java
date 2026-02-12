package Objects;

public class SCone extends SObject {
    private int numSegments;
    private float radius = 1.0f;
    private float height = 2.0f;

    public SCone(int segments) {
        super();
        this.numSegments = segments;
        update();
    }

    @Override
    protected void genData() {
        // Total vertices: center of base + base circle + apex
        int numBaseVertices = numSegments;
        int totalVertices = numBaseVertices + 2; // +1 for base center, +1 for apex

        numVertices = totalVertices;
        numIndices = numSegments * 3 * 2; // 3 indices per triangle, 2 triangles per segment (side + base)

        vertices = new float[numVertices * 3];
        normals = new float[numVertices * 3];
        indices = new int[numIndices];

        int vIndex = 0;
        int nIndex = 0;

        // 1. Base center vertex (at origin)
        vertices[vIndex++] = 0.0f;
        vertices[vIndex++] = 0.0f;
        vertices[vIndex++] = 0.0f;

        normals[nIndex++] = 0.0f;
        normals[nIndex++] = 0.0f;
        normals[nIndex++] = -1.0f; // Normal pointing down for base

        // 2. Base circle vertices
        for (int i = 0; i < numSegments; i++) {
            float angle = (float)(2.0 * Math.PI * i / numSegments);
            float x = radius * (float)Math.cos(angle);
            float y = radius * (float)Math.sin(angle);

            vertices[vIndex++] = x;
            vertices[vIndex++] = y;
            vertices[vIndex++] = 0.0f;

            // Normal for base (pointing down)
            normals[nIndex++] = 0.0f;
            normals[nIndex++] = 0.0f;
            normals[nIndex++] = -1.0f;
        }

        // 3. Apex vertex
        vertices[vIndex++] = 0.0f;
        vertices[vIndex++] = 0.0f;
        vertices[vIndex++] = height;

        // Calculate normal for apex (average of side normals)
        // For a cone, the side normal has a specific angle
        float slantHeight = (float)Math.sqrt(radius * radius + height * height);
        float normalZ = radius / slantHeight;
        float normalXY = height / slantHeight;

        normals[nIndex++] = 0.0f;
        normals[nIndex++] = 0.0f;
        normals[nIndex++] = normalZ;

        // Generate indices
        int iIndex = 0;

        // Base triangles (fan from center)
        for (int i = 0; i < numSegments; i++) {
            int next = (i + 1) % numSegments;

            // Base triangle (clockwise from bottom)
            indices[iIndex++] = 0; // Base center
            indices[iIndex++] = i + 1;
            indices[iIndex++] = next + 1;
        }

        // Side triangles
        int apexIndex = numSegments + 1;
        for (int i = 0; i < numSegments; i++) {
            int next = (i + 1) % numSegments;

            // Side triangle
            indices[iIndex++] = i + 1;
            indices[iIndex++] = next + 1;
            indices[iIndex++] = apexIndex;
        }

        // Recalculate normals for side vertices (proper cone normals)
        for (int i = 1; i <= numSegments; i++) {
            float x = vertices[i * 3];
            float y = vertices[i * 3 + 1];

            // Normalize the position to get direction
            float len = (float)Math.sqrt(x * x + y * y);
            if (len > 0) {
                float nx = (x / len) * normalXY;
                float ny = (y / len) * normalXY;

                normals[i * 3] = nx;
                normals[i * 3 + 1] = ny;
                normals[i * 3 + 2] = normalZ;
            }
        }
    }

    public void setRadius(float radius) {
        this.radius = radius;
        updated = false;
    }

    public void setHeight(float height) {
        this.height = height;
        updated = false;
    }

    public float getRadius() {
        return radius;
    }

    public float getHeight() {
        return height;
    }
}