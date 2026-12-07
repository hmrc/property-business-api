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

import play.api.libs.json.{JsValue, Json}
import v6.createForeignPropertyDetails.model.request.CreateForeignPropertyDetailsRequestBody
import v6.createForeignPropertyDetails.model.response.CreateForeignPropertyDetailsResponse

trait CreateForeignPropertyDetailsFixtures {

  val createForeignPropertyDetailsModel: CreateForeignPropertyDetailsRequestBody = CreateForeignPropertyDetailsRequestBody(
    "Bob & Bobby Co",
    "FRA",
    Some("2026-08-24"),
    Some("no-longer-renting-property-out")
  )

  val createForeignPropertyDetailsWriteJson: JsValue = Json.parse(
    """
      |{
      |  "foreignPropertyDetails": {
      |    "propertyName": "Bob & Bobby Co",
      |    "countryCode": "FRA",
      |    "endDate": "2026-08-24",
      |    "endReason": "noLongerRentingPropertyOut"
      |  }
      |}
    """.stripMargin
  )

  val createForeignPropertyDetailsReadJson: JsValue = Json.parse(
    """
      |{
      |  "propertyName": "Bob & Bobby Co",
      |  "countryCode": "FRA",
      |  "endDate": "2026-08-24",
      |  "endReason": "no-longer-renting-property-out"
      |}
    """.stripMargin
  )

  val createForeignPropertyDetailsResponseModel: CreateForeignPropertyDetailsResponse = CreateForeignPropertyDetailsResponse(
    "8e8b8450-dc1b-4360-8109-7067337b42cb"
  )

  val createForeignPropertyDetailsResponseJson: JsValue = Json.parse(
    """
      |{
      |  "propertyId": "8e8b8450-dc1b-4360-8109-7067337b42cb"
      |}
    """.stripMargin
  )

}
