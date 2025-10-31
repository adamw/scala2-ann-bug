lazy val commonSettings = Seq(
  organization := "com.softwaremill.bug",
  scalaVersion := "2.13.17"
)

lazy val rootProject = (project in file("."))
  .settings(commonSettings: _*)
  .settings(publishArtifact := false, name := "root")
  .aggregate(macros, test)

lazy val macros: Project = (project in file("macros"))
  .settings(commonSettings: _*)
  .settings(
    name := "macros",
    libraryDependencies += "org.scala-lang" % "scala-reflect" % scalaVersion.value % Provided
  )

lazy val test: Project = (project in file("test"))
  .settings(commonSettings: _*)
  .settings(
    name := "test"
  )
  .dependsOn(macros)
