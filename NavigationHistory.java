/**
 * NavigationHistory.java
 * Part II — Browser Back / Forward navigation using two LStacks.
 *
 * YOUR TASK: implement every method marked TODO.
 *
 * You must use LStack (which implements the Stack ADT) as your
 * only storage. No arrays, no java.util collections.
 *
 * ---------------------------------------------------------------
 * Mental model:
 *
 *   backStack   = pages you can go BACK to    (most recent on top)
 *   fwdStack    = pages you can go FORWARD to (most recent on top)
 *   currentPage = the page currently displayed
 *
 * Navigation rules:
 *
 *   visit(page):
 *     push currentPage onto backStack (if currentPage != null)
 *     if backStack exceeds MAX_HISTORY, trim the oldest (bottom) entry
 *     clear fwdStack
 *     set currentPage = page
 *
 *   goBack():
 *     push currentPage onto fwdStack
 *     pop from backStack → becomes new currentPage
 *     return new currentPage
 *
 *   goForward():
 *     push currentPage onto backStack
 *     pop from fwdStack → becomes new currentPage
 *     return new currentPage
 *
 * ---------------------------------------------------------------
 * The tricky part — trimming the BOTTOM of a stack:
 *
 *   Stacks only expose the TOP. To remove the oldest (bottom) entry:
 *
 *   Transfer-and-discard strategy:
 *     1. Pop ALL items from backStack into a temporary LStack
 *        (this reverses their order — oldest item is now on top of temp).
 *     2. Discard (pop-and-ignore) the top item of temp
 *        (that is the oldest entry).
 *     3. Pop all remaining items from temp back into backStack.
 *
 *   Document this strategy with a comment inside your visit() method.
 * ---------------------------------------------------------------
 */
public class NavigationHistory {

    public static final int MAX_HISTORY = 10;

    // -------------------------------------------------------
    // Fields  (use LStack — Stack ADT — not java.util)
    // -------------------------------------------------------

    private LStack backStack;    // pages reachable via Back
    private LStack fwdStack;     // pages reachable via Forward
    private String currentPage;  // filename currently displayed

    // -------------------------------------------------------
    // Constructor
    // -------------------------------------------------------

    public NavigationHistory() {
        backStack   = new LStack();
        fwdStack    = new LStack();
        currentPage = null;
    }

    // -------------------------------------------------------
    // Navigation Actions
    // -------------------------------------------------------

    /**
     * Navigate to a new page.
     *
     * @param filename the .md file being opened
     */
    public void visit(String filename) {
        // TODO:
        //   1. If currentPage != null, push it onto backStack.
        //
        //   2. If backStack.length() > MAX_HISTORY after the push,
        //      use the transfer-and-discard strategy to remove the
        //      oldest (bottom) entry. Comment your strategy here.
        //
        //   3. Call fwdStack.clear() — going somewhere new erases
        //      any forward history.
        //
        //   4. Set currentPage = filename.
	if(currentPage!=null){
		backStack.push(currentPage);
	}if(backStack.length() > MAX_HISTORY){
		LStack s = new LStack();
		while(!backStack.isEmpty()){
			s.push(backStack.pop());
		}
		s.pop();
		while(!s.isEmpty()){
			backStack.push(s.pop());
		}

		}
	
	fwdStack.clear();
	currentPage=filename;

    }

    /**
     * Go back one page.
     *
     * @return the filename to now display, or null if not possible
     */
    public String goBack() {
        if (!canGoBack()) return null;
        // TODO:
        //   1. Push currentPage onto fwdStack.
        //   2. currentPage = (String) backStack.pop()
        //   3. Return currentPage.
		fwdStack.push(currentPage);
		currentPage= (String) backStack.pop();

        return currentPage; 
    }

    /**
     * Go forward one page (after having gone back).
     *
     * @return the filename to now display, or null if not possible
     */
    public String goForward() {
        if (!canGoForward()) return null;
        // TODO:
        //   1. Push currentPage onto backStack.
        //   2. currentPage = (String) fwdStack.pop()
        //   3. Return currentPage.
	backStack.push(currentPage);
	currentPage= (String) fwdStack.pop();
        return currentPage;
    }

    // -------------------------------------------------------
    // Status Queries
    // -------------------------------------------------------

    /** True if there is at least one page to go back to. */
    public boolean canGoBack()    { return !backStack.isEmpty(); }

    /** True if there is at least one page to go forward to. */
    public boolean canGoForward() { return !fwdStack.isEmpty(); }

    /** The filename of the page currently displayed. */
    public String getCurrentPage() { return currentPage; }

    // -------------------------------------------------------
    // toString  (helpful for debugging)
    // -------------------------------------------------------
    @Override
    public String toString() {
        return "NavigationHistory["
             + "current="    + currentPage
             + ", backDepth=" + backStack.length()
             + ", fwdDepth="  + fwdStack.length()
             + "]";
    }
}
