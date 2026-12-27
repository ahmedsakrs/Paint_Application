# Paint Application

A Java Swing drawing editor for building pictures from lines, rectangles, squares, circles and triangles. Edit individual shapes, undo changes and export a PNG. No third-party dependencies.

![Swing editor displaying a landscape made from triangles, a circle and lines](docs/editor.png)

## Run

From the repository root with a **JDK 21** installation and a graphical desktop:

```sh
javac -d out src/finalproject/*.java
java -cp out finalproject.FinalProject
```

In an IDE, mark `src` as the source root and run `finalproject.FinalProject`. The original NetBeans project is preserved in `FinalProject.zip`. The commands above build the updated source directly.

## Draw and edit

- Drag to draw a line, rectangle, square or circle. For a triangle, click three corners. Press Escape to cancel.
- Choose **Select** and click a shape. For outlines, click the edge. Drag to move. When shapes overlap, the topmost matching shape wins.
- **Color** and **Fill** update the selection or set defaults for new shapes. **Grow** and **Shrink** resize the selected shape around its first point.
- **Export PNG** saves the entire canvas on a white background, without selection marks. PNG files are flat images. Save before closing the window because editable shapes live only in memory.

| Action | Shortcut |
| --- | --- |
| Undo | Ctrl+Z |
| Redo | Ctrl+Y or Ctrl+Shift+Z |
| Duplicate selection | Ctrl+D |
| Remove selection | Delete |
| Deselect or cancel drawing | Escape |

## Implementation

- [Figure](src/finalproject/Figure.java) stores immutable geometry and style and handles drawing and hit testing with Java2D.
- [Drawing](src/finalproject/Drawing.java) keeps up to 100 undo steps per document. A new edit clears the redo stack.
- [Board](src/finalproject/Board.java) previews a drag without adding history entries until release.
- [FinalProject](src/finalproject/FinalProject.java) assembles the Swing controls on the event dispatch thread.

## Test without a display

```sh
javac -d out src/finalproject/*.java test/finalproject/*.java
java -Djava.awt.headless=true -cp out finalproject.EditorTest
```

The test drives Swing controls and mouse events, checks editing and history behavior, and encodes and decodes a PNG in memory.
