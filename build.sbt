val scala3Version = "3.10.1"

lazy val root = project
  .in(file("."))
  .settings(
    name    := "CatsEffect",
    version := "0.1.0-SNAPSHOT",

    scalaVersion := scala3Version,

    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect" % "3.7.1",
      "org.scalameta" %% "munit"       % "1.3.6" % Test
    )
  )
