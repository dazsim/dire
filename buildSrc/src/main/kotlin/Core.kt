/** Workshop Core, bundled on every target (jar-in-jar). */
object Core {
    const val VERSION = "1.0.0-alpha.14"
    const val RANGE = "[1.0.0-alpha.14,2.0)"
    const val GROUP = "com.workshopcraft.workshopcore"
    const val MAVEN = "/workspace/mods/workshopcore-maven"
    fun artifact(loader: String, mc: String) = "$GROUP:workshopcore-$loader-$mc"
}
