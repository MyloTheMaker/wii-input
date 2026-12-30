package dev.padventure.view;

/** Where you look from. */
public final class Cam {
    public float x, y, z, yaw, pitch, roll, fov = 40;
    /** more than 0: no perspective, this many blocks from the middle to the top */
    public float flat;
    public float wide = 16 / 9f;
    /** without perspective: how far it sees, forwards and back */
    public float deep = 300;

    /** projection times view, rows first */
    public float[] matrix() {
        double cy = Math.cos(yaw), sy = Math.sin(yaw), cp = Math.cos(pitch), sp = Math.sin(pitch), cr = Math.cos(roll), sr = Math.sin(roll);
        // right, up and back of the camera
        double[] r = {cy, 0, -sy}, u = {sy * sp, cp, cy * sp}, b = {sy * cp, -sp, cy * cp};
        double[] r2 = new double[3], u2 = new double[3];
        for (int i = 0; i < 3; i++) { r2[i] = r[i] * cr + u[i] * sr; u2[i] = u[i] * cr - r[i] * sr; }
        double[][] v = {{r2[0], r2[1], r2[2], -(r2[0] * x + r2[1] * y + r2[2] * z)}, {u2[0], u2[1], u2[2], -(u2[0] * x + u2[1] * y + u2[2] * z)}, {b[0], b[1], b[2], -(b[0] * x + b[1] * y + b[2] * z)}, {0, 0, 0, 1}};
        double near = .3, far = 400;
        double[][] p;
        if (flat > 0) { near = -deep; far = deep; p = new double[][]{{1 / (flat * wide), 0, 0, 0}, {0, 1 / flat, 0, 0}, {0, 0, -2 / (far - near), -(far + near) / (far - near)}, {0, 0, 0, 1}}; }
        else { double f = 1 / Math.tan(Math.toRadians(fov) / 2); p = new double[][]{{f / wide, 0, 0, 0}, {0, f, 0, 0}, {0, 0, -(far + near) / (far - near), -2 * far * near / (far - near)}, {0, 0, -1, 0}}; }
        float[] m = new float[16];
        for (int i = 0; i < 4; i++) for (int k = 0; k < 4; k++) { double s = 0; for (int j = 0; j < 4; j++) s += p[i][j] * v[j][k]; m[i * 4 + k] = (float) s; }
        return m;
    }
    /** Where a point in the world ends up, from -1 to 1 and up; null when it's behind you. */
    public float[] see(float px, float py, float pz) { float[] m = matrix(); float w = m[12] * px + m[13] * py + m[14] * pz + m[15]; if (w <= 0) return null; return new float[]{(m[0] * px + m[1] * py + m[2] * pz + m[3]) / w, (m[4] * px + m[5] * py + m[6] * pz + m[7]) / w}; }
    /** The ray under a point of the picture (-1 to 1): where it starts, and where it goes. */
    public float[] ray(float sx, float sy) {
        double cy = Math.cos(yaw), sn = Math.sin(yaw), cp = Math.cos(pitch), sp = Math.sin(pitch);
        double[] r = {cy, 0, -sn}, u = {sn * sp, cp, cy * sp}, b = {sn * cp, -sp, cy * cp};
        if (flat > 0) return new float[]{(float) (x + r[0] * sx * flat * wide + u[0] * sy * flat), (float) (y + u[1] * sy * flat), (float) (z + r[2] * sx * flat * wide + u[2] * sy * flat), (float) -b[0], (float) -b[1], (float) -b[2]};
        double t = Math.tan(Math.toRadians(fov) / 2);
        return new float[]{x, y, z, (float) (r[0] * sx * t * wide + u[0] * sy * t - b[0]), (float) (u[1] * sy * t - b[1]), (float) (r[2] * sx * t * wide + u[2] * sy * t - b[2])};
    }
    /** where that ray meets the plane at depth pz, or null */
    public float[] on(float sx, float sy, float pz) { float[] q = ray(sx, sy); if (Math.abs(q[5]) < 1e-5) return null; float t = (pz - q[2]) / q[5]; return t < 0 && flat <= 0 ? null : new float[]{q[0] + q[3] * t, q[1] + q[4] * t}; }
}
