package cricarena.utils;

import java.util.*;

/** Small JSON reader for the CricArena PHP API. */
public class Json {
    private final String source;
    private int index;
    private Json(String source) { this.source = source; }

    public static Object parse(String source) {
        Json parser = new Json(source == null ? "" : source);
        Object value = parser.readValue();
        parser.skipSpace();
        if (parser.index < parser.source.length()) throw new IllegalArgumentException("Unexpected JSON text.");
        return value;
    }
    private Object readValue() {
        skipSpace();
        if (index >= source.length()) return null;
        char c = source.charAt(index);
        if (c == '{') return readObject();
        if (c == '[') return readArray();
        if (c == '"') return readString();
        if (source.startsWith("true", index)) { index += 4; return true; }
        if (source.startsWith("false", index)) { index += 5; return false; }
        if (source.startsWith("null", index)) { index += 4; return null; }
        return readNumber();
    }
    private Map<String,Object> readObject() {
        Map<String,Object> map = new LinkedHashMap<>(); index++;
        skipSpace(); if (take('}')) return map;
        do { skipSpace(); String key = readString(); skipSpace(); require(':'); map.put(key, readValue()); skipSpace(); if (take('}')) return map; require(','); } while (true);
    }
    private List<Object> readArray() {
        List<Object> list = new ArrayList<>(); index++;
        skipSpace(); if (take(']')) return list;
        do { list.add(readValue()); skipSpace(); if (take(']')) return list; require(','); } while (true);
    }
    private String readString() {
        require('"'); StringBuilder out = new StringBuilder();
        while (index < source.length()) {
            char c = source.charAt(index++);
            if (c == '"') return out.toString();
            if (c == '\\') {
                if (index >= source.length()) break;
                char e = source.charAt(index++);
                switch (e) {
                    case '"': out.append('"'); break; case '\\': out.append('\\'); break; case '/': out.append('/'); break;
                    case 'b': out.append('\b'); break; case 'f': out.append('\f'); break; case 'n': out.append('\n'); break;
                    case 'r': out.append('\r'); break; case 't': out.append('\t'); break;
                    case 'u': if (index + 4 <= source.length()) { out.append((char)Integer.parseInt(source.substring(index,index+4),16)); index += 4; } break;
                    default: out.append(e);
                }
            } else out.append(c);
        }
        throw new IllegalArgumentException("Unclosed JSON string.");
    }
    private Number readNumber() {
        int start=index; while(index<source.length() && "-+0123456789.eE".indexOf(source.charAt(index))>=0) index++;
        String value=source.substring(start,index); if(value.isEmpty()) throw new IllegalArgumentException("Invalid JSON value.");
        if(value.contains(".") || value.contains("e") || value.contains("E")) return Double.parseDouble(value);
        return Long.parseLong(value);
    }
    private void skipSpace() { while(index<source.length() && Character.isWhitespace(source.charAt(index))) index++; }
    private boolean take(char c) { if(index<source.length() && source.charAt(index)==c){index++;return true;} return false; }
    private void require(char c) { if(!take(c)) throw new IllegalArgumentException("Expected '"+c+"' in JSON."); }
}
