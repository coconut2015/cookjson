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

import javax.json.*;

import org.junit.Test;
import org.junit.Assert;

/**
 * Changing a builder after build () does not change the built value.
 * Like the reference implementation, build () hands the values over and
 * empties the builder.
 *
 * @author	Heng Yuan
 */
public class BuilderAfterBuildTest
{
	@Test
	public void testArrayBuilderAfterBuild ()
	{
		JsonArrayBuilder ab = new CookJsonProvider ().createArrayBuilder ().add (1);
		JsonArray array = ab.build ();
		ab.add (2);
		Assert.assertEquals ("[1]", array.toString ());
		Assert.assertEquals ("[2]", ab.build ().toString ());
		Assert.assertEquals ("[]", ab.build ().toString ());
	}

	@Test
	public void testObjectBuilderAfterBuild ()
	{
		JsonObjectBuilder ob = new CookJsonProvider ().createObjectBuilder ().add ("a", 1);
		JsonObject obj = ob.build ();
		ob.add ("b", 2);
		Assert.assertEquals (1, obj.size ());
		Assert.assertEquals (1, obj.getInt ("a"));
		JsonObject obj2 = ob.build ();
		Assert.assertEquals (1, obj2.size ());
		Assert.assertEquals (2, obj2.getInt ("b"));
		Assert.assertEquals (0, ob.build ().size ());
	}

	@Test
	public void testNestedBuilder ()
	{
		CookJsonProvider provider = new CookJsonProvider ();
		JsonArrayBuilder inner = provider.createArrayBuilder ().add (1);
		JsonObject obj = provider.createObjectBuilder ().add ("a", inner).build ();
		inner.add (2);
		Assert.assertEquals ("[1]", obj.getJsonArray ("a").toString ());
	}

	@Test
	public void testAddToItself ()
	{
		JsonArrayBuilder ab = new CookJsonProvider ().createArrayBuilder ().add (1);
		ab.add (ab);
		Assert.assertEquals ("[[1]]", ab.build ().toString ());

		JsonObjectBuilder ob = new CookJsonProvider ().createObjectBuilder ().add ("a", 1);
		ob.add ("b", ob);
		JsonObject obj = ob.build ();
		Assert.assertEquals (1, obj.size ());
		Assert.assertEquals (1, obj.getJsonObject ("b").getInt ("a"));
	}
}
