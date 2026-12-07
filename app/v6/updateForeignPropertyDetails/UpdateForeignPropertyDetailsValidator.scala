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

package v6.updateForeignPropertyDetails

import api.controllers.validators.Validator
import api.controllers.validators.resolvers.*
import api.models.domain.TaxYear
import api.models.errors.*
import cats.data.Validated
import cats.implicits.*
import common.controllers.validators.resolvers.ResolveUuid
import common.models.domain.PropertyId
import play.api.libs.json.JsValue
import v6.updateForeignPropertyDetails.UpdateForeignPropertyDetailsRulesValidator.validateBusinessRules
import v6.updateForeignPropertyDetails.model.request.{UpdateForeignPropertyDetailsRequestBody, UpdateForeignPropertyDetailsRequestData}

import javax.inject.Inject

class UpdateForeignPropertyDetailsValidator @Inject() (nino: String, propertyId: String, taxYear: String, body: JsValue)
    extends Validator[UpdateForeignPropertyDetailsRequestData] {

  private val resolveJson    = new ResolveNonEmptyJsonObject[UpdateForeignPropertyDetailsRequestBody]()
  private val resolveTaxYear = ResolveDetailedTaxYear(TaxYear.fromMtd("2026-27"))

  def validate: Validated[Seq[MtdError], UpdateForeignPropertyDetailsRequestData] =
    (
      ResolveNino(nino),
      ResolveUuid(propertyId, PropertyIdFormatError)(PropertyId.apply),
      resolveTaxYear(taxYear),
      resolveJson(body)
    ).mapN((validNino, validPropertyId, validTaxYear, validBody) =>
      UpdateForeignPropertyDetailsRequestData(validNino, validPropertyId, validTaxYear, validBody))
      .andThen(validateBusinessRules)

}
