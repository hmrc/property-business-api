/*
 * Copyright 2025 HM Revenue & Customs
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

package v6.createForeignPropertyDetails

import api.controllers.validators.Validator
import api.controllers.validators.resolvers.*
import api.models.domain.TaxYear
import api.models.errors.MtdError
import cats.data.Validated
import cats.implicits.*
import play.api.libs.json.JsValue
import v6.createForeignPropertyDetails.CreateForeignPropertyDetailsRulesValidator.validateBusinessRules
import v6.createForeignPropertyDetails.model.request.{CreateForeignPropertyDetailsRequestBody, CreateForeignPropertyDetailsRequestData}

class CreateForeignPropertyDetailsValidator(nino: String, businessId: String, taxYear: String, body: JsValue)
    extends Validator[CreateForeignPropertyDetailsRequestData] {

  private val resolveJson    = new ResolveNonEmptyJsonObject[CreateForeignPropertyDetailsRequestBody]()
  private val resolveTaxYear = ResolveDetailedTaxYear(TaxYear.fromMtd("2026-27"))

  def validate: Validated[Seq[MtdError], CreateForeignPropertyDetailsRequestData] =
    (
      ResolveNino(nino),
      ResolveBusinessId(businessId),
      resolveTaxYear(taxYear),
      resolveJson(body)
    ).mapN((validNino, validBusinessId, validTaxYear, validBody) =>
      CreateForeignPropertyDetailsRequestData(validNino, validBusinessId, validTaxYear, validBody))
      .andThen(validateBusinessRules)

}
