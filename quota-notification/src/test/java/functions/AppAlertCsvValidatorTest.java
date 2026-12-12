/*
Copyright 2023 Google LLC

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/

package functions;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.StringReader;
import org.junit.Test;

public class AppAlertCsvValidatorTest {
  private static final String HEADER = "project_id,email_id,app_code,dashboard_url\n";

  private boolean valid(String csv) throws Exception {
    return AppAlertCsvValidator.isValid(new BufferedReader(new StringReader(csv)));
  }

  @Test public void acceptsOrdinaryRowsAndOptionalTrailingField() throws Exception {
    assertTrue(valid(HEADER + "p,e,app,\np,e,other,url\n"));
  }

  @Test public void rejectsShortRowsWithoutThrowing() throws Exception {
    assertFalse(valid(HEADER + "p,e\n"));
    assertFalse(valid(HEADER + "\n"));
  }

  @Test public void rejectsEmptyRequiredFields() throws Exception {
    assertFalse(valid(HEADER + "p,e,\n"));
    assertFalse(valid(HEADER + "p, ,app,url\n"));
  }

  @Test public void headerIsNotAnAppCode() throws Exception {
    assertTrue(valid(HEADER + "p,e,app_code,url\n"));
  }

  @Test public void validatesQuotedCsvFields() throws Exception {
    assertTrue(valid(HEADER + "p,\"a@example.test,b@example.test\",app,url\n"));
    assertTrue(valid(HEADER + "p,e,\"app,one\",url\np,e,\"app,two\",url\n"));
    assertFalse(valid(HEADER + "p,e,\"app\",url\np,e,app,url\n"));
    assertFalse(valid(HEADER + "p,e,\"\",url\n"));
    assertFalse(valid(HEADER + "p,e,\"unterminated,url\n"));
    assertFalse(valid(HEADER + "p,e,\"app\"suffix,url\n"));
  }

  @Test public void rejectsDuplicateAppCodes() throws Exception {
    assertFalse(valid(HEADER + "p,e,app,url\nq,f,app,url\n"));
  }
}
