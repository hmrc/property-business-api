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

import api.models.domain.*
import api.models.errors.*
import api.models.utils.JsonErrorValidators
import api.utils.UnitSpec
import common.models.domain.PropertyId
import play.api.libs.json.*
import v6.updateForeignPropertyDetails.UpdateForeignPropertyDetailsFixtures.*
import v6.updateForeignPropertyDetails.model.request.UpdateForeignPropertyDetailsRequestData

class UpdateForeignPropertyDetailsValidatorSpec extends UnitSpec with JsonErrorValidators {

  private implicit val correlationId: String = "1234"

  private val validNino       = "AA999999A"
  private val validPropertyId = "8e8b8450-dc1b-4360-8109-7067337b42cb"
  private val validTaxYear    = "2026-27"

  private val parsedNino       = Nino(validNino)
  private val parsedPropertyId = PropertyId(validPropertyId)
  private val parsedTaxYear    = TaxYear.fromMtd(validTaxYear)

  private def validator(nino: String, propertyId: String, taxYear: String, body: JsValue) =
    new UpdateForeignPropertyDetailsValidator(nino, propertyId, taxYear, body)

  "validator" should {
    "return the parsed domain object" when {
      "passed a valid request" in {
        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, updateForeignPropertyDetailsMtdJson).validateAndWrapResult()

        result shouldBe Right(
          UpdateForeignPropertyDetailsRequestData(parsedNino, parsedPropertyId, parsedTaxYear, updateForeignPropertyDetailsModel)
        )
      }

      "passed a request with no 'endDate' and 'endReason'" in {
        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, updateForeignPropertyDetailsMinimumMtdJson).validateAndWrapResult()

        result shouldBe Right(
          UpdateForeignPropertyDetailsRequestData(parsedNino, parsedPropertyId, parsedTaxYear, updateForeignPropertyDetailsMinimumModel)
        )
      }
    }

    "return a single error" when {
      "passed an invalid nino" in {
        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator("invalid nino", validPropertyId, validTaxYear, updateForeignPropertyDetailsMtdJson).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, NinoFormatError))
      }

      "passed an invalid tax year" in {
        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, "invalid", updateForeignPropertyDetailsMtdJson).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, TaxYearFormatError))
      }

      "passed a tax year with an invalid range" in {
        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, "2025-27", updateForeignPropertyDetailsMtdJson).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleTaxYearRangeInvalidError))
      }

      "passed an unsupported tax year" in {
        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, "2025-26", updateForeignPropertyDetailsMtdJson).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleTaxYearNotSupportedError))
      }

      "passed an invalid property id" in {
        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, "invalid", validTaxYear, updateForeignPropertyDetailsMtdJson).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, PropertyIdFormatError))
      }

      "passed an empty body" in {
        val invalidBody: JsObject = JsObject.empty

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleIncorrectOrEmptyBodyError))
      }

      "passed a body without property name" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.removeProperty("/propertyName")

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleIncorrectOrEmptyBodyError.withPath("/propertyName")))
      }

      "passed a body with an endDate but no endReason" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.removeProperty("/endReason")

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleMissingEndDetailsError))
      }

      "passed a body with an endReason but no endDate" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.removeProperty("/endDate")

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleMissingEndDetailsError))
      }

      "passed a body with an invalid propertyName" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.update("/propertyName", JsString(""))

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, PropertyNameFormatError))
      }

      "passed a body with an invalid endDate" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.update("/endDate", JsString("2342-56-1"))

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, EndDateFormatError))
      }

      "passed a body with an invalid endReason" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.update("/endReason", JsString("Invalid"))

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, EndReasonFormatError))
      }

      "passed a body with an endDate that is before the start of the tax year" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.update("/endDate", JsString("2026-04-05"))

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleEndDateBeforeTaxYearStartError))
      }

      "passed a body with an endDate that is after the end of the tax year" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.update("/endDate", JsString("2027-04-06"))

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleEndDateAfterTaxYearEndError))
      }
    }

    "return multiple errors" when {
      "passed a body with an invalidly formatted propertyName and missing end details" in {
        val invalidBody: JsValue = updateForeignPropertyDetailsMtdJson.update("/propertyName", JsString("")).removeProperty("/endReason")

        val result: Either[ErrorWrapper, UpdateForeignPropertyDetailsRequestData] =
          validator(validNino, validPropertyId, validTaxYear, invalidBody).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, BadRequestError, Some(List(PropertyNameFormatError, RuleMissingEndDetailsError))))
      }
    }
  }

}
