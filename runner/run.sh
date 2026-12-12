#!/bin/sh
set -eu
kotlinc -J-Xmx768m /input/Submission.kt /input/Tests.kt -include-runtime -d /tmp/exercise.jar
java -Xmx256m -cp /tmp/exercise.jar TestsKt
