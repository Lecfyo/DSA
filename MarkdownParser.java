import java.io.*;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.io.*;
import java.util.Scanner;


/**
 * MarkdownParser.java
 * Reads a .md file, validates its syntax (Part II), and renders
 * it as plain text with word wrapping and paging (Part I).
 *
 * Parts to complete:
 *   Part I  — renderFile(), wrapLine(), extractLinks()
 *   Part II — validateSyntax() using LinkedStack
 */
public class MarkdownParser {

    // -------------------------------------------------------
    // Constants — feel free to change the defaults
    // -------------------------------------------------------
    public static final int DEFAULT_COLUMNS = 60;
    public static final int DEFAULT_ROWS    = 20;
    public static final int MAX_LINKS       = 20;  // max links per page

    // -------------------------------------------------------
    // Fields
    // -------------------------------------------------------
    private int columns;       // display width  (number of chars per line)
    private int rows;          // display height (lines before paging)

    /** Parallel arrays: linkText[i] and linkTarget[i] for link i+1 */
    private String[] linkText;
    private String[] linkTarget;
    private int      linkCount;

    // -------------------------------------------------------
    // Constructor
    // -------------------------------------------------------
    public MarkdownParser(int columns, int rows) {
        this.columns    = columns;
        this.rows       = rows;
        this.linkText   = new String[MAX_LINKS];
        this.linkTarget = new String[MAX_LINKS];
        this.linkCount  = 0;
    }

    /** Convenience constructor using defaults. */
    public MarkdownParser() {
        this(DEFAULT_COLUMNS, DEFAULT_ROWS);
    }

    // -------------------------------------------------------
    // Part I — File Rendering
    // -------------------------------------------------------

    /**
     * Reads the specified Markdown file, renders it to the
     * console, and populates the link arrays.
     *
     * Steps:
     *  1. Open the file (handle FileNotFoundException gracefully).
     *  2. For each line, call parseLine() to convert Markdown to plain text.
     *  3. Word-wrap each rendered line to `columns` width.
     *  4. Collect rendered lines; after every `rows` lines, pause for paging.
     *  5. After the full file, print the link summary.
     *
     * @param filename the .md file to open
     * @return true if the file was loaded successfully, false otherwise
     */
    public boolean renderFile(String filename, Scanner in) {
        linkCount = 0;  // reset links for each new file
	boolean loop= true;
        // TODO: open the file, loop over lines, call parseLine(),
        //       handle paging, print link summary.
        //
        // Starter skeleton:
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            java.util.List<String> renderedLines = new ArrayList<>();
            String rawLine;
            int lineNumber = 0;
	    int counter=0;

            while (((rawLine = reader.readLine()) != null) && (loop!=false)) {
                lineNumber++;
		if(validateLine(rawLine,lineNumber)!=null){
			loop=false;
			renderedLines.addAll(parseLine(validateLine(rawLine, lineNumber),lineNumber));
		} else renderedLines.addAll(parseLine(rawLine, lineNumber));
            }

            reader.close();
	    for(int i=0; i<renderedLines.size(); i++){
		for(int j=0; j<renderedLines.get(i).length(); j++){
			if((renderedLines.get(i).charAt(j)=='\n')){
				System.out.print(renderedLines.get(i).charAt(j));
				counter++;
			} else{
				System.out.print(renderedLines.get(i).charAt(j));
			}
			if((counter==rows)){
				System.out.print("\n[Press ENTER for next page, Q to stop] "); 
				String input = in.nextLine().trim();
				if(input.equalsIgnoreCase("Q")){
					System.out.print("\nLinks on this page:\n");
					for(int b=0; b<linkCount; b++){
		   				System.out.println("  [" + (b + 1) + "] " + linkText[b]);
			}
			return true;
			}
			counter=0;
				}
			}
			}
			if(linkCount>0) System.out.print("\nLinks on this page:\n");
			for(int b=0; b<linkCount; b++){
		   		System.out.println("  [" + (b + 1) + "] " + linkText[b]);
			}

		
	   
            // TODO: page through renderedLines, pausing every `rows` lines
            // TODO: print link summary (if linkCount > 0)

            return true;
	} catch (FileNotFoundException e) {
            System.out.println("Error: File '" + filename + "' not found.");
            return false;
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return false;
        }
    }


    /**
     * Converts a single raw Markdown line into one or more plain-text
     * output lines (word-wrapped to `columns`).
     *
     * Markdown constructs to handle:
     *   - Lines starting with #, ##, ### → heading decoration
     *   - **text**  → *text*
     *   - _text_    → _text_  (kept)
     *   - [text](target.md) → [N] text []  (and store in linkText/linkTarget)
     *   - --- alone on a line → full-width divider
     *   - blank line → blank line
     *   - everything else → plain text, collapsed whitespace, word-wrapped
     *
     * @param rawLine   the original line from the file
     * @param lineNum   1-based line number (used for error messages in Part II)
     * @return a List of display strings (may be multiple due to wrapping)
     */
    public java.util.List<String> parseLine(String rawLine, int lineNum) {
        java.util.List<String> output = new ArrayList<>();

        if (rawLine == null || rawLine.trim().isEmpty()) {
            output.add("\n");   // blank line → paragraph break
            return output;
        }

        String line = rawLine.trim();
	
        // --- Heading detection ---
        if (line.startsWith("### ")) {
            output.add("~ " + rawLine.substring(4) + " ~" +"\n");
        } else if (line.startsWith("## ")) {
            output.add("--- " + rawLine.substring(3) + " ---" + "\n");
        } else if (line.startsWith("# ")) {
	    String text = rawLine.substring(2).toUpperCase();
            output.add("\n"+"=".repeat(this.columns)+"\n");
	    output.add(center(text, columns));
	    output.add("\n" + "=".repeat(this.columns)+"\n");
        } else if (line.equals("---")) {
	    output.add("-".repeat(this.columns)+"\n");
        } 
	else {
            // --- Inline formatting pass ---
            String processed = processInline(line, lineNum);
	    output.addAll(wrapLine(processed,columns));
	}
        return output;
    
    }

    /**
     * Processes inline Markdown within a single paragraph line:
     *   **bold** → *bold*
     *   _italic_ → _italic_ (unchanged)
     *   [text](url) → [N] text []
     *
     * You do NOT need to handle nested formatting (e.g. **_bold italic_**).
     *1
     * @param line    the line text (after heading detection)
     * @param lineNum used for syntax-error messages (Part II)
     * @return the processed line ready for word-wrapping
     */
    private String processInline(String line, int lineNum) {
        StringBuilder result = new StringBuilder();
	int i=0;
	String linkData="";
	while (i < line.length()) {
        	char c = line.charAt(i);
                if (c == '*' && i+1 < line.length() && line.charAt(i+1) == '*') {
                   for(int j=i+2; j<line.length(); j++){
			c=line.charAt(j);
			if((c == '*' && j+1 < line.length() && line.charAt(j+1) == '*')){
				i++;
				while(i<j+1){
					result.append(line.charAt(i));
					i++;
				}
				j=line.length();
			}
		   }

               }else if (c == '[') {
                   for(int j=i+1; j<line.length(); j++){
			c=line.charAt(j);
			if((c == ']' && j < line.length() && line.charAt(j+1) == '(')){
				for(int a=j+1; a<line.length(); a++){
					if(line.charAt(a)==')'){
						linkCount++;
						result.append("[" +linkCount +"] ");
						i++;
						while(i<j){
							result.append(line.charAt(i));
							i++;
						}
						result.append(" []");
						i++;
						i++;
						while(i<a){
							linkData=linkData+line.charAt(i);
							i++;}
						linkText[linkCount-1]=linkData;
						linkData="";
						a=line.length();
						j=line.length();

					}

				}
				

               }
	       }
	       }else {
                   result.append(c);
               }
               i++;

		

	   }
        return result.toString();
    }

    /**
     * Word-wraps a string to at most `maxWidth` characters per line,
     * never breaking in the middle of a word.
     *
     * @param text     the text to wrap
     * @param maxWidth the maximum line width
     * @return a List of lines, each at most maxWidth characters long
     */
    public java.util.List<String> wrapLine(String text, int maxWidth) {
        java.util.List<String> lines = new ArrayList<>();
	String tempString= "";
	int k=0;
	String[] words = text.split(" ");
	    for(int i=0; i<words.length; i++){
		k+=words[i].length();
		if(k>maxWidth){
			lines.add(tempString.substring(0,k-words[i].length()-1)+"\n");
			tempString=words[i] + " ";
			k=tempString.length();
			if((i==words.length-1)) lines.add(tempString.substring(0,k-1) + "\n");
			k++;
		} else if(k==maxWidth){
			tempString= tempString + words[i];
			if(i==(words.length-1)&&(tempString!="")) lines.add(tempString.substring(0,k)+"\n");
		} else {
			tempString = tempString + words[i] + " ";
			k++;
			if(i==(words.length-1)&&(tempString!="")){
				lines.add(tempString.substring(0,k-1)+"\n");
			}
		}
		}
	return lines;
	    }

    // -------------------------------------------------------
    // Part II — Syntax Validation
    // -------------------------------------------------------

    /**
     * Validates delimiter balance in a single line using a LinkedStack.
     *
     * Delimiters to check (in priority order as you scan left-to-right):
     *   **  opens/closes bold  → push/pop a token "**"
     *   _   opens/closes italic → push/pop "_"
     *   [   opens link text    → push "["
     *   ]   closes link text   → pop, expect "["
     *   (   opens link URL     → push "("
     *   )   closes link URL    → pop, expect "("
     *
     * Note: "](" is NOT a mismatch — ] closes [ and ( opens next.
     *
     * @param line    the line to validate
     * @param lineNum the 1-based line number (for error messages)
     * @return null if the line is valid; an error message string if not
     */
    public String validateLine(String line, int lineNum) {
        // TODO: use a LinkedStack<String> to check balance.
        //
        // When you detect an error, return a descriptive message such as:
        //   "SYNTAX ERROR on line 5: Unexpected ')' — no matching '(' found."
        //
        // After scanning the whole line, if the stack is non-empty:
        //   "SYNTAX ERROR on line 5: Unclosed '[' — missing closing ']'."
	LStack stack= new LStack();
	int i=0;
	while(i<line.length()){
		if(line.charAt(i)=='*' && i+1 < line.length() && line.charAt(i+1)=='*'){
			if(stack.isEmpty()!=true){
				if(stack.topValue()=="**"){
					stack.pop();
			} else if((stack.topValue()!="**")){
				return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue()+ stack.topValue() +"' delimiter.";
			}
		} else stack.push("**");
		}
	
		if(line.charAt(i)=='_'){
			if(stack.isEmpty()!=true){
				if(stack.topValue()=="_"){
					stack.pop();
			} else if((stack.topValue()!="_")){
				return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() +"' delimiter.";
			}
		} else stack.push("_");
		}
		if(line.charAt(i)=='['){
			if(stack.isEmpty()){
			stack.push("[");
			} else{
				return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() +"' delimiter.";
		}
		}
		if(line.charAt(i)==']'){
			if(stack.isEmpty()!=true){
				if(stack.topValue()=="["){
				stack.pop();
				} else return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() +"' delimiter.";
			}else return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() +"' delimiter.";
		}
		if(line.charAt(i)=='('){
			if(stack.isEmpty()){
			stack.push("(");
			} else{
				return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() +"' delimiter.";
		}
		}
		if(line.charAt(i)==')'){
			if(stack.isEmpty()!=true){
				if(stack.topValue()=="("){
					stack.pop();
				} else return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() +"' delimiter.";
			}else return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() +"' delimiter.";
		}
		i++;

	}
	if(stack.isEmpty()){
	return null;
	} else if(stack.topValue()=="**"){
	return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() + stack.topValue() + "' delimiter."; 
	}else return "SYNTAX ERROR on line " + lineNum + ": Unclosed '" + stack.topValue() + "' delimiter."; 
    }

    
    // -------------------------------------------------------
    // Accessor Methods
    // -------------------------------------------------------

    /** Returns the number of links found on the last rendered page. */
    public int getLinkCount() { return linkCount; }

    /**
     * Returns the filename target of link number `n` (1-based).
     * Returns null if n is out of range.
     */
    public String getLinkTarget(int n) {
        if (n < 1 || n > linkCount) return null;
        return linkTarget[n - 1];
    }

    /** Returns the display text of link number `n` (1-based). */
    public String getLinkText(int n) {
        if (n < 1 || n > linkCount) return null;
        return linkText[n - 1];
    }

    // -------------------------------------------------------
    // Helper utilities (already implemented for you)
    // -------------------------------------------------------

    /**
     * Returns a string of `n` repetitions of character `c`.
     * Useful for drawing horizontal rules and heading decorations.
     */
    public static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    /**
     * Centers a string within a field of width `width`,
     * padding both sides with spaces.
     */
    public static String center(String s, int width) {
        if (s.length() >= width) return s;
        int totalPad = width - s.length();
        int leftPad  = totalPad / 2;
        int rightPad = totalPad - leftPad;
        return repeat(' ', leftPad) + s + repeat(' ', rightPad);
    }
}
