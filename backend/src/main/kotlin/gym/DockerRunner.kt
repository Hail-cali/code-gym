package gym

import org.springframework.stereotype.Service
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.util.UUID
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

data class RunResult(val status: String, val output: String)

/** Local, trusted-user MVP only. Never expose this service to the public internet. */
@Service
class DockerRunner {
    private val slots = Semaphore(1)
    fun run(source: String, tests: String): RunResult {
        if (!slots.tryAcquire()) throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Runner busy")
        var dir: java.nio.file.Path? = null
        var process: Process? = null
        val name = "kotlin-gym-${UUID.randomUUID()}"
        try {
            val workspace = Files.createTempDirectory("kotlin-gym-").toRealPath()
            dir = workspace
            Files.writeString(workspace.resolve("Submission.kt"), source)
            Files.writeString(workspace.resolve("Tests.kt"), tests)
            // Docker runs on the local machine; bind mounts are read-only.
            val command = listOf("docker", "run", "--rm", "--name", name,
                "--pull=never", "--network=none", "--read-only", "--cap-drop=ALL",
                "--security-opt=no-new-privileges", "--memory=1536m", "--cpus=2", "--pids-limit=128",
                "--user=65532:65532", "--log-driver=none", "--tmpfs", "/tmp:rw,exec,nosuid,size=256m",
                "--env", "HOME=/tmp", "--mount", "type=bind,source=$workspace,target=/input,readonly",
                "kotlin-gym-runner:0.1")
            // A non-root container user needs to traverse the host temporary directory.
            Files.setPosixFilePermissions(workspace, java.nio.file.attribute.PosixFilePermissions.fromString("r-xr-xr-x"))
            listOf("Submission.kt", "Tests.kt").forEach {
                Files.setPosixFilePermissions(workspace.resolve(it), java.nio.file.attribute.PosixFilePermissions.fromString("r--r--r--"))
            }
            val running = ProcessBuilder(command).redirectErrorStream(true).start()
            process = running
            val output = ByteArrayOutputStream()
            val reader = thread(isDaemon = true) {
                try {
                    running.inputStream.use { input ->
                        val bytes = ByteArray(4096)
                        while (true) {
                            val n = input.read(bytes)
                            if (n < 0) break
                            val remaining = 65_536 - output.size()
                            if (remaining > 0) output.write(bytes, 0, minOf(n, remaining))
                        }
                    }
                } catch (_: java.io.IOException) { }
            }
            val finished = running.waitFor(60, TimeUnit.SECONDS)
            if (!finished) {
                running.destroyForcibly()
                return RunResult("TIMEOUT", "Execution exceeded 60 seconds")
            }
            reader.join(2000)
            if (reader.isAlive) return RunResult("ERROR", "Could not collect runner output")
            val status = when (running.exitValue()) { 0 -> "PASSED"; 125, 126, 127 -> "ERROR"; else -> "FAILED" }
            return RunResult(status, output.toString(Charsets.UTF_8) + if (output.size() >= 65_536) "\n[output truncated]" else "")
        } catch (e: java.io.IOException) {
            return RunResult("ERROR", "Runner unavailable. Check Docker and the runner image.")
        } finally {
            process?.destroyForcibly()
            try {
                val cleanup = ProcessBuilder("docker", "rm", "-f", name).redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start()
                if (!cleanup.waitFor(5, TimeUnit.SECONDS)) cleanup.destroyForcibly()
            } catch (_: java.io.IOException) { }
            finally {
                try {
                    dir?.let {
                        Files.setPosixFilePermissions(it, java.nio.file.attribute.PosixFilePermissions.fromString("rwx------"))
                        it.toFile().deleteRecursively()
                    }
                } finally { slots.release() }
            }
        }
    }
}
