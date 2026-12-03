/*
 * Copyright 2024 HM Revenue & Customs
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

package v6.historicFhlUkPropertyPeriodSummary.amend

import api.connectors.DownstreamOutcome
import org.scalamock.handlers.CallHandler
import org.scalamock.scalatest.MockFactory
import org.scalatest.TestSuite
import uk.gov.hmrc.http.HeaderCarrier
import v6.historicFhlUkPropertyPeriodSummary.amend.model.request.AmendHistoricFhlUkPropertyPeriodSummaryRequestData

import scala.concurrent.{ExecutionContext, Future}

trait MockAmendHistoricFhlUkPropertyPeriodSummaryConnector extends TestSuite with MockFactory {

  val mockAmendHistoricFhlUkPropertyPeriodSummaryConnector: AmendHistoricFhlUkPropertyPeriodSummaryConnector =
    mock[AmendHistoricFhlUkPropertyPeriodSummaryConnector]

  object MockAmendHistoricFhlUkPropertyPeriodSummaryConnector {

    def amend(requestData: AmendHistoricFhlUkPropertyPeriodSummaryRequestData): CallHandler[Future[DownstreamOutcome[Unit]]] = {
      (
        mockAmendHistoricFhlUkPropertyPeriodSummaryConnector
          .amend(_: AmendHistoricFhlUkPropertyPeriodSummaryRequestData)(
            _: HeaderCarrier,
            _: ExecutionContext,
            _: String
          )
        )
        .expects(requestData, *, *, *)
    }

  }

}
