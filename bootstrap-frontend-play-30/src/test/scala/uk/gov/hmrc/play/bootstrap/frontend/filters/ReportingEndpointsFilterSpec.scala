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

package uk.gov.hmrc.play.bootstrap.frontend.filters

import org.scalatest.OptionValues
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.Application
import play.api.http.DefaultHttpFilters
import play.api.http.HttpFilters
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.mvc.Results
import play.api.routing.Router
import play.api.test.FakeRequest
import play.api.test.Helpers._
import uk.gov.hmrc.play.bootstrap.frontend.filters.ReportingEndpointsFilter

import javax.inject.Inject

object ReportingEndpointsFilterSpec {
  class Filters @Inject()(reportingEndpointsFilter: ReportingEndpointsFilter)
      extends DefaultHttpFilters(reportingEndpointsFilter)
}

class ReportingEndpointsFilterSpec
    extends AnyWordSpec
    with Matchers
    with OptionValues
    with GuiceOneAppPerSuite {

  import ReportingEndpointsFilterSpec._

  override lazy val app: Application = {

    import play.api.inject._
    import play.api.routing.sird._

    val Action = stubControllerComponents().actionBuilder

    new GuiceApplicationBuilder()
      .configure(
        "play.filters.csp.directives.report-to" -> "csp-reporting-endpoint",
        "csp-reporting-endpoint" -> "https://reports.example.com/content-security-policy-reports/report-to/my-service"
      )
      .router(
        Router.from {
          case GET(p"/test") =>
            Action {
              Results.Ok
            }
        }
      )
      .overrides(
        bind[HttpFilters].to[Filters]
      )
      .build()
  }

  ".apply" should {
    "add the Reporting-Endpoints response header" in {
      val result = route(app, FakeRequest(GET, "/test")).value

      status(result) shouldBe OK

      header("Reporting-Endpoints", result) shouldBe Some(
        """csp-reporting-endpoint="https://reports.example.com/content-security-policy-reports/report-to/my-service""""
      )
    }
  }
}