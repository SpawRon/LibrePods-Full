
import java.util.Properties

val props = Properties().apply {
    rootProject.file("version.properties").inputStream().use(::load)
}

val major = props.getProperty("major").toInt()
val minor = props.getProperty("minor").toInt()
val patch = props.getProperty("patch").toInt()
val stage = props.getProperty("stage").toString()
val buildNumber = props.getProperty("build").toInt()

val revision = props.getProperty("revision").toInt()
require(major in 0..99 && minor in 0..99 && patch in 0..99)
require(stage in setOf("alpha", "beta", "rc", "stable"))
require(buildNumber in 1..99 && revision in 1..1_899_999_996)

val upstreamVersion = "$major.$minor.$patch" +
    if (stage == "stable") "" else "-$stage.$buildNumber"
val appVersionName = "$upstreamVersion-r$revision"
// Existing installations use 200000004 and 200000006. Keep one sequence across branches.
val appVersionCode = 200_000_004 + revision

extensions.extraProperties["appVersionName"] = appVersionName
extensions.extraProperties["appVersionCode"] = appVersionCode

tasks.register("printAppVersion") {
    description = "Prints the current app version."

    val name = appVersionName
    val code = appVersionCode

    doLast {
        println("VERSION_NAME=$name")
        println("VERSION_CODE=$code")
    }
}

