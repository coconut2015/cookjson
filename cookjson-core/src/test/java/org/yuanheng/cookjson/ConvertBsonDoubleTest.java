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

import javax.json.stream.JsonGenerator;

import org.apache.commons.codec.binary.Hex;
import org.junit.Test;
import org.junit.Assert;

/**
 * Utils.convert keeps BSON doubles as they are.
 *
 * @author	Heng Yuan
 */
public class ConvertBsonDoubleTest
{
	private static byte[] bytes (String hex) throws Exception
	{
		return Hex.decodeHex (hex.toCharArray ());
	}

	@Test
	public void testConvert () throws Exception
	{
		String bson = "000000000161009a9999999999b93f00";

		// BSON to BSON
		ByteArrayOutputStream os = new ByteArrayOutputStream ();
		JsonGenerator g = new BsonGenerator (os);
		Utils.convert (new BsonParser (new ByteArrayInputStream (bytes (bson))), g);
		g.close ();
		Assert.assertEquals (bson, Hex.encodeHexString (os.toByteArray ()));

		// BSON to JSON
		StringWriter out = new StringWriter ();
		g = new TextJsonGenerator (out);
		Utils.convert (new BsonParser (new ByteArrayInputStream (bytes (bson))), g);
		g.close ();
		Assert.assertEquals ("{\"a\":0.1}", out.toString ());
	}
}
