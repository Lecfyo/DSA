import java.util.NoSuchElementException;

/**
 * LList.java — Linked-list implementation of the List ADT.
 *
 * YOUR TASK: implement every method marked TODO.
 *
 * Unlike AList, LList uses nodes linked by pointers rather than
 * a contiguous array. You will use two node types:
 *
 *   - Link  (defined at the bottom of this file) — holds one data element
 *   - A "header node" (a Link with data == null) at the front of the chain
 *     so that insert() never has a special case for an empty list.
 *
 * ---------------------------------------------------------------
 * Structure diagram (4-element list, curr points at "C"):
 *
 *   head                    curr
 *    |                       |
 *    v                       v
 *  [null|*]-->[A|*]-->[B|*]-->[C|*]-->[D|*]-->[null]
 *  header
 *
 *  - head  always points to the header node (never changes).
 *  - curr  points to the node BEFORE the "current" element,
 *            so that insert() and remove() can splice in O(1).
 *    Wait — that means getValue() returns curr.next.element, not curr.element!
 *    Make sure you understand why before you start coding.
 *
 *  - listSize tracks the number of real data elements (not counting header).
 * ---------------------------------------------------------------
 *
 * Before writing any method, re-read the matching AList method
 * and ask: "How would I do the same thing without array indices?"
 */
public class LList implements List {

    // -------------------------------------------------------
    // Inner Node Class  (provided — do not modify)
    // -------------------------------------------------------

    /** A single node in the linked chain. */
    private static class Link {
        Object element;
        Link   next;

        Link(Object it, Link nextVal) { element = it; next = nextVal; }
        Link(Link nextVal)            { element = null; next = nextVal; }
    }

    // -------------------------------------------------------
    // Fields
    // -------------------------------------------------------

    private Link head;      // header node — always exists, data is null
    private Link curr;      // node BEFORE the current element
    private int  listSize;  // number of real data elements

    // -------------------------------------------------------
    // Constructor
    // -------------------------------------------------------

    /**
     * Create an empty LList.
     *
     * The header node trick: allocate one Link with null data and
     * point both head and curr at it.
     */
    public LList() {
        head     = new Link(null);  // header node
        curr     = head;
        listSize = 0;
    }

    // -------------------------------------------------------
    // List ADT — implement each method below
    // -------------------------------------------------------

    /**
     * Remove all elements.
     * Reset to the same state as a freshly-constructed LList.
     *
     * Hint: just re-initialize head and curr like the constructor does.
     */
    @Override
    public void clear() {
        head = new Link(null);
	curr = head;
	listSize = 0;
    }

    /**
     * Insert "it" at the current position (before the current element).
     *
     * Steps:
     *  1. Create a new Link whose next points to curr.next.
     *  2. Set curr.next to the new Link.
     *  3. Increment listSize.
     *
     * Example — inserting X with curr pointing before C:
     *   Before: head-->[A]-->[B]-->[C]-->[D]--null
     *                           ^curr
     *   After:  head-->[A]-->[B]-->[X]-->[C]-->[D]--null
     *                           ^curr (still before X, i.e. points at B's link)
     *
     * Wait — re-read the diagram in the class comment.
     * curr points to the node BEFORE the current element.
     * So "insert before C" means inserting between curr and curr.next.
     */
    @Override
    public boolean insert(Object it) {
        curr.next = new Link(it, curr.next);
	listSize++;
	return true; 
    }

    /**
     * Append "it" after the last element.
     *
     * Hint: walk to the end of the list and attach a new node.
     * (Or maintain a tail pointer — your choice, but document it.)
     *
     * Does not change curr.
     */
    @Override
    public boolean append(Object it) {
        Link pointer= curr;
	while(pointer.next!=null){
		pointer=pointer.next;
	}
	pointer.next= new Link(it, pointer.next);
	listSize++;
        return true;
    }

    /**
     * Remove and return the current element (curr.next).
     *
     * Steps:
     *  1. If isAtEnd(), throw NoSuchElementException.
     *  2. Save the element from curr.next.
     *  3. Splice out curr.next (curr.next = curr.next.next).
     *  4. Decrement listSize.
     *  5. Return the saved element.
     */
    @Override
    public Object remove() throws NoSuchElementException {
	if(curr.next==null){
	throw new NoSuchElementException("Current is null");
	} else{
	Object deletedElement=curr.next.element;
	curr.next=curr.next.next;
	listSize--;
        return deletedElement; // replace
    }
    }

    /** Move the current position to just before the first real element. */
    @Override
    public void moveToStart() {
        curr = head;   // curr = header node → curr.next = first element
    }

    /**
     * Move the current position to the end (past the last element).
     *
     * Hint: walk curr forward until curr.next == null.
     */
    @Override
    public void moveToEnd() {
	while(curr.next!=null) curr=curr.next;

    }

    /**
     * Move the current position one step backward.
     * No change if already at the beginning (curr == head).
     *
     * This is the trickiest method in LList because you can only
     * walk forward in a singly-linked list.
     *
     * Strategy: if curr != head, walk from head forward until
     * you reach the node just before curr, then set curr to it.
     *
     * Time complexity: O(n) — that is expected and acceptable.
     */
    @Override
    public void prev() {
        if (curr == head) return; // already at start
        Link node=head;
	while(node.next!=curr) node=node.next;
	curr=node;
    }

    /**
     * Move the current position one step forward.
     * No change if already at end (isAtEnd()).
     */
    @Override
    public void next() {
        if (!isAtEnd()) curr = curr.next;
    }

    /** Return the number of real data elements in the list. */
    @Override
    public int length() {
        return listSize;
    }

    /**
     * Return the 0-based index of the current position.
     *
     * Hint: walk from head, counting steps until you reach curr.
     */
    @Override
    public int currPos() {
        int steps=0;
	Link node= head;
	while(node!=curr){
	steps++;
	node=node.next;
	}
        return steps; 
    }

    /**
     * Set the current position to index "pos" (0-based).
     * Returns false if pos < 0 or pos > listSize.
     *
     * Hint: start from head and call next() pos times.
     */
    @Override
    public boolean moveToPos(int pos) {
        if (pos < 0 || pos > listSize) return false;
        curr = head;
        for(int i=0; i<pos; i++) curr=curr.next;
        return true;
    }

    /**
     * Return true if the current position is past the last element
     * (i.e., curr.next == null).
     */
    @Override
    public boolean isAtEnd() {
        return curr.next == null;
    }

    /**
     * Return the current element (the data in curr.next).
     *
     * @throws NoSuchElementException if isAtEnd() is true
     */
    @Override
    public Object getValue() throws NoSuchElementException {
        if (isAtEnd()) {
            throw new NoSuchElementException("getValue() called past end of list");
        }
        return curr.next.element;
    }

    /** Return true if the list contains no real data elements. */
    @Override
    public boolean isEmpty() {
        return listSize == 0;
    }

    // -------------------------------------------------------
    // toString  (useful for debugging — implement after the rest works)
    // -------------------------------------------------------

    /**
     * Returns something like:  LList[ A B <C> D ]
     * where the element after curr is marked with <>.
     *
     * Hint: walk from head.next, comparing each node to curr.next.
     */
    @Override
    public String toString() {
	String LList = "LList[ ";
        Link node = head;
	   for(int i=0; i<listSize; i++){
		   if(node==curr){
			LList= LList + "< " + node.next.element + " > ";
		   }
		   LList=LList + node.next.element + " ";
		   node=node.next;
	   }
        return LList + "]";
    }
}
