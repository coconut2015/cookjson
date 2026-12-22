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

import javax.json.stream.JsonParsingException;

import org.apache.commons.codec.binary.Hex;
import org.junit.Test;
import org.junit.Assert;

/**
 * Invalid string and binary sizes in BSON.
 *
 * @author	Heng Yuan
 */
public class BsonInvalidSizeTest
{
	private static byte[] bytes (String hex) throws Exception
	{
		return Hex.decodeHex (hex.toCharArray ());
	}

	@Test
	public void testInvalidSize () throws Exception
	{
		String[] invalid =
		{
			"000000000261000000000000",		// string size 0
			"00000000026100ffffffff0000",	// string size -1
			"00000000056100ffffffff0000"	// binary size -1
		};
		for (String hex : invalid)
		{
			BsonParser p = new BsonParser (new ByteArrayInputStream (bytes (hex)));
			p.next ();
			p.next ();
			try
			{
				p.next ();
				Assert.fail (hex);
			}
			catch (JsonParsingException ex)
			{
			}
		}
	}
}
