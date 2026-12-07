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

import api.connectors.{ConnectorSpec, DownstreamOutcome}
import api.models.domain.*
import api.models.outcomes.ResponseWrapper
import uk.gov.hmrc.http.StringContextOps
import v6.createForeignPropertyDetails.model.request.{CreateForeignPropertyDetailsRequestBody, CreateForeignPropertyDetailsRequestData}
import v6.createForeignPropertyDetails.model.response.CreateForeignPropertyDetailsResponse

import scala.concurrent.Future

class CreateForeignPropertyDetailsConnectorSpec extends ConnectorSpec with CreateForeignPropertyDetailsFixtures {

  private val nino       = Nino("AA123456A")
  private val businessId = BusinessId("XAIS12345678910")

  private val tysTaxYear = TaxYear.fromMtd("2026-27")

  "connector" must {

    "put a valid body and return 204 for a valid tax year" in new HipTest with Test {
      def taxYear: TaxYear             = tysTaxYear
      val tysDownstreamTaxYear: String = tysTaxYear.asTysDownstream

      val outcome: DownstreamOutcome[CreateForeignPropertyDetailsResponse] = Right(ResponseWrapper(correlationId, response))

      willPost(
        url = url"$baseUrl/itsd/income-sources/$nino/foreign-property-details/$businessId?taxYear=$tysDownstreamTaxYear",
        body = requestBody
      ).returns(Future.successful(outcome))

      val result: DownstreamOutcome[CreateForeignPropertyDetailsResponse] = await(connector.createForeignPropertyDetails(request))
      result shouldBe outcome
    }
  }

  trait Test {
    self: ConnectorTest =>

    def taxYear: TaxYear

    protected val connector: CreateForeignPropertyDetailsConnector =
      new CreateForeignPropertyDetailsConnector(
        http = mockHttpClient,
        appConfig = mockAppConfig
      )

    protected val requestBody: CreateForeignPropertyDetailsRequestBody = createForeignPropertyDetailsModel

    protected val request: CreateForeignPropertyDetailsRequestData =
      CreateForeignPropertyDetailsRequestData(nino, businessId, taxYear, requestBody)

    protected val response: CreateForeignPropertyDetailsResponse = CreateForeignPropertyDetailsResponse(
      "8e8b8450-dc1b-4360-8109-7067337b42cb"
    )

  }

}
