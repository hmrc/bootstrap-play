import sbt._

object LibDependencies {
  private val httpVerbsVersion  = "15.8.0"
  private val akkaVersion       = "2.6.21"
  private val pekkoVersion      = "1.0.3"
  private val dropwizardVersion = "4.2.40"
  private val jacksonVersion    = "2.22.4"
  private val logbackVersion    = "1.6.5"

  def common(playSuffix: String) =
    Seq(
      playOrg(playSuffix)       %% "play-guice"                 % playVersion(playSuffix),
      "io.dropwizard.metrics"   %  "metrics-graphite"           % dropwizardVersion,
      "io.dropwizard.metrics"   %  "metrics-jvm"                % dropwizardVersion,
      "io.dropwizard.metrics"   %  "metrics-logback"            % dropwizardVersion,
      "uk.gov.hmrc"             %% s"auth-client-$playSuffix"   % "8.8.0",
      "uk.gov.hmrc"             %% "crypto"                     % "8.4.0",
      "uk.gov.hmrc"             %% s"http-verbs-$playSuffix"    % httpVerbsVersion,
      "uk.gov.hmrc"             %% s"play-auditing-$playSuffix" % "9.7.0",
      // the following are not used by bootstrap - but transitively added for clients
      playOrg(playSuffix)       %% "play-filters-helpers"       % playVersion(playSuffix),
      "uk.gov.hmrc"             %% "logback-json-logger"        % "5.7.0",

      // test dependencies
      "org.scalatestplus.play"  %% "scalatestplus-play"         % scalaTestPlusPlayVersion(playSuffix) % Test,
      "org.scalatest"           %% "scalatest"                  % "3.2.20"       % Test,
      "org.scalatestplus"       %% "mockito-4-11"               % "3.2.18.0"     % Test, // added explicitly, since not provided for Play 2.8 by scalatestplus-play
      "com.vladsch.flexmark"    %  "flexmark-all"               % "0.64.8"       % Test,
      "org.scalatestplus"       %% "scalacheck-1-17"            % "3.2.18.0"     % Test,
      "org.wiremock"            %  "wiremock"                   % "3.13.2"        % Test
    ) ++ playSecurityOverrides ++ logbackSecurityOverrides

  //  overrides to pin patched versions of dependencies pulled in by Play to address CVEs
  private def playSecurityOverrides =
    Seq(
      "com.google.guava"                 %  "guava"                          % "33.8.0-jre",
      "at.yawk.lz4"                      %  "lz4-java"                       % "1.12.1",
      "com.fasterxml.jackson.core"       %  "jackson-annotations"            % "2.22",  // jackson-annotations uses a different versioning scheme to other jackson dependencies
      "com.fasterxml.jackson.core"       %  "jackson-core"                   % jacksonVersion,
      "com.fasterxml.jackson.core"       %  "jackson-databind"               % jacksonVersion,
      "com.fasterxml.jackson.dataformat" %  "jackson-dataformat-cbor"        % jacksonVersion,
      "com.fasterxml.jackson.datatype"   %  "jackson-datatype-jdk8"          % jacksonVersion,
      "com.fasterxml.jackson.datatype"   %  "jackson-datatype-jsr310"        % jacksonVersion,
      "com.fasterxml.jackson.module"     %  "jackson-module-parameter-names" % jacksonVersion,
      "com.fasterxml.jackson.module"     %% "jackson-module-scala"           % jacksonVersion
    )

  // overrides to pin patched version of logback-classic to mitigate CVE-2026-104721 and keep logback-core on the same version.
  private def logbackSecurityOverrides =
    Seq(
      "ch.qos.logback" % "logback-classic" % logbackVersion,
      "ch.qos.logback" % "logback-core"    % logbackVersion
    )

  def backend(playSuffix: String) =
    common(playSuffix)

  def frontend(playSuffix: String) =
    common(playSuffix) :+
      (
         "org.apache.pekko"     %% "pekko-stream-testkit"         % pekkoVersion  % Test
      )

  def test(playSuffix: String) =
    Seq(
      "uk.gov.hmrc"             %% s"http-verbs-test-$playSuffix" % httpVerbsVersion,
      "org.scalatestplus.play"  %% "scalatestplus-play"           % scalaTestPlusPlayVersion(playSuffix),
      // this is already provided by scalatestplus-play, but we want the latest version
      playOrg(playSuffix)       %% "play-test"                    % playVersion(playSuffix),
      // provides the optional dependency of scalatest as pulled in by scalatestplus-play
      "com.vladsch.flexmark"    %  "flexmark-all"                 % "0.64.8",
      // we use the same version of scalatest across play versions for simplicity for internal testing
      // but most clients probably just want to use the one provided transitively by scalatestplus-play
      "org.scalatest"           %% "scalatest"                    % "3.2.17"      % Test,
      "com.vladsch.flexmark"    %  "flexmark-all"                 % "0.64.8"      % Test,
      (if (playSuffix == "play-30")
         "org.apache.pekko"     %% "pekko-stream-testkit"         % pekkoVersion  % Test
       else
         "com.typesafe.akka"    %% "akka-stream-testkit"          % akkaVersion   % Test
      ),
      playOrg(playSuffix)      %% (if (playSuffix == "play-30") "play-pekko-http-server"
                                   else                         "play-akka-http-server"
                                  )                               % playVersion(playSuffix) % Test
    )

  def health(playSuffix: String) =
    Seq(
      playOrg(playSuffix)       %% "play"                       % playVersion(playSuffix),
      // test dependencies
      "org.scalatestplus.play"  %% "scalatestplus-play"         % scalaTestPlusPlayVersion(playSuffix) % Test,
      "org.scalatest"           %% "scalatest"                  % "3.2.20"      % Test,
      "com.vladsch.flexmark"    %  "flexmark-all"               % "0.64.8"      % Test
    ) ++ playSecurityOverrides ++ logbackSecurityOverrides.map(_ % Test)

  private def playVersion(playSuffix: String) =
    playSuffix match {
      case "play-30" => "3.0.12"
    }

  private def playOrg(playSuffix: String): String =
    playSuffix match {
      case "play-30" => "org.playframework"
    }

  private def scalaTestPlusPlayVersion(playSuffix: String): String =
    playSuffix match {
      case "play-30" => "7.0.1"
    }
}
