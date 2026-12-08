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

package schema.config;

import java.io.StringReader;

import junit.framework.TestCase;

import org.apache.xerces.impl.Constants;
import org.apache.xerces.parsers.SAXParser;
import org.apache.xerces.parsers.XMLGrammarPreparser;
import org.apache.xerces.util.SymbolTable;
import org.apache.xerces.util.XMLGrammarPoolImpl;
import org.apache.xerces.xni.grammars.XMLGrammarDescription;
import org.apache.xerces.xni.parser.XMLInputSource;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

public class UseGrammarPoolOnly_DTD_Test extends TestCase {

    private static final String SCHEMA =
        "<xsd:schema xmlns:xsd='http://www.w3.org/2001/XMLSchema'>"
        + "<xsd:element name='A' type='xsd:string'/>"
        + "</xsd:schema>";

    public static void main(String[] args) {
        junit.textui.TestRunner.run(UseGrammarPoolOnly_DTD_Test.class);
    }

    public UseGrammarPoolOnly_DTD_Test(String name) {
        super(name);
    }

    public void testRootNotInGrammarPoolIsReportedWhenDocumentHasDoctype() throws Exception {
        String errors = validate("<!DOCTYPE B [<!ELEMENT B (#PCDATA)>]><B>text</B>");
        assertTrue("cvc-elt.1 should have been reported, errors: " + errors, errors.indexOf("cvc-elt.1") >= 0);
    }

    public void testRootInGrammarPoolIsValidWhenDocumentHasDoctype() throws Exception {
        String errors = validate("<!DOCTYPE A [<!ELEMENT A (#PCDATA)>]><A>text</A>");
        assertEquals("", errors);
    }

    private String validate(String document) throws Exception {
        SymbolTable symbolTable = new SymbolTable();
        XMLGrammarPoolImpl grammarPool = new XMLGrammarPoolImpl();
        XMLGrammarPreparser preparser = new XMLGrammarPreparser(symbolTable);
        preparser.registerPreparser(XMLGrammarDescription.XML_SCHEMA, null);
        preparser.setGrammarPool(grammarPool);
        preparser.preparseGrammar(XMLGrammarDescription.XML_SCHEMA,
                new XMLInputSource(null, "schema.xsd", null, new StringReader(SCHEMA), null));
        grammarPool.lockPool();

        SAXParser parser = new SAXParser(symbolTable, grammarPool);
        parser.setFeature("http://xml.org/sax/features/namespaces", true);
        parser.setFeature("http://xml.org/sax/features/validation", true);
        parser.setFeature(Constants.XERCES_FEATURE_PREFIX + Constants.SCHEMA_VALIDATION_FEATURE, true);
        parser.setFeature(Constants.XERCES_FEATURE_PREFIX + Constants.USE_GRAMMAR_POOL_ONLY_FEATURE, true);
        final StringBuffer errors = new StringBuffer();
        parser.setErrorHandler(new DefaultHandler() {
            public void error(SAXParseException e) {
                errors.append(e.getMessage()).append('\n');
            }
        });
        parser.parse(new InputSource(new StringReader(document)));
        return errors.toString();
    }
}
