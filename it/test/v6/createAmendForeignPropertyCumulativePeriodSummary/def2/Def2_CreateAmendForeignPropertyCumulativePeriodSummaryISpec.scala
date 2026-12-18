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

package v6.createAmendForeignPropertyCumulativePeriodSummary.def2

import api.models.errors.*
import api.models.utils.JsonErrorValidators
import api.services.*
import api.support.IntegrationBaseSpec
import com.github.tomakehurst.wiremock.stubbing.StubMapping
import play.api.libs.json.*
import play.api.libs.ws.DefaultBodyReadables.readableAsString
import play.api.libs.ws.WSBodyWritables.{writeableOf_JsValue, writeableOf_String}
import play.api.libs.ws.{WSRequest, WSResponse}
import play.api.test.Helpers.*


class Def2_CreateAmendForeignPropertyCumulativePeriodSummaryISpec extends IntegrationBaseSpec with JsonErrorValidators {

  private val invalidEntryWithConsolidatedExpenses = Json.parse(
    """
      |{
      |  "propertyId": "8e8b8450-dc1b-4360-8109-7067337b42cb",
      |  "expenses": {
      |    "premisesRunningCosts": 3123.21,
      |    "consolidatedExpenses": 1.23
      |  }
      |}
    """.stripMargin
  )

  private def entryWith(propertyId: String, premisesRunningCosts: BigDecimal = 3123.21) = Json.parse(
    s"""
      |{
      |  "propertyId": "$propertyId",
      |  "expenses": {
      |    "premisesRunningCosts": $premisesRunningCosts
      |  }
      |}
    """.stripMargin
  )

  private def requestBodyWith(entries: JsValue*) = Json.parse(
    s"""
      |{
      |  "fromDate": "2026-04-06",
      |  "toDate": "2026-07-05",
      |  "foreignProperty": ${JsArray(entries)}
      |}
    """.stripMargin
  )

  private val entry       = entryWith("8e8b8450-dc1b-4360-8109-7067337b42cb")
  private val requestBody = requestBodyWith(entry)

  "calling the create and amend endpoint" should {

    "return a 204 status" when {

      "any valid request is made" in new Test {
        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          AuthStub.authorised()
          MtdIdLookupStub.ninoFound(nino)
          DownstreamStub
            .when(method = DownstreamStub.PUT, uri = downstreamUri)
            .thenReturn(status = NO_CONTENT, None)
        }

        val response: WSResponse = await(request().put(requestBody))
        response.status shouldBe NO_CONTENT
        response.body shouldBe ""
        response.header("Content-Type") shouldBe None
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }
    }

    "return bad request error" when {
      "badly formed json body" in new Test {
        override def setupStubs(): StubMapping = {
          AuditStub.audit()
          AuthStub.authorised()
          MtdIdLookupStub.ninoFound(nino)
        }
        val response: WSResponse = await(request().addHttpHeaders(("Content-Type", "application/json")).put("{ badJson }"))
        response.json shouldBe Json.toJson(BadRequestError)
        response.status shouldBe BAD_REQUEST
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }
    }

    "return error according to spec" when {
      "validation error" when {
        def validationErrorTest(requestNino: String,
                                requestBusinessId: String,
                                requestTaxYear: String,
                                requestBody: JsValue,
                                expectedStatus: Int,
                                expectedBody: MtdError,
                                scenario: Option[String]): Unit = {
          s"validation fails with ${expectedBody.code} error ${scenario.getOrElse("")}" in new Test {

            override val nino: String       = requestNino
            override val businessId: String = requestBusinessId
            override val mtdTaxYear: String = requestTaxYear

            override def setupStubs(): StubMapping = {
              AuditStub.audit()
              AuthStub.authorised()
              MtdIdLookupStub.ninoFound(nino)
            }

            val response: WSResponse = await(request().put(requestBody))
            response.json shouldBe Json.toJson(expectedBody)
            response.status shouldBe expectedStatus
            response.header("Content-Type") shouldBe Some("application/json")
            response.header("X-CorrelationId").nonEmpty shouldBe true
          }
        }
        val input = List(
          ("AA1123A", "XAIS12345678910", "2026-27", requestBody, BAD_REQUEST, NinoFormatError, None),
          ("AA123456A", "XA***IS1", "2026-27", requestBody, BAD_REQUEST, BusinessIdFormatError, None),
          ("AA123456A", "XAIS12345678910", "20256", requestBody, BAD_REQUEST, TaxYearFormatError, None),
          ("AA123456A", "XAIS12345678910", "2026-28", requestBody, BAD_REQUEST, RuleTaxYearRangeInvalidError, None),
          ("AA123456A", "XAIS12345678910", "2024-25", requestBody, BAD_REQUEST, RuleTaxYearNotSupportedError, None),
          (
            "AA123456A",
            "XAIS12345678910",
            "2026-27",
            requestBodyWith(entryWith("8e8b8450-dc1b-4360-8109-7067337b42cb", 1.234)),
            BAD_REQUEST,
            ValueFormatError.forPathAndRange(
              path = "/foreignProperty/0/expenses/premisesRunningCosts",
              min = "-99999999999.99",
              max = "99999999999.99"
            ),
            None
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2026-27",
            requestBodyWith(invalidEntryWithConsolidatedExpenses),
            BAD_REQUEST,
            RuleBothExpensesSuppliedWithForeignPropertyError.withPath("/foreignProperty/0/expenses"),
            None
          ),
          ("AA123456A", "XAIS12345678910", "2026-27", JsObject.empty, BAD_REQUEST, RuleIncorrectOrEmptyBodyError, None),
          ("AA123456A", "XAIS12345678910", "2026-27", requestBody.update("/fromDate", JsString("XX")), BAD_REQUEST, FromDateFormatError, None),
          ("AA123456A", "XAIS12345678910", "2026-27", requestBody.update("/toDate", JsString("XX")), BAD_REQUEST, ToDateFormatError, None),
          (
            "AA123456A",
            "XAIS12345678910",
            "2026-27",
            requestBody.removeProperty("/fromDate"),
            BAD_REQUEST,
            RuleMissingSubmissionDatesError,
            Some("for a missing fromDate")
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2026-27",
            requestBody.removeProperty("/toDate"),
            BAD_REQUEST,
            RuleMissingSubmissionDatesError,
            Some("for a missing toDate")
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2026-27",
            requestBody.update("/toDate", JsString("1999-01-01")),
            BAD_REQUEST,
            RuleToDateBeforeFromDateError,
            None
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2026-27",
            requestBodyWith(entryWith("Not-a-uuid")),
            BAD_REQUEST,
            PropertyIdFormatError.withPath("/foreignProperty/0/propertyId"),
            None
          ),
          (
            "AA123456A",
            "XAIS12345678910",
            "2026-27",
            requestBodyWith(entry, entry),
            BAD_REQUEST,
            RuleDuplicatePropertyIdError.forDuplicatedIdsAndPaths(
              id = "8e8b8450-dc1b-4360-8109-7067337b42cb",
              paths = List("/foreignProperty/0/propertyId", "/foreignProperty/1/propertyId")
            ),
            None
          )
        )

        input.foreach(args => validationErrorTest.tupled(args))
      }

      "downstream service error" when {
        def serviceErrorTest(downstreamStatus: Int, downstreamCode: String, expectedStatus: Int, expectedBody: MtdError): Unit = {
          s"downstream returns an $downstreamCode error and status $downstreamStatus" in new Test {

            override def setupStubs(): StubMapping = {
              AuditStub.audit()
              AuthStub.authorised()
              MtdIdLookupStub.ninoFound(nino)
              DownstreamStub.onError(DownstreamStub.PUT, downstreamUri, downstreamStatus, errorBody(downstreamCode))
            }

            val response: WSResponse = await(request().put(requestBody))
            response.json shouldBe Json.toJson(expectedBody)
            response.status shouldBe expectedStatus
            response.header("Content-Type") shouldBe Some("application/json")
            response.header("X-CorrelationId").nonEmpty shouldBe true
          }
        }

        val errors = List(
          (BAD_REQUEST, "INVALID_TAXABLE_ENTITY_ID", BAD_REQUEST, NinoFormatError),
          (BAD_REQUEST, "INVALID_INCOME_SOURCE_ID", BAD_REQUEST, BusinessIdFormatError),
          (BAD_REQUEST, "INVALID_PAYLOAD", INTERNAL_SERVER_ERROR, InternalError),
          (BAD_REQUEST, "INVALID_CORRELATION_ID", INTERNAL_SERVER_ERROR, InternalError),
          (BAD_REQUEST, "INVALID_TAX_YEAR", INTERNAL_SERVER_ERROR, InternalError),
          (NOT_FOUND, "INCOME_SOURCE_NOT_FOUND", NOT_FOUND, NotFoundError),
          (UNPROCESSABLE_ENTITY, "SUBMITTED_TAX_YEAR_NOT_SUPPORTED", BAD_REQUEST, RuleTaxYearNotSupportedError),
          (UNPROCESSABLE_ENTITY, "TAX_YEAR_NOT_SUPPORTED", BAD_REQUEST, RuleTaxYearNotSupportedError),
          (UNPROCESSABLE_ENTITY, "MISSING_EXPENSES", INTERNAL_SERVER_ERROR, InternalError),
          (UNPROCESSABLE_ENTITY, "INVALID_SUBMISSION_END_DATE", BAD_REQUEST, RuleAdvanceSubmissionRequiresPeriodEndDateError),
          (UNPROCESSABLE_ENTITY, "SUBMISSION_END_DATE_VALUE", BAD_REQUEST, RuleSubmissionEndDateCannotMoveBackwardsError),
          (UNPROCESSABLE_ENTITY, "INVALID_START_DATE", BAD_REQUEST, RuleStartDateNotAlignedWithReportingTypeError),
          (UNPROCESSABLE_ENTITY, "START_DATE_NOT_ALIGNED", BAD_REQUEST, RuleStartDateNotAlignedToCommencementDateError),
          (UNPROCESSABLE_ENTITY, "END_DATE_NOT_ALIGNED", BAD_REQUEST, RuleEndDateNotAlignedWithReportingTypeError),
          (UNPROCESSABLE_ENTITY, "MISSING_SUBMISSION_DATES", BAD_REQUEST, RuleMissingSubmissionDatesError),
          (UNPROCESSABLE_ENTITY, "START_END_DATE_NOT_ACCEPTED", BAD_REQUEST, RuleStartAndEndDateNotAllowedError),
          (UNPROCESSABLE_ENTITY, "OUTSIDE_AMENDMENT_WINDOW", BAD_REQUEST, RuleOutsideAmendmentWindowError),
          (UNPROCESSABLE_ENTITY, "EARLY_DATA_SUBMISSION_NOT_ACCEPTED", BAD_REQUEST, RuleEarlyDataSubmissionNotAcceptedError),
          (UNPROCESSABLE_ENTITY, "PROPERTY_ID_DO_NOT_MATCH", BAD_REQUEST, RulePropertyIdMismatchError),
          (INTERNAL_SERVER_ERROR, "SERVER_ERROR", INTERNAL_SERVER_ERROR, InternalError),
          (SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", INTERNAL_SERVER_ERROR, InternalError)
        )

        errors.foreach(args => serviceErrorTest.tupled(args))
      }
    }
  }

  private trait Test {
    val nino: String       = "TC663795B"
    val businessId: String = "XAIS12345678910"

    def mtdTaxYear: String = "2026-27"
    def setupStubs(): StubMapping
    def downstreamUri: String = s"/itsa/income-tax/v1/26-27/business/periodic/foreign-property/$nino/$businessId"

    def request(): WSRequest = {
      setupStubs()
      buildRequest(s"/foreign/$nino/$businessId/cumulative/$mtdTaxYear")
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
