package finalproject;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import static java.awt.event.MouseEvent.*;
import static finalproject.Figure.Kind.*;

public final class EditorTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void mouse(Board b, int type, int x, int y) {
        b.dispatchEvent(new MouseEvent(b,type,0,0,x,y,1,false,BUTTON1));
    }

    private static void drag(Board b, int x, int y, int u, int v) {
        mouse(b,MOUSE_PRESSED,x,y);
        mouse(b,MOUSE_DRAGGED,u,v);
        mouse(b,MOUSE_RELEASED,u,v);
    }

    private static void click(Container c, String label) {
        AbstractButton button = find(c,label);
        check(button != null && button.isEnabled(),label);
        button.doClick(0);
    }

    private static AbstractButton find(Container c, String label) {
        for (Component child : c.getComponents()) {
            if (child instanceof AbstractButton b && label.equals(b.getText())) return b;
            if (child instanceof Container nested) {
                var result = find(nested,label);
                if (result != null) return result;
            }
        }
        return null;
    }

    private static void test() {
        var ui = new FinalProject();
        var b = ui.board;
        b.setSize(400,300);
        Drawing d = b.drawing;
        d.undo();
        d.redo();
        click(ui,"Fill");
        drag(b,100,100,20,20);
        Figure original = d.figures().get(0);
        check(b.image().getRGB(50,50) == b.ink.getRGB(),"reverse drag and fill");
        click(ui,"Select");
        drag(b,50,50,80,90);
        check(b.active().equals(original.move(30,40)),"move");
        click(ui,"Undo");
        check(d.figures().equals(java.util.List.of(original)),"snapshot");
        click(ui,"Redo");
        check(d.figures().get(0).equals(original.move(30,40)),"redo");
        click(ui,"Undo");
        drag(b,50,50,50,50);
        click(ui,"Copy");
        check(!d.canRedo() && d.figures().size()==2,"branch after undo");
        click(ui,"Grow");
        check(b.active().geometry().getBounds().width==100,"resize");
        click(ui,"Delete");
        click(ui,"Clear");
        check(d.figures().isEmpty(),"clear");
        click(ui,"Undo");
        check(d.figures().size()==1,"undo clear");
        click(ui,"Triangle");
        for (int[] p : new int[][]{{100,20},{170,130},{250,100}}) drag(b,p[0],p[1],p[0],p[1]);
        check(d.figures().size()==2 && d.figures().get(1).kind()==Triangle,"triangle");
        for (var kind : new Figure.Kind[]{Line,Square,Circle}) {
            click(ui,kind.name());
            drag(b,300,200,220,140);
            check(d.figures().get(d.figures().size()-1).kind()==kind,"tool");
        }
        check(new Board().drawing.figures().isEmpty(),"independent boards");
        try {
            var bytes = new ByteArrayOutputStream();
            ImageIO.write(b.image(),"png",bytes);
            var decoded = ImageIO.read(new ByteArrayInputStream(bytes.toByteArray()));
            check(decoded.getRGB(50,50)==b.ink.getRGB(),"PNG round trip");
        } catch (IOException ex) { throw new AssertionError(ex); }
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(EditorTest::test);
        System.out.println("Editor tests passed");
    }
}
