package finalproject;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import finalproject.Figure.Kind;

final class Board extends JPanel {
    final Drawing drawing = new Drawing();
    Kind tool = Kind.Rectangle;
    Color ink = new Color(0x2359bd);
    int width = 3;
    boolean fill;
    int selected = -1;
    Runnable refresh = () -> {};
    private Point start, second;
    private Figure preview;

    Board() {
        setPreferredSize(new Dimension(1024, 640));
        setBackground(Color.WHITE);
        var mouse = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                Point p = e.getPoint();
                if (tool == Kind.Triangle) {
                    if (start == null) start = p;
                    else if (second == null) second = p;
                    else {
                        drawing.add(create(p));
                        cancel();
                    }
                } else {
                    start = p;
                    if (tool == Kind.Select) {
                        selected = -1;
                        for (int i = drawing.figures().size()-1; i >= 0; i--) {
                            if (drawing.figures().get(i).hit(p)) {
                                selected = i;
                                break;
                            }
                        }
                    }
                }
                updateView();
            }

            public void mouseMoved(MouseEvent e) {
                if (tool == Kind.Triangle && start != null) {
                    preview = create(e.getPoint());
                    repaint();
                }
            }

            public void mouseDragged(MouseEvent e) {
                if (start == null || tool == Kind.Triangle) return;
                if (tool != Kind.Select) preview = create(e.getPoint());
                else if (selected >= 0) preview = active().move(e.getX()-start.x, e.getY()-start.y);
                repaint();
            }

            public void mouseReleased(MouseEvent e) {
                if (tool == Kind.Triangle || start == null || !SwingUtilities.isLeftMouseButton(e)) return;
                mouseDragged(e);
                if (selected >= 0) drawing.change(selected, preview);
                else if (preview != null && !start.equals(e.getPoint())) drawing.add(preview);
                start = null;
                preview = null;
                updateView();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private Figure create(Point p) {
        if (tool == Kind.Triangle && second != null)
            return new Figure(tool,start.x,start.y,second.x,second.y,p.x,p.y,ink,fill,width);
        return new Figure(tool == Kind.Triangle ? Kind.Line : tool,start.x,start.y,p.x,p.y,0,0,ink,fill,width);
    }

    Figure active() { return drawing.figures().get(selected); }

    void cancel() {
        start = second = null;
        preview = null;
        selected = -1;
        updateView();
    }

    void updateView() {
        repaint();
        refresh.run();
    }

    static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        smooth(g);
        for (int i = 0; i < drawing.figures().size(); i++) {
            Figure f = i == selected && preview != null ? preview : drawing.figures().get(i);
            f.draw(g);
            if (i == selected) {
                Rectangle box = f.geometry().getBounds();
                box.grow(5,5);
                g.setColor(new Color(0x2464eb));
                g.setStroke(new BasicStroke(1,0,0,1,new float[]{5,3},0));
                g.draw(box);
            }
        }
        if (preview != null && selected < 0) preview.draw(g);
        g.dispose();
    }

    BufferedImage image() {
        var image = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(getBackground());
        g.fillRect(0,0,getWidth(),getHeight());
        smooth(g);
        for (Figure f : drawing.figures()) f.draw(g);
        g.dispose();
        return image;
    }
}
