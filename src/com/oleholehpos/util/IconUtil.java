package com.oleholehpos.util;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

public class IconUtil {
    public enum Type {
        STORE, USER, HOME, TRANSAKSI, PRODUK, KATEGORI, PELANGGAN, RIWAYAT, LAPORAN, WARNING, CALENDAR, CART
    }

    private IconUtil() {
    }

    public static Icon create(Type type, int size, Color color) {
        return new VectorIcon(type, size, color);
    }

    private static class VectorIcon implements Icon {
        private final Type type;
        private final int size;
        private final Color color;

        public VectorIcon(Type type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            float s = size;
            switch (type) {
                case STORE:
                    g2.draw(new Rectangle2D.Float(s * 0.15f, s * 0.42f, s * 0.70f, s * 0.44f));
                    g2.draw(new Line2D.Float(s * 0.10f, s * 0.42f, s * 0.22f, s * 0.16f));
                    g2.draw(new Line2D.Float(s * 0.22f, s * 0.16f, s * 0.78f, s * 0.16f));
                    g2.draw(new Line2D.Float(s * 0.78f, s * 0.16f, s * 0.90f, s * 0.42f));
                    g2.draw(new Rectangle2D.Float(s * 0.40f, s * 0.58f, s * 0.20f, s * 0.28f));
                    break;
                case USER:
                    g2.draw(new Ellipse2D.Float(s * 0.12f, s * 0.12f, s * 0.76f, s * 0.76f));
                    g2.draw(new Ellipse2D.Float(s * 0.36f, s * 0.28f, s * 0.28f, s * 0.28f));
                    g2.drawArc((int) (s * 0.24f), (int) (s * 0.62f), (int) (s * 0.52f), (int) (s * 0.34f), 20, 140);
                    break;
                case HOME:
                    Path2D roof = new Path2D.Float();
                    roof.moveTo(s * 0.14f, s * 0.48f);
                    roof.lineTo(s * 0.50f, s * 0.16f);
                    roof.lineTo(s * 0.86f, s * 0.48f);
                    g2.draw(roof);
                    g2.draw(new Rectangle2D.Float(s * 0.24f, s * 0.46f, s * 0.52f, s * 0.38f));
                    g2.draw(new Rectangle2D.Float(s * 0.42f, s * 0.60f, s * 0.16f, s * 0.24f));
                    break;
                case TRANSAKSI:
                    g2.draw(new Rectangle2D.Float(s * 0.18f, s * 0.20f, s * 0.64f, s * 0.64f));
                    g2.draw(new Line2D.Float(s * 0.30f, s * 0.38f, s * 0.70f, s * 0.38f));
                    g2.draw(new Line2D.Float(s * 0.30f, s * 0.54f, s * 0.58f, s * 0.54f));
                    g2.draw(new Line2D.Float(s * 0.30f, s * 0.70f, s * 0.50f, s * 0.70f));
                    break;
                case PRODUK:
                    g2.draw(new Rectangle2D.Float(s * 0.16f, s * 0.30f, s * 0.68f, s * 0.54f));
                    g2.draw(new Line2D.Float(s * 0.16f, s * 0.46f, s * 0.84f, s * 0.46f));
                    g2.draw(new Line2D.Float(s * 0.40f, s * 0.60f, s * 0.60f, s * 0.60f));
                    break;
                case KATEGORI:
                    g2.draw(new Rectangle2D.Float(s * 0.16f, s * 0.16f, s * 0.28f, s * 0.28f));
                    g2.draw(new Rectangle2D.Float(s * 0.56f, s * 0.16f, s * 0.28f, s * 0.28f));
                    g2.draw(new Rectangle2D.Float(s * 0.16f, s * 0.56f, s * 0.28f, s * 0.28f));
                    g2.draw(new Rectangle2D.Float(s * 0.56f, s * 0.56f, s * 0.28f, s * 0.28f));
                    break;
                case PELANGGAN:
                    g2.draw(new Ellipse2D.Float(s * 0.32f, s * 0.16f, s * 0.36f, s * 0.36f));
                    g2.drawArc((int) (s * 0.16f), (int) (s * 0.58f), (int) (s * 0.68f), (int) (s * 0.44f), 0, 180);
                    break;
                case RIWAYAT:
                    g2.draw(new Ellipse2D.Float(s * 0.16f, s * 0.16f, s * 0.68f, s * 0.68f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.30f, s * 0.50f, s * 0.52f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.52f, s * 0.66f, s * 0.60f));
                    break;
                case LAPORAN:
                    g2.draw(new Line2D.Float(s * 0.22f, s * 0.80f, s * 0.22f, s * 0.52f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.80f, s * 0.50f, s * 0.24f));
                    g2.draw(new Line2D.Float(s * 0.78f, s * 0.80f, s * 0.78f, s * 0.40f));
                    g2.draw(new Line2D.Float(s * 0.14f, s * 0.82f, s * 0.86f, s * 0.82f));
                    break;
                case WARNING:
                    Path2D tri = new Path2D.Float();
                    tri.moveTo(s * 0.50f, s * 0.14f);
                    tri.lineTo(s * 0.88f, s * 0.82f);
                    tri.lineTo(s * 0.12f, s * 0.82f);
                    tri.closePath();
                    g2.draw(tri);
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.40f, s * 0.50f, s * 0.60f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.70f, s * 0.50f, s * 0.72f));
                    break;
                case CALENDAR:
                    g2.draw(new RoundRectangle2D.Float(s * 0.16f, s * 0.24f, s * 0.68f, s * 0.60f, 3, 3));
                    g2.draw(new Line2D.Float(s * 0.16f, s * 0.42f, s * 0.84f, s * 0.42f));
                    g2.draw(new Line2D.Float(s * 0.34f, s * 0.14f, s * 0.34f, s * 0.28f));
                    g2.draw(new Line2D.Float(s * 0.66f, s * 0.14f, s * 0.66f, s * 0.28f));
                    break;
                case CART:
                    Path2D cart = new Path2D.Float();
                    cart.moveTo(s * 0.12f, s * 0.22f);
                    cart.lineTo(s * 0.26f, s * 0.22f);
                    cart.lineTo(s * 0.36f, s * 0.64f);
                    cart.lineTo(s * 0.80f, s * 0.64f);
                    cart.lineTo(s * 0.88f, s * 0.32f);
                    cart.lineTo(s * 0.28f, s * 0.32f);
                    g2.draw(cart);
                    g2.draw(new Ellipse2D.Float(s * 0.36f, s * 0.74f, s * 0.12f, s * 0.12f));
                    g2.draw(new Ellipse2D.Float(s * 0.68f, s * 0.74f, s * 0.12f, s * 0.12f));
                    break;
            }
            g2.dispose();
        }
    }
}