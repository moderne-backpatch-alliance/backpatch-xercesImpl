/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package scanner;

import java.io.StringReader;

import junit.framework.TestCase;

import org.apache.xerces.parsers.SAXParser;
import org.apache.xerces.xni.XNIException;
import org.apache.xerces.xni.parser.XMLErrorHandler;
import org.apache.xerces.xni.parser.XMLParseException;
import org.xml.sax.InputSource;

public class CarriageReturnAtEntityEndTest extends TestCase {

    private static final String ERROR_HANDLER =
        "http://apache.org/xml/properties/internal/error-handler";

    // The line feed at index 1 stays in the buffer slot that the carriage
    // return lookahead reads once the entity has ended.
    private static final String HEAD = " \n";

    public CarriageReturnAtEntityEndTest(String name) {
        super(name);
    }

    public void testAttributeValueEndingTheEntityReportsItsEnd() throws Exception {
        assertEquals("MarkupEntityMismatch", fatalErrorKey(HEAD + "<a b='x\r"));
    }

    public void testPublicIdEndingTheEntityReportsItsEnd() throws Exception {
        assertEquals("MarkupEntityMismatch", fatalErrorKey(HEAD + "<!DOCTYPE a PUBLIC 'x\r"));
    }

    private static String fatalErrorKey(String document) throws Exception {
        final String[] key = new String[1];
        SAXParser parser = new SAXParser();
        parser.setProperty(ERROR_HANDLER, new XMLErrorHandler() {
            public void warning(String domain, String k, XMLParseException e) {
            }
            public void error(String domain, String k, XMLParseException e) {
            }
            public void fatalError(String domain, String k, XMLParseException e) throws XNIException {
                if (key[0] == null) {
                    key[0] = k;
                }
                throw e;
            }
        });
        try {
            parser.parse(new InputSource(new StringReader(document)));
        }
        catch (Exception e) {
        }
        return key[0];
    }
}
