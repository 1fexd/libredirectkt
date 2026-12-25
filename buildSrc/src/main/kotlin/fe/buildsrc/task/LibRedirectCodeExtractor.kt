package fe.buildsrc.task

import fe.buildsrc.BunLocator
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.AbstractExecTask
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import java.io.File
import javax.inject.Inject
import kotlin.io.path.pathString

abstract class LibRedirectCodeExtractor @Inject constructor(
    private val execOperations: ExecOperations
) : AbstractExecTask<LibRedirectCodeExtractor>(LibRedirectCodeExtractor::class.java) {
    @get:InputFile
    abstract val extractorJsPath: Property<File>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun extract() {
        val bunPath = BunLocator().bunPath(execOperations)?.pathString ?: error("Bun not found")
        val apiDir = outputDir.get().dir("api").asFile

        // TODO: Clean this up
        execOperations.exec {
            executable = bunPath
            args = listOf("install", "--frozen-lockfile", "--cwd", apiDir.absolutePath)
        }

        executable = bunPath
        args = listOf(extractorJsPath.get().toString(), outputDir.get().toString())
        environment("NODE_PATH", apiDir.resolve("node_modules").absolutePath)
        super.exec()
    }
}
