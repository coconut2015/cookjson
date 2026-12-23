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

import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.ArrayList;
import java.util.Map;

import javax.json.JsonException;
import javax.json.JsonNumber;
import javax.json.JsonString;
import javax.json.JsonStructure;
import javax.json.JsonValue;

import org.yuanheng.cookjson.value.*;

import com.jayway.jsonpath.InvalidJsonException;
import com.jayway.jsonpath.spi.json.AbstractJsonProvider;

/**
 * This class is a very simple javax.json based Jayway {@link com.jayway.jsonpath.spi.json.JsonProvider}.
 *
 * @author	Heng Yuan
 */
public class JsonPathProvider extends AbstractJsonProvider
{
	/**
	 * An array created by JsonPath for its results, rather than one in a document.
	 */
	private static class ResultArray extends CookJsonArray
	{
		private static final long serialVersionUID = 1L;
	}

	@Override
	public Object createArray ()
	{
		return new ResultArray ();
	}

	@Override
	public Object createMap ()
	{
		return new CookJsonObject ();
	}

	@Override
	public Object parse (String jsonString) throws InvalidJsonException
	{
		try
		{
			Reader r = new StringReader (jsonString);
			TextJsonParser p = new TextJsonParser (r);
			p.next ();	// read the very first token to get initiated.
			// JsonPath can edit the document, so it cannot be read only.
			JsonValue v = Utils.getStructure (p, false);
			p.close ();
			return v;
		}
		catch (JsonException ex)
		{
			throw new InvalidJsonException (ex);
		}
	}

	@Override
	public Object parse (InputStream is, String charset) throws InvalidJsonException
	{
		try
		{
			CookJsonParser p = TextJsonConfigHandler.getJsonParser (is, Charset.forName (charset));
			p.next ();	// read the very first token to get initiated.
			// JsonPath can edit the document, so it cannot be read only.
			JsonValue v = Utils.getStructure (p, false);
			p.close ();
			return v;
		}
		catch (UnsupportedCharsetException ex)
		{
			throw new InvalidJsonException (ex);
		}
		catch (JsonException ex)
		{
			throw new InvalidJsonException (ex);
		}
	}

	@Override
	public String toJson (Object obj)
	{
		StringWriter writer = new StringWriter ();
		TextJsonGenerator g = new TextJsonGenerator (writer);
		if (obj instanceof ResultArray)
			obj = toJsonValue (obj);
		if (obj instanceof JsonValue && !(obj instanceof JsonStructure))
		{
			// the generator only accepts an array or object as the root
			// value.  Write the value in an array, and remove the brackets.
			g.writeStartArray ();
			g.write ((JsonValue) obj);
			g.writeEnd ();
			g.close ();
			String str = writer.toString ();
			return str.substring (1, str.length () - 1);
		}
		g.write ((JsonValue) obj);
		g.close ();
		return writer.toString ();
	}

	/**
	 * Get the Java value of a JsonValue.  JsonPath needs it to compare values
	 * in a filter.
	 */
	@Override
	public Object unwrap (Object obj)
	{
		if (!(obj instanceof JsonValue))
			return obj;
		switch (((JsonValue) obj).getValueType ())
		{
			case NULL:
				return null;
			case TRUE:
				return Boolean.TRUE;
			case FALSE:
				return Boolean.FALSE;
			case STRING:
				return ((JsonString) obj).getString ();
			case NUMBER:
			{
				// keep the type, since the result of a function also comes
				// here, such as the Integer from length ().
				JsonNumber number = (JsonNumber) obj;
				if (number instanceof CookJsonInt)
					return number.intValue ();
				if (number instanceof CookJsonLong)
					return number.longValue ();
				if (number instanceof CookJsonDouble)
					return number.doubleValue ();
				return number.bigDecimalValue ();
			}
			default:
				return obj;
		}
	}

	/**
	 * JsonPath functions, such as sum (), only use the values that are Number.
	 * <p>
	 * Strings are not unwrapped, since a filter puts the values from here in
	 * its result, where a String cannot be told from a path.
	 */
	@Override
	public Iterable<?> toIterable (Object obj)
	{
		ArrayList<Object> list = new ArrayList<Object> ();
		for (Object value : super.toIterable (obj))
			list.add (value instanceof JsonString ? value : unwrap (value));
		return list;
	}

	@Override
	public void setArrayIndex (Object array, int index, Object newValue)
	{
		// JsonPath also keeps the paths found in an array it creates, and
		// needs the same String back.
		if (!(array instanceof ResultArray && newValue instanceof String))
			newValue = toJsonValue (newValue);
		super.setArrayIndex (array, index, newValue);
	}

	@Override
	public void setProperty (Object obj, Object key, Object value)
	{
		super.setProperty (obj, key, toJsonValue (value));
	}

	/**
	 * Convert a value given to JsonPath, such as in DocumentContext.set, to
	 * the JsonValue that JsonArray and JsonObject require.
	 *
	 * @param	obj
	 *			the value to convert.
	 * @return	the JsonValue.
	 * @throws	IllegalArgumentException
	 *			if there is no JSON value for the object.
	 */
	private static JsonValue toJsonValue (Object obj)
	{
		if (obj == null)
			return JsonValue.NULL;
		// a ResultArray can have values that are not JsonValue.
		if (obj instanceof JsonValue && !(obj instanceof ResultArray))
			return (JsonValue) obj;
		if (obj instanceof CharSequence || obj instanceof Character)
			return new CookJsonString (obj.toString ());
		if (obj instanceof Boolean)
			return ((Boolean) obj) ? JsonValue.TRUE : JsonValue.FALSE;
		if (obj instanceof Integer || obj instanceof Short || obj instanceof Byte)
			return new CookJsonInt (((Number) obj).intValue ());
		if (obj instanceof Long)
			return new CookJsonLong ((Long) obj);
		if (obj instanceof Double)
			return new CookJsonDouble ((Double) obj);
		if (obj instanceof Float)
			// go through the string, so that 1.1f is 1.1 rather than 1.100000023841858
			return new CookJsonDouble (Double.parseDouble (obj.toString ()));
		if (obj instanceof BigDecimal)
			return new CookJsonBigDecimal ((BigDecimal) obj);
		if (obj instanceof BigInteger)
			return new CookJsonBigDecimal ((BigInteger) obj);
		if (obj instanceof byte[])
			return new CookJsonBinary ((byte[]) obj);
		if (obj instanceof Map)
		{
			CookJsonObject map = new CookJsonObject ();
			for (Map.Entry<?, ?> entry : ((Map<?, ?>) obj).entrySet ())
				map.put (entry.getKey ().toString (), toJsonValue (entry.getValue ()));
			return map;
		}
		if (obj instanceof Iterable)
		{
			CookJsonArray array = new CookJsonArray ();
			for (Object o : (Iterable<?>) obj)
				array.add (toJsonValue (o));
			return array;
		}
		throw new IllegalArgumentException ("Cannot convert " + obj.getClass ().getName () + " to a JSON value.");
	}
}
