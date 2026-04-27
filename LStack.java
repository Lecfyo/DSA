/**
 * LStack.java — Linked-list-based Stack implementation.
 *
 * YOUR TASK: implement every method marked TODO.
 *
 * IMPORTANT DESIGN RULE:
 *   You must use an LList as your ONLY internal storage.
 *   You may NOT add any other fields (no Node pointers, no arrays).
 *   Every operation must delegate to your LList.
 *
 * ---------------------------------------------------------------
 * Mapping stack operations to List operations:
 *
 *   Stack concept     | LList operation
 *   ------------------|-------------------------------
 *   "top" of stack    | position 0 (front of list)
 *   push(it)          | moveToStart(), then insert(it)
 *   pop()             | moveToStart(), then remove()
 *   topValue()        | moveToStart(), then getValue()
 *
 * Why front-of-list as the top?
 *   insert() at the current position is O(1) for LList,
 *   and so is remove() — making both push and pop O(1).
 *
 * ---------------------------------------------------------------
 * Think before you code:
 *   Q1: Why does push use insert() rather than append()?
 *   Q2: What would happen to topValue() if you used append()
 *       for push instead?  Try it mentally!
 * ---------------------------------------------------------------
 */
public class LStack implements Stack {

    // -------------------------------------------------------
    // Fields  (exactly one — do not add others)
    // -------------------------------------------------------

    private LList list;   // the underlying linked list

    // -------------------------------------------------------
    // Constructor
    // -------------------------------------------------------

    /** Create an empty stack. */
    public LStack() {
        list = new LList();
    }

    // -------------------------------------------------------
    // Stack ADT Implementation
    // -------------------------------------------------------

    /**
     * Reinitialize the stack to empty.
     * Delegate to LList.
     */
    @Override
    public void clear() {
        list.clear();
    }

    /**
     * Push "it" onto the top of the stack.
     *
     * Steps:
     *   1. Move the list cursor to the start (so position 0 is current).
     *   2. Insert "it" at the current position.
     *
     * @return true (always succeeds for a linked list)
     */
    @Override
    public boolean push(Object it) {
        list.moveToStart();
	list.insert(it);
        return true; 
    }

    /**
     * Remove and return the top element.
     *
     * Steps:
     *   1. Move the list cursor to the start.
     *   2. Remove and return the current element.
     *
     * @throws java.util.NoSuchElementException if the stack is empty
     */
    @Override
    public Object pop() {
        list.moveToStart();
        return list.remove();
    }

    /**
     * Return the top element without removing it.
     *
     * Steps:
     *   1. Move the list cursor to the start.
     *   2. Return getValue().
     *
     * @throws java.util.NoSuchElementException if the stack is empty
     */
    @Override
    public Object topValue() {
        list.moveToStart();
        return list.getValue(); 
    }

    /** Return the number of elements in the stack. */
    @Override
    public int length() {
        return list.length();
    }

    /** Return true if the stack is empty. */
    @Override
    public boolean isEmpty() {
        return list.isEmpty(); 
    }

    // -------------------------------------------------------
    // toString  (delegate to LList — free debugging help)
    // -------------------------------------------------------

    /**
     * Returns a string like:  LStack(top) [ A B C ] (bottom)
     */
    @Override
    public String toString() {
        return "LStack(top) " + list.toString() + " (bottom)";
    }
}
