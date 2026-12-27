package finalproject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

final class Drawing {
    private final ArrayDeque<List<Figure>> past = new ArrayDeque<>(), future = new ArrayDeque<>();
    private List<Figure> current = List.of();

    List<Figure> figures() { return current; }
    boolean canUndo() { return !past.isEmpty(); }
    boolean canRedo() { return !future.isEmpty(); }

    void add(Figure f) { change(current.size(), f); }
    void remove(int i) { change(i, null); }
    void clear() { commit(List.of()); }

    void change(int i, Figure f) {
        var next = new ArrayList<>(current);
        if (f == null) next.remove(i);
        else if (i == next.size()) next.add(f);
        else next.set(i, f);
        commit(List.copyOf(next));
    }

    private void commit(List<Figure> next) {
        if (current.equals(next)) return;
        if (past.size() == 100) past.removeLast();
        past.push(current);
        current = next;
        future.clear();
    }

    void undo() {
        if (!canUndo()) return;
        future.push(current);
        current = past.pop();
    }

    void redo() {
        if (!canRedo()) return;
        past.push(current);
        current = future.pop();
    }
}
