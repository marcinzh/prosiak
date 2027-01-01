version := "0.1.0-SNAPSHOT"
organization := "io.github.marcinzh"

scalaVersion := "3.9.0"
scalacOptions ++= Seq(
  "-deprecation",
  "-feature",
  "-unchecked",
  "-Xkind-projector:underscores",
  "-Werror",
)

val V_turbolift = "0.130.0"
val D_turbolift = "io.github.marcinzh" %% "turbolift-core" % V_turbolift
val D_turbolift_bindless = "io.github.marcinzh" %% "turbolift-bindless" % V_turbolift
val D_turbolift_extra = "io.github.marcinzh" %% "turbolift-extra-effects" % V_turbolift
val D_scalatest = "org.scalatest" %% "scalatest" % "3.2.20" % "test"
val D_scopt = "com.github.scopt" %% "scopt" % "4.1.1-M3"
val D_sourcecode = "com.lihaoyi" %% "sourcecode" % "0.4.6"

//-------------------------------------------------

lazy val root = project
  .in(file("."))
  .settings(name := "prosiak")
  .settings(sourcesInBase := false)
  .settings(publish / skip := false)
  .settings(
    inThisBuild(
      inConfig(Test)(Seq(
        parallelExecution := false,
        fork := true,
      ))
    )
  )
  .aggregate(runtime, generator, makro, examples, devel)

lazy val generator = project
  .in(file("modules/generator"))
  .settings(name := "prosiak-generator")
  .settings(libraryDependencies ++= Seq(
    D_scopt,
    D_sourcecode,
    D_scalatest,
    D_turbolift,
    D_turbolift_bindless,
    D_turbolift_extra,
  ))
  .settings(Compile / doc / scalacOptions += "-skip-by-regex:prosiak\\.generator\\.(common|frontend|middle|backend)")
  .settings(runScriptName := Some("dist/a"))
  .dependsOn(runtime)

lazy val runtime = project
  .in(file("modules/runtime"))
  .settings(name := "prosiak-runtime")

lazy val makro = project
  .in(file("modules/makro"))
  .settings(name := "prosiak-makro")
  .settings(libraryDependencies += "org.scala-lang" %% "scala3-compiler" % scalaVersion.value)
  .dependsOn(generator)

lazy val examples = project
  .in(file("modules/examples"))
  .settings(publish / skip := true)
  .settings(scalacOptions -= "-Werror")
  .dependsOn(makro)

lazy val devel = project
  .in(file("modules/devel"))
  .settings(publish / skip := true)
  .settings(runScriptName := Some("dist/r"))
  .dependsOn(generator)

//-------------------------------------------------

description := "DFA lexer + LALR(1) parser generator for Scala"
organizationName := "marcinzh"
homepage := Some(uri("https://github.com/marcinzh/prosiak"))
scmInfo := Some(ScmInfo(uri("https://github.com/marcinzh/prosiak"), "scm:git@github.com:marcinzh/prosiak.git"))
licenses := List("MIT" -> uri("http://www.opensource.org/licenses/MIT"))
versionScheme := Some("semver-spec")
pomIncludeRepository := { _ => false }
publishMavenStyle := true
publishTo := {
  val centralSnapshots = "https://central.sonatype.com/repository/maven-snapshots/"
  if isSnapshot.value then Some("central-snapshots" at centralSnapshots)
  else localStaging.value
}
pomExtra := (
  <developers>
    <developer>
      <id>marcinzh</id>
      <name>Marcin Żebrowski</name>
      <url>https://github.com/marcinzh</url>
    </developer>
  </developers>
)

//-------------------------------------------------

val cls = taskKey[Unit]("cls")
cls := { print("\u001b[0m\u001b[2J\u001bc") }

watchBeforeCommand := Watch.clearScreen
watchTriggeredMessage := Watch.clearScreenOnTrigger
watchForceTriggerOnAnyChange := true

lazy val runScriptName = settingKey[Option[String]]("Optional script name for makeRunScript")
lazy val makeRunScript = taskKey[Unit]("Generate a run script for the subproject")
makeRunScript := Def.uncached {
  val N = "\\\n"
  implicit val conv: xsbti.FileConverter = fileConverter.value

  val mainClass = (Compile / discoveredMainClasses).value.headOption
    .getOrElse(sys.error("No main class found in this subproject"))

  val cp = (Compile / fullClasspath).value
    .map(e => conv.toPath(e.data).toFile)
    .mkString(java.io.File.pathSeparator + N)

  val scriptName = runScriptName.?.value.flatten.getOrElse(s"run-${thisProject.value.id}.sh")
  val script = file(scriptName)
  IO.write(script, s"#!/bin/sh\njava -cp $N$cp$N $mainClass $$@")
  script.setExecutable(true)
  println(s"Script written to: ${script.getAbsolutePath}")
}
