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

package v6.createAmendUkPropertyCumulativeSummary

import api.controllers.validators.Validator
import api.controllers.validators.resolvers.{ResolveBusinessId, ResolveDetailedTaxYear, ResolveNino, ResolveNonEmptyJsonObject}
import api.models.domain.TaxYear
import api.models.errors.MtdError
import cats.data.Validated
import cats.implicits.catsSyntaxTuple4Semigroupal
import play.api.libs.json.JsValue
import v6.createAmendUkPropertyCumulativeSummary.CreateAmendUkPropertyCumulativeSummaryValidator.{resolveJson, resolveTaxYear, rulesValidator}
import v6.createAmendUkPropertyCumulativeSummary.model.request.{
  CreateAmendUkPropertyCumulativeSummaryRequestBody,
  CreateAmendUkPropertyCumulativeSummaryRequestData
}

import javax.inject.Inject

class CreateAmendUkPropertyCumulativeSummaryValidator @Inject() (nino: String, businessId: String, taxYear: String, body: JsValue)
    extends Validator[CreateAmendUkPropertyCumulativeSummaryRequestData] {

  def validate: Validated[Seq[MtdError], CreateAmendUkPropertyCumulativeSummaryRequestData] = {
    (
      ResolveNino(nino),
      resolveTaxYear(taxYear),
      ResolveBusinessId(businessId),
      resolveJson(body)
    ).mapN(CreateAmendUkPropertyCumulativeSummaryRequestData.apply).andThen(rulesValidator.validateBusinessRules)

  }

}

object CreateAmendUkPropertyCumulativeSummaryValidator {
  private val resolveJson    = new ResolveNonEmptyJsonObject[CreateAmendUkPropertyCumulativeSummaryRequestBody]()
  private val rulesValidator = new CreateAmendUkPropertyCumulativeSummaryRulesValidator()
  private val resolveTaxYear = ResolveDetailedTaxYear(minimumTaxYear = TaxYear.starting(2025))

}
