import java.util.Scanner;

/**
 * MarkdownConverter.java
 * Main driver — brings together all three parts.
 *
 * Usage:
 *   java MarkdownConverter [startFile]
 *
 * If startFile is provided, that file is loaded immediately.
 * If no argument is given, the user is prompted for a filename.
 *
 * Parts to complete:
 *   Part I  — basic renderLoop()
 *   Part II — add Back/Forward via NavigationHistory
 *   Part III — add [C] Crawl option via SiteCrawler
 */
public class MarkdownConverter {

    // -------------------------------------------------------
    // Fields
    // -------------------------------------------------------
    private MarkdownParser     parser;
    private NavigationHistory  history;   // Part II
    //private SiteCrawler        crawler;   // Part III
    private Scanner            input;

    // -------------------------------------------------------
    // Constructor
    // -------------------------------------------------------
    public MarkdownConverter() {
        parser  = new MarkdownParser();
        history = new NavigationHistory();   // Part II: uncomment when ready
      //  crawler = new SiteCrawler();         // Part III: uncomment when ready
        input   = new Scanner(System.in);
    }

    // -------------------------------------------------------
    // Main Entry Point
    // -------------------------------------------------------
    public static void main(String[] args) {
        MarkdownConverter mc = new MarkdownConverter();

        String startFile;
        if (args.length > 0) {
            startFile = args[0];
        } else {
            System.out.print("Enter a Markdown file to open:");
            startFile = mc.input.nextLine().trim();
        }

        mc.run(startFile);
    }

    // -------------------------------------------------------
    // Main Loop
    // -------------------------------------------------------

    /**
     * Loads the given file and enters the interactive menu loop.
     *
     * @param startFile the .md file to load first
     */
    public void run(String startFile) {
        // TODO (Part II): record the starting file in history
        // history.visit(startFile);
	history.visit(startFile);
        boolean loaded = parser.renderFile(startFile, input);
        if (!loaded) {
            System.out.println("Could not open " + startFile + ". Exiting.");
            return;
        }

        // main menu loop
        while (true) {
            printMenu();
            String choice = input.nextLine().trim();

            if (choice.equalsIgnoreCase("Q")) {
                System.out.println("Goodbye!");
                break;

            } else if (choice.equalsIgnoreCase("F")) {
                // --- Open file by name ---
                System.out.print("Enter filename: ");
                String filename = input.nextLine().trim();
                boolean ok = parser.renderFile(filename, input);
                if (ok) {
                    // TODO (Part II): 
		    history.visit(filename);
                }

            } else if (choice.equalsIgnoreCase("B")) {
                // --- Back (Part II) ---
                // TODO: check history.canGoBack(), call history.goBack(),
                //       then parser.renderFile(page)
		if(history.canGoBack()){

			parser.renderFile(history.goBack(), input);
			} else System.out.println("Unknown option: '" + choice + "'");

            } else if (choice.equalsIgnoreCase("W")) {
                // --- Forward (Part II) ---
                // TODO: check history.canGoForward(), call history.goForward(),
                //       then parser.renderFile(page)
		if(history.canGoForward()){
			parser.renderFile(history.goForward(), input);
		} else System.out.println("Unknown option: '" + choice + "'");

            } else if (choice.equalsIgnoreCase("C")) {
                // --- Crawl (Part III) ---
                // TODO: get current page from history, run crawler.crawl(page),
                //       then crawler.printResults(page)

            } else {
                // --- Follow link number ---
                try {
                    int linkNum = Integer.parseInt(choice);
                    String target = parser.getLinkText(linkNum);
                    if (target == null) {
                        System.out.println("Invalid link number: " + linkNum);
                    } else {
                        boolean ok = parser.renderFile(target, input);
                        if (ok) {
                            // TODO (Part II): 
			    history.visit(target);
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Unknown option: '" + choice + "'");
                }
            }
        }

        input.close();
    }

    // -------------------------------------------------------
    // Menu Printer
    // -------------------------------------------------------

    /**
     * Prints the interactive menu.
     * Only shows [B] and [W] options when navigation allows it (Part II).
     * Only shows [C] after Part III is implemented.
     */
    private void printMenu() {
        System.out.println();
        System.out.println("Options:");

        int linkCount = parser.getLinkCount();
        if (linkCount > 0) {
            System.out.println("  [1-" + linkCount + "]  Follow a link");
        }

        System.out.println("  [F]    Open a file by name");

        // TODO (Part II): conditionally show Back/Forward
        if(history.canGoBack())    System.out.println("  [B]    Go Back");
        if(history.canGoForward()) System.out.println("  [W]    Go Forward");

        // TODO (Part III): show Crawl option
        System.out.println("  [C]    Crawl site from current page");

        System.out.println("  [Q]    Quit");
        System.out.print("Your choice: ");
    }
}
