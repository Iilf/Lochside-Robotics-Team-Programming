package org.firstinspires.ftc.teamcode.link;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/**
 * Tiny streaming JSON writer (no external library needed). Non-finite doubles are written as
 * {@code null} because JSON has no NaN/Infinity.
 */
public final class JsonWriter {

    private final StringBuilder out = new StringBuilder(4096);
    /** One entry per open object/array: true while that container has no elements yet. */
    private final Deque<Boolean> firstInContainer = new ArrayDeque<>();
    private boolean afterName = false;

    public JsonWriter beginObject() {
        beforeValue();
        out.append('{');
        firstInContainer.push(Boolean.TRUE);
        return this;
    }

    public JsonWriter endObject() {
        out.append('}');
        firstInContainer.pop();
        return this;
    }

    public JsonWriter beginArray() {
        beforeValue();
        out.append('[');
        firstInContainer.push(Boolean.TRUE);
        return this;
    }

    public JsonWriter endArray() {
        out.append(']');
        firstInContainer.pop();
        return this;
    }

    /** Writes an object key; the next call must write its value. */
    public JsonWriter name(String name) {
        if (!firstInContainer.peek()) {
            out.append(',');
        }
        appendQuoted(name);
        out.append(':');
        afterName = true;
        return this;
    }

    public JsonWriter value(String value) {
        if (value == null) {
            return nullValue();
        }
        beforeValue();
        appendQuoted(value);
        return this;
    }

    public JsonWriter value(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return nullValue();
        }
        beforeValue();
        out.append(String.format(Locale.US, "%.5f", value));
        return this;
    }

    public JsonWriter value(long value) {
        beforeValue();
        out.append(value);
        return this;
    }

    public JsonWriter value(boolean value) {
        beforeValue();
        out.append(value ? "true" : "false");
        return this;
    }

    public JsonWriter nullValue() {
        beforeValue();
        out.append("null");
        return this;
    }

    // Convenience: name + value in one call.
    public JsonWriter field(String name, String value) {
        return name(name).value(value);
    }

    public JsonWriter field(String name, double value) {
        return name(name).value(value);
    }

    public JsonWriter field(String name, long value) {
        return name(name).value(value);
    }

    public JsonWriter field(String name, boolean value) {
        return name(name).value(value);
    }

    @Override
    public String toString() {
        return out.toString();
    }

    private void beforeValue() {
        if (afterName) {
            afterName = false; // comma already written by name()
        } else if (!firstInContainer.isEmpty() && !firstInContainer.peek()) {
            out.append(',');
        }
        if (!firstInContainer.isEmpty()) {
            firstInContainer.pop();
            firstInContainer.push(Boolean.FALSE);
        }
    }

    private void appendQuoted(String text) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }
}
