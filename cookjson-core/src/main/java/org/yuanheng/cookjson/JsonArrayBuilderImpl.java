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

import java.math.BigDecimal;
import java.math.BigInteger;

import javax.json.JsonArray;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObjectBuilder;
import javax.json.JsonValue;

import org.yuanheng.cookjson.value.*;

/**
 * @author	Heng Yuan
 */
class JsonArrayBuilderImpl implements JsonArrayBuilder
{
	private CookJsonArray m_array = new CookJsonArray ();

	/**
	 * Null is not allowed in a JsonArray.  Use addNull () for the JSON null.
	 */
	private static void checkValue (Object value)
	{
		if (value == null)
			throw new NullPointerException ("The value cannot be null.");
	}

	@Override
	public JsonArrayBuilder add (JsonValue value)
	{
		checkValue (value);
		m_array.add (value);
		return this;
	}

	@Override
	public JsonArrayBuilder add (String value)
	{
		checkValue (value);
		m_array.add (new CookJsonString (value));
		return this;
	}

	@Override
	public JsonArrayBuilder add (BigDecimal value)
	{
		checkValue (value);
		m_array.add (new CookJsonBigDecimal (value));
		return this;
	}

	@Override
	public JsonArrayBuilder add (BigInteger value)
	{
		checkValue (value);
		m_array.add (new CookJsonBigDecimal (value));
		return this;
	}

	@Override
	public JsonArrayBuilder add (int value)
	{
		m_array.add (new CookJsonInt (value));
		return this;
	}

	@Override
	public JsonArrayBuilder add (long value)
	{
		m_array.add (new CookJsonLong (value));
		return this;
	}

	@Override
	public JsonArrayBuilder add (double value)
	{
		m_array.add (new CookJsonDouble (value));
		return this;
	}

	@Override
	public JsonArrayBuilder add (boolean value)
	{
		m_array.add (value ? JsonValue.TRUE : JsonValue.FALSE);
		return this;
	}

	@Override
	public JsonArrayBuilder addNull ()
	{
		m_array.add (JsonValue.NULL);
		return this;
	}

	@Override
	public JsonArrayBuilder add (JsonObjectBuilder builder)
	{
		// build first: builder may be this builder, and build () replaces m_array.
		JsonValue value = builder.build ();
		m_array.add (value);
		return this;
	}

	@Override
	public JsonArrayBuilder add (JsonArrayBuilder builder)
	{
		// build first: builder may be this builder, and build () replaces m_array.
		JsonValue value = builder.build ();
		m_array.add (value);
		return this;
	}

	@Override
	public JsonArray build ()
	{
		// Hand the array over and start a new one, so that later changes
		// to this builder do not change the array built.
		JsonArray array = new ReadOnlyJsonArray (m_array);
		m_array = new CookJsonArray ();
		return array;
	}
}
