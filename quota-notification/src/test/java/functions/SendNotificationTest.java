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

import static com.google.common.truth.Truth.assertThat;

import functions.eventpojos.Alert;
import java.util.Collections;
import org.junit.Test;

public class SendNotificationTest {
  @Test
  public void formatsEmptyAlertList() {
    String message = SendNotification.buildAlertMessage(Collections.emptyList(), null);
    assertThat(message).contains("## 0 quota metric usages above threshold");
    assertThat(message).contains("|ProjectId | Scope | Metric  | Consumption(%) |");
  }

  @Test
  public void formatsQuotaAlertWithoutCloudCredentials() {
    Alert alert = new Alert();
    alert.setProjectId("example-project");
    alert.setRegion("global");
    alert.setQuotaMetric("VPC");
    alert.setCurrentConsumption(80f);
    String message = SendNotification.buildAlertMessage(Collections.singletonList(alert), null);
    assertThat(message).contains("## 1 quota metric usages above threshold");
    assertThat(message).contains("|example-project|global|`VPC`|80.0|");
  }

  @Test
  public void includesAppCodeForAppSpecificAlert() {
    String message = SendNotification.buildAlertMessage(Collections.emptyList(), "app-1");
    assertThat(message).contains("|AppCode-app-1 | ProjectId | Scope |");
  }
}
