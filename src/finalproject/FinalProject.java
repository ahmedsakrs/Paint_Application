package finalproject;

import java.awt.*;
import java.io.*;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.*;
import finalproject.Figure.Kind;

public final class FinalProject extends JPanel {
    final Board board = new Board();
    private final Drawing drawing = board.drawing;
    private final JLabel status = new JLabel();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Paint");
            frame.setContentPane(new FinalProject());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setMinimumSize(frame.getMinimumSize());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    FinalProject() {
        super(new BorderLayout());
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 10));
        tools.setBackground(new Color(0x172844));
        JLabel name = new JLabel("   PAINT    ");
        name.setForeground(Color.WHITE);
        tools.add(name);
        ButtonGroup group = new ButtonGroup();
        for (Kind kind : Kind.values()) {
            JToggleButton b = new JToggleButton(kind.name(), kind == board.tool);
            b.addActionListener(e -> {
                board.tool = kind;
                board.cancel();
            });
            group.add(b);
            tools.add(b);
        }
        button(tools,"Export PNG",this::save);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT,4,6));
        JButton color = button(actions,"Color",() -> {
            Color c = JColorChooser.showDialog(this,"Choose color",board.ink);
            if (c == null) return;
            board.ink = c;
            if (board.selected >= 0) {
                Figure f = board.active();
                replace(f.style(c,f.filled(),f.weight()));
            }
            board.updateView();
        });
        JButton fill = button(actions,"Fill",() -> {
            if (board.selected < 0) board.fill = !board.fill;
            else {
                Figure f = board.active();
                replace(f.style(f.color(),!f.filled(),f.weight()));
            }
            board.updateView();
        });
        JButton undo = button(actions,"Undo",() -> { board.cancel(); drawing.undo(); });
        JButton redo = button(actions,"Redo",() -> { board.cancel(); drawing.redo(); });
        JButton copy = button(actions,"Copy",() -> {
            drawing.add(board.active().move(16,16));
            board.selected = drawing.figures().size()-1;
        });
        JButton smaller = button(actions,"Shrink",() -> resizeFigure(0.8));
        JButton larger = button(actions,"Grow",() -> resizeFigure(1.25));
        JButton delete = button(actions,"Delete",() -> {
            drawing.remove(board.selected);
            board.cancel();
        });
        JButton clear = button(actions,"Clear",() -> { board.cancel(); drawing.clear(); });
        setMinimumSize(new Dimension(Math.max(tools.getPreferredSize().width, actions.getPreferredSize().width) + 32, 460));
        JPanel bars = new JPanel(new BorderLayout());
        bars.add(tools,BorderLayout.NORTH);
        bars.add(actions,BorderLayout.SOUTH);
        add(bars,BorderLayout.NORTH);
        add(new JScrollPane(board),BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
        add(status,BorderLayout.SOUTH);
        board.refresh = () -> {
            boolean editing = board.selected >= 0;
            for (JButton b : new JButton[]{copy,smaller,larger,delete}) b.setEnabled(editing);
            undo.setEnabled(drawing.canUndo());
            redo.setEnabled(drawing.canRedo());
            clear.setEnabled(!drawing.figures().isEmpty());
            color.setIcon(new Icon() {
                public int getIconWidth() { return 14; }
                public int getIconHeight() { return 14; }
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    g.setColor(editing ? board.active().color() : board.ink);
                    g.fillRect(x,y,14,14);
                }
            });
            fill.setText((editing ? board.active().filled() : board.fill) ? "Unfill" : "Fill");
            String hint = switch (board.tool) {
                case Triangle -> "Click three corners. Escape cancels.";
                case Select -> "Click a shape to edit it or drag to move. Select outlines by their edges.";
                default -> "Drag to draw a " + board.tool.name().toLowerCase(Locale.ROOT) + ".";
            };
            status.setText("Shapes: " + drawing.figures().size() + "      " + hint);
        };
        bind("ctrl Z",undo);
        bind("ctrl Y",redo);
        bind("ctrl shift Z",redo);
        bind("DELETE",delete);
        bind("ctrl D",copy);
        registerKeyboardAction(e -> board.cancel(),KeyStroke.getKeyStroke("ESCAPE"),WHEN_IN_FOCUSED_WINDOW);
        board.updateView();
    }

    private void replace(Figure f) { drawing.change(board.selected,f); }

    private void resizeFigure(double factor) {
        Figure next = board.active().scale(factor);
        Rectangle bounds = next.geometry().getBounds();
        if (Math.max(bounds.width,bounds.height) >= 2 && bounds.width <= board.getWidth()
                && bounds.height <= board.getHeight()) replace(next);
    }

    private JButton button(JPanel panel, String label, Runnable action) {
        JButton b = new JButton(label);
        b.addActionListener(e -> {
            action.run();
            board.updateView();
        });
        panel.add(b);
        return b;
    }

    private void bind(String key, JButton button) {
        registerKeyboardAction(e -> button.doClick(0),KeyStroke.getKeyStroke(key),WHEN_IN_FOCUSED_WINDOW);
    }

    private void save() {
        JFileChooser picker = new JFileChooser();
        picker.setSelectedFile(new File("drawing.png"));
        if (picker.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = picker.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".png")) file = new File(file + ".png");
        if (file.exists() && JOptionPane.showConfirmDialog(this,"Replace " + file.getName() + "?",
                "Export", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            ImageIO.write(board.image(),"png",file);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Export failed",JOptionPane.ERROR_MESSAGE);
        }
    }
}
