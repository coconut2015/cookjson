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

import java.io.StringReader;
import java.util.*;

import javax.json.*;

import org.junit.Assert;
import org.junit.Test;
import org.yuanheng.cookjson.value.*;

/**
 * JsonArray and JsonObject from builders, readers and parsers are immutable.
 *
 * @author	Heng Yuan
 */
public class ImmutableTest
{
	private final static String JSON = "{\"a\":[1,\"x\",true,null,[2],{\"b\":3}],\"o\":{\"c\":4},\"i\":5,\"s\":\"y\",\"t\":false,\"n\":null}";

	private static void assertArray (JsonArray array)
	{
		String text = array.toString ();
		for (int i = 0; i < 13; ++i)
		{
			try
			{
				switch (i)
				{
					case 0: array.add (JsonValue.NULL); break;
					case 1: array.add (0, JsonValue.NULL); break;
					case 2: array.addAll (Collections.singleton (JsonValue.NULL)); break;
					case 3: array.set (0, JsonValue.NULL); break;
					case 4: array.remove (0); break;
					case 5: array.remove (array.get (0)); break;
					case 6: array.clear (); break;
					case 7: array.removeAll (Collections.singleton (array.get (0))); break;
					case 8: array.retainAll (Collections.emptySet ()); break;
					case 9: { Iterator<JsonValue> it = array.iterator (); it.next (); it.remove (); break; }
					case 10: { ListIterator<JsonValue> it = array.listIterator (); it.next (); it.set (JsonValue.NULL); break; }
					case 11: array.subList (0, 1).clear (); break;
					case 12: array.getValuesAs (JsonValue.class).add (JsonValue.NULL); break;
				}
				Assert.fail ("array " + i);
			}
			catch (UnsupportedOperationException ex)
			{
			}
		}
		Assert.assertEquals (text, array.toString ());
	}

	private static void assertObject (JsonObject obj)
	{
		String text = obj.toString ();
		String name = obj.keySet ().iterator ().next ();
		for (int i = 0; i < 9; ++i)
		{
			try
			{
				switch (i)
				{
					case 0: obj.put ("z", JsonValue.NULL); break;
					case 1: obj.putAll (Collections.singletonMap ("z", JsonValue.NULL)); break;
					case 2: obj.remove (name); break;
					case 3: obj.remove ("not there"); break;
					case 4: obj.clear (); break;
					case 5: obj.keySet ().remove (name); break;
					case 6: obj.values ().clear (); break;
					case 7: obj.entrySet ().iterator ().next ().setValue (JsonValue.NULL); break;
					case 8: obj.entrySet ().clear (); break;
				}
				Assert.fail ("object " + i);
			}
			catch (UnsupportedOperationException ex)
			{
			}
		}
		Assert.assertEquals (text, obj.toString ());
	}

	private static JsonObject read ()
	{
		return new CookJsonProvider ().createReader (new StringReader (JSON)).readObject ();
	}

	@Test
	public void testReader ()
	{
		JsonObject obj = read ();
		assertObject (obj);
		assertObject (obj.getJsonObject ("o"));
		JsonArray array = obj.getJsonArray ("a");
		assertArray (array);
		assertArray (array.getJsonArray (4));
		assertObject (array.getJsonObject (5));
	}

	@Test
	public void testBuilder ()
	{
		CookJsonProvider provider = new CookJsonProvider ();
		JsonArray array = provider.createArrayBuilder ().add (1).add (provider.createObjectBuilder ().add ("a", 1)).build ();
		assertArray (array);
		assertObject (array.getJsonObject (1));
		JsonObject obj = provider.createObjectBuilder ().add ("a", provider.createArrayBuilder ().add (1)).build ();
		assertObject (obj);
		assertArray (obj.getJsonArray ("a"));
	}

	@Test
	public void testParser ()
	{
		TextJsonParser p = new TextJsonParser (new StringReader (JSON));
		p.next ();
		assertObject ((JsonObject) p.getValue ());
	}

	/**
	 * The read only values behave the same as CookJsonArray and CookJsonObject.
	 */
	@Test
	public void testGetters ()
	{
		TextJsonParser p = new TextJsonParser (new StringReader (JSON));
		p.next ();
		JsonObject mutable = (JsonObject) Utils.getStructure (p, false);
		Assert.assertTrue (mutable instanceof CookJsonObject);
		Assert.assertTrue (mutable.get ("a") instanceof CookJsonArray);

		JsonObject obj = read ();
		Assert.assertEquals (mutable, obj);
		Assert.assertEquals (obj, mutable);
		Assert.assertEquals (mutable.hashCode (), obj.hashCode ());
		Assert.assertEquals (mutable.toString (), obj.toString ());
		Assert.assertEquals (JsonValue.ValueType.OBJECT, obj.getValueType ());
		Assert.assertTrue (obj.containsKey ("n"));
		Assert.assertFalse (obj.containsKey ("z"));
		Assert.assertNull (obj.get ("z"));
		Assert.assertEquals (5, obj.getInt ("i"));
		Assert.assertEquals (5, obj.getJsonNumber ("i").intValue ());
		Assert.assertEquals (6, obj.getInt ("s", 6));
		Assert.assertEquals ("y", obj.getString ("s"));
		Assert.assertEquals ("y", obj.getJsonString ("s").getString ());
		Assert.assertEquals ("d", obj.getString ("z", "d"));
		Assert.assertFalse (obj.getBoolean ("t"));
		Assert.assertTrue (obj.getBoolean ("z", true));
		Assert.assertTrue (obj.isNull ("n"));

		JsonArray array = obj.getJsonArray ("a");
		Assert.assertEquals (JsonValue.ValueType.ARRAY, array.getValueType ());
		Assert.assertEquals (6, array.size ());
		Assert.assertEquals (1, array.getInt (0));
		Assert.assertEquals (1, array.getJsonNumber (0).intValue ());
		Assert.assertEquals (9, array.getInt (1, 9));
		Assert.assertEquals ("x", array.getString (1));
		Assert.assertEquals ("x", array.getJsonString (1).getString ());
		Assert.assertEquals ("d", array.getString (99, "d"));
		Assert.assertTrue (array.getBoolean (2));
		Assert.assertFalse (array.getBoolean (0, false));
		Assert.assertTrue (array.isNull (3));
	}
}
