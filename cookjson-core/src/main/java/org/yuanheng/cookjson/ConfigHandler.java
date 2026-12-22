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
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.Map;

import javax.json.stream.JsonGenerator;

/**
 * @author	Heng Yuan
 */
interface ConfigHandler
{
	/**
	 * Get the configuration properties used by the parsers.
	 *
	 * @param	config
	 *			the configuration specified by the user.
	 * @return	a read only map with only the supported properties.
	 */
	public Map<String, ?> getParserConfig (Map<String, ?> config);

	/**
	 * Get the configuration properties used by the generators.
	 *
	 * @param	config
	 *			the configuration specified by the user.
	 * @return	a read only map with only the supported properties.
	 */
	public Map<String, ?> getGeneratorConfig (Map<String, ?> config);

	public CookJsonParser createParser (Map<String, ?> config, Reader reader);

	public CookJsonParser createParser (Map<String, ?> config, InputStream is);

	public CookJsonParser createParser (Map<String, ?> config, InputStream is, Charset charset);

	public JsonGenerator createGenerator (Map<String, ?> config, Writer writer);

	public JsonGenerator createGenerator (Map<String, ?> config, OutputStream os);

	public JsonGenerator createGenerator (Map<String, ?> config, OutputStream os, Charset charset);
}
