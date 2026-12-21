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

import java.io.*;

import javax.json.JsonStructure;
import javax.json.stream.JsonLocation;

import org.junit.Test;
import org.junit.Assert;

/**
 * BsonParser.getLocation () does not change after it is returned.
 *
 * @author	Heng Yuan
 */
public class BsonLocationTest
{
	private static JsonStructure parse (String json)
	{
		CookJsonParser p = new TextJsonParser (new StringReader (json));
		p.next ();
		return (JsonStructure) p.getValue ();
	}

	private static byte[] toBson (JsonStructure value)
	{
		ByteArrayOutputStream os = new ByteArrayOutputStream ();
		BsonGenerator g = new BsonGenerator (os);
		g.write (value);
		g.close ();
		return os.toByteArray ();
	}

	@Test
	public void testLocation ()
	{
		BsonParser p = new BsonParser (new ByteArrayInputStream (toBson (parse ("{\"a\":1}"))));
		p.next ();
		JsonLocation location = p.getLocation ();
		while (p.hasNext ())
			p.next ();
		Assert.assertEquals (0, location.getStreamOffset ());
	}
}
