/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package v6.createAmendUkPropertyCumulativeSummary.model.request

import play.api.libs.functional.syntax.*
import play.api.libs.json.{JsPath, Json, OWrites, Reads}

case class CreateAmendUkPropertyCumulativeSummaryRequestBody(
    fromDate: Option[String],
    toDate: Option[String],
    ukProperty: UkProperty
)

object CreateAmendUkPropertyCumulativeSummaryRequestBody {

  implicit val reads: Reads[CreateAmendUkPropertyCumulativeSummaryRequestBody] =
    Json.reads[CreateAmendUkPropertyCumulativeSummaryRequestBody]

  implicit val writes: OWrites[CreateAmendUkPropertyCumulativeSummaryRequestBody] = (
    (JsPath \ "fromDate").writeNullable[String] and
      (JsPath \ "toDate").writeNullable[String] and
      (JsPath \ "ukOtherProperty").write[UkProperty]
  )(o => Tuple.fromProductTyped(o))

}
