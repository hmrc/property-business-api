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

package v6.historicFhlUkPropertyPeriodSummary.create.model.request

import api.utils.EmptinessChecker
import api.utils.EmptinessChecker.field
import play.api.libs.functional.syntax.toFunctionalBuilderOps
import play.api.libs.json.{JsPath, OWrites, Reads, __}

case class CreateHistoricFhlUkPiePeriodSummaryRequestBody(
    fromDate: String,
    toDate: String,
    income: Option[UkFhlPropertyIncome],
    expenses: Option[UkFhlPropertyExpenses]
)

object CreateHistoricFhlUkPiePeriodSummaryRequestBody {

  implicit val emptinessChecker: EmptinessChecker[CreateHistoricFhlUkPiePeriodSummaryRequestBody] = EmptinessChecker.use { body =>
    List(
      field("income", body.income),
      field("expenses", body.expenses)
    )
  }

  implicit val reads: Reads[CreateHistoricFhlUkPiePeriodSummaryRequestBody] = (
    (__ \ "fromDate").read[String] and
      (__ \ "toDate").read[String] and
      (__ \ "income").readNullable[UkFhlPropertyIncome] and
      (__ \ "expenses").readNullable[UkFhlPropertyExpenses]
  )(CreateHistoricFhlUkPiePeriodSummaryRequestBody.apply)

  implicit val writes: OWrites[CreateHistoricFhlUkPiePeriodSummaryRequestBody] = (
    (JsPath \ "from").write[String] and
      (JsPath \ "to").write[String] and
      (JsPath \ "financials" \ "incomes").writeNullable[UkFhlPropertyIncome] and
      (JsPath \ "financials" \ "deductions").writeNullable[UkFhlPropertyExpenses]
  )(o => Tuple.fromProductTyped(o))

}
