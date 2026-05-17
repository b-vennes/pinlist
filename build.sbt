import Dependencies._

ThisBuild / scalaVersion := "3.7.4"
ThisBuild / scalacOptions ++= Seq(
  "-source:future",
  "-Wunused:imports",
  "-preview"
)

ThisBuild / semanticdbEnabled := true
ThisBuild / semanticdbVersion := scalafixSemanticdb.revision

lazy val domain = crossProject(JSPlatform, JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("domain"))
  .settings(
    name := "pinlist-domain",
    libraryDependencies ++= Seq(
      CatsEffect.org %%% CatsEffect.name % CatsEffect.version,
      Circe.org %%% Circe.Core.name % Circe.version,
      Circe.org %%% Circe.Generic.name % Circe.version,
      Circe.org %%% Circe.Parser.name % Circe.version,
      MUnit.org %%% MUnit.name % MUnit.version % Test
    )
  )

lazy val easyEndpoints = project
  .in(file("easy-endpoints"))
  .settings(
    name := "easy-endpoints",
    libraryDependencies ++= Seq(
      CatsEffect.org %% CatsEffect.name % CatsEffect.version,
      FS2.Data.org %% FS2.Data.CSV.name % FS2.Data.version,
      Http4s.org %% Http4s.Server.name % Http4s.version,
      Http4s.org %% Http4s.DSL.name % Http4s.version,
      Http4s.org %% Http4s.Circe.name % Http4s.version,
      Log4Cats.org %% Log4Cats.name % Log4Cats.version,
      Slf4j.org % Slf4j.name % Slf4j.version,
      Doobie.org %% Doobie.Core.name % Doobie.version,
      Doobie.org %% Doobie.Postgresql.name % Doobie.version,
      Circe.org %% Circe.Core.name % Circe.version,
      Circe.org %% Circe.Generic.name % Circe.version,
      CatsMTL.org %% CatsMTL.name % CatsMTL.version,
    )
  )

lazy val api = project
  .in(file("api"))
  .enablePlugins(DockerPlugin, JavaAppPackaging)
  .settings(
    name := "pinlist-api",
    Docker / dockerRepository := Some("bvennes"),
    Docker / packageName := "pinlist-api",
    Docker / dockerExposedPorts := Seq(8010),
    dockerBuildOptions ++= Seq("--builder", "cloud-bvennes-primary"),
    dockerBaseImage := "eclipse-temurin:25-ubi10-minimal",
    libraryDependencies ++= Seq(
      Decline.org %% Decline.name % Decline.version,
      CatsEffect.org %% CatsEffect.name % CatsEffect.version,
      Flyway.org % Flyway.Core.name % Flyway.version,
      Flyway.org % Flyway.Postgresql.name % Flyway.version,
      FS2.Data.org %% FS2.Data.CSV.name % FS2.Data.version,
      Http4s.org %% Http4s.Server.name % Http4s.version,
      Http4s.org %% Http4s.DSL.name % Http4s.version,
      Http4s.org %% Http4s.Circe.name % Http4s.version,
      Log4Cats.org %% Log4Cats.name % Log4Cats.version,
      Slf4j.org % Slf4j.name % Slf4j.version,
      Doobie.org %% Doobie.Core.name % Doobie.version,
      Doobie.org %% Doobie.Postgresql.name % Doobie.version,
      Circe.org %% Circe.Core.name % Circe.version,
      Circe.org %% Circe.Generic.name % Circe.version,
      CatsMTL.org %% CatsMTL.name % CatsMTL.version
    ),
    Compile / run / fork := true
  )
  .dependsOn(domain.jvm, easyEndpoints)

lazy val app = project
  .in(file("app"))
  .enablePlugins(ScalaJSPlugin)
  .enablePlugins(ScalablyTypedConverterPlugin)
  .settings(
    name := "pinlist-app",
    libraryDependencies ++= Seq(
      CatsEffect.org %%% CatsEffect.name % CatsEffect.version,
      Tyrian.org %%% Tyrian.name % Tyrian.version,
      Monocle.org %%% Monocle.Core.name % Monocle.version,
      Monocle.org %%% Monocle.Macro.name % Monocle.version,
    ),
    scalaJSLinkerConfig ~= {
      _.withModuleKind(ModuleKind.ESModule)
    },
  )
  .dependsOn(domain.js)

lazy val root = project
  .in(file("."))
  .settings(
    name := "pinlist"
  )
  .aggregate(
    domain.jvm,
    domain.js,
    easyEndpoints,
    api,
    app,
  )
