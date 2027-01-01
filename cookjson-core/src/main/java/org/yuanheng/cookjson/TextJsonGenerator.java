/*
 * Copyright 2016 Heng Yuan
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *   http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.yuanheng.cookjson;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Map;

import javax.json.JsonArray;
import javax.json.JsonNumber;
import javax.json.JsonObject;
import javax.json.JsonString;
import javax.json.JsonValue;
import javax.json.stream.JsonGenerationException;
import javax.json.stream.JsonGenerator;

import org.yuanheng.cookjson.value.CookJsonBinary;
import org.yuanheng.cookjson.value.CookJsonDouble;

/**
 * This is a straightforward implementation of text based JSON output in
 * space saving format.  For nicely indented format, use {@link PrettyTextJsonGenerator}.
 *
 * @author	Heng Yuan
 */
public class TextJsonGenerator implements CookJsonGenerator
{
	/**
	 * If the name is already being escaped.
	 */
	boolean m_keyNameEscaped;
	/**
	 * The output writer.
	 */
	final Writer m_out;
	/**
	 * Saved state.
	 */
	final ArrayList<Boolean> m_states = new ArrayList<Boolean> ();
	/**
	 * The current state.
	 * <p>
	 * Subclasses should not modify this value.
	 */
	int m_state = GeneratorState.INITIAL;
	/**
	 * Are we dealing with the first element in an array / object?
	 * <p>
	 * Subclasses should not modify this value.
	 */
	boolean m_first = true;

	/**
	 * Internal write buffer.  We manually buffer it rather than
	 * using BufferedWriter due to slight performance improvement.
	 */
	final static int m_max = 8192;
	final char[] m_buffer = new char[m_max + 1];	// +1 so that our single char padding logic is simpler
	/** Buffer position */
	int m_pos;

	final static int m_valueLen = 22;
	final char[] m_valueBuffer = new char[m_valueLen];

	int m_binaryFormat;

	private boolean m_closed;

	public TextJsonGenerator (OutputStream os)
	{
		m_out = new OutputStreamWriter (os, BOM.utf8);
	}

	public TextJsonGenerator (Writer out)
	{
		m_out = out;
	}

	void writeComma () throws IOException
	{
		if (m_first)
			m_first = false;
		else
			w (',');
	}

	void writeName (String name) throws IOException
	{
		writeName (name, m_keyNameEscaped);
	}

	/**
	 * Write a key name.
	 *
	 * @param	name
	 *			the key name.
	 * @param	escaped
	 *			true if the name is already quoted and escaped.
	 * @throws	IOException
	 *			in case of I/O error.
	 */
	void writeName (String name, boolean escaped) throws IOException
	{
		if (m_first)
			m_first = false;
		else
			w (',');
		if (escaped)
			w (name);
		else
			quote (name);
		w (':');
	}

	void quote (String str) throws IOException
	{
		int strLength = str.length ();
		char[] esc = m_valueBuffer;
		int start = 0;
		int i;
		w ('"');
		for (i = 0; i < strLength; ++i)
		{
			char ch = str.charAt (i);
			// most frequent chars are lower case letters.
			if (ch > '\\')
				continue;
			// upper case letters and numbers are pretty frequent too
			else if (ch > '"')
			{
				if (ch < '\\')
					continue;
				// handle '\\' case
				int len = i - start + 1;
				w (str, start, len);
				start = i;
			}
			else if (ch >= ' ')
			{
				if (ch < '"')
					continue;
				// handle '"' case
				int len = i - start;
				if (len > 0)
				{
					w (str, start, len);
				}
				w ('\\');
				start = i;
			}
			else
			{
				int len = i - start;
				if (len > 0)
				{
					w (str, start, len);
				}
				start = i + 1;
				// handle the escape sequences
				if (esc[0] == 0)
				{
					esc[0] = '\\';
					esc[2] = '0';
					esc[3] = '0';
				}
				switch (ch)
				{
					case '\b':	// 0x08
					{
						esc[1] = 'b';
						w (esc, 0, 2);
						break;
					}
					case '\t':	// 0x09
					{
						esc[1] = 't';
						w (esc, 0, 2);
						break;
					}
					case '\n':	// 0x0a
					{
						esc[1] = 'n';
						w (esc, 0, 2);
						break;
					}
					case '\r':	// 0x0d
					{
						esc[1] = 'r';
						w (esc, 0, 2);
						break;
					}
					case '\f':	// 0x0c
					{
						esc[1] = 'f';
						w (esc, 0, 2);
						break;
					}
					default:
					{
						esc[1] = 'u';
						esc[4] = Quote.hex[(ch >> 4) & 0x0f];
						esc[5] = Quote.hex[ch & 0x0f];
						w (esc, 0, 6);
						break;
					}
				}
			}
		}
		int len = i - start;
		if (len > 0)
		{
			w (str, start, len);
		}
		w ('"');
	}

	void base64Encode (byte[] value) throws IOException
	{
		// mime base 64 chars
		char[] chars = Base64.CHARS;
		w ('"');

		char[] buf = m_buffer;
		int pos = m_pos;
		final int max = m_max - 4;

		// code / algorithm from Wikipedia
		int b;
		final int len = value.length;
		for (int i = 0; i < len; i += 3)
		{
			if (pos >= max)
			{
				m_out.write (buf, 0, pos);
				pos = 0;
			}
			b = (value[i] & 0xfc) >> 2;
			buf[pos++] = chars[b];
			b = (value[i] & 0x03) << 4;
			if (i + 1 < len)
			{
				b |= (value[i + 1] & 0xf0) >> 4;
				buf[pos++] = chars[b];
				b = (value[i + 1] & 0x0f) << 2;
				if (i + 2 < len)
				{
					b |= (value[i + 2] & 0xc0) >> 6;
					buf[pos++] = chars[b];
					b = value[i + 2] & 0x3f;
					buf[pos++] = chars[b];
				}
				else
				{
					buf[pos++] = chars[b];
					buf[pos++] = '=';
				}
			}
			else
			{
				buf[pos++] = chars[b];
				buf[pos++] = '=';
				buf[pos++] = '=';
			}
		}
		m_pos = pos;
        w ('"');
	}

	void hexEncode (byte[] value) throws IOException
	{
		char[] hex = Quote.hex;
		w ('"');

		char[] buf = m_buffer;
		int pos = m_pos;
		final int max = m_max - 2;
		for (byte b : value)
		{
			if (pos >= max)
			{
				m_out.write (buf, 0, pos);
				pos = 0;
			}
			buf[pos++] = hex[(b >> 4) & 0x0f];
			buf[pos++] = hex[b & 0x0f];
		}
		m_pos = pos;

		w ('"');
	}

	/* chars length is very small comparing to m_max */
	void w (char[] chars, int offset, int length) throws IOException
	{
		int pos = m_pos;
		char[] buf = m_buffer;
		if (pos + length < m_max)
		{
			for (int i = 0; i < length; ++i)
				buf[pos++] = chars[offset++];
			m_pos = pos;
			return;
		}
		{
			int len = m_max - pos;
			for (int i = 0; i < len; ++i)
				buf[pos++] = chars[offset++];
			m_out.write (buf, 0, m_max);
			length -= len;
		}
		while (length > m_max)
		{
			m_out.write (chars, offset, m_max);
			offset += m_max;
			length -= m_max;
		}

		for (int i = 0; i < length; ++i)
			buf[i] = chars[offset++];
		m_pos = length;
	}

	void w (String str) throws IOException
	{
		w (str, 0, str.length ());
	}

	void w (String str, int offset, int length) throws IOException
	{
		int pos = m_pos;
		char[] buf = m_buffer;
		if (pos + length < m_max)
		{
			str.getChars (offset, offset + length, buf, pos);
			m_pos += length;
			return;
		}
		{
			int len = m_max - pos;
			str.getChars (offset, offset + len, buf, pos);
			m_out.write (buf, 0, m_max);
			offset += len;
			length -= len;
			pos = 0;
		}
		while (length > m_max)
		{
			m_out.write (str, offset, m_max);
			offset += m_max;
			length -= m_max;
		}
		if (length > 0)
		{
			str.getChars (offset, offset + length, buf, 0);
		}
		m_pos = length;
	}

	void w (char ch) throws IOException
	{
		char[] buf = m_buffer;
		int pos = m_pos;
		buf[pos++] = ch;
		if (pos >= m_max)
		{
			m_out.write (buf, 0, pos);
			m_pos = 0;
		}
		else
		{
			m_pos = pos;
		}
	}

	void wi (int value) throws IOException
	{
		char[] buf = m_valueBuffer;

		int pos = m_valueLen;
		boolean negative;
		if (value < 0)
		{
			if (value == Integer.MIN_VALUE)
			{
				// this value cannot be negated.  So just print it out
				// and return.
				w ("-2147483648");
				return;
			}
			negative = true;
			value = -value;
		}
		else
			negative = false;
		char[] digits = Quote.hex;
		// use do-while to generate at least 1 digit.
		do
		{
			int v = value / 10;
			int r = value % 10;
			value = v;
			buf[--pos] = digits[r];
		}
		while (value > 0);
		if (negative)
			buf[--pos] = '-';
		w (buf, pos, m_valueLen - pos);
	}

	/**
	 * JSON has no representation for NaN and infinity.
	 *
	 * @param	value
	 *			the value to check.
	 * @throws	NumberFormatException
	 *			if the value is NaN or infinity.
	 */
	private static void checkDouble (double value)
	{
		if (Double.isNaN (value) || Double.isInfinite (value))
			throw new NumberFormatException (value + " cannot be written as a JSON number.");
	}

	/**
	 * Check a value before anything is written for it, so that a rejected
	 * value leaves the output unchanged.
	 *
	 * @param	value
	 *			the value to check.
	 * @throws	NumberFormatException
	 *			if the value is NaN or infinity.
	 */
	private static void checkValue (JsonValue value)
	{
		if (value instanceof CookJsonDouble)
			checkDouble (((CookJsonDouble) value).doubleValue ());
	}

	void writeNumber (JsonNumber value) throws IOException
	{
		if (value instanceof CookJsonDouble)
			checkDouble (value.doubleValue ());
		w (value.toString ());
	}

	JsonGenerator writeValue (JsonValue value) throws IOException
	{
		switch (value.getValueType ())
		{
			case ARRAY:
			{
				JsonArray array = (JsonArray) value;
				w ('[');
				m_first = true;
				for (JsonValue v : array)
				{
					writeComma ();
					writeValue (v);
				}
				w (']');
				m_first = false;
				break;
			}
			case OBJECT:
			{
				JsonObject obj = (JsonObject) value;
				w ('{');
				m_first = true;
				for (Map.Entry<String, JsonValue> entry : obj.entrySet ())
				{
					JsonValue v = entry.getValue ();
					// names in a JsonObject are never escaped.
					writeName (entry.getKey (), false);
					writeValue (v);
				}
				w ('}');
				m_first = false;
				break;
			}
			case NULL:
			{
				w ("null");
				break;
			}
			case NUMBER:
			{
				writeNumber ((JsonNumber) value);
				break;
			}
			case STRING:
			{
				if (value instanceof CookJsonBinary)
				{
					byte[] bytes = ((CookJsonBinary) value).getBytes ();
					if (m_binaryFormat == BinaryFormat.BINARY_FORMAT_BASE64)
						base64Encode (bytes);
					else
						hexEncode (bytes);
				}
				else
				{
					quote (((JsonString)value).getString ());
				}
				break;
			}
			case TRUE:
			{
				w ("true");
				break;
			}
			case FALSE:
			{
				w ("false");
				break;
			}
		}
		return this;
	}

	@Override
	public JsonGenerator writeStartObject ()
	{
//		assert Debug.debug ("WRITE: START_OBJECT");
		if (m_state != GeneratorState.INITIAL &&
			m_state != GeneratorState.IN_ARRAY)
			throw new JsonGenerationException (ErrorMessage.invalidContext);
		try
		{
			writeComma ();
			w ('{');
			pushState (false);
			m_first = true;
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator writeStartObject (String name)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: START_OBJECT");
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			w ('{');
			pushState (false);
			m_first = true;
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator writeStartArray ()
	{
//		assert Debug.debug ("WRITE: START_ARRAY");
		if (m_state != GeneratorState.INITIAL &&
			m_state != GeneratorState.IN_ARRAY)
			throw new JsonGenerationException (ErrorMessage.invalidContext);
		try
		{
			writeComma ();
			w ('[');
			pushState (true);
			m_first = true;
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator writeStartArray (String name)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: START_ARRAY");
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			w ('[');
			pushState (true);
			m_first = true;
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, JsonValue value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: JsonValue");
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		checkValue (value);
		try
		{
			writeName (name);
			writeValue (value);
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, byte[] value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_STRING");
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			if (m_binaryFormat == BinaryFormat.BINARY_FORMAT_BASE64)
				base64Encode (value);
			else
				hexEncode (value);
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, String value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_STRING");
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			quote (value);
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, BigInteger value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (BigInteger)" + value);
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			w (value.toString ());
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, BigDecimal value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (BigDecimal)" + value);
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			w (value.toString ());
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, int value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (int)" + value);
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			wi (value);
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, long value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (long)" + value);
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			w (Long.toString (value));
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, double value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (double)" + value);
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		checkDouble (value);
		try
		{
			writeName (name);
			w (DoubleUtils.toString (value));
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String name, boolean value)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_" + (value ? "TRUE" : "FALSE"));
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			w (value ? "true" : "false");
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator writeNull (String name)
	{
//		assert Debug.debug ("WRITE: KEY_NAME: " + name);
//		assert Debug.debug ("WRITE: VALUE_NULL");
		if (m_state != GeneratorState.IN_OBJECT)
			throw new JsonGenerationException (ErrorMessage.notInObjectContext);
		try
		{
			writeName (name);
			w ("null");
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator writeEnd ()
	{
		if (m_state == GeneratorState.END)
			throw new JsonGenerationException (ErrorMessage.invalidContext);
		boolean isArray = popState ();
//		assert Debug.debug ("WRITE: " + (isArray ? "END_ARRAY" : "END_OBJECT"));
		m_first = false;
		char ch = isArray ? ']' : '}';
		try
		{
			w (ch);
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	/**
	 * Get the exception for a call that is only valid in an array.
	 *
	 * @return	the exception to be thrown.
	 */
	private JsonGenerationException notInArrayError ()
	{
		// nothing can be written after the root value.
		if (m_state == GeneratorState.END)
			return new JsonGenerationException (ErrorMessage.invalidContext);
		return new JsonGenerationException (ErrorMessage.notInArrayContext);
	}

	@Override
	public JsonGenerator write (JsonValue value)
	{
//		assert Debug.debug ("WRITE: JsonValue");
		if (m_state != GeneratorState.IN_ARRAY)
		{
			if (m_state == GeneratorState.INITIAL)
			{
				if (!(value instanceof JsonArray) &&
					!(value instanceof JsonObject))
					throw new JsonGenerationException (ErrorMessage.invalidContext);
			}
			else
				throw notInArrayError ();
		}
		checkValue (value);
		try
		{
			writeComma ();
			writeValue (value);
			// only one root value is allowed.
			if (m_state == GeneratorState.INITIAL)
				m_state = GeneratorState.END;
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (byte[] value)
	{
//		assert Debug.debug ("WRITE: VALUE_STRING");
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			if (m_binaryFormat == BinaryFormat.BINARY_FORMAT_BASE64)
				base64Encode (value);
			else
				hexEncode (value);
			return this;
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	@Override
	public JsonGenerator write (String value)
	{
//		assert Debug.debug ("WRITE: VALUE_STRING");
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			quote (value);
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public JsonGenerator write (BigDecimal value)
	{
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (BigDecimal)" + value);
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			w (value.toString ());
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public JsonGenerator write (BigInteger value)
	{
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (BigInteger)" + value);
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			w (value.toString ());
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public JsonGenerator write (int value)
	{
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (int)" + value);
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			wi (value);
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public JsonGenerator write (long value)
	{
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (long)" + value);
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			w (Long.toString (value));
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public JsonGenerator write (double value)
	{
//		assert Debug.debug ("WRITE: VALUE_NUMBER: (double)" + value);
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		checkDouble (value);
		try
		{
			writeComma ();
			w (DoubleUtils.toString (value));
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public JsonGenerator write (boolean value)
	{
//		assert Debug.debug ("WRITE: VALUE_" + (value ? "TRUE" : "FALSE"));
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			w (value ? "true" : "false");
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public JsonGenerator writeNull ()
	{
//		assert Debug.debug ("WRITE: VALUE_NULL");
		if (m_state != GeneratorState.IN_ARRAY)
			throw notInArrayError ();
		try
		{
			writeComma ();
			w ("null");
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		return this;
	}

	@Override
	public void close ()
	{
		if (m_closed)
			return;
		m_closed = true;
		try
		{
			flush ();
			m_out.close ();
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
		// check this last, so that the output is always closed.
		if (m_state != GeneratorState.END)
			throw new JsonGenerationException (ErrorMessage.incomplete);
	}

	@Override
	public void flush ()
	{
		try
		{
			if (m_pos > 0)
			{
				m_out.write (m_buffer, 0, m_pos);
				m_pos = 0;
			}
			m_out.flush ();
		}
		catch (IOException ex)
		{
			throw new JsonGenerationException (ex.getMessage (), ex);
		}
	}

	void pushState (boolean isArray)
	{
		m_state = isArray ? GeneratorState.IN_ARRAY : GeneratorState.IN_OBJECT;
		m_states.add (isArray);
	}

	boolean popState ()
	{
		ArrayList<Boolean> states = m_states;
		int index = states.size () - 1;
		boolean isArray = states.remove (index);
		if (index == 0)
			m_state = GeneratorState.END;
		else
		{
			m_state = states.get (index - 1) ? GeneratorState.IN_ARRAY : GeneratorState.IN_OBJECT;
		}
		return isArray;
	}

	/**
	 * Check if the key names given are already quoted and escaped.
	 * @return	true if key names are written as is.  false if they are quoted
	 *			and escaped by this generator.
	 */
	public boolean isKeyNameEscaped ()
	{
		return m_keyNameEscaped;
	}

	/**
	 * By default, key names are quoted and escaped.  However, if the names
	 * are already quoted and escaped, such as by {@link Quote#quote(String)},
	 * you can avoid having it done again.
	 * <p>
	 * This is useful in certain situations where the same key names
	 * were repeatedly used.  Such as exporting data to JSON from
	 * JDBC ResultSet.
	 * <p>
	 * It does not apply to the names inside a JsonObject that is written as
	 * a value.  These are always quoted and escaped.
	 *
	 * @param	b
	 *			true if the key names are already quoted and escaped, and
	 *			should be written as is.  false otherwise.
	 */
	public void setKeyNameEscaped (boolean b)
	{
		m_keyNameEscaped = b;
	}

	/**
	 * Gets the binary format for storing byte[].
	 * <p>
	 * It is one of {@link BinaryFormat#BINARY_FORMAT_BASE64} and
	 * {@link BinaryFormat#BINARY_FORMAT_HEX}.
	 *
	 * @return	the binaryFormat
	 */
	public int getBinaryFormat ()
	{
		return m_binaryFormat;
	}

	/**
	 * Sets the binary format for storing byte[].  The default is Base64.
	 * <p>
	 * It is one of {@link BinaryFormat#BINARY_FORMAT_BASE64} and
	 * {@link BinaryFormat#BINARY_FORMAT_HEX}.
	 *
	 * @param	binaryFormat
	 *			the binary format
	 */
	public void setBinaryFormat (int binaryFormat)
	{
		m_binaryFormat = binaryFormat;
	}
}
