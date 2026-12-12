package dev.maxmod.client.veilfx;
import java.util.ArrayDeque;
import java.util.Objects;

/** Bounded immutable document history, independent of Minecraft and GUI state. */
public final class VeilFxEditHistory<T> {
    private static final int LIMIT=128;
    private final ArrayDeque<T> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    private T current;
    public VeilFxEditHistory(T initial){current=Objects.requireNonNull(initial);}
    public T current(){return current;}
    public boolean canUndo(){return !undo.isEmpty();}
    public boolean canRedo(){return !redo.isEmpty();}
    public boolean record(T next){
        Objects.requireNonNull(next);if(next.equals(current))return false;
        push(undo,current);current=next;redo.clear();return true;
    }
    public T undo(){if(canUndo()){push(redo,current);current=undo.removeLast();}return current;}
    public T redo(){if(canRedo()){push(undo,current);current=redo.removeLast();}return current;}
    private void push(ArrayDeque<T> stack,T value){if(stack.size()>=LIMIT)stack.removeFirst();stack.addLast(value);}
}
