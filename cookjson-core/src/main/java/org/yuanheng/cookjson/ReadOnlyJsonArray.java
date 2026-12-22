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

import java.util.AbstractList;
import java.util.List;
import java.util.RandomAccess;

import javax.json.*;

import org.yuanheng.cookjson.value.CookJsonArray;

/**
 * An immutable view of a CookJsonArray.  Nothing is copied, so whoever creates
 * it must not change the array afterwards.
 *
 * @author	Heng Yuan
 */
class ReadOnlyJsonArray extends AbstractList<JsonValue> implements JsonArray, RandomAccess
{
	private final CookJsonArray m_array;

	public ReadOnlyJsonArray (CookJsonArray array)
	{
		m_array = array;
	}

	@Override
	public ValueType getValueType ()
	{
		return ValueType.ARRAY;
	}

	@Override
	public JsonValue get (int index)
	{
		return m_array.get (index);
	}

	@Override
	public int size ()
	{
		return m_array.size ();
	}

	@SuppressWarnings ("unchecked")
	@Override
	public <T extends JsonValue> List<T> getValuesAs (Class<T> clazz)
	{
		return (List<T>) this;
	}

	@Override
	public JsonArray getJsonArray (int index)
	{
		return m_array.getJsonArray (index);
	}

	@Override
	public JsonObject getJsonObject (int index)
	{
		return m_array.getJsonObject (index);
	}

	@Override
	public JsonNumber getJsonNumber (int index)
	{
		return m_array.getJsonNumber (index);
	}

	@Override
	public JsonString getJsonString (int index)
	{
		return m_array.getJsonString (index);
	}

	@Override
	public String getString (int index)
	{
		return m_array.getString (index);
	}

	@Override
	public String getString (int index, String defaultValue)
	{
		return m_array.getString (index, defaultValue);
	}

	@Override
	public int getInt (int index)
	{
		return m_array.getInt (index);
	}

	@Override
	public int getInt (int index, int defaultValue)
	{
		return m_array.getInt (index, defaultValue);
	}

	@Override
	public boolean getBoolean (int index)
	{
		return m_array.getBoolean (index);
	}

	@Override
	public boolean getBoolean (int index, boolean defaultValue)
	{
		return m_array.getBoolean (index, defaultValue);
	}

	@Override
	public boolean isNull (int index)
	{
		return m_array.isNull (index);
	}
}
