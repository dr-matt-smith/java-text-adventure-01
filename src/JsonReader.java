import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A very small JSON reader, so the game needs no extra libraries.
 *
 * It turns JSON text into ordinary Java objects:
 *
 *   JSON object  { ... }   ->  HashMap<String, Object>
 *   JSON array   [ ... ]   ->  ArrayList<Object>
 *   JSON string  "..."     ->  String
 *   JSON number  42        ->  Integer   (or Double if it has a '.' or 'e')
 *   true / false           ->  Boolean
 *   null                   ->  null
 *
 * It works by looking at one character at a time ("pos" is where we are
 * in the text) and calling a method for whatever kind of value starts there.
 */
public class JsonReader {
    private String text;
    private int pos;

    /** Read a JSON file and return what it contains (usually a HashMap). */
    public static Object readFile(String fileName) throws IOException {
        String text = Files.readString(Path.of(fileName));
        JsonReader reader = new JsonReader(text);
        Object result = reader.readValue();

        reader.skipSpaces();
        if (reader.pos < text.length()) {
            throw reader.error("unexpected text after the end of the JSON");
        }
        return result;
    }

    private JsonReader(String text) {
        this.text = text;
        this.pos = 0;
    }

    // ------------------------------------------------------------------
    // read one value - look at the first character to decide what it is
    // ------------------------------------------------------------------

    private Object readValue() {
        skipSpaces();
        if (pos >= text.length()) {
            throw error("unexpected end of file");
        }

        char c = text.charAt(pos);
        if (c == '{') {
            return readObject();
        } else if (c == '[') {
            return readArray();
        } else if (c == '"') {
            return readString();
        } else if (c == '-' || Character.isDigit(c)) {
            return readNumber();
        } else if (text.startsWith("true", pos)) {
            pos += 4;
            return true;
        } else if (text.startsWith("false", pos)) {
            pos += 5;
            return false;
        } else if (text.startsWith("null", pos)) {
            pos += 4;
            return null;
        } else {
            throw error("unexpected character '" + c + "'");
        }
    }

    // { "key": value, "key": value }
    private HashMap<String, Object> readObject() {
        HashMap<String, Object> map = new HashMap<String, Object>();
        expect('{');

        skipSpaces();
        if (peek() == '}') {
            pos++;
            return map; // empty object
        }

        while (true) {
            skipSpaces();
            String key = readString();
            skipSpaces();
            expect(':');
            Object value = readValue();
            map.put(key, value);

            skipSpaces();
            if (peek() == ',') {
                pos++;
            } else {
                expect('}');
                return map;
            }
        }
    }

    // [ value, value, value ]
    private ArrayList<Object> readArray() {
        ArrayList<Object> list = new ArrayList<Object>();
        expect('[');

        skipSpaces();
        if (peek() == ']') {
            pos++;
            return list; // empty array
        }

        while (true) {
            list.add(readValue());

            skipSpaces();
            if (peek() == ',') {
                pos++;
            } else {
                expect(']');
                return list;
            }
        }
    }

    // "some text"   (handles \" \\ \/ \n \t \r \b \f and A style escapes)
    private String readString() {
        expect('"');
        StringBuilder sb = new StringBuilder();

        while (true) {
            if (pos >= text.length()) {
                throw error("a string is missing its closing \"");
            }
            char c = text.charAt(pos);
            pos++;

            if (c == '"') {
                return sb.toString();
            }

            if (c != '\\') {
                sb.append(c);
                continue;
            }

            // a backslash: the next character says what to add
            char next = text.charAt(pos);
            pos++;
            switch (next) {
                case 'n':  sb.append('\n'); break;
                case 't':  sb.append('\t'); break;
                case 'r':  sb.append('\r'); break;
                case 'b':  sb.append('\b'); break;
                case 'f':  sb.append('\f'); break;
                case '"':  sb.append('"');  break;
                case '\\': sb.append('\\'); break;
                case '/':  sb.append('/');  break;
                case 'u':
                    String hex = text.substring(pos, pos + 4);
                    sb.append((char) Integer.parseInt(hex, 16));
                    pos += 4;
                    break;
                default:
                    throw error("unknown escape \\" + next);
            }
        }
    }

    // 42   -7   3.5   1e3
    private Object readNumber() {
        int start = pos;
        while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
            pos++;
        }
        String number = text.substring(start, pos);

        if (number.contains(".") || number.contains("e") || number.contains("E")) {
            return Double.parseDouble(number);
        }
        return Integer.parseInt(number);
    }

    // ------------------------------------------------------------------
    // small helpers
    // ------------------------------------------------------------------

    private void skipSpaces() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    private char peek() {
        if (pos >= text.length()) {
            throw error("unexpected end of file");
        }
        return text.charAt(pos);
    }

    private void expect(char c) {
        if (peek() != c) {
            throw error("expected '" + c + "' but found '" + peek() + "'");
        }
        pos++;
    }

    /** Make an error message that says which line of the file is wrong. */
    private RuntimeException error(String message) {
        int line = 1;
        for (int i = 0; i < pos && i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                line++;
            }
        }
        return new RuntimeException("JSON error on line " + line + ": " + message);
    }
}
