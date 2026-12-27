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

import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import javax.json.*;

import org.yuanheng.cookjson.value.CookJsonObject;

/**
 * An immutable view of a CookJsonObject.  Nothing is copied, so whoever creates
 * it must not change the object afterwards.
 *
 * @author	Heng Yuan
 */
class ReadOnlyJsonObject extends AbstractMap<String, JsonValue> implements JsonObject
{
	private final CookJsonObject m_object;

	public ReadOnlyJsonObject (CookJsonObject object)
	{
		m_object = object;
	}

	@Override
	public ValueType getValueType ()
	{
		return ValueType.OBJECT;
	}

	@Override
	public Set<Map.Entry<String, JsonValue>> entrySet ()
	{
		return Collections.<String, JsonValue>unmodifiableMap (m_object).entrySet ();
	}

	/**
	 * Get the entries of an object without the protection against changes, which
	 * makes going through them slower.  The entries must not be changed or
	 * given to the user.
	 *
	 * @param	object
	 *			any JsonObject
	 * @return	the entries of the object
	 */
	static Set<Map.Entry<String, JsonValue>> getEntries (JsonObject object)
	{
		if (object instanceof ReadOnlyJsonObject)
			return ((ReadOnlyJsonObject) object).m_object.entrySet ();
		return object.entrySet ();
	}

	@Override
	public JsonValue get (Object key)
	{
		return m_object.get (key);
	}

	@Override
	public boolean containsKey (Object key)
	{
		return m_object.containsKey (key);
	}

	@Override
	public JsonValue remove (Object key)
	{
		// AbstractMap only throws it if the key exists.
		throw new UnsupportedOperationException ();
	}

	@Override
	public JsonArray getJsonArray (String name)
	{
		return m_object.getJsonArray (name);
	}

	@Override
	public JsonObject getJsonObject (String name)
	{
		return m_object.getJsonObject (name);
	}

	@Override
	public JsonNumber getJsonNumber (String name)
	{
		return m_object.getJsonNumber (name);
	}

	@Override
	public JsonString getJsonString (String name)
	{
		return m_object.getJsonString (name);
	}

	@Override
	public String getString (String name)
	{
		return m_object.getString (name);
	}

	@Override
	public String getString (String name, String defaultValue)
	{
		return m_object.getString (name, defaultValue);
	}

	@Override
	public int getInt (String name)
	{
		return m_object.getInt (name);
	}

	@Override
	public int getInt (String name, int defaultValue)
	{
		return m_object.getInt (name, defaultValue);
	}

	@Override
	public boolean getBoolean (String name)
	{
		return m_object.getBoolean (name);
	}

	@Override
	public boolean getBoolean (String name, boolean defaultValue)
	{
		return m_object.getBoolean (name, defaultValue);
	}

	@Override
	public boolean isNull (String name)
	{
		return m_object.isNull (name);
	}

	/**
	 * Gets the JSON text of this object.
	 *
	 * @return	the JSON text of this object.
	 */
	@Override
	public String toString ()
	{
		return m_object.toString ();
	}
}
