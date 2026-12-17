/*
 * Copyright 2026 HM Revenue & Customs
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

package v6.createAmendForeignPropertyAnnualSubmission.def2

import api.models.errors.*
import api.services.*
import api.support.IntegrationBaseSpec
import com.github.tomakehurst.wiremock.stubbing.StubMapping
import play.api.libs.json.{JsObject, JsValue, Json}
import play.api.libs.ws.DefaultBodyReadables.readableAsString
import play.api.libs.ws.WSBodyWritables.writeableOf_JsValue
import play.api.libs.ws.{WSRequest, WSResponse}
import play.api.test.Helpers.*
import v6.createAmendForeignPropertyAnnualSubmission.def2.model.request.Def2_Fixtures

class Def2_CreateAmendForeignPropertyAnnualSubmissionISpec extends IntegrationBaseSpec with Def2_Fixtures {

  val invalidFieldsTypeRequestBodyJson: JsValue = Json.parse("""
                                                               |{
                                                               |   "foreignProperty":[
                                                               |      {
                                                               |         "countryCode":"IND",
                                                               |         "adjustments":{
                                                               |            "privateUseAdjustment":"OK",
                                                               |            "balancingCharge":"OK"
                                                               |         },
                                                               |         "allowances":{
                                                               |            "annualInvestmentAllowance":"OK",
                                                               |            "costOfReplacingDomesticItems":2.25,
                                                               |            "otherCapitalAllowance":4.25,
                                                               |            "zeroEmissionsCarAllowance":6.25,
                                                               |            "structuredBuildingAllowance":[
                                                               |               {
                                                               |                  "amount":3000.3,
                                                               |                  "firstYear":{
                                                               |                     "qualifyingDate":1.25,
                                                               |                     "qualifyingAmountExpenditure":3000.4
                                                               |                  },
                                                               |                  "building":{
                                                               |                     "name":11,
                                                               |                     "number":44,
                                                               |                     "postcode":99
                                                               |                  }
                                                               |               }
                                                               |            ]
                                                               |         }
                                                               |      }
                                                               |   ]
                                                               |}
                                                               |""".stripMargin)

  val invalidFieldsRequestBodyJson: JsValue = Json.parse("""
                                                           |{
                                                           |   "foreignProperty":[
                                                           |      {
                                                           |         "countryCode":"IND",
                                                           |         "adjustments":{
                                                           |            "privateUseAdjustment":123.456,
                                                           |            "balancingCharge":123.456
                                                           |         },
                                                           |         "allowances":{
                                                           |            "annualInvestmentAllowance":123.456,
                                                           |            "costOfReplacingDomesticItems":2.25,
                                                           |            "otherCapitalAllowance":4.25,
                                                           |            "zeroEmissionsCarAllowance":6.25,
                                                           |            "structuredBuildingAllowance":[
                                                           |               {
                                                           |                  "amount":3000.3,
                                                           |                  "firstYear":{
                                                           |                     "qualifyingDate":"9999-99-99",
                                                           |                     "qualifyingAmountExpenditure":3000.4
                                                           |                  },
                                                           |                  "building":{
                                                           |                     "name": "x * 91",
                                                           |                     "number":"x * 91",
                                                           |                     "postcode":"x * 91"
                                                           |                  }
                                                           |               }
                                                           |            ]
                                                           |         }
                                                           |      }
                                                           |   ]
                                                           |}
                                                           |""".stripMargin)

  val ruleCountryCodeErrorRequestJson: JsValue = Json.parse("""
                                                              |{
                                                              |   "foreignProperty":[
                                                              |      {
                                                              |         "countryCode":"QQQ",
                                                              |         "adjustments":{
                                                              |            "privateUseAdjustment":1.25,
                                                              |            "balancingCharge":2.25
                                                              |         }
                                                              |      }
                                                              |   ]
                                                              |}
                                                              |""".stripMargin)

  val formatCountryCodeErrorRequestJson: JsValue = Json.parse("""
                                                                |{
                                                                |   "foreignProperty":[
                                                                |      {
                                                                |         "countryCode":"QQQQ",
                                                                |         "adjustments":{
                                                                |            "privateUseAdjustment":1.25,
                                                                |            "balancingCharge":2.25
                                                                |         }
                                                                |      }
                                                                |   ]
                                                                |}
                                                                |""".stripMargin)

  val duplicateCountryCodeErrorRequestJson: JsValue = Json.parse("""
                                                                   |{
                                                                   |   "foreignProperty":[
                                                                   |      {
                                                                   |         "countryCode":"IND",
                                                                   |         "adjustments":{
                                                                   |            "privateUseAdjustment":1.25,
                                                                   |            "balancingCharge":2.25
                                                                   |         }
                                                                   |      },
                                                                   |      {
                                                                   |         "countryCode":"IND",
                                                                   |         "adjustments":{
                                                                   |            "privateUseAdjustment":1.25,
                                                                   |            "balancingCharge":2.25
                                                                   |         }
                                                                   |      }
                                                                   |   ]
                                                                   |}
                                                                   |""".stripMargin)

  val bothAllowancesSuppliedErrorRequestJson: JsValue = Json.parse("""
                                                                     |{
                                                                     |   "foreignProperty":[
                                                                     |      {
                                                                     |         "countryCode":"IND",
                                                                     |         "allowances":{
                                                                     |            "annualInvestmentAllowance":1.25,
                                                                     |            "costOfReplacingDomesticItems":2.25,
                                                                     |            "otherCapitalAllowance":4.25,
                                                                     |            "zeroEmissionsCarAllowance":6.25,
                                                                     |            "propertyIncomeAllowance":5.25
                                                                     |         }
                                                                     |      }
                                                                     |   ]
                                                                     |}
                                                                     |""".stripMargin)

  val ruleBuildingNameOrNumberErrorRequestJson: JsValue = Json.parse("""
                                                                       |{
                                                                       |   "foreignProperty":[
                                                                       |      {
                                                                       |        "countryCode":"IND",
                                                                       |        "allowances":{
                                                                       |            "structuredBuildingAllowance":[
                                                                       |               {
                                                                       |                  "amount":3000.3,
                                                                       |                  "building":{
                                                                       |                    "postcode":"GF49JH"
                                                                       |                  }
                                                                       |               }
                                                                       |            ]
                                                                       |         }
                                                                       |      }
                                                                       |   ]
                                                                       |}
                                                                       |""".stripMargin)

  "Calling the amend foreign property annual submission endpoint" should {

    "return a 200 status code" when {

      "any valid request is made" in new Test {

        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          AuthStub.authorised()
          MtdIdLookupStub.ninoFound(nino)
          DownstreamStub.onSuccess(DownstreamStub.PUT, downstreamUri, NO_CONTENT, JsObject.empty)
        }

        val response: WSResponse = await(request().put(def2_createAmendForeignPropertyAnnualSubmissionRequestBodyMtdJson))
        response.status shouldBe OK
        response.body shouldBe ""
        response.header("Content-Type") shouldBe None
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }
    }

    "return a 400 with multiple errors" when {
      "field type validations fail on the request body" in new Test {

        val errorResponseJson: JsValue =
          Json.parse("""
                       |{
                       |   "code":"RULE_INCORRECT_OR_EMPTY_BODY_SUBMITTED",
                       |   "message":"An empty or non-matching body was submitted",
                       |   "paths":[
                       |      "/foreignProperty/0/adjustments/balancingCharge",
                       |      "/foreignProperty/0/adjustments/privateUseAdjustment",
                       |      "/foreignProperty/0/allowances/annualInvestmentAllowance",
                       |      "/foreignProperty/0/allowances/structuredBuildingAllowance/0/building/name",
                       |      "/foreignProperty/0/allowances/structuredBuildingAllowance/0/building/number",
                       |      "/foreignProperty/0/allowances/structuredBuildingAllowance/0/building/postcode",
                       |      "/foreignProperty/0/allowances/structuredBuildingAllowance/0/firstYear/qualifyingDate"
                       |   ]
                       |}
                       |""".stripMargin)

        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          AuthStub.authorised()
          MtdIdLookupStub.ninoFound(nino)
        }

        val response: WSResponse = await(request().put(invalidFieldsTypeRequestBodyJson))
        response.status shouldBe BAD_REQUEST
        response.json shouldBe errorResponseJson
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }

      "field data validations fail on the request body" in new Test {

        val allInvalidFieldsRequestErrors: List[MtdError] = List(
          DateFormatError.withPath("/foreignProperty/0/allowances/structuredBuildingAllowance/0/firstYear/qualifyingDate"),
          StringFormatError.withPaths(
            List(
              "/foreignProperty/0/allowances/structuredBuildingAllowance/0/building/postcode",
              "/foreignProperty/0/allowances/structuredBuildingAllowance/0/building/name",
              "/foreignProperty/0/allowances/structuredBuildingAllowance/0/building/number"
            )
          ),
          ValueFormatError.withPaths(
            List(
              "/foreignProperty/0/adjustments/privateUseAdjustment",
              "/foreignProperty/0/adjustments/balancingCharge",
              "/foreignProperty/0/allowances/annualInvestmentAllowance"
            )
          )
        )

        val wrappedErrors: ErrorWrapper = ErrorWrapper(
          correlationId = correlationId,
          error = BadRequestError,
          errors = Some(allInvalidFieldsRequestErrors)
        )

        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          AuthStub.authorised()
          MtdIdLookupStub.ninoFound(nino)
        }

        val response: WSResponse = await(request().put(invalidFieldsRequestBodyJson))
        response.status shouldBe BAD_REQUEST
        response.json shouldBe Json.toJson(wrappedErrors)
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }
    }

    "return an error according to spec" when {
      "validation error occurs" when {
        def validationErrorTest(requestNino: String,
                                requestBusinessId: String,
                                requestTaxYear: String,
                                requestBody: JsValue,
                                expectedStatus: Int,
                                expectedBody: MtdError): Unit = {
          s"validation fails with ${expectedBody.code} error" in new Test {

            override val nino: String = requestNino
            override val businessId: String = requestBusinessId
            override val taxYear: String = requestTaxYear

            override def setupStubs(): StubMapping = {
              AuditStub.audit()
              AuthStub.authorised()
              MtdIdLookupStub.ninoFound(nino)
            }

            val response: WSResponse = await(request().put(requestBody))
            response.status shouldBe expectedStatus
            response.json shouldBe Json.toJson(expectedBody)
            response.header("Content-Type") shouldBe Some("application/json")
            response.header("X-CorrelationId").nonEmpty shouldBe true
          }
        }

        val input = List(
          ("AA1123A", "XAIS12345678910", "2025-26", def2_createAmendForeignPropertyAnnualSubmissionRequestBodyMtdJson, BAD_REQUEST, NinoFormatError),
          ("AA123456A", "XAIS12345678910", "202362-23", def2_createAmendForeignPropertyAnnualSubmissionRequestBodyMtdJson, BAD_REQUEST, TaxYearFormatError),
          ("AA123456A", "XAIS1234dfxgchjbn5678910", "2025-26", def2_createAmendForeignPropertyAnnualSubmissionRequestBodyMtdJson, BAD_REQUEST, BusinessIdFormatError),
          ("AA123456A", "XAIS12345678910", "2021-24", def2_createAmendForeignPropertyAnnualSubmissionRequestBodyMtdJson, BAD_REQUEST, RuleTaxYearRangeInvalidError),
          ("AA123456A", "XAIS12345678910", "2025-26", JsObject.empty, BAD_REQUEST, RuleIncorrectOrEmptyBodyError),
          (
            "AA123456A",
            "XAIS12345678910",
            "2025-26",
            ruleCountryCodeErrorRequestJson,
            BAD_REQUEST,
            RuleCountryCodeError.withPath("/foreignProperty/0/countryCode")
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2025-26",
            formatCountryCodeErrorRequestJson,
            BAD_REQUEST,
            CountryCodeFormatError.withPath("/foreignProperty/0/countryCode")
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2025-26",
            duplicateCountryCodeErrorRequestJson,
            BAD_REQUEST,
            RuleDuplicateCountryCodeError.forDuplicatedCodesAndPaths(
              code = "IND",
              paths = List("/foreignProperty/0/countryCode", "/foreignProperty/1/countryCode")
            )
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2025-26",
            bothAllowancesSuppliedErrorRequestJson,
            BAD_REQUEST,
            RuleBothAllowancesSuppliedError.withPath("/foreignProperty/0/allowances")
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2025-26",
            ruleBuildingNameOrNumberErrorRequestJson,
            BAD_REQUEST,
            RuleBuildingNameNumberError.withPath("/foreignProperty/0/allowances/structuredBuildingAllowance/0/building")
          )
        )

        input.foreach(args => validationErrorTest.tupled(args))
      }

      "downstream service error" when {
        def serviceErrorTest(downstreamStatus: Int, downstreamCode: String, expectedStatus: Int, expectedBody: MtdError): Unit = {
          s"downstream returns a code $downstreamCode error and status $downstreamStatus" in new Test {

            override def setupStubs(): StubMapping = {
              AuditStub.audit()
              AuthStub.authorised()
              MtdIdLookupStub.ninoFound(nino)
              DownstreamStub.onError(DownstreamStub.PUT, downstreamUri, downstreamStatus, errorBody(downstreamCode))
            }

            val response: WSResponse = await(request().put(def2_createAmendForeignPropertyAnnualSubmissionRequestBodyMtdJson))
            response.status shouldBe expectedStatus
            response.json shouldBe Json.toJson(expectedBody)
            response.header("X-CorrelationId").nonEmpty shouldBe true
            response.header("Content-Type") shouldBe Some("application/json")
            response.header("X-CorrelationId").nonEmpty shouldBe true
          }
        }

        val errors = List(
          (BAD_REQUEST, "INVALID_TAXABLE_ENTITY_ID", BAD_REQUEST, NinoFormatError),
          (BAD_REQUEST, "INVALID_TAX_YEAR", BAD_REQUEST, TaxYearFormatError),
          (UNPROCESSABLE_ENTITY, "INCOMPATIBLE_PAYLOAD", BAD_REQUEST, RuleTypeOfBusinessIncorrectError),
          (UNPROCESSABLE_ENTITY, "TAX_YEAR_NOT_SUPPORTED", BAD_REQUEST, RuleTaxYearNotSupportedError),
          (BAD_REQUEST, "INVALID_PAYLOAD", INTERNAL_SERVER_ERROR, InternalError),
          (BAD_REQUEST, "INVALID_CORRELATION_ID", INTERNAL_SERVER_ERROR, InternalError),
          (NOT_FOUND, "INCOME_SOURCE_NOT_FOUND", NOT_FOUND, NotFoundError),
          (UNPROCESSABLE_ENTITY, "DUPLICATE_COUNTRY_CODE", BAD_REQUEST, RuleDuplicateCountryCodeError),
          (INTERNAL_SERVER_ERROR, "SERVER_ERROR", INTERNAL_SERVER_ERROR, InternalError),
          (SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", INTERNAL_SERVER_ERROR, InternalError),
          (UNPROCESSABLE_ENTITY, "OUTSIDE_AMENDMENT_WINDOW", BAD_REQUEST, RuleOutsideAmendmentWindowError)
        )

        val extraTysErrors = List(
          (UNPROCESSABLE_ENTITY, "MISSING_EXPENSES", INTERNAL_SERVER_ERROR, InternalError),
          (UNPROCESSABLE_ENTITY, "FIELD_CONFLICT", BAD_REQUEST, RulePropertyIncomeAllowanceError),
          (BAD_REQUEST, "INVALID_INCOME_SOURCE_ID", BAD_REQUEST, BusinessIdFormatError)
        )

        (errors ++ extraTysErrors).foreach(args => serviceErrorTest.tupled(args))
      }
    }
  }

  private trait Test {

    val nino: String          = "TC663795B"
    val businessId: String    = "XAIS12345678910"
    val taxYear: String       = "2025-26"

    val correlationId: String = "X-123"

    val downstreamUri: String =  s"/itsa/income-tax/v1/25-26/business/property/annual/$nino/$businessId"

    def setupStubs(): StubMapping

    def request(): WSRequest = {
      setupStubs()
      buildRequest(s"/foreign/$nino/$businessId/annual/$taxYear")
        .withHttpHeaders(
          (ACCEPT, "application/vnd.hmrc.6.0+json"),
          (AUTHORIZATION, "Bearer 123")
        )
    }

    def errorBody(code: String): String =
      s"""
         |{
         |   "origin": "HoD",
         |   "response": {
         |      "failures": [
         |         {
         |            "type": "$code",
         |            "reason": "error message"
         |         }
         |      ]
         |   }
         |}
       """.stripMargin

  }

}
