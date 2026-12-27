package finalproject;

import java.awt.*;
import java.awt.geom.*;

// Store coordinates rather than mutable Points so history can share unchanged figures.
record Figure(Kind kind, int x, int y, int u, int v, int tx, int ty,
              Color color, boolean filled, int weight) {
    enum Kind { Select, Line, Rectangle, Square, Circle, Triangle }

    Shape geometry() {
        int w = Math.abs(u - x), h = Math.abs(v - y);
        int left = Math.min(x, u), top = Math.min(y, v);
        int side = Math.max(w, h);
        int sx = u < x ? x - side : x, sy = v < y ? y - side : y;
        return switch (kind) {
            case Line -> new Line2D.Double(x, y, u, v);
            case Rectangle -> new Rectangle2D.Double(left, top, w, h);
            case Square -> new Rectangle2D.Double(sx, sy, side, side);
            case Circle -> new Ellipse2D.Double(sx, sy, side, side);
            case Triangle -> new Polygon(new int[]{x, u, tx}, new int[]{y, v, ty}, 3);
            case Select -> throw new IllegalStateException("Selection is not a shape");
        };
    }

    boolean hit(Point p) {
        Shape s = geometry();
        return (filled && s.contains(p)) || new BasicStroke(weight + 8).createStrokedShape(s).contains(p);
    }

    void draw(Graphics2D g) {
        g.setColor(color);
        g.setStroke(new BasicStroke(weight, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (filled) g.fill(geometry());
        g.draw(geometry());
    }

    Figure move(int dx, int dy) {
        return new Figure(kind, x+dx, y+dy, u+dx, v+dy, tx+dx, ty+dy, color, filled, weight);
    }

    Figure style(Color c, boolean fill, int width) {
        return new Figure(kind, x, y, u, v, tx, ty, c, fill, width);
    }

    Figure scale(double factor) {
        return new Figure(kind, x, y, stretch(x,u,factor), stretch(y,v,factor),
                stretch(x,tx,factor), stretch(y,ty,factor), color, filled, weight);
    }

    private static int stretch(int anchor, int end, double factor) {
        return anchor + (int) Math.round((end-anchor)*factor);
    }
}
