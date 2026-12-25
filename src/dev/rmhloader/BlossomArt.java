package dev.rmhloader;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/**
 * The hero header art: a blush blossom branch reaching in from the right, soft five-petal sakura blossoms,
 * drifting petals and a pale heart. Drawn in a 480 x 150 design box and right-aligned in its bounds.
 */
final class BlossomArt extends View {
    private static final float DW = 480f, DH = 150f;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path branch = new Path();
    private final Path heart = new Path();
    /** blossom centres in design units: x, y, radius, rotation, alpha */
    private static final float[][] BLOOMS = {
            {424, 40, 25, 14, 235}, {389, 76, 17, 52, 225}, {344, 48, 21, 96, 235},
            {318, 96, 13, 8, 215}, {449, 88, 12, 40, 200}, {292, 62, 10, 30, 190},
            {366, 24, 9, 70, 190}, {254, 98, 8, 20, 175},
    };
    /** loose petals: x, y, w, h, rotation, alpha, colour index */
    private static final float[][] PETALS = {
            {238, 46, 13, 7, -28, 170, 0}, {212, 92, 10, 6, 24, 150, 1}, {276, 30, 9, 5, 12, 150, 0},
            {300, 118, 12, 7, -18, 140, 0}, {408, 118, 10, 6, 36, 160, 1}, {334, 20, 8, 5, -42, 130, 0},
            {262, 124, 8, 5, 8, 120, 0}, {194, 62, 9, 5, -12, 120, 1}, {452, 124, 9, 5, -30, 130, 0},
    };
    private static final int[] PETAL_FILL = {0xFFFFFFFF, 0xFFFFD6E8};

    BlossomArt(Context c) {
        super(c);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        branch.moveTo(486, 18);
        branch.cubicTo(452, 30, 432, 40, 408, 56);
        branch.cubicTo(388, 70, 366, 72, 344, 66);
        branch.cubicTo(322, 60, 302, 68, 282, 80);
        branch.cubicTo(268, 88, 256, 92, 242, 90);
        heartPath();
    }

    private void heartPath() {
        heart.reset();
        float cx = 246, cy = 52;
        heart.moveTo(cx, cy + 11);
        heart.cubicTo(cx - 16, cy + 1, cx - 14, cy - 12, cx - 5, cy - 12);
        heart.cubicTo(cx - 1, cy - 12, cx, cy - 8, cx, cy - 6);
        heart.cubicTo(cx, cy - 8, cx + 1, cy - 12, cx + 5, cy - 12);
        heart.cubicTo(cx + 14, cy - 12, cx + 16, cy + 1, cx, cy + 11);
        heart.close();
    }

    @Override protected void onDraw(Canvas c) {
        float h = getHeight();
        if (h <= 0) return;
        float sc = h / DH;
        float ox = getWidth() - DW * sc;
        c.save();
        c.translate(ox, 0);
        c.scale(sc, sc);

        // soft heart
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(246, 48, 26, new int[]{0x88FFFFFF, 0x22FFE4F1, 0x00FFFFFF},
                new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(heart, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(0x66E79BC0);
        c.drawPath(heart, p);

        // branch + twigs
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setShader(new LinearGradient(486, 18, 242, 90, 0xFF8C5F72, 0xFFC796AC, Shader.TileMode.CLAMP));
        p.setStrokeWidth(3.2f);
        c.drawPath(branch, p);
        p.setShader(null);
        p.setStrokeWidth(2.0f);
        p.setColor(0xFFA87A8E);
        float[][] twigs = {{408, 56, 390, 38, 376, 30}, {344, 66, 342, 84, 326, 96}, {424, 40, 442, 58, 452, 74},
                {389, 76, 372, 88, 366, 100}, {300, 68, 296, 50, 288, 42}};
        for (float[] t : twigs) {
            Path q = new Path();
            q.moveTo(t[0], t[1]);
            q.quadTo(t[2], t[3], t[4], t[5]);
            c.drawPath(q, p);
        }

        // drifting petals
        for (float[] q : PETALS) {
            c.save();
            c.translate(q[0], q[1]);
            c.rotate(q[4]);
            p.setStyle(Paint.Style.FILL);
            p.setColor(PETAL_FILL[(int) q[6]]);
            p.setAlpha((int) q[5]);
            c.drawOval(-q[2], -q[3], q[2], q[3], p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(0.8f);
            p.setColor(0xFFF3A9C8);
            p.setAlpha((int) (q[5] * 0.6f));
            c.drawOval(-q[2], -q[3], q[2], q[3], p);
            c.restore();
        }

        // blossoms
        for (float[] b : BLOOMS) Brand.drawBlossom(c, b[0], b[1], b[2], b[3], (int) b[4]);

        // a few tiny buds on the twig tips
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFF7A8C8);
        c.drawCircle(376, 29, 3.2f, p);
        c.drawCircle(326, 97, 2.6f, p);
        c.drawCircle(452, 75, 2.8f, p);
        c.restore();
    }
}
