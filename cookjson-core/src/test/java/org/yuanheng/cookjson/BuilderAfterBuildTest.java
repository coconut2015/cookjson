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
 *
 * @author	Heng Yuan
 */
public class BuilderAfterBuildTest
{
	@Test
	public void testBuilderAfterBuild ()
	{
		JsonArrayBuilder ab = new CookJsonProvider ().createArrayBuilder ().add (1);
		JsonArray array = ab.build ();
		ab.add (2);
		Assert.assertEquals (1, array.size ());
		Assert.assertEquals (2, ab.build ().size ());

		JsonObjectBuilder ob = new CookJsonProvider ().createObjectBuilder ().add ("a", 1);
		JsonObject obj = ob.build ();
		ob.add ("b", 2);
		Assert.assertEquals (1, obj.size ());
		Assert.assertEquals (2, ob.build ().size ());
	}
}
