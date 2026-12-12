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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
      List<String> cells = parseRow(row);
      if (cells == null
          || cells.size() < 3
          || cells.get(0).trim().isEmpty()
          || cells.get(1).trim().isEmpty()
          || cells.get(2).trim().isEmpty()
          || !appCodes.add(cells.get(2))) {
        return false;
      }
    }
    return true;
  }

  // Parse quoted fields and escaped quotes, matching the single-line CSV format.
  // The BigQuery load does not enable quoted newlines.
  private static List<String> parseRow(String row) {
    List<String> cells = new ArrayList<>();
    int i = 0;
    while (true) {
      StringBuilder cell = new StringBuilder();
      if (i < row.length() && row.charAt(i) == '"') {
        i++;
        boolean closed = false;
        while (i < row.length()) {
          char ch = row.charAt(i++);
          if (ch == '"') {
            if (i < row.length() && row.charAt(i) == '"') {
              cell.append('"');
              i++;
            } else {
              closed = true;
              break;
            }
          } else {
            cell.append(ch);
          }
        }
        if (!closed || (i < row.length() && row.charAt(i) != ',')) {
          return null;
        }
      } else {
        while (i < row.length() && row.charAt(i) != ',') {
          char ch = row.charAt(i++);
          if (ch == '"') {
            return null;
          }
          cell.append(ch);
        }
      }
      cells.add(cell.toString());
      if (i == row.length()) {
        return cells;
      }
      i++; // comma, including an empty trailing field
    }
  }
}
