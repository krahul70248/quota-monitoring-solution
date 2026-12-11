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

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/** Validates the required fields of the app alert CSV before loading it. */
final class AppAlertCsvValidator {
  private AppAlertCsvValidator() {}

  static boolean isValid(BufferedReader reader) throws IOException {
    // BigQuery skips the first row, so validation must skip it too.
    if (reader.readLine() == null) {
      return false;
    }
    Set<String> appCodes = new HashSet<>();
    String row;
    while ((row = reader.readLine()) != null) {
      String[] cells = row.split(",", -1);
      if (cells.length < 3
          || cells[0].trim().isEmpty()
          || cells[1].trim().isEmpty()
          || cells[2].trim().isEmpty()
          || !appCodes.add(cells[2])) {
        return false;
      }
    }
    return true;
  }
}
