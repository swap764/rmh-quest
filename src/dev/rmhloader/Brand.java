package dev.rmhloader;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * The app mark: a pink cherry blossom behind a gradient R (same as art/icon.svg, art/icon.png and the launcher icon).
 * Drawn in a 512 x 512 design space; drawLogo draws the rounded-square icon, drawBlossom / drawR the parts on their own.
 */
final class Brand {
    /** owner canary: unique mark so copied code can be traced back (search "dildowater111" in the smali) */
    static String canary() { return "dildowater111"; }
    static final String CANARY = canary();
    static final float R_STROKE = 50f;
    private static final int[] PETAL_COLORS = {0xFFFFF2F8, 0xFFFFD0E5, 0xFFFF8FC0, 0xFFFA509A, 0xFFE22470};
    private static final float[] PETAL_STOPS = {0f, .18f, .42f, .72f, 1f};
    /** R bounds in the design space (stroke 50, round caps): x 179..351, y 145..369, centre 265,257 */
    private static final float R_CX = 265f, R_CY = 257f, R_HEIGHT = 224f;

    private static Path petal, rPath;

    private Brand() {}

    private static synchronized Path petal() {
        if (petal == null) {
            Path p = new Path();
            p.moveTo(0f, 14.20f);
            p.cubicTo(-48.28f, -36.92f, -102.24f, -73.84f, -107.92f, -133.48f);
            p.cubicTo(-110.76f, -167.56f, -88.04f, -187.44f, -59.64f, -184.60f);
            p.cubicTo(-34.08f, -181.76f, -12.78f, -167.56f, 0f, -144.84f);
            p.cubicTo(12.78f, -167.56f, 34.08f, -181.76f, 59.64f, -184.60f);
            p.cubicTo(88.04f, -187.44f, 110.76f, -167.56f, 107.92f, -133.48f);
            p.cubicTo(102.24f, -73.84f, 48.28f, -36.92f, 0f, 14.20f);
            p.close();
            petal = p;
        }
        return petal;
    }

    private static synchronized Path rPath() {
        if (rPath == null) {
            Path p = new Path();
            p.moveTo(204f, 344f); p.lineTo(204f, 170f); p.lineTo(252f, 170f);
            p.cubicTo(300f, 170f, 326f, 191f, 326f, 226f);
            p.cubicTo(326f, 262f, 300f, 282f, 252f, 282f);
            p.lineTo(204f, 282f);
            p.moveTo(256f, 282f); p.lineTo(318f, 344f);
            rPath = p;
        }
        return rPath;
    }

    /** the five petals, rotated by rot degrees around the blossom centre 256,250 */
    private static Path petals(float rot) {
        Path all = new Path();
        for (int i = 0; i < 5; i++) {
            Matrix m = new Matrix();
            m.setRotate(rot + i * 72f);
            m.postTranslate(256f, 250f);
            Path tp = new Path(petal());
            tp.transform(m);
            all.addPath(tp);
        }
        return all;
    }

    /** the R path scaled and centred on (cx, cy); scale q = R height / 224 */
    static Path rAt(float cx, float cy, float q) {
        Matrix m = new Matrix();
        m.setScale(q, q);
        m.postTranslate(cx - R_CX * q, cy - R_CY * q);
        Path p = new Path(rPath());
        p.transform(m);
        return p;
    }

    /**
     * The full rounded-square icon: plum background, glowing sakura petals, veins, the gradient R.
     * petalRot turns only the blossom, so the R stays upright.
     */
    static void drawLogo(Canvas c, float left, float top, float size, float petalRot) {
        float k = size / 512f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        c.save();
        c.translate(left, top);
        c.scale(k, k);

        Path bg = new Path();
        bg.addRoundRect(new RectF(0f, 0f, 512f, 512f), 112f, 112f, Path.Direction.CW);
        c.save();
        c.clipPath(bg);

        // plum background, top-left pink tint, pink aura behind the blossom
        p.setShader(new LinearGradient(0f, 0f, 512f, 512f, 0xFF24102A, 0xFF0F0610, Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, 512f, 512f, p);
        p.setShader(new RadialGradient(123f, 41f, 461f, 0x387A1F53, 0x007A1F53, Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, 512f, 512f, p);
        p.setShader(new RadialGradient(256f, 244f, 235f,
                new int[]{0x6BFF4F9A, 0x24FF4F9A, 0x00FF4F9A}, new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(256f, 244f, 235f, p);

        Path petals = petals(petalRot);
        p.setShader(new RadialGradient(256f, 250f, 195f, PETAL_COLORS, PETAL_STOPS, Shader.TileMode.CLAMP));
        c.drawPath(petals, p);
        p.setShader(null);

        // veins, clipped to the blossom
        c.save();
        c.clipPath(petals);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2f);
        p.setColor(0x2EFFF0F8);
        for (int i = 0; i < 5; i++) {
            for (int[] v : VEINS) {
                double a = Math.toRadians(petalRot - 90f + i * 72f + v[0]);
                double l0 = v[1] / 100.0, l1 = v[2] / 100.0;
                float x0 = 256f + (float) (Math.cos(a) * 195f * l0), y0 = 250f + (float) (Math.sin(a) * 195f * l0);
                float x1 = 256f + (float) (Math.cos(a) * 195f * l1), y1 = 250f + (float) (Math.sin(a) * 195f * l1);
                c.drawLine(x0, y0, x1, y1, p);
            }
        }
        c.restore();

        // petal edge highlight
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.2f);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(0x33FFE1F0);
        c.drawPath(petals, p);

        // soft drop shadow, then the gradient R
        p.setStrokeWidth(R_STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(0x9E30061A);
        c.save();
        c.translate(0f, 7f);
        c.drawPath(rPath(), p);
        c.restore();
        p.setShader(new LinearGradient(0f, 145f, 0f, 375f, 0xFFFFFDFF, 0xFFFFCDE4, Shader.TileMode.CLAMP));
        c.drawPath(rPath(), p);
        p.setShader(null);
        c.restore();

        // thin inner rim
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f);
        p.setColor(0x30FFB4D7);
        c.drawRoundRect(new RectF(2f, 2f, 510f, 510f), 110f, 110f, p);
        c.restore();
    }

    /** the blossom only, radius is the 195 design px -> px scale; alpha 0..255 */
    static void drawBlossom(Canvas c, float cx, float cy, float radius, float rot, int alpha) {
        float k = radius / 195f;
        Path petals = petals(rot);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setAlpha(alpha);
        c.save();
        c.translate(cx, cy);
        c.scale(k, k);
        c.translate(-256f, -250f);
        p.setShader(new RadialGradient(256f, 250f, 195f, PETAL_COLORS, PETAL_STOPS, Shader.TileMode.CLAMP));
        c.drawPath(petals, p);
        p.setShader(null);
        c.save();
        c.clipPath(petals);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2f);
        p.setColor((Math.round(0x2E * alpha / 255f) << 24) | 0xFFF0F8);
        for (int i = 0; i < 5; i++) {
            for (int[] v : VEINS) {
                double a = Math.toRadians(rot - 90f + i * 72f + v[0]);
                double l0 = v[1] / 100.0, l1 = v[2] / 100.0;
                float x0 = 256f + (float) (Math.cos(a) * 195f * l0), y0 = 250f + (float) (Math.sin(a) * 195f * l0);
                float x1 = 256f + (float) (Math.cos(a) * 195f * l1), y1 = 250f + (float) (Math.sin(a) * 195f * l1);
                c.drawLine(x0, y0, x1, y1, p);
            }
        }
        c.restore();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.2f);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor((Math.round(0x33 * alpha / 255f) << 24) | 0xFFE1F0);
        c.drawPath(petals, p);
        c.restore();
    }

    /** compact mark for boot screens: blossom behind an R of the given height, R colour/alpha supplied by the caller */
    static void drawMini(Canvas c, float cx, float cy, float rHeight, float rot, int rColor, int alpha) {
        float q = rHeight / R_HEIGHT;
        drawBlossom(c, cx, cy, 195f * q, rot, alpha);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(R_STROKE * q);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(rColor);
        p.setAlpha(alpha);
        c.drawPath(rAt(cx, cy, q), p);
    }

    /** vein angle offset (deg) and start/end fractions along the petal radius */
    private static final int[][] VEINS = {
            {0, 22, 86}, {-13, 22, 66}, {13, 22, 66}, {-26, 20, 48}, {26, 20, 48}
    };
}
